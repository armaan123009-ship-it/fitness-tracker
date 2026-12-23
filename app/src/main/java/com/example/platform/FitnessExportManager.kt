package com.example.platform

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.CalendarContract
import androidx.core.content.FileProvider
import com.example.data.ActivityRecord
import com.example.data.ActivityType
import com.example.data.FuelLog
import com.example.data.SavedRoute
import com.example.data.ScheduledRun
import com.example.data.UnitSystem
import com.example.data.WorkoutSession
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object FitnessExportManager {

    private fun exportsDir(context: Context): File =
        File(context.cacheDir, "exports").apply { mkdirs() }

    private fun isoUtc(millis: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date(millis))
    }

    private fun escapeXml(input: String): String =
        input.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")

    private fun escapeCsv(input: String): String =
        if (input.contains(',') || input.contains('"') || input.contains('\n')) {
            "\"${input.replace("\"", "\"\"")}\""
        } else input

    fun createActivityGpxFile(context: Context, activity: ActivityRecord): File {
        val safeName = activity.title.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(32).ifBlank { "activity" }
        val file = File(exportsDir(context), "vektor_${safeName}.gpx")
        val typeTag = when (ActivityType.fromRaw(activity.type)) {
            ActivityType.RUN -> "running"
            ActivityType.WALK -> "walking"
            ActivityType.CYCLE -> "cycling"
        }
        val sb = StringBuilder()
        sb.appendLine("""<?xml version="1.0" encoding="UTF-8"?>""")
        sb.appendLine("""<gpx version="1.1" creator="Vektor Android" xmlns="http://www.topografix.com/GPX/1/1">""")
        sb.appendLine("""  <metadata><name>${escapeXml(activity.title)}</name><time>${isoUtc(activity.startedAtMillis)}</time></metadata>""")
        sb.appendLine("""  <trk><name>${escapeXml(activity.title)}</name><type>$typeTag</type><trkseg>""")
        activity.routePoints.forEach { pt ->
            val pointTime = isoUtc(activity.startedAtMillis + pt.t * 1000L)
            sb.appendLine("""    <trkpt lat="${pt.lat}" lon="${pt.lng}"><ele>${"%.1f".format(Locale.US, pt.alt)}</ele><time>$pointTime</time></trkpt>""")
        }
        sb.appendLine("""  </trkseg></trk>""")
        sb.appendLine("""</gpx>""")
        file.writeText(sb.toString(), Charsets.UTF_8)
        return file
    }

    fun createRouteGpxFile(context: Context, route: SavedRoute): File {
        val safeName = route.name.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(32).ifBlank { "route" }
        val file = File(exportsDir(context), "vektor_route_${safeName}.gpx")
        val sb = StringBuilder()
        sb.appendLine("""<?xml version="1.0" encoding="UTF-8"?>""")
        sb.appendLine("""<gpx version="1.1" creator="Vektor Android" xmlns="http://www.topografix.com/GPX/1/1">""")
        sb.appendLine("""  <rte><name>${escapeXml(route.name)}</name>""")
        route.waypoints.forEach { wp ->
            sb.appendLine("""    <rtept lat="${wp.lat}" lon="${wp.lng}"><ele>${"%.1f".format(Locale.US, wp.alt)}</ele></rtept>""")
        }
        sb.appendLine("""  </rte>""")
        sb.appendLine("""</gpx>""")
        file.writeText(sb.toString(), Charsets.UTF_8)
        return file
    }

    fun createFullCsvFile(
        context: Context,
        activities: List<ActivityRecord>,
        workouts: List<WorkoutSession>,
        fuelLogs: List<FuelLog>
    ): File {
        val file = File(exportsDir(context), "vektor_fitness_export.csv")
        val sb = StringBuilder()
        sb.appendLine("Section,Date,Type,Title,PrimaryMetric,Unit,DurationSec,ElevationM,CaloriesKcal,VolumeKg")
        activities.forEach { a ->
            sb.appendLine(
                listOf(
                    "ACTIVITY",
                    isoUtc(a.startedAtMillis),
                    a.type,
                    escapeCsv(a.title),
                    "%.2f".format(Locale.US, a.distanceMeters / 1000.0),
                    "km",
                    a.durationSeconds,
                    "%.1f".format(Locale.US, a.elevationGainMeters),
                    "%.0f".format(Locale.US, a.caloriesBurned),
                    ""
                ).joinToString(",")
            )
        }
        workouts.forEach { w ->
            val date = w.createdAt?.toDate()?.time ?: System.currentTimeMillis()
            sb.appendLine(
                listOf(
                    "WORKOUT",
                    isoUtc(date),
                    w.environment,
                    escapeCsv(w.title),
                    w.exercises.size.toString(),
                    "exercises",
                    w.durationSeconds,
                    "",
                    "%.0f".format(Locale.US, w.caloriesBurned),
                    "%.1f".format(Locale.US, w.totalVolumeKg)
                ).joinToString(",")
            )
        }
        fuelLogs.forEach { f ->
            sb.appendLine(
                listOf(
                    "FUEL",
                    f.dateKey,
                    f.category,
                    escapeCsv(f.label),
                    "%.1f".format(Locale.US, f.amount),
                    if (f.category == "WATER") "ml" else "g",
                    "",
                    "",
                    "%.0f".format(Locale.US, f.calories),
                    ""
                ).joinToString(",")
            )
        }
        file.writeText(sb.toString(), Charsets.UTF_8)
        return file
    }

    fun shareFile(context: Context, file: File, mimeType: String, subject: String): Result<Unit> {
        return try {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, subject)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, subject).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun launchEmailSummaryDraft(
        context: Context,
        recipientEmail: String?,
        activities: List<ActivityRecord>,
        workouts: List<WorkoutSession>,
        todayWaterMl: Double,
        todayProteinG: Double,
        unitSystem: UnitSystem
    ): Result<Unit> {
        val totalKm = activities.sumOf { it.distanceMeters } / 1000.0
        val totalCal = activities.sumOf { it.caloriesBurned } + workouts.sumOf { it.caloriesBurned }
        val totalElev = activities.sumOf { it.elevationGainMeters }
        val distText = if (unitSystem == UnitSystem.IMPERIAL) "${"%.2f".format(totalKm * 0.621371)} mi" else "${"%.2f".format(totalKm)} km"
        val body = buildString {
            appendLine("Vektor Kinetic Telemetry Digest")
            appendLine("-------------------------------")
            appendLine("Outdoor Activities Logged: ${activities.size}")
            appendLine("Total Distance: $distText")
            appendLine("Elevation Gain: ${"%.0f".format(totalElev)} m")
            appendLine("Strength Workouts Logged: ${workouts.size}")
            appendLine("Estimated Calories Burned: ${"%.0f".format(totalCal)} kcal")
            appendLine("Today's Water Intake: ${"%.0f".format(todayWaterMl)} ml")
            appendLine("Today's Protein Intake: ${"%.0f".format(todayProteinG)} g")
            if (activities.isNotEmpty()) {
                appendLine()
                appendLine("Recent Sessions:")
                activities.take(5).forEach { act ->
                    val d = if (unitSystem == UnitSystem.IMPERIAL) "${"%.2f".format((act.distanceMeters / 1000.0) * 0.621371)} mi" else "${"%.2f".format(act.distanceMeters / 1000.0)} km"
                    appendLine("• [${act.type}] ${act.title} — $d, ${formatDuration(act.durationSeconds)}, ${"%.0f".format(act.caloriesBurned)} kcal")
                }
            }
        }
        return try {
            val mailUri = Uri.parse("mailto:${recipientEmail.orEmpty()}")
            val intent = Intent(Intent.ACTION_SENDTO, mailUri).apply {
                putExtra(Intent.EXTRA_SUBJECT, "Vektor Performance Summary — $distText")
                putExtra(Intent.EXTRA_TEXT, body)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            Result.success(Unit)
        } catch (_: ActivityNotFoundException) {
            try {
                val fallback = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Vektor Performance Summary — $distText")
                    putExtra(Intent.EXTRA_TEXT, body)
                }
                context.startActivity(Intent.createChooser(fallback, "Send Vektor Summary").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun launchCalendarEventIntent(context: Context, scheduledRun: ScheduledRun): Result<Unit> {
        return try {
            val endMillis = scheduledRun.scheduledTimeMillis + 60L * 60L * 1000L
            val desc = if (scheduledRun.targetDistanceKm > 0) {
                "Vektor ${scheduledRun.activityType} · Target ${"%.1f".format(scheduledRun.targetDistanceKm)} km"
            } else {
                "Vektor ${scheduledRun.activityType} session"
            }
            val intent = Intent(Intent.ACTION_INSERT).apply {
                data = CalendarContract.Events.CONTENT_URI
                putExtra(CalendarContract.Events.TITLE, "Vektor: ${scheduledRun.title}")
                putExtra(CalendarContract.Events.DESCRIPTION, desc)
                putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, scheduledRun.scheduledTimeMillis)
                putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endMillis)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun openRouteInGoogleMaps(context: Context, waypoints: List<com.example.data.RouteWaypoint>): Result<Unit> {
        if (waypoints.isEmpty()) return Result.failure(IllegalArgumentException("Route has no waypoints"))
        return try {
            val origin = waypoints.first()
            val dest = waypoints.last()
            val uri = Uri.parse(
                "https://www.google.com/maps/dir/?api=1&origin=${origin.lat},${origin.lng}&destination=${dest.lat},${dest.lng}&travelmode=walking"
            )
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

fun formatDuration(seconds: Long): String {
    val hrs = seconds / 3600
    val mins = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hrs > 0) "%d:%02d:%02d".format(hrs, mins, secs)
    else "%02d:%02d".format(mins, secs)
}

fun formatPace(secPerKm: Double, unitSystem: UnitSystem): String {
    if (secPerKm <= 0.0 || secPerKm.isNaN() || secPerKm.isInfinite()) return "--:--"
    val adjusted = if (unitSystem == UnitSystem.IMPERIAL) secPerKm * 1.60934 else secPerKm
    val clamped = adjusted.coerceAtMost(3599.0).toLong()
    val unit = if (unitSystem == UnitSystem.IMPERIAL) "/mi" else "/km"
    return "%d:%02d%s".format(clamped / 60, clamped % 60, unit)
}

fun formatDistance(meters: Double, unitSystem: UnitSystem): String {
    val km = meters / 1000.0
    return if (unitSystem == UnitSystem.IMPERIAL) {
        "${"%.2f".format(km * 0.621371)} mi"
    } else {
        "${"%.2f".format(km)} km"
    }
}
