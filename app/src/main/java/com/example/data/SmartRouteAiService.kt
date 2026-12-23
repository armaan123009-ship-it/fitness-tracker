package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "SmartRouteAi"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class SmartRouteAiService {

    private val waypointSchema = Schema.obj(
        properties = mapOf(
            "lat" to Schema.double(description = "Latitude near the requested start point"),
            "lng" to Schema.double(description = "Longitude near the requested start point"),
            "alt" to Schema.double(description = "Realistic elevation in meters above sea level")
        )
    )

    private val routeResponseSchema = Schema.obj(
        properties = mapOf(
            "routes" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "name" to Schema.string(description = "Memorable route title"),
                        "distanceKm" to Schema.double(description = "Estimated total route distance in km"),
                        "elevationGainM" to Schema.double(description = "Total positive elevation gain in meters"),
                        "difficulty" to Schema.enumeration(
                            values = listOf("EASY", "MODERATE", "CHALLENGING"),
                            description = "Route difficulty"
                        ),
                        "terrainType" to Schema.string(description = "e.g. Scenic Loop, Rolling Hills, Flat Tempo, Waterfront"),
                        "surface" to Schema.string(description = "e.g. Paved path, Mixed gravel, Trail"),
                        "summary" to Schema.string(description = "Concise 1-2 sentence overview of route flow"),
                        "safetyNotes" to Schema.string(description = "Lighting, traffic crossings, or hydration notes"),
                        "waypoints" to Schema.array(
                            items = waypointSchema,
                            description = "10 to 16 sequential GPS waypoints forming the route"
                        )
                    )
                ),
                description = "Exactly 3 tailored route suggestions"
            )
        )
    )

    private fun routeConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = routeResponseSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = routeConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = routeConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary route model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary route model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun suggestRoutes(
        centerLat: Double,
        centerLng: Double,
        activityType: ActivityType,
        targetDistanceKm: Double,
        terrainPreference: String,
        areaHint: String
    ): Result<List<SavedRoute>> {
        val locationLabel = areaHint.trim().ifBlank { "the current GPS coordinates" }
        val prompt = """
            Suggest 3 distinct, realistic ${activityType.label.lowercase()} routes starting and ending near latitude ${"%.5f".format(centerLat)}, longitude ${"%.5f".format(centerLng)} ($locationLabel).
            Target distance: approximately ${"%.1f".format(targetDistanceKm)} km per route.
            Preferred vibe/terrain: $terrainPreference.
            For each route, produce 12 ordered GPS waypoints closely anchored around (${"%.5f".format(centerLat)}, ${"%.5f".format(centerLng)}) forming a smooth, realistic geographic shape (such as a loop or out-and-back) whose total span matches ${"%.1f".format(targetDistanceKm)} km, with realistic gradual elevation (`alt` in meters) suited to the terrain.
            Include concise summary and practical safety/hydration tips.
        """.trimIndent()

        return try {
            val rawJson = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
            if (rawJson.isBlank()) {
                return Result.failure(IllegalStateException("Route suggestion service returned an empty response."))
            }
            val parsed = parseRoutesJson(rawJson, activityType)
            if (parsed.isEmpty()) {
                Result.failure(IllegalStateException("No routes could be generated for those parameters."))
            } else {
                Result.success(parsed)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Route suggestion timed out", e)
            Result.failure(IllegalStateException("Route generation timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Route suggestion failed", e)
            Result.failure(e)
        }
    }

    private fun parseRoutesJson(rawJson: String, activityType: ActivityType): List<SavedRoute> {
        val root = JSONObject(rawJson)
        val routesArray = root.optJSONArray("routes") ?: return emptyList()
        val results = mutableListOf<SavedRoute>()
        for (i in 0 until routesArray.length()) {
            val obj = routesArray.optJSONObject(i) ?: continue
            val wpArray = obj.optJSONArray("waypoints")
            val waypoints = mutableListOf<RouteWaypoint>()
            if (wpArray != null) {
                for (j in 0 until wpArray.length()) {
                    val wp = wpArray.optJSONObject(j) ?: continue
                    waypoints.add(
                        RouteWaypoint(
                            lat = wp.optDouble("lat", 0.0),
                            lng = wp.optDouble("lng", 0.0),
                            alt = wp.optDouble("alt", 0.0)
                        )
                    )
                }
            }
            results.add(
                SavedRoute(
                    name = obj.optString("name", "Suggested ${activityType.label} Route"),
                    activityType = activityType.name,
                    distanceKm = obj.optDouble("distanceKm", 5.0).coerceIn(0.1, 500.0),
                    elevationGainM = obj.optDouble("elevationGainM", 25.0).coerceIn(0.0, 20000.0),
                    difficulty = RouteDifficulty.fromRaw(obj.optString("difficulty", "MODERATE")).name,
                    terrainType = obj.optString("terrainType", "Loop"),
                    surface = obj.optString("surface", "Paved"),
                    summary = obj.optString("summary", ""),
                    safetyNotes = obj.optString("safetyNotes", ""),
                    waypoints = waypoints,
                    aiSuggested = true
                )
            )
        }
        return results
    }

    // --- Post-Run Personalized Motivational Quote (Streaming) ---

    private fun quoteConfig(level: ThinkingLevel) = generationConfig {
        maxOutputTokens = 1024
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryQuoteModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = quoteConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackQuoteModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = quoteConfig(ThinkingLevel.MINIMAL)
        )
    }

    suspend fun streamPostRunQuote(
        athleteName: String,
        activity: ActivityRecord,
        streakDays: Long,
        scoreEarned: Long,
        beatGhost: Boolean?,
        onDelta: (String) -> Unit
    ): Result<String> {
        val km = "%.2f".format(activity.distanceMeters / 1000.0)
        val mins = (activity.durationSeconds / 60L).coerceAtLeast(1L)
        val elev = "%.0f".format(activity.elevationGainMeters)
        val ghostLine = when (beatGhost) {
            true -> "They even beat a community ghost runner!"
            false -> "They pushed hard against a tough ghost pacer."
            null -> ""
        }
        val prompt = """
            You are Vektor Coach, a sharp, warm, motivating stylized 3D athletic coach.
            ${athleteName.ifBlank { "Athlete" }} just finished a ${activity.type.lowercase()} session:
            $km km in $mins minutes, +$elev m climb, earned $scoreEarned points, current active streak: $streakDays day(s). $ghostLine
            Write ONE inspiring, memorable, punchy motivational quote + 1 short coaching compliment (2 sentences total, under 36 words, no emojis, no quotes around it). Keep it energizing, genuine, and positive.
        """.trimIndent()

        return try {
            val resultText = try {
                withTimeout(PRIMARY_TIMEOUT_MS) {
                    val buf = StringBuilder()
                    primaryQuoteModel.generateContentStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buf.append(delta)
                            onDelta(buf.toString())
                        }
                    }
                    buf.toString()
                }
            } catch (e: TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                Log.w(TAG, "Primary quote model timed out; falling back", e)
                withTimeout(FALLBACK_TIMEOUT_MS) {
                    val buf = StringBuilder()
                    fallbackQuoteModel.generateContentStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buf.append(delta)
                            onDelta(buf.toString())
                        }
                    }
                    buf.toString()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (!isTransientFailure(e)) throw e
                Log.w(TAG, "Primary quote model transient error; falling back", e)
                withTimeout(FALLBACK_TIMEOUT_MS) {
                    val buf = StringBuilder()
                    fallbackQuoteModel.generateContentStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buf.append(delta)
                            onDelta(buf.toString())
                        }
                    }
                    buf.toString()
                }
            }
            if (resultText.isBlank()) {
                Result.failure(IllegalStateException("Coach returned an empty quote."))
            } else {
                Result.success(resultText.trim())
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Quote generation timed out", e)
            Result.failure(IllegalStateException("Coach quote timed out. Tap retry to load."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Quote generation failed", e)
            Result.failure(e)
        }
    }
}
