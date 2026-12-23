package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class ActivityType(val label: String, val met: Double) {
    RUN("Run", 9.8),
    WALK("Walk", 3.8),
    CYCLE("Cycle", 7.5);

    companion object {
        fun fromRaw(raw: String?): ActivityType =
            entries.firstOrNull { it.name == raw } ?: RUN
    }
}

enum class UnitSystem(val distanceUnit: String, val weightUnit: String) {
    METRIC("km", "kg"),
    IMPERIAL("mi", "lbs");

    companion object {
        fun fromRaw(raw: String?): UnitSystem =
            entries.firstOrNull { it.name == raw } ?: METRIC
    }
}

enum class WorkoutEnvironment(val label: String) {
    GYM("Gym"),
    HOME("Home");

    companion object {
        fun fromRaw(raw: String?): WorkoutEnvironment =
            entries.firstOrNull { it.name == raw } ?: GYM
    }
}

enum class FuelCategory(val label: String, val unit: String) {
    WATER("Water", "ml"),
    PROTEIN("Protein", "g");

    companion object {
        fun fromRaw(raw: String?): FuelCategory =
            entries.firstOrNull { it.name == raw } ?: WATER
    }
}

enum class RouteDifficulty(val label: String) {
    EASY("Easy"),
    MODERATE("Moderate"),
    CHALLENGING("Challenging");

    companion object {
        fun fromRaw(raw: String?): RouteDifficulty =
            entries.firstOrNull { it.name == raw } ?: MODERATE
    }
}

enum class MuscleGroup(val label: String, val isBackSide: Boolean) {
    CHEST("Chest", false),
    SHOULDERS("Shoulders", false),
    BICEPS("Biceps", false),
    ABS("Core", false),
    QUADS("Quads", false),
    BACK("Back", true),
    TRICEPS("Triceps", true),
    GLUTES("Glutes", true),
    HAMSTRINGS("Hamstrings", true),
    CALVES("Calves", true);

    companion object {
        fun fromName(name: String): MuscleGroup? =
            entries.firstOrNull { it.label.equals(name, ignoreCase = true) || it.name.equals(name, ignoreCase = true) }
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Athlete",
    val email: String? = null,
    val weightKg: Double = 70.0,
    val heightCm: Double = 175.0,
    val unitSystem: String = UnitSystem.METRIC.name,
    val dailyWaterGoalMl: Long = 2500L,
    val dailyProteinGoalG: Long = 130L,
    val dailyCalorieBurnGoal: Long = 600L,
    val remindersEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RoutePoint(
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val alt: Double = 0.0,
    val t: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class RouteWaypoint(
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val alt: Double = 0.0
)

@Keep
@IgnoreExtraProperties
data class ActivitySplit(
    val km: Long = 0L,
    val sec: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class ActivityRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = ActivityType.RUN.name,
    val title: String = "Run",
    val distanceMeters: Double = 0.0,
    val durationSeconds: Long = 0L,
    val avgPaceSecPerKm: Double = 0.0,
    val elevationGainMeters: Double = 0.0,
    val caloriesBurned: Double = 0.0,
    val routePoints: List<RoutePoint> = emptyList(),
    val splits: List<ActivitySplit> = emptyList(),
    val notes: String = "",
    val syncedToHealth: Boolean = false,
    val startedAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedRoute(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val activityType: String = ActivityType.RUN.name,
    val distanceKm: Double = 5.0,
    val elevationGainM: Double = 0.0,
    val difficulty: String = RouteDifficulty.MODERATE.name,
    val terrainType: String = "Loop",
    val surface: String = "Paved",
    val summary: String = "",
    val safetyNotes: String = "",
    val waypoints: List<RouteWaypoint> = emptyList(),
    val aiSuggested: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExerciseSet(
    val reps: Long = 10L,
    val weightKg: Double = 0.0,
    val done: Boolean = false
)

@Keep
@IgnoreExtraProperties
data class WorkoutExercise(
    val name: String = "",
    val muscleGroup: String = MuscleGroup.CHEST.label,
    val sets: List<ExerciseSet> = emptyList()
)

@Keep
@IgnoreExtraProperties
data class WorkoutSession(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val environment: String = WorkoutEnvironment.GYM.name,
    val durationSeconds: Long = 0L,
    val caloriesBurned: Double = 0.0,
    val totalVolumeKg: Double = 0.0,
    val muscleGroupLoad: Map<String, Double> = emptyMap(),
    val exercises: List<WorkoutExercise> = emptyList(),
    val syncedToHealth: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FuelLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val category: String = FuelCategory.WATER.name,
    val label: String = "",
    val amount: Double = 0.0,
    val calories: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ScheduledRun(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val activityType: String = ActivityType.RUN.name,
    val targetDistanceKm: Double = 5.0,
    val scheduledTimeMillis: Long = 0L,
    val reminderMinutesBefore: Long = 30L,
    val calendarAdded: Boolean = false,
    val notificationScheduled: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AiRouteState {
    data object Idle : AiRouteState
    data object Loading : AiRouteState
    data class Success(val routes: List<SavedRoute>) : AiRouteState
    data class Error(val message: String) : AiRouteState
}

// --- Community Arena Models ---

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val weekKey: String = "",
    val displayName: String = "Athlete",
    val primaryMode: String = ActivityType.RUN.name,
    val score: Long = 0L,
    val distanceKm: Double = 0.0,
    val streakDays: Long = 0L,
    val activityCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GroupChallenge(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val activityType: String = ActivityType.RUN.name,
    val targetKm: Double = 10.0,
    val endsAtMillis: Long = 0L,
    val creatorUid: String = "",
    val memberUids: List<String> = emptyList(),
    val memberNames: Map<String, String> = emptyMap(),
    val memberProgressKm: Map<String, Double> = emptyMap(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RunningClub(
    @DocumentId val id: String = "",
    val code: String = "",
    val name: String = "",
    val description: String = "",
    val ownerUid: String = "",
    val memberUids: List<String> = emptyList(),
    val memberNames: Map<String, String> = emptyMap(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GhostRun(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Athlete",
    val title: String = "",
    val activityType: String = ActivityType.RUN.name,
    val distanceKm: Double = 5.0,
    val durationSeconds: Long = 1500L,
    val avgPaceSecPerKm: Double = 300.0,
    val elevationGainM: Double = 0.0,
    val splitPaceSecs: List<Long> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class ScoreBreakdown(
    val distancePoints: Long,
    val paceBonus: Long,
    val elevationBonus: Long,
    val streakBonus: Long
) {
    val total: Long get() = distancePoints + paceBonus + elevationBonus + streakBonus
}

sealed interface CelebrationPopupState {
    data object Hidden : CelebrationPopupState

    data class PostRun(
        val activity: ActivityRecord,
        val score: ScoreBreakdown,
        val streakDays: Long,
        val milestoneBadge: String,
        val beatGhost: Boolean?,
        val ghostDeltaMeters: Double?,
        val ghostName: String?,
        val quote: String = "",
        val quoteLoading: Boolean = true,
        val quoteError: String? = null
    ) : CelebrationPopupState

    data class Milestone(
        val badge: String,
        val title: String,
        val subtitle: String,
        val pointsEarned: Long = 0L,
        val accentHex: Long = 0xFF00E5FF
    ) : CelebrationPopupState
}

object CommunityScoringEngine {
    /**
     * Balanced competition score mixing distance, aerobic pace efficiency, elevation climb,
     * and active streak consistency so walkers, runners, and cyclists all compete fairly.
     */
    fun scoreActivity(activity: ActivityRecord, streakDays: Long): ScoreBreakdown {
        val km = (activity.distanceMeters / 1000.0).coerceAtLeast(0.0)
        val type = ActivityType.fromRaw(activity.type)
        val modeFactor = when (type) {
            ActivityType.RUN -> 1.0
            ActivityType.WALK -> 1.15
            ActivityType.CYCLE -> 0.50
        }
        val distancePts = kotlin.math.round(km * 100.0 * modeFactor).toLong().coerceAtLeast(10L)

        val paceBonus = if (activity.avgPaceSecPerKm > 60.0 && km >= 0.3) {
            val targetSec = when (type) {
                ActivityType.RUN -> 390.0   // 6:30 /km baseline
                ActivityType.WALK -> 780.0  // 13:00 /km baseline
                ActivityType.CYCLE -> 180.0 // 3:00 /km baseline
            }
            val ratio = (targetSec / activity.avgPaceSecPerKm).coerceIn(0.6, 1.8)
            kotlin.math.round(km * 28.0 * ratio).toLong().coerceIn(5L, 600L)
        } else 0L

        val elevBonus = kotlin.math.round(activity.elevationGainMeters.coerceAtLeast(0.0) * 0.5)
            .toLong().coerceIn(0L, 400L)
        val streakBonus = (streakDays.coerceIn(0L, 30L) * 25L)
        return ScoreBreakdown(distancePts, paceBonus, elevBonus, streakBonus)
    }

    fun computeStreakDays(activities: List<ActivityRecord>, workouts: List<WorkoutSession>): Long {
        val fmt = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        val activeDays = mutableSetOf<String>()
        activities.forEach { if (it.startedAtMillis > 0L) activeDays.add(fmt.format(java.util.Date(it.startedAtMillis))) }
        workouts.forEach { w ->
            val ms = w.createdAt?.toDate()?.time ?: 0L
            if (ms > 0L) activeDays.add(fmt.format(java.util.Date(ms)))
        }
        val cal = java.util.Calendar.getInstance()
        var streak = 0L
        if (!activeDays.contains(fmt.format(cal.time))) {
            cal.add(java.util.Calendar.DAY_OF_YEAR, -1)
        }
        while (activeDays.contains(fmt.format(cal.time)) && streak < 365L) {
            streak++
            cal.add(java.util.Calendar.DAY_OF_YEAR, -1)
        }
        return streak
    }

    fun currentWeekKey(): String {
        val cal = java.util.Calendar.getInstance(java.util.Locale.US).apply {
            firstDayOfWeek = java.util.Calendar.MONDAY
            minimalDaysInFirstWeek = 4
        }
        val year = cal.get(java.util.Calendar.YEAR)
        val week = cal.get(java.util.Calendar.WEEK_OF_YEAR)
        return String.format(java.util.Locale.US, "%04d-W%02d", year, week)
    }

    fun expectedGhostDistanceMeters(ghost: GhostRun, elapsedSeconds: Long): Double {
        if (elapsedSeconds <= 0L) return 0.0
        val avgSecPerKm = ghost.avgPaceSecPerKm.coerceAtLeast(60.0)
        if (ghost.splitPaceSecs.isEmpty()) {
            return ((elapsedSeconds / avgSecPerKm) * 1000.0).coerceAtMost(ghost.distanceKm * 1000.0)
        }
        var remaining = elapsedSeconds.toDouble()
        var meters = 0.0
        for (splitSec in ghost.splitPaceSecs) {
            val s = splitSec.coerceAtLeast(60L).toDouble()
            if (remaining >= s) {
                meters += 1000.0
                remaining -= s
            } else {
                meters += (remaining / s) * 1000.0
                remaining = 0.0
                break
            }
        }
        if (remaining > 0.0 && meters < ghost.distanceKm * 1000.0) {
            meters += (remaining / avgSecPerKm) * 1000.0
        }
        return meters.coerceAtMost(ghost.distanceKm * 1000.0)
    }

    fun generateClubCode(): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return (1..6).map { alphabet.random() }.joinToString("")
    }
}

data class WorkoutTemplate(
    val id: String,
    val title: String,
    val environment: WorkoutEnvironment,
    val estimatedMinutes: Int,
    val met: Double,
    val focusMuscles: List<MuscleGroup>,
    val exercises: List<WorkoutExercise>
)

object ExerciseCatalog {
    val templates: List<WorkoutTemplate> = listOf(
        WorkoutTemplate(
            id = "gym_push",
            title = "Upper Push Power",
            environment = WorkoutEnvironment.GYM,
            estimatedMinutes = 48,
            met = 6.0,
            focusMuscles = listOf(MuscleGroup.CHEST, MuscleGroup.SHOULDERS, MuscleGroup.TRICEPS),
            exercises = listOf(
                WorkoutExercise("Barbell Bench Press", MuscleGroup.CHEST.label, listOf(ExerciseSet(8, 60.0), ExerciseSet(8, 65.0), ExerciseSet(6, 70.0))),
                WorkoutExercise("Overhead Dumbbell Press", MuscleGroup.SHOULDERS.label, listOf(ExerciseSet(10, 18.0), ExerciseSet(10, 20.0), ExerciseSet(8, 22.0))),
                WorkoutExercise("Incline Dumbbell Fly", MuscleGroup.CHEST.label, listOf(ExerciseSet(12, 14.0), ExerciseSet(12, 14.0))),
                WorkoutExercise("Cable Tricep Pushdown", MuscleGroup.TRICEPS.label, listOf(ExerciseSet(12, 25.0), ExerciseSet(12, 27.5), ExerciseSet(12, 27.5)))
            )
        ),
        WorkoutTemplate(
            id = "gym_pull",
            title = "Back & Biceps Pull",
            environment = WorkoutEnvironment.GYM,
            estimatedMinutes = 45,
            met = 6.0,
            focusMuscles = listOf(MuscleGroup.BACK, MuscleGroup.BICEPS, MuscleGroup.SHOULDERS),
            exercises = listOf(
                WorkoutExercise("Lat Pulldown", MuscleGroup.BACK.label, listOf(ExerciseSet(10, 50.0), ExerciseSet(10, 55.0), ExerciseSet(8, 60.0))),
                WorkoutExercise("Seated Cable Row", MuscleGroup.BACK.label, listOf(ExerciseSet(12, 45.0), ExerciseSet(10, 50.0), ExerciseSet(10, 50.0))),
                WorkoutExercise("Face Pulls", MuscleGroup.SHOULDERS.label, listOf(ExerciseSet(15, 18.0), ExerciseSet(15, 18.0))),
                WorkoutExercise("EZ-Bar Bicep Curl", MuscleGroup.BICEPS.label, listOf(ExerciseSet(12, 25.0), ExerciseSet(10, 27.5), ExerciseSet(10, 27.5)))
            )
        ),
        WorkoutTemplate(
            id = "gym_legs",
            title = "Lower Drive & Glutes",
            environment = WorkoutEnvironment.GYM,
            estimatedMinutes = 52,
            met = 6.5,
            focusMuscles = listOf(MuscleGroup.QUADS, MuscleGroup.HAMSTRINGS, MuscleGroup.GLUTES, MuscleGroup.CALVES),
            exercises = listOf(
                WorkoutExercise("Barbell Back Squat", MuscleGroup.QUADS.label, listOf(ExerciseSet(8, 70.0), ExerciseSet(8, 80.0), ExerciseSet(6, 85.0))),
                WorkoutExercise("Romanian Deadlift", MuscleGroup.HAMSTRINGS.label, listOf(ExerciseSet(10, 60.0), ExerciseSet(10, 65.0), ExerciseSet(10, 65.0))),
                WorkoutExercise("Hip Thrust", MuscleGroup.GLUTES.label, listOf(ExerciseSet(12, 70.0), ExerciseSet(12, 80.0))),
                WorkoutExercise("Standing Calf Raise", MuscleGroup.CALVES.label, listOf(ExerciseSet(15, 40.0), ExerciseSet(15, 45.0), ExerciseSet(15, 45.0)))
            )
        ),
        WorkoutTemplate(
            id = "home_bodyweight",
            title = "Zero-Gear Full Body",
            environment = WorkoutEnvironment.HOME,
            estimatedMinutes = 30,
            met = 7.2,
            focusMuscles = listOf(MuscleGroup.CHEST, MuscleGroup.QUADS, MuscleGroup.ABS, MuscleGroup.GLUTES),
            exercises = listOf(
                WorkoutExercise("Tempo Push-Ups", MuscleGroup.CHEST.label, listOf(ExerciseSet(15, 0.0), ExerciseSet(15, 0.0), ExerciseSet(12, 0.0))),
                WorkoutExercise("Bulgarian Split Squats", MuscleGroup.QUADS.label, listOf(ExerciseSet(12, 0.0), ExerciseSet(12, 0.0), ExerciseSet(12, 0.0))),
                WorkoutExercise("Glute Bridges", MuscleGroup.GLUTES.label, listOf(ExerciseSet(20, 0.0), ExerciseSet(20, 0.0))),
                WorkoutExercise("Hollow Body Plank Hold", MuscleGroup.ABS.label, listOf(ExerciseSet(45, 0.0), ExerciseSet(45, 0.0), ExerciseSet(45, 0.0)))
            )
        ),
        WorkoutTemplate(
            id = "home_core_hiit",
            title = "Runner Core & Mobility",
            environment = WorkoutEnvironment.HOME,
            estimatedMinutes = 24,
            met = 7.8,
            focusMuscles = listOf(MuscleGroup.ABS, MuscleGroup.HAMSTRINGS, MuscleGroup.CALVES, MuscleGroup.SHOULDERS),
            exercises = listOf(
                WorkoutExercise("Mountain Climbers", MuscleGroup.ABS.label, listOf(ExerciseSet(30, 0.0), ExerciseSet(30, 0.0), ExerciseSet(30, 0.0))),
                WorkoutExercise("Single-Leg Deadlift", MuscleGroup.HAMSTRINGS.label, listOf(ExerciseSet(12, 0.0), ExerciseSet(12, 0.0))),
                WorkoutExercise("Pike Push-Ups", MuscleGroup.SHOULDERS.label, listOf(ExerciseSet(10, 0.0), ExerciseSet(10, 0.0))),
                WorkoutExercise("Single-Leg Calf Hops", MuscleGroup.CALVES.label, listOf(ExerciseSet(20, 0.0), ExerciseSet(20, 0.0)))
            )
        )
    )

    val libraryByMuscle: Map<MuscleGroup, List<Pair<String, WorkoutEnvironment>>> = mapOf(
        MuscleGroup.CHEST to listOf("Bench Press" to WorkoutEnvironment.GYM, "Tempo Push-Ups" to WorkoutEnvironment.HOME, "Incline DB Press" to WorkoutEnvironment.GYM),
        MuscleGroup.BACK to listOf("Lat Pulldown" to WorkoutEnvironment.GYM, "Doorframe Row" to WorkoutEnvironment.HOME, "Seated Cable Row" to WorkoutEnvironment.GYM),
        MuscleGroup.SHOULDERS to listOf("Overhead Press" to WorkoutEnvironment.GYM, "Pike Push-Ups" to WorkoutEnvironment.HOME, "Lateral Raises" to WorkoutEnvironment.GYM),
        MuscleGroup.BICEPS to listOf("EZ-Bar Curl" to WorkoutEnvironment.GYM, "Backpack Hammer Curl" to WorkoutEnvironment.HOME),
        MuscleGroup.TRICEPS to listOf("Cable Pushdown" to WorkoutEnvironment.GYM, "Diamond Push-Ups" to WorkoutEnvironment.HOME),
        MuscleGroup.ABS to listOf("Hanging Leg Raise" to WorkoutEnvironment.GYM, "Dead Bug" to WorkoutEnvironment.HOME, "Mountain Climbers" to WorkoutEnvironment.HOME),
        MuscleGroup.QUADS to listOf("Back Squat" to WorkoutEnvironment.GYM, "Split Squats" to WorkoutEnvironment.HOME, "Walking Lunges" to WorkoutEnvironment.HOME),
        MuscleGroup.HAMSTRINGS to listOf("Romanian Deadlift" to WorkoutEnvironment.GYM, "Nordic Negative" to WorkoutEnvironment.HOME, "Single-Leg RDL" to WorkoutEnvironment.HOME),
        MuscleGroup.GLUTES to listOf("Hip Thrust" to WorkoutEnvironment.GYM, "Glute Bridge" to WorkoutEnvironment.HOME),
        MuscleGroup.CALVES to listOf("Standing Calf Raise" to WorkoutEnvironment.GYM, "Single-Leg Calf Hops" to WorkoutEnvironment.HOME)
    )
}
