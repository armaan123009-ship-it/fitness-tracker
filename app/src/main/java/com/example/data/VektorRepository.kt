package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class VektorRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to sync your Vektor data.")

    private fun <T> Flow<T>.guardFirestoreErrors(uid: String, path: String, op: OperationType): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val toLog = firestoreError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(toLog, op, path)
            }
            throw error
        }

    // --- Profile ---

    fun observeProfile(uid: String): Flow<UserProfile?> = flow {
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .guardFirestoreErrors(uid, path, OperationType.GET)
        )
    }

    suspend fun upsertProfile(profile: UserProfile, isExisting: Boolean): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            path = docRef.path
            val safeName = profile.displayName.trim().ifBlank { "Athlete" }.take(100)
            val safeWeight = profile.weightKg.coerceIn(20.0, 300.0)
            val safeHeight = profile.heightCm.coerceIn(80.0, 250.0)
            val safeUnit = UnitSystem.fromRaw(profile.unitSystem).name
            val safeWater = profile.dailyWaterGoalMl.coerceIn(500L, 10000L)
            val safeProtein = profile.dailyProteinGoalG.coerceIn(20L, 500L)
            val safeCal = profile.dailyCalorieBurnGoal.coerceIn(100L, 5000L)

            if (isExisting) {
                val updates = mutableMapOf<String, Any?>(
                    "displayName" to safeName,
                    "weightKg" to safeWeight,
                    "heightCm" to safeHeight,
                    "unitSystem" to safeUnit,
                    "dailyWaterGoalMl" to safeWater,
                    "dailyProteinGoalG" to safeProtein,
                    "dailyCalorieBurnGoal" to safeCal,
                    "remindersEnabled" to profile.remindersEnabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                profile.email?.takeIf { it.isNotBlank() }?.let { updates["email"] = it.take(150) }
                docRef.update(updates.filterValues { it != null }).await()
            } else {
                val payload = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to profile.email?.takeIf { it.isNotBlank() }?.take(150),
                    "weightKg" to safeWeight,
                    "heightCm" to safeHeight,
                    "unitSystem" to safeUnit,
                    "dailyWaterGoalMl" to safeWater,
                    "dailyProteinGoalG" to safeProtein,
                    "dailyCalorieBurnGoal" to safeCal,
                    "remindersEnabled" to profile.remindersEnabled,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isExisting) OperationType.UPDATE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- Activities (Run / Walk / Cycle) ---

    fun observeActivities(uid: String): Flow<List<ActivityRecord>> = flow {
        val path = "users/$uid/activities"
        emitAll(
            db.collection("users").document(uid).collection("activities")
                .orderBy("startedAtMillis", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ActivityRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .guardFirestoreErrors(uid, path, OperationType.LIST)
        )
    }

    suspend fun saveActivity(record: ActivityRecord): Result<String> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/activities"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("activities").document()
            path = docRef.path
            val boundedPoints = record.routePoints.take(500).map {
                mapOf("lat" to it.lat, "lng" to it.lng, "alt" to it.alt, "t" to it.t)
            }
            val boundedSplits = record.splits.take(200).map {
                mapOf("km" to it.km, "sec" to it.sec)
            }
            val payload = mapOf(
                "userId" to uid,
                "type" to ActivityType.fromRaw(record.type).name,
                "title" to record.title.trim().ifBlank { "Outdoor Activity" }.take(100),
                "distanceMeters" to record.distanceMeters.coerceIn(0.0, 1_000_000.0),
                "durationSeconds" to record.durationSeconds.coerceIn(0L, 604_800L),
                "avgPaceSecPerKm" to record.avgPaceSecPerKm.coerceIn(0.0, 36_000.0),
                "elevationGainMeters" to record.elevationGainMeters.coerceIn(0.0, 50_000.0),
                "caloriesBurned" to record.caloriesBurned.coerceIn(0.0, 50_000.0),
                "routePoints" to boundedPoints,
                "splits" to boundedSplits,
                "notes" to record.notes.take(500),
                "syncedToHealth" to record.syncedToHealth,
                "startedAtMillis" to (if (record.startedAtMillis > 0L) record.startedAtMillis else System.currentTimeMillis()),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun markActivitySynced(activityId: String, synced: Boolean): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/activities/$activityId"
        return try {
            val uid = requireUserId()
            require(activityId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("activities").document(activityId)
            path = docRef.path
            docRef.update(mapOf("syncedToHealth" to synced, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteActivity(activityId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/activities/$activityId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("activities").document(activityId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Saved Routes ---

    fun observeSavedRoutes(uid: String): Flow<List<SavedRoute>> = flow {
        val path = "users/$uid/savedRoutes"
        emitAll(
            db.collection("users").document(uid).collection("savedRoutes")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SavedRoute::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .guardFirestoreErrors(uid, path, OperationType.LIST)
        )
    }

    suspend fun saveRoute(route: SavedRoute): Result<String> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/savedRoutes"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("savedRoutes").document()
            path = docRef.path
            val boundedWaypoints = route.waypoints.take(200).map {
                mapOf("lat" to it.lat, "lng" to it.lng, "alt" to it.alt)
            }
            val payload = mapOf(
                "userId" to uid,
                "name" to route.name.trim().ifBlank { "Suggested Route" }.take(120),
                "activityType" to ActivityType.fromRaw(route.activityType).name,
                "distanceKm" to route.distanceKm.coerceIn(0.1, 500.0),
                "elevationGainM" to route.elevationGainM.coerceIn(0.0, 20_000.0),
                "difficulty" to RouteDifficulty.fromRaw(route.difficulty).name,
                "terrainType" to route.terrainType.trim().ifBlank { "Loop" }.take(60),
                "surface" to route.surface.trim().ifBlank { "Mixed" }.take(80),
                "summary" to route.summary.take(500),
                "safetyNotes" to route.safetyNotes.take(400),
                "waypoints" to boundedWaypoints,
                "aiSuggested" to route.aiSuggested,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteRoute(routeId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/savedRoutes/$routeId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("savedRoutes").document(routeId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Home & Gym Workouts ---

    fun observeWorkouts(uid: String): Flow<List<WorkoutSession>> = flow {
        val path = "users/$uid/workouts"
        emitAll(
            db.collection("users").document(uid).collection("workouts")
                .snapshots()
                .map { snap ->
                    snap.toObjects(WorkoutSession::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .guardFirestoreErrors(uid, path, OperationType.LIST)
        )
    }

    suspend fun saveWorkout(session: WorkoutSession): Result<String> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/workouts"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("workouts").document()
            path = docRef.path
            val boundedLoad = session.muscleGroupLoad.entries.take(20)
                .associate { it.key to it.value.coerceIn(0.0, 1.0) }
            val boundedExercises = session.exercises.take(40).map { ex ->
                mapOf(
                    "name" to ex.name.take(80),
                    "muscleGroup" to ex.muscleGroup.take(40),
                    "sets" to ex.sets.take(20).map { s ->
                        mapOf("reps" to s.reps.coerceAtLeast(0L), "weightKg" to s.weightKg.coerceAtLeast(0.0), "done" to s.done)
                    }
                )
            }
            val payload = mapOf(
                "userId" to uid,
                "title" to session.title.trim().ifBlank { "Strength Session" }.take(120),
                "environment" to WorkoutEnvironment.fromRaw(session.environment).name,
                "durationSeconds" to session.durationSeconds.coerceIn(0L, 86_400L),
                "caloriesBurned" to session.caloriesBurned.coerceIn(0.0, 10_000.0),
                "totalVolumeKg" to session.totalVolumeKg.coerceIn(0.0, 500_000.0),
                "muscleGroupLoad" to boundedLoad,
                "exercises" to boundedExercises,
                "syncedToHealth" to session.syncedToHealth,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun markWorkoutSynced(workoutId: String, synced: Boolean): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/workouts/$workoutId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("workouts").document(workoutId)
            path = docRef.path
            docRef.update(mapOf("syncedToHealth" to synced, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteWorkout(workoutId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/workouts/$workoutId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("workouts").document(workoutId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Fuel Logs (Water & Protein) ---

    fun observeFuelLogs(uid: String): Flow<List<FuelLog>> = flow {
        val path = "users/$uid/fuelLogs"
        emitAll(
            db.collection("users").document(uid).collection("fuelLogs")
                .snapshots()
                .map { snap ->
                    snap.toObjects(FuelLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .guardFirestoreErrors(uid, path, OperationType.LIST)
        )
    }

    suspend fun addFuelLog(
        category: FuelCategory,
        label: String,
        amount: Double,
        calories: Double = 0.0,
        dateKey: String = todayDateKey()
    ): Result<String> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/fuelLogs"
        return try {
            val uid = requireUserId()
            val safeAmount = amount.coerceIn(1.0, 10_000.0)
            val safeCal = calories.coerceIn(0.0, 10_000.0)
            val docRef = db.collection("users").document(uid).collection("fuelLogs").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "dateKey" to dateKey,
                "category" to category.name,
                "label" to label.trim().ifBlank { category.label }.take(100),
                "amount" to safeAmount,
                "calories" to safeCal,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteFuelLog(logId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/fuelLogs/$logId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("fuelLogs").document(logId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Scheduled Runs & Calendar ---

    fun observeScheduledRuns(uid: String): Flow<List<ScheduledRun>> = flow {
        val path = "users/$uid/scheduledRuns"
        emitAll(
            db.collection("users").document(uid).collection("scheduledRuns")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ScheduledRun::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.scheduledTimeMillis }
                }
                .guardFirestoreErrors(uid, path, OperationType.LIST)
        )
    }

    suspend fun addScheduledRun(run: ScheduledRun): Result<String> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/scheduledRuns"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("scheduledRuns").document()
            path = docRef.path
            val validTypes = setOf("RUN", "WALK", "CYCLE", "GYM", "HOME")
            val safeType = if (run.activityType in validTypes) run.activityType else "RUN"
            val payload = mapOf(
                "userId" to uid,
                "title" to run.title.trim().ifBlank { "Scheduled Session" }.take(120),
                "activityType" to safeType,
                "targetDistanceKm" to run.targetDistanceKm.coerceIn(0.0, 500.0),
                "scheduledTimeMillis" to (if (run.scheduledTimeMillis > 0L) run.scheduledTimeMillis else System.currentTimeMillis() + 86_400_000L),
                "reminderMinutesBefore" to run.reminderMinutesBefore.coerceIn(0L, 1440L),
                "calendarAdded" to run.calendarAdded,
                "notificationScheduled" to run.notificationScheduled,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteScheduledRun(scheduleId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/scheduledRuns/$scheduleId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("scheduledRuns").document(scheduleId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Community Arena: Leaderboard, Challenges, Clubs & Ghost Runs ---

    fun observeWeeklyLeaderboard(uid: String, weekKey: String): Flow<List<LeaderboardEntry>> = flow {
        val path = "leaderboard"
        emitAll(
            db.collection("leaderboard")
                .whereEqualTo("weekKey", weekKey)
                .snapshots()
                .map { snap ->
                    snap.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.score }
                }
                .guardFirestoreErrors(uid, path, OperationType.LIST)
        )
    }

    suspend fun upsertLeaderboardScore(
        displayName: String,
        primaryMode: ActivityType,
        scoreDelta: Long,
        distanceKmDelta: Double,
        streakDays: Long
    ): Result<Unit> {
        var path = "leaderboard"
        return try {
            val uid = requireUserId()
            val weekKey = CommunityScoringEngine.currentWeekKey()
            val entryId = "${weekKey}_$uid"
            val docRef = db.collection("leaderboard").document(entryId)
            path = docRef.path
            val snap = docRef.get().await()
            val safeName = displayName.trim().ifBlank { "Athlete" }.take(100)
            if (snap.exists()) {
                val prevScore = (snap.get("score") as? Number)?.toLong() ?: 0L
                val prevDist = (snap.get("distanceKm") as? Number)?.toDouble() ?: 0.0
                val prevCount = (snap.get("activityCount") as? Number)?.toLong() ?: 0L
                docRef.update(
                    mapOf(
                        "displayName" to safeName,
                        "primaryMode" to primaryMode.name,
                        "score" to (prevScore + scoreDelta.coerceAtLeast(0L)).coerceIn(0L, 1_000_000L),
                        "distanceKm" to (prevDist + distanceKmDelta.coerceAtLeast(0.0)).coerceIn(0.0, 10_000.0),
                        "streakDays" to streakDays.coerceIn(0L, 3650L),
                        "activityCount" to (prevCount + 1L).coerceIn(0L, 1000L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "weekKey" to weekKey,
                        "displayName" to safeName,
                        "primaryMode" to primaryMode.name,
                        "score" to scoreDelta.coerceIn(0L, 1_000_000L),
                        "distanceKm" to distanceKmDelta.coerceIn(0.0, 10_000.0),
                        "streakDays" to streakDays.coerceIn(0L, 3650L),
                        "activityCount" to 1L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeChallenges(uid: String): Flow<List<GroupChallenge>> = flow {
        val path = "challenges"
        emitAll(
            db.collection("challenges")
                .snapshots()
                .map { snap ->
                    snap.toObjects(GroupChallenge::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.endsAtMillis }
                }
                .guardFirestoreErrors(uid, path, OperationType.LIST)
        )
    }

    suspend fun createChallenge(
        title: String,
        description: String,
        activityType: ActivityType,
        targetKm: Double,
        durationDays: Int,
        displayName: String
    ): Result<String> {
        var path = "challenges"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("challenges").document()
            path = docRef.path
            val safeName = displayName.trim().ifBlank { "Athlete" }.take(60)
            val endsAt = System.currentTimeMillis() + durationDays.coerceIn(1, 90).toLong() * 86_400_000L
            docRef.set(
                mapOf(
                    "title" to title.trim().ifBlank { "Community Challenge" }.take(100),
                    "description" to description.trim().take(300),
                    "activityType" to activityType.name,
                    "targetKm" to targetKm.coerceIn(1.0, 2000.0),
                    "endsAtMillis" to endsAt,
                    "creatorUid" to uid,
                    "memberUids" to listOf(uid),
                    "memberNames" to mapOf(uid to safeName),
                    "memberProgressKm" to mapOf(uid to 0.0),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinChallenge(challenge: GroupChallenge, displayName: String): Result<Unit> {
        var path = "challenges/${challenge.id}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("challenges").document(challenge.id)
            path = docRef.path
            val safeName = displayName.trim().ifBlank { "Athlete" }.take(60)
            val newMembers = (challenge.memberUids + uid).distinct().take(200)
            val newNames = challenge.memberNames.toMutableMap().apply { put(uid, safeName) }
            val newProgress = challenge.memberProgressKm.toMutableMap().apply { putIfAbsent(uid, 0.0) }
            docRef.update(
                mapOf(
                    "memberUids" to newMembers,
                    "memberNames" to newNames,
                    "memberProgressKm" to newProgress,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addChallengeProgress(challenge: GroupChallenge, distanceKmDelta: Double, displayName: String): Result<Unit> {
        var path = "challenges/${challenge.id}"
        return try {
            val uid = requireUserId()
            if (uid !in challenge.memberUids) return Result.success(Unit)
            val docRef = db.collection("challenges").document(challenge.id)
            path = docRef.path
            val safeName = displayName.trim().ifBlank { "Athlete" }.take(60)
            val newNames = challenge.memberNames.toMutableMap().apply { put(uid, safeName) }
            val newProgress = challenge.memberProgressKm.toMutableMap().apply {
                val cur = this[uid] ?: 0.0
                put(uid, (cur + distanceKmDelta.coerceAtLeast(0.0)).coerceAtMost(challenge.targetKm * 5.0))
            }
            docRef.update(
                mapOf(
                    "memberUids" to challenge.memberUids,
                    "memberNames" to newNames,
                    "memberProgressKm" to newProgress,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeMyClubs(uid: String): Flow<List<RunningClub>> = flow {
        val path = "clubs"
        emitAll(
            db.collection("clubs")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(RunningClub::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .guardFirestoreErrors(uid, path, OperationType.LIST)
        )
    }

    suspend fun createClub(name: String, description: String, displayName: String): Result<String> {
        var path = "clubs"
        return try {
            val uid = requireUserId()
            val code = CommunityScoringEngine.generateClubCode()
            val docRef = db.collection("clubs").document(code)
            path = docRef.path
            val safeName = displayName.trim().ifBlank { "Athlete" }.take(60)
            docRef.set(
                mapOf(
                    "code" to code,
                    "name" to name.trim().ifBlank { "Vektor Crew" }.take(80),
                    "description" to description.trim().take(240),
                    "ownerUid" to uid,
                    "memberUids" to listOf(uid),
                    "memberNames" to mapOf(uid to safeName),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(code)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinClubByCode(rawCode: String, displayName: String): Result<String> {
        val code = rawCode.trim().uppercase(Locale.US)
        if (!code.matches(Regex("^[A-Z0-9]{6}$"))) {
            return Result.failure(IllegalArgumentException("Enter a valid 6-character club invite code."))
        }
        var path = "clubs/$code"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("clubs").document(code)
            path = docRef.path
            val snap = docRef.get().await()
            if (!snap.exists()) {
                return Result.failure(IllegalArgumentException("No club found with code $code."))
            }
            val club = snap.toObject(RunningClub::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("Could not read club data."))
            val safeName = displayName.trim().ifBlank { "Athlete" }.take(60)
            val newMembers = (club.memberUids + uid).distinct().take(100)
            val newNames = club.memberNames.toMutableMap().apply { put(uid, safeName) }
            docRef.update(
                mapOf(
                    "memberUids" to newMembers,
                    "memberNames" to newNames,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(club.name)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeGhostRuns(uid: String): Flow<List<GhostRun>> = flow {
        val path = "ghostRuns"
        emitAll(
            db.collection("ghostRuns")
                .snapshots()
                .map { snap ->
                    snap.toObjects(GhostRun::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .guardFirestoreErrors(uid, path, OperationType.LIST)
        )
    }

    suspend fun publishGhostRun(activity: ActivityRecord, displayName: String): Result<String> {
        var path = "ghostRuns"
        return try {
            val uid = requireUserId()
            val distKm = (activity.distanceMeters / 1000.0).coerceIn(0.1, 500.0)
            val durSec = activity.durationSeconds.coerceIn(30L, 604_800L)
            val avgPace = (activity.avgPaceSecPerKm.takeIf { it >= 60.0 } ?: (durSec / distKm)).coerceIn(60.0, 36_000.0)
            val docRef = db.collection("ghostRuns").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "displayName" to displayName.trim().ifBlank { "Athlete" }.take(100),
                    "title" to activity.title.trim().ifBlank { "Tempo Ghost" }.take(100),
                    "activityType" to ActivityType.fromRaw(activity.type).name,
                    "distanceKm" to distKm,
                    "durationSeconds" to durSec,
                    "avgPaceSecPerKm" to avgPace,
                    "elevationGainM" to activity.elevationGainMeters.coerceIn(0.0, 20_000.0),
                    "splitPaceSecs" to activity.splits.take(100).map { it.sec.coerceAtLeast(60L) },
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    companion object {
        fun todayDateKey(): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
}
