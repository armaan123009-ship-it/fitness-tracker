package com.example.ui

import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActivityRecord
import com.example.data.ActivitySplit
import com.example.data.ActivityType
import com.example.data.AiRouteState
import com.example.data.CelebrationPopupState
import com.example.data.CommunityScoringEngine
import com.example.data.ExerciseCatalog
import com.example.data.ExerciseSet
import com.example.data.FuelCategory
import com.example.data.FuelLog
import com.example.data.GhostRun
import com.example.data.GroupChallenge
import com.example.data.LeaderboardEntry
import com.example.data.MuscleGroup
import com.example.data.RoutePoint
import com.example.data.RunningClub
import com.example.data.SavedRoute
import com.example.data.ScheduledRun
import com.example.data.SmartRouteAiService
import com.example.data.UiState
import com.example.data.UnitSystem
import com.example.data.UserProfile
import com.example.data.VektorRepository
import com.example.data.WorkoutEnvironment
import com.example.data.WorkoutExercise
import com.example.data.WorkoutSession
import com.example.data.WorkoutTemplate
import com.example.platform.HealthConnectManager
import com.example.platform.LocationTracker
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.max

data class TrackingState(
    val mode: ActivityType = ActivityType.RUN,
    val active: Boolean = false,
    val paused: Boolean = false,
    val elapsedSeconds: Long = 0L,
    val distanceMeters: Double = 0.0,
    val elevationGainMeters: Double = 0.0,
    val currentSpeedMps: Double = 0.0,
    val caloriesBurned: Double = 0.0,
    val points: List<RoutePoint> = emptyList(),
    val splits: List<ActivitySplit> = emptyList(),
    val startedAtMillis: Long = 0L,
    val lastLat: Double = 37.7749,
    val lastLng: Double = -122.4194,
    val hasGpsFix: Boolean = false
)

data class ActiveWorkoutState(
    val title: String = "Upper Push Power",
    val environment: WorkoutEnvironment = WorkoutEnvironment.GYM,
    val exercises: List<WorkoutExercise> = ExerciseCatalog.templates.first().exercises,
    val met: Double = 6.0,
    val elapsedSeconds: Long = 0L,
    val running: Boolean = false,
    val restSecondsRemaining: Int = 0
)

class VektorViewModel(
    private val uid: String,
    private val displayName: String,
    private val email: String?,
    private val repository: VektorRepository?,
    private val aiService: SmartRouteAiService,
    private val locationTracker: LocationTracker,
    private val healthConnect: HealthConnectManager,
    val isGuestMode: Boolean = false
) : ViewModel() {

    private fun unwrapFirestoreError(error: Throwable, fallback: String): String {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val root = firestoreError ?: error
        return root.message ?: fallback
    }

    private val _guestProfile = MutableStateFlow<UserProfile?>(
        UserProfile(
            userId = "guest",
            displayName = displayName.ifBlank { "Guest Athlete" },
            email = null
        )
    )
    private val _guestActivities = MutableStateFlow<List<ActivityRecord>>(emptyList())
    private val _guestRoutes = MutableStateFlow<List<SavedRoute>>(emptyList())
    private val _guestWorkouts = MutableStateFlow<List<WorkoutSession>>(emptyList())
    private val _guestFuelLogs = MutableStateFlow<List<FuelLog>>(emptyList())
    private val _guestScheduledRuns = MutableStateFlow<List<ScheduledRun>>(emptyList())
    private val _guestLeaderboard = MutableStateFlow<List<LeaderboardEntry>>(emptyList())
    private val _guestChallenges = MutableStateFlow<List<GroupChallenge>>(emptyList())
    private val _guestClubs = MutableStateFlow<List<RunningClub>>(emptyList())
    private val _guestGhostRuns = MutableStateFlow<List<GhostRun>>(emptyList())

    private fun useLocalGuest(): Boolean = isGuestMode || repository == null

    private fun newLocalId(): String = "local_${UUID.randomUUID()}"

    val currentWeekKey: String = CommunityScoringEngine.currentWeekKey()

    val profileState: StateFlow<UiState<UserProfile?>> = if (useLocalGuest()) {
        _guestProfile.map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(_guestProfile.value))
    } else {
        repository!!.observeProfile(uid)
            .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
            .catch { e -> emit(UiState.Error(unwrapFirestoreError(e, "Failed to load profile"))) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
    }

    val activitiesState: StateFlow<UiState<List<ActivityRecord>>> = if (useLocalGuest()) {
        _guestActivities.map<List<ActivityRecord>, UiState<List<ActivityRecord>>> { UiState.Success(it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(emptyList()))
    } else {
        repository!!.observeActivities(uid)
            .map<List<ActivityRecord>, UiState<List<ActivityRecord>>> { UiState.Success(it) }
            .catch { e -> emit(UiState.Error(unwrapFirestoreError(e, "Failed to load activities"))) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
    }

    val savedRoutesState: StateFlow<UiState<List<SavedRoute>>> = if (useLocalGuest()) {
        _guestRoutes.map<List<SavedRoute>, UiState<List<SavedRoute>>> { UiState.Success(it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(emptyList()))
    } else {
        repository!!.observeSavedRoutes(uid)
            .map<List<SavedRoute>, UiState<List<SavedRoute>>> { UiState.Success(it) }
            .catch { e -> emit(UiState.Error(unwrapFirestoreError(e, "Failed to load saved routes"))) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
    }

    val workoutsState: StateFlow<UiState<List<WorkoutSession>>> = if (useLocalGuest()) {
        _guestWorkouts.map<List<WorkoutSession>, UiState<List<WorkoutSession>>> { UiState.Success(it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(emptyList()))
    } else {
        repository!!.observeWorkouts(uid)
            .map<List<WorkoutSession>, UiState<List<WorkoutSession>>> { UiState.Success(it) }
            .catch { e -> emit(UiState.Error(unwrapFirestoreError(e, "Failed to load workouts"))) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
    }

    val fuelLogsState: StateFlow<UiState<List<FuelLog>>> = if (useLocalGuest()) {
        _guestFuelLogs.map<List<FuelLog>, UiState<List<FuelLog>>> { UiState.Success(it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(emptyList()))
    } else {
        repository!!.observeFuelLogs(uid)
            .map<List<FuelLog>, UiState<List<FuelLog>>> { UiState.Success(it) }
            .catch { e -> emit(UiState.Error(unwrapFirestoreError(e, "Failed to load nutrition logs"))) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
    }

    val scheduledRunsState: StateFlow<UiState<List<ScheduledRun>>> = if (useLocalGuest()) {
        _guestScheduledRuns.map<List<ScheduledRun>, UiState<List<ScheduledRun>>> { UiState.Success(it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(emptyList()))
    } else {
        repository!!.observeScheduledRuns(uid)
            .map<List<ScheduledRun>, UiState<List<ScheduledRun>>> { UiState.Success(it) }
            .catch { e -> emit(UiState.Error(unwrapFirestoreError(e, "Failed to load scheduled runs"))) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
    }

    // --- Community Arena Flows ---

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> = if (useLocalGuest()) {
        _guestLeaderboard.map<List<LeaderboardEntry>, UiState<List<LeaderboardEntry>>> { UiState.Success(it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(emptyList()))
    } else {
        repository!!.observeWeeklyLeaderboard(uid, currentWeekKey)
            .map<List<LeaderboardEntry>, UiState<List<LeaderboardEntry>>> { UiState.Success(it) }
            .catch { e -> emit(UiState.Error(unwrapFirestoreError(e, "Failed to load leaderboard"))) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
    }

    val challengesState: StateFlow<UiState<List<GroupChallenge>>> = if (useLocalGuest()) {
        _guestChallenges.map<List<GroupChallenge>, UiState<List<GroupChallenge>>> { UiState.Success(it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(emptyList()))
    } else {
        repository!!.observeChallenges(uid)
            .map<List<GroupChallenge>, UiState<List<GroupChallenge>>> { UiState.Success(it) }
            .catch { e -> emit(UiState.Error(unwrapFirestoreError(e, "Failed to load challenges"))) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
    }

    val myClubsState: StateFlow<UiState<List<RunningClub>>> = if (useLocalGuest()) {
        _guestClubs.map<List<RunningClub>, UiState<List<RunningClub>>> { UiState.Success(it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(emptyList()))
    } else {
        repository!!.observeMyClubs(uid)
            .map<List<RunningClub>, UiState<List<RunningClub>>> { UiState.Success(it) }
            .catch { e -> emit(UiState.Error(unwrapFirestoreError(e, "Failed to load clubs"))) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
    }

    val ghostRunsState: StateFlow<UiState<List<GhostRun>>> = if (useLocalGuest()) {
        _guestGhostRuns.map<List<GhostRun>, UiState<List<GhostRun>>> { UiState.Success(it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(emptyList()))
    } else {
        repository!!.observeGhostRuns(uid)
            .map<List<GhostRun>, UiState<List<GhostRun>>> { UiState.Success(it) }
            .catch { e -> emit(UiState.Error(unwrapFirestoreError(e, "Failed to load ghost runs"))) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
    }

    private val _tracking = MutableStateFlow(TrackingState())
    val tracking: StateFlow<TrackingState> = _tracking.asStateFlow()

    private val _aiRouteState = MutableStateFlow<AiRouteState>(AiRouteState.Idle)
    val aiRouteState: StateFlow<AiRouteState> = _aiRouteState.asStateFlow()

    private val _previewRoute = MutableStateFlow<SavedRoute?>(null)
    val previewRoute: StateFlow<SavedRoute?> = _previewRoute.asStateFlow()

    private val _activeWorkout = MutableStateFlow(ActiveWorkoutState())
    val activeWorkout: StateFlow<ActiveWorkoutState> = _activeWorkout.asStateFlow()

    private val _selectedMuscle = MutableStateFlow<MuscleGroup>(MuscleGroup.CHEST)
    val selectedMuscle: StateFlow<MuscleGroup> = _selectedMuscle.asStateFlow()

    private val _healthConnected = MutableStateFlow(false)
    val healthConnected: StateFlow<Boolean> = _healthConnected.asStateFlow()

    private val _activeGhost = MutableStateFlow<GhostRun?>(null)
    val activeGhost: StateFlow<GhostRun?> = _activeGhost.asStateFlow()

    private val _ghostDeltaMeters = MutableStateFlow(0.0)
    val ghostDeltaMeters: StateFlow<Double> = _ghostDeltaMeters.asStateFlow()

    private val _celebrationPopup = MutableStateFlow<CelebrationPopupState>(CelebrationPopupState.Hidden)
    val celebrationPopup: StateFlow<CelebrationPopupState> = _celebrationPopup.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private var timerJob: Job? = null
    private var locationJob: Job? = null
    private var workoutTimerJob: Job? = null
    private var restTimerJob: Job? = null
    private var quoteJob: Job? = null
    private var lastLocation: Location? = null
    private var nextSplitKm: Long = 1L
    private var lastSplitTimeSec: Long = 0L

    init {
        refreshHealthConnectStatus()
    }

    fun currentUserId(): String = uid

    fun currentProfileOrDefault(): UserProfile =
        (profileState.value as? UiState.Success)?.data ?: UserProfile(
            userId = uid,
            displayName = displayName.ifBlank { "Athlete" },
            email = email
        )

    fun refreshHealthConnectStatus() {
        viewModelScope.launch {
            _healthConnected.value = healthConnect.hasAllPermissions()
        }
    }

    fun emitMessage(text: String) {
        _messages.tryEmit(text)
    }

    fun dismissCelebration() {
        _celebrationPopup.value = CelebrationPopupState.Hidden
    }

    // --- Profile ---

    fun saveProfile(
        name: String,
        weightKg: Double,
        heightCm: Double,
        unitSystem: UnitSystem,
        dailyWaterGoalMl: Long,
        dailyProteinGoalG: Long,
        dailyCalorieBurnGoal: Long,
        remindersEnabled: Boolean
    ) {
        val safeProfile = UserProfile(
            userId = if (useLocalGuest()) "guest" else uid,
            displayName = name.trim().ifBlank { if (useLocalGuest()) "Guest Athlete" else "Athlete" }.take(100),
            email = if (useLocalGuest()) null else email,
            weightKg = weightKg.coerceIn(20.0, 300.0),
            heightCm = heightCm.coerceIn(80.0, 250.0),
            unitSystem = unitSystem.name,
            dailyWaterGoalMl = dailyWaterGoalMl.coerceIn(500L, 10000L),
            dailyProteinGoalG = dailyProteinGoalG.coerceIn(20L, 500L),
            dailyCalorieBurnGoal = dailyCalorieBurnGoal.coerceIn(100L, 5000L),
            remindersEnabled = remindersEnabled
        )
        if (useLocalGuest()) {
            val now = Timestamp.now()
            _guestProfile.value = safeProfile.copy(createdAt = _guestProfile.value?.createdAt ?: now, updatedAt = now)
            emitMessage("Profile updated locally (Guest Mode).")
            return
        }
        val repo = repository ?: return
        val existing = (profileState.value as? UiState.Success)?.data != null
        viewModelScope.launch {
            val result = repo.upsertProfile(safeProfile, isExisting = existing)
            result.onSuccess { emitMessage("Athlete profile synced to cloud.") }
                .onFailure { emitMessage(it.localizedMessage ?: "Failed to save profile.") }
        }
    }

    // --- GPS Tracking ---

    fun setTrackingMode(mode: ActivityType) {
        if (!_tracking.value.active) {
            _tracking.update { it.copy(mode = mode) }
        }
    }

    fun fetchInitialLocation() {
        viewModelScope.launch {
            val loc = locationTracker.getLastKnownLocation()
            if (loc != null) {
                lastLocation = loc
                _tracking.update { it.copy(lastLat = loc.latitude, lastLng = loc.longitude, hasGpsFix = true) }
            }
        }
    }

    fun startTracking() {
        if (_tracking.value.active) return
        nextSplitKm = 1L
        lastSplitTimeSec = 0L
        lastLocation = null
        val now = System.currentTimeMillis()
        _tracking.update {
            it.copy(
                active = true,
                paused = false,
                elapsedSeconds = 0L,
                distanceMeters = 0.0,
                elevationGainMeters = 0.0,
                currentSpeedMps = 0.0,
                caloriesBurned = 0.0,
                points = emptyList(),
                splits = emptyList(),
                startedAtMillis = now
            )
        }
        startTimersAndGps()
    }

    fun togglePauseTracking() {
        val current = _tracking.value
        if (!current.active) return
        val nextPaused = !current.paused
        _tracking.update { it.copy(paused = nextPaused, currentSpeedMps = if (nextPaused) 0.0 else it.currentSpeedMps) }
    }

    private fun startTimersAndGps() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_tracking.value.active) {
                delay(1000L)
                val state = _tracking.value
                if (!state.paused) {
                    val weight = currentProfileOrDefault().weightKg
                    val elapsed = state.elapsedSeconds + 1L
                    val kcal = (state.mode.met * weight * (elapsed / 3600.0))
                    _tracking.update { it.copy(elapsedSeconds = elapsed, caloriesBurned = kcal) }
                    _activeGhost.value?.let { ghost ->
                        val expected = CommunityScoringEngine.expectedGhostDistanceMeters(ghost, elapsed)
                        _ghostDeltaMeters.value = state.distanceMeters - expected
                    }
                }
            }
        }

        locationJob?.cancel()
        locationJob = viewModelScope.launch {
            locationTracker.locationUpdates(2000L)
                .catch { e ->
                    emitMessage("GPS unavailable: ${e.localizedMessage ?: "check location permission"}")
                }
                .collect { loc ->
                    if (!_tracking.value.active || _tracking.value.paused) return@collect
                    val prev = lastLocation
                    lastLocation = loc
                    val state = _tracking.value
                    var newDist = state.distanceMeters
                    var newElev = state.elevationGainMeters
                    val newSplits = state.splits.toMutableList()
                    if (prev != null) {
                        val delta = prev.distanceTo(loc).toDouble()
                        if (delta in 1.5..250.0) {
                            newDist += delta
                            if (loc.hasAltitude() && prev.hasAltitude()) {
                                val altDelta = loc.altitude - prev.altitude
                                if (altDelta in 0.5..30.0) newElev += altDelta
                            }
                            if (newDist >= nextSplitKm * 1000.0) {
                                val splitSec = state.elapsedSeconds - lastSplitTimeSec
                                newSplits.add(ActivitySplit(nextSplitKm, splitSec))
                                lastSplitTimeSec = state.elapsedSeconds
                                nextSplitKm += 1L
                            }
                        }
                    }
                    val newPoints = (state.points + RoutePoint(
                        lat = loc.latitude,
                        lng = loc.longitude,
                        alt = if (loc.hasAltitude()) loc.altitude else 0.0,
                        t = state.elapsedSeconds
                    )).takeLast(500)
                    _tracking.update {
                        it.copy(
                            lastLat = loc.latitude,
                            lastLng = loc.longitude,
                            hasGpsFix = true,
                            distanceMeters = newDist,
                            elevationGainMeters = newElev,
                            currentSpeedMps = if (loc.hasSpeed()) loc.speed.toDouble() else 0.0,
                            points = newPoints,
                            splits = newSplits
                        )
                    }
                    _activeGhost.value?.let { ghost ->
                        val expected = CommunityScoringEngine.expectedGhostDistanceMeters(ghost, state.elapsedSeconds)
                        _ghostDeltaMeters.value = newDist - expected
                    }
                }
        }
    }

    fun finishAndSaveTracking(customTitle: String, notes: String, syncHealth: Boolean) {
        val snap = _tracking.value
        timerJob?.cancel()
        locationJob?.cancel()
        _tracking.update { it.copy(active = false, paused = false, currentSpeedMps = 0.0) }
        if (snap.elapsedSeconds < 5L && snap.distanceMeters < 10.0) {
            emitMessage("Session too short to save.")
            return
        }
        val avgPace = if (snap.distanceMeters > 10.0) {
            snap.elapsedSeconds / (snap.distanceMeters / 1000.0)
        } else 0.0
        val record = ActivityRecord(
            type = snap.mode.name,
            title = customTitle.ifBlank { "${snap.mode.label} Session" },
            distanceMeters = snap.distanceMeters,
            durationSeconds = snap.elapsedSeconds,
            avgPaceSecPerKm = avgPace,
            elevationGainMeters = snap.elevationGainMeters,
            caloriesBurned = max(1.0, snap.caloriesBurned),
            routePoints = snap.points,
            splits = snap.splits,
            notes = notes,
            syncedToHealth = false,
            startedAtMillis = snap.startedAtMillis.takeIf { it > 0 } ?: System.currentTimeMillis()
        )
        val currentActivities = (activitiesState.value as? UiState.Success)?.data ?: emptyList()
        val currentWorkouts = (workoutsState.value as? UiState.Success)?.data ?: emptyList()
        val streakDays = CommunityScoringEngine.computeStreakDays(
            activities = currentActivities + record,
            workouts = currentWorkouts
        ).coerceAtLeast(1L)
        val score = CommunityScoringEngine.scoreActivity(record, streakDays)

        val ghost = _activeGhost.value
        val finalGhostDelta = ghost?.let {
            val expected = CommunityScoringEngine.expectedGhostDistanceMeters(it, record.durationSeconds)
            record.distanceMeters - expected
        }
        val beatGhost = finalGhostDelta?.let { it >= 0.0 }
        val milestoneBadge = when {
            beatGhost == true -> "GHOST CONQUERED"
            record.distanceMeters >= 10_000.0 -> "10K CRUSHER"
            record.distanceMeters >= 5_000.0 -> "5K FINISHER"
            streakDays >= 7L -> "${streakDays}-DAY STREAK"
            else -> "SESSION COMPLETE"
        }

        _celebrationPopup.value = CelebrationPopupState.PostRun(
            activity = record,
            score = score,
            streakDays = streakDays,
            milestoneBadge = milestoneBadge,
            beatGhost = beatGhost,
            ghostDeltaMeters = finalGhostDelta,
            ghostName = ghost?.displayName,
            quote = "",
            quoteLoading = true,
            quoteError = null
        )
        _activeGhost.value = null
        _ghostDeltaMeters.value = 0.0
        triggerCoachQuote(record, score.total, streakDays, beatGhost)

        val distKm = (record.distanceMeters / 1000.0).coerceAtLeast(0.0)
        val athleteName = currentProfileOrDefault().displayName

        if (useLocalGuest()) {
            val localId = newLocalId()
            val now = Timestamp.now()
            val localRecord = record.copy(id = localId, userId = "guest", createdAt = now, updatedAt = now)
            _guestActivities.update { listOf(localRecord) + it }
            _guestLeaderboard.update { list ->
                val entryId = "${currentWeekKey}_guest"
                val existing = list.firstOrNull { it.id == entryId }
                val updated = if (existing != null) {
                    existing.copy(
                        displayName = athleteName,
                        primaryMode = record.type,
                        score = existing.score + score.total,
                        distanceKm = existing.distanceKm + distKm,
                        streakDays = streakDays,
                        activityCount = existing.activityCount + 1L,
                        updatedAt = now
                    )
                } else {
                    LeaderboardEntry(
                        id = entryId,
                        userId = "guest",
                        weekKey = currentWeekKey,
                        displayName = athleteName,
                        primaryMode = record.type,
                        score = score.total,
                        distanceKm = distKm,
                        streakDays = streakDays,
                        activityCount = 1L,
                        createdAt = now,
                        updatedAt = now
                    )
                }
                (list.filterNot { it.id == entryId } + updated).sortedByDescending { it.score }
            }
            _guestChallenges.update { list ->
                list.map { ch ->
                    if ("guest" in ch.memberUids && ch.activityType == record.type) {
                        val cur = ch.memberProgressKm["guest"] ?: 0.0
                        ch.copy(memberProgressKm = ch.memberProgressKm + ("guest" to (cur + distKm).coerceAtMost(ch.targetKm * 5.0)))
                    } else ch
                }
            }
            emitMessage("Saved ${localRecord.title} locally (+${score.total} pts).")
            if (syncHealth) {
                viewModelScope.launch {
                    healthConnect.syncActivity(localRecord).onSuccess {
                        _guestActivities.update { list ->
                            list.map { if (it.id == localId) it.copy(syncedToHealth = true) else it }
                        }
                        emitMessage("Synced to Health Connect.")
                    }.onFailure {
                        emitMessage(it.localizedMessage ?: "Health Connect sync skipped.")
                    }
                }
            }
            return
        }
        val repo = repository ?: return
        viewModelScope.launch {
            val saved = repo.saveActivity(record)
            saved.onSuccess { id ->
                emitMessage("Saved ${record.title} (+${score.total} pts).")
                repo.upsertLeaderboardScore(
                    displayName = athleteName,
                    primaryMode = snap.mode,
                    scoreDelta = score.total,
                    distanceKmDelta = distKm,
                    streakDays = streakDays
                )
                val challenges = (challengesState.value as? UiState.Success)?.data ?: emptyList()
                challenges.filter { uid in it.memberUids && it.activityType == record.type }.forEach { ch ->
                    repo.addChallengeProgress(ch, distKm, athleteName)
                }
                if (syncHealth) {
                    val hc = healthConnect.syncActivity(record.copy(id = id))
                    hc.onSuccess {
                        repo.markActivitySynced(id, true)
                        emitMessage("Synced to Health Connect.")
                    }.onFailure {
                        emitMessage(it.localizedMessage ?: "Health Connect sync skipped.")
                    }
                }
            }.onFailure {
                emitMessage(it.localizedMessage ?: "Failed to save activity.")
            }
        }
    }

    private fun triggerCoachQuote(
        activity: ActivityRecord,
        scoreEarned: Long,
        streakDays: Long,
        beatGhost: Boolean?
    ) {
        quoteJob?.cancel()
        val athleteName = currentProfileOrDefault().displayName
        quoteJob = viewModelScope.launch {
            val res = aiService.streamPostRunQuote(
                athleteName = athleteName,
                activity = activity,
                streakDays = streakDays,
                scoreEarned = scoreEarned,
                beatGhost = beatGhost,
                onDelta = { partial ->
                    _celebrationPopup.update { cur ->
                        if (cur is CelebrationPopupState.PostRun && cur.activity.startedAtMillis == activity.startedAtMillis) {
                            cur.copy(quote = partial, quoteLoading = true, quoteError = null)
                        } else cur
                    }
                }
            )
            _celebrationPopup.update { cur ->
                if (cur is CelebrationPopupState.PostRun && cur.activity.startedAtMillis == activity.startedAtMillis) {
                    res.fold(
                        onSuccess = { finalText ->
                            cur.copy(quote = finalText, quoteLoading = false, quoteError = null)
                        },
                        onFailure = { err ->
                            cur.copy(
                                quoteLoading = false,
                                quoteError = err.localizedMessage ?: "Could not load coach quote."
                            )
                        }
                    )
                } else cur
            }
        }
    }

    fun retryCoachQuote() {
        val cur = _celebrationPopup.value as? CelebrationPopupState.PostRun ?: return
        _celebrationPopup.value = cur.copy(quote = "", quoteLoading = true, quoteError = null)
        triggerCoachQuote(cur.activity, cur.score.total, cur.streakDays, cur.beatGhost)
    }

    fun discardTracking() {
        timerJob?.cancel()
        locationJob?.cancel()
        _tracking.update {
            it.copy(
                active = false, paused = false, elapsedSeconds = 0L,
                distanceMeters = 0.0, elevationGainMeters = 0.0,
                currentSpeedMps = 0.0, caloriesBurned = 0.0,
                points = emptyList(), splits = emptyList()
            )
        }
    }

    fun syncActivityToHealth(activity: ActivityRecord) {
        viewModelScope.launch {
            val result = healthConnect.syncActivity(activity)
            result.onSuccess {
                if (useLocalGuest()) {
                    _guestActivities.update { list ->
                        list.map { if (it.id == activity.id) it.copy(syncedToHealth = true) else it }
                    }
                } else {
                    repository?.markActivitySynced(activity.id, true)
                }
                emitMessage("${activity.title} synced to Health Connect.")
            }.onFailure {
                emitMessage(it.localizedMessage ?: "Unable to sync with Health Connect.")
            }
        }
    }

    fun deleteActivity(id: String) {
        if (useLocalGuest()) {
            _guestActivities.update { list -> list.filterNot { it.id == id } }
            emitMessage("Activity removed.")
            return
        }
        val repo = repository ?: return
        viewModelScope.launch {
            repo.deleteActivity(id)
                .onSuccess { emitMessage("Activity removed.") }
                .onFailure { emitMessage(it.localizedMessage ?: "Delete failed.") }
        }
    }

    // --- AI Smart Routes ---

    fun requestAiRoutes(
        activityType: ActivityType,
        targetDistanceKm: Double,
        terrainPreference: String,
        areaHint: String
    ) {
        val state = _tracking.value
        _aiRouteState.value = AiRouteState.Loading
        viewModelScope.launch {
            val result = aiService.suggestRoutes(
                centerLat = state.lastLat,
                centerLng = state.lastLng,
                activityType = activityType,
                targetDistanceKm = targetDistanceKm,
                terrainPreference = terrainPreference,
                areaHint = areaHint
            )
            result.onSuccess { routes ->
                _aiRouteState.value = AiRouteState.Success(routes)
                if (routes.isNotEmpty()) _previewRoute.value = routes.first()
            }.onFailure { err ->
                _aiRouteState.value = AiRouteState.Error(
                    err.localizedMessage ?: "Could not generate route suggestions."
                )
            }
        }
    }

    fun selectPreviewRoute(route: SavedRoute?) {
        _previewRoute.value = route
    }

    fun saveSuggestedRoute(route: SavedRoute) {
        if (useLocalGuest()) {
            val now = Timestamp.now()
            val localRoute = route.copy(id = newLocalId(), userId = "guest", createdAt = now, updatedAt = now)
            _guestRoutes.update { listOf(localRoute) + it }
            emitMessage("Saved '${route.name}' locally (Guest Mode).")
            return
        }
        val repo = repository ?: return
        viewModelScope.launch {
            repo.saveRoute(route)
                .onSuccess { emitMessage("Saved '${route.name}' to your routes.") }
                .onFailure { emitMessage(it.localizedMessage ?: "Could not save route.") }
        }
    }

    fun deleteSavedRoute(routeId: String) {
        if (useLocalGuest()) {
            _guestRoutes.update { list -> list.filterNot { it.id == routeId } }
            emitMessage("Route deleted.")
            return
        }
        val repo = repository ?: return
        viewModelScope.launch {
            repo.deleteRoute(routeId)
                .onSuccess { emitMessage("Route deleted.") }
                .onFailure { emitMessage(it.localizedMessage ?: "Could not delete route.") }
        }
    }

    // --- Home & Gym Workout Builder ---

    fun selectMuscleGroup(group: MuscleGroup) {
        _selectedMuscle.value = group
    }

    fun loadTemplate(template: WorkoutTemplate) {
        workoutTimerJob?.cancel()
        _activeWorkout.value = ActiveWorkoutState(
            title = template.title,
            environment = template.environment,
            exercises = template.exercises.map { ex ->
                ex.copy(sets = ex.sets.map { it.copy(done = false) })
            },
            met = template.met,
            elapsedSeconds = 0L,
            running = false,
            restSecondsRemaining = 0
        )
    }

    fun startWorkoutTimer() {
        if (_activeWorkout.value.running) return
        _activeWorkout.update { it.copy(running = true) }
        workoutTimerJob?.cancel()
        workoutTimerJob = viewModelScope.launch {
            while (_activeWorkout.value.running) {
                delay(1000L)
                _activeWorkout.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1L) }
            }
        }
    }

    fun startRestTimer(seconds: Int = 60) {
        restTimerJob?.cancel()
        _activeWorkout.update { it.copy(restSecondsRemaining = seconds) }
        restTimerJob = viewModelScope.launch {
            var remaining = seconds
            while (remaining > 0) {
                delay(1000L)
                remaining -= 1
                _activeWorkout.update { it.copy(restSecondsRemaining = remaining) }
            }
        }
    }

    fun addExerciseToActive(name: String, muscleGroup: MuscleGroup) {
        val cleanName = name.trim()
        if (cleanName.isBlank()) return
        _activeWorkout.update { current ->
            current.copy(
                exercises = current.exercises + WorkoutExercise(
                    name = cleanName,
                    muscleGroup = muscleGroup.label,
                    sets = listOf(ExerciseSet(10, if (current.environment == WorkoutEnvironment.GYM) 20.0 else 0.0, false))
                )
            )
        }
    }

    fun addSetToExercise(exIndex: Int) {
        _activeWorkout.update { current ->
            val updated = current.exercises.mapIndexed { idx, ex ->
                if (idx != exIndex) ex
                else {
                    val last = ex.sets.lastOrNull() ?: ExerciseSet(10, 0.0, false)
                    ex.copy(sets = ex.sets + last.copy(done = false))
                }
            }
            current.copy(exercises = updated)
        }
    }

    fun toggleSetDone(exIndex: Int, setIndex: Int) {
        startWorkoutTimer()
        _activeWorkout.update { current ->
            val updated = current.exercises.mapIndexed { i, ex ->
                if (i != exIndex) ex
                else ex.copy(sets = ex.sets.mapIndexed { j, s ->
                    if (j != setIndex) s else s.copy(done = !s.done)
                })
            }
            current.copy(exercises = updated)
        }
    }

    fun updateSetValues(exIndex: Int, setIndex: Int, reps: Long, weightKg: Double) {
        _activeWorkout.update { current ->
            val updated = current.exercises.mapIndexed { i, ex ->
                if (i != exIndex) ex
                else ex.copy(sets = ex.sets.mapIndexed { j, s ->
                    if (j != setIndex) s else s.copy(reps = reps.coerceIn(0, 500), weightKg = weightKg.coerceIn(0.0, 500.0))
                })
            }
            current.copy(exercises = updated)
        }
    }

    fun removeExercise(exIndex: Int) {
        _activeWorkout.update { current ->
            current.copy(exercises = current.exercises.filterIndexed { idx, _ -> idx != exIndex })
        }
    }

    fun estimateActiveWorkoutCalories(): Double {
        val state = _activeWorkout.value
        val weight = currentProfileOrDefault().weightKg
        val doneSets = state.exercises.sumOf { ex -> ex.sets.count { it.done } }
        val activeMinutes = max(state.elapsedSeconds / 60.0, doneSets * 2.5)
        return state.met * weight * (activeMinutes / 60.0)
    }

    fun finishWorkoutSession() {
        val state = _activeWorkout.value
        workoutTimerJob?.cancel()
        restTimerJob?.cancel()
        val doneExercises = state.exercises.map { ex ->
            ex.copy(sets = ex.sets.filter { it.done }.ifEmpty { ex.sets })
        }
        if (doneExercises.isEmpty()) {
            emitMessage("Add at least one exercise before saving.")
            return
        }
        val totalVol = doneExercises.sumOf { ex ->
            ex.sets.sumOf { s ->
                val effWeight = if (s.weightKg > 0.0) s.weightKg else currentProfileOrDefault().weightKg * 0.35
                s.reps * effWeight
            }
        }
        val rawCounts = mutableMapOf<String, Int>()
        doneExercises.forEach { ex ->
            rawCounts[ex.muscleGroup] = (rawCounts[ex.muscleGroup] ?: 0) + ex.sets.size
        }
        val maxSets = (rawCounts.values.maxOrNull() ?: 1).coerceAtLeast(1)
        val muscleLoad = rawCounts.mapValues { (_, count) -> (count.toDouble() / maxSets).coerceIn(0.2, 1.0) }
        val duration = max(state.elapsedSeconds, doneExercises.sumOf { it.sets.size } * 90L)
        val kcal = max(15.0, estimateActiveWorkoutCalories())

        val session = WorkoutSession(
            title = state.title,
            environment = state.environment.name,
            durationSeconds = duration,
            caloriesBurned = kcal,
            totalVolumeKg = totalVol,
            muscleGroupLoad = muscleLoad,
            exercises = doneExercises,
            syncedToHealth = false
        )
        val workoutPts = (doneExercises.sumOf { it.sets.size } * 20L + (kcal / 8.0).toLong()).coerceIn(40L, 450L)
        if (useLocalGuest()) {
            val localId = newLocalId()
            val now = Timestamp.now()
            val localSession = session.copy(id = localId, userId = "guest", createdAt = now, updatedAt = now)
            _guestWorkouts.update { listOf(localSession) + it }
            emitMessage("Logged '${session.title}' locally (${"%.0f".format(kcal)} kcal).")
            _activeWorkout.update { it.copy(running = false, elapsedSeconds = 0L, restSecondsRemaining = 0) }
            _celebrationPopup.value = CelebrationPopupState.Milestone(
                badge = "WORKOUT CRUSHED",
                title = session.title,
                subtitle = "Awesome consistency! You burned ${"%.0f".format(kcal)} kcal across ${doneExercises.size} moves.",
                pointsEarned = workoutPts,
                accentHex = 0xFF9C7BFF
            )
            if (_healthConnected.value) {
                viewModelScope.launch {
                    healthConnect.syncWorkout(localSession).onSuccess {
                        _guestWorkouts.update { list ->
                            list.map { if (it.id == localId) it.copy(syncedToHealth = true) else it }
                        }
                    }
                }
            }
            return
        }
        val repo = repository ?: return
        viewModelScope.launch {
            repo.saveWorkout(session)
                .onSuccess { id ->
                    emitMessage("Logged '${session.title}' (${"%.0f".format(kcal)} kcal).")
                    _activeWorkout.update { it.copy(running = false, elapsedSeconds = 0L, restSecondsRemaining = 0) }
                    _celebrationPopup.value = CelebrationPopupState.Milestone(
                        badge = "WORKOUT CRUSHED",
                        title = session.title,
                        subtitle = "Power session logged! ${"%.0f".format(kcal)} kcal burned and ${"%.0f".format(totalVol)} kg moved.",
                        pointsEarned = workoutPts,
                        accentHex = 0xFF9C7BFF
                    )
                    if (_healthConnected.value) {
                        healthConnect.syncWorkout(session.copy(id = id)).onSuccess {
                            repo.markWorkoutSynced(id, true)
                        }
                    }
                }
                .onFailure { emitMessage(it.localizedMessage ?: "Failed to save workout.") }
        }
    }

    // --- Fuel (Water & Protein) ---

    fun logFuel(category: FuelCategory, label: String, amount: Double, calories: Double = 0.0) {
        val todayKey = VektorRepository.todayDateKey()
        val prevLogs = (fuelLogsState.value as? UiState.Success)?.data ?: emptyList()
        val prevTotal = prevLogs.filter { it.dateKey == todayKey && it.category == category.name }.sumOf { it.amount }
        val profile = currentProfileOrDefault()
        val goal = if (category == FuelCategory.WATER) profile.dailyWaterGoalMl.toDouble() else profile.dailyProteinGoalG.toDouble()
        val crossedGoal = prevTotal < goal && (prevTotal + amount) >= goal

        fun maybeCelebrateGoal() {
            if (!crossedGoal) return
            _celebrationPopup.value = if (category == FuelCategory.WATER) {
                CelebrationPopupState.Milestone(
                    badge = "HYDRATION GOAL HIT",
                    title = "Peak Hydration!",
                    subtitle = "You hit your ${goal.toInt()} ml water target today. Recovery and energy stay sharp.",
                    pointsEarned = 35L,
                    accentHex = 0xFF00E5FF
                )
            } else {
                CelebrationPopupState.Milestone(
                    badge = "PROTEIN GOAL HIT",
                    title = "Fueled & Ready!",
                    subtitle = "You hit ${goal.toInt()} g protein today. Your muscles are primed to rebuild stronger.",
                    pointsEarned = 35L,
                    accentHex = 0xFF22E39B
                )
            }
        }

        if (useLocalGuest()) {
            val now = Timestamp.now()
            val entry = FuelLog(
                id = newLocalId(),
                userId = "guest",
                dateKey = todayKey,
                category = category.name,
                label = label.trim().ifBlank { category.label },
                amount = amount,
                calories = calories,
                createdAt = now,
                updatedAt = now
            )
            _guestFuelLogs.update { listOf(entry) + it }
            emitMessage(
                if (category == FuelCategory.WATER) "+${amount.toInt()} ml water logged locally."
                else "+${amount.toInt()} g protein logged locally."
            )
            maybeCelebrateGoal()
            if (category == FuelCategory.WATER && _healthConnected.value) {
                viewModelScope.launch { healthConnect.syncHydrationMl(amount) }
            }
            return
        }
        val repo = repository ?: return
        viewModelScope.launch {
            repo.addFuelLog(category, label, amount, calories)
                .onSuccess {
                    emitMessage(
                        if (category == FuelCategory.WATER) "+${amount.toInt()} ml water logged."
                        else "+${amount.toInt()} g protein logged."
                    )
                    maybeCelebrateGoal()
                    if (category == FuelCategory.WATER && _healthConnected.value) {
                        healthConnect.syncHydrationMl(amount)
                    }
                }
                .onFailure { emitMessage(it.localizedMessage ?: "Failed to log entry.") }
        }
    }

    fun deleteFuelLog(id: String) {
        if (useLocalGuest()) {
            _guestFuelLogs.update { list -> list.filterNot { it.id == id } }
            return
        }
        val repo = repository ?: return
        viewModelScope.launch {
            repo.deleteFuelLog(id)
                .onFailure { emitMessage(it.localizedMessage ?: "Failed to delete entry.") }
        }
    }

    // --- Scheduled Runs & Calendar ---

    fun saveScheduledRun(run: ScheduledRun) {
        if (useLocalGuest()) {
            val now = Timestamp.now()
            val localRun = run.copy(id = newLocalId(), userId = "guest", createdAt = now, updatedAt = now)
            _guestScheduledRuns.update { list ->
                (list + localRun).sortedBy { it.scheduledTimeMillis }
            }
            emitMessage("Scheduled '${run.title}' locally.")
            return
        }
        val repo = repository ?: return
        viewModelScope.launch {
            repo.addScheduledRun(run)
                .onSuccess { emitMessage("Scheduled '${run.title}'.") }
                .onFailure { emitMessage(it.localizedMessage ?: "Could not schedule session.") }
        }
    }

    fun deleteScheduledRun(id: String) {
        if (useLocalGuest()) {
            _guestScheduledRuns.update { list -> list.filterNot { it.id == id } }
            emitMessage("Schedule removed.")
            return
        }
        val repo = repository ?: return
        viewModelScope.launch {
            repo.deleteScheduledRun(id)
                .onSuccess { emitMessage("Schedule removed.") }
                .onFailure { emitMessage(it.localizedMessage ?: "Could not remove schedule.") }
        }
    }

    // --- Community Arena Actions ---

    fun startGhostRace(ghost: GhostRun) {
        _activeGhost.value = ghost
        _ghostDeltaMeters.value = 0.0
        _tracking.update {
            if (!it.active) it.copy(mode = ActivityType.fromRaw(ghost.activityType)) else it
        }
        emitMessage("Ghost pacer locked: ${ghost.displayName} (${"%.1f".format(ghost.distanceKm)} km).")
    }

    fun clearGhostRace() {
        _activeGhost.value = null
        _ghostDeltaMeters.value = 0.0
    }

    fun createChallenge(
        title: String,
        description: String,
        activityType: ActivityType,
        targetKm: Double,
        durationDays: Int
    ) {
        val athleteName = currentProfileOrDefault().displayName
        if (useLocalGuest()) {
            val now = Timestamp.now()
            val endsAt = System.currentTimeMillis() + durationDays.coerceIn(1, 90).toLong() * 86_400_000L
            val localChallenge = GroupChallenge(
                id = newLocalId(),
                title = title.trim().ifBlank { "Community Challenge" }.take(100),
                description = description.trim().take(300),
                activityType = activityType.name,
                targetKm = targetKm.coerceIn(1.0, 2000.0),
                endsAtMillis = endsAt,
                creatorUid = "guest",
                memberUids = listOf("guest"),
                memberNames = mapOf("guest" to athleteName),
                memberProgressKm = mapOf("guest" to 0.0),
                createdAt = now,
                updatedAt = now
            )
            _guestChallenges.update { listOf(localChallenge) + it }
            _celebrationPopup.value = CelebrationPopupState.Milestone(
                badge = "CHALLENGE LIVE",
                title = localChallenge.title,
                subtitle = "Local preview created! Sign in with Google to invite athletes worldwide.",
                pointsEarned = 0L,
                accentHex = 0xFFFF5E62
            )
            return
        }
        val repo = repository ?: return
        viewModelScope.launch {
            repo.createChallenge(title, description, activityType, targetKm, durationDays, athleteName)
                .onSuccess {
                    _celebrationPopup.value = CelebrationPopupState.Milestone(
                        badge = "CHALLENGE LIVE",
                        title = title.trim().ifBlank { "Community Challenge" },
                        subtitle = "Your ${"%.0f".format(targetKm)} km race is live in the Arena. Every session counts!",
                        pointsEarned = 25L,
                        accentHex = 0xFFFF5E62
                    )
                }
                .onFailure { emitMessage(it.localizedMessage ?: "Could not create challenge.") }
        }
    }

    fun joinChallenge(challenge: GroupChallenge) {
        val athleteName = currentProfileOrDefault().displayName
        if (useLocalGuest()) {
            emitMessage("Sign in with Google to join community races.")
            return
        }
        val repo = repository ?: return
        viewModelScope.launch {
            repo.joinChallenge(challenge, athleteName)
                .onSuccess {
                    _celebrationPopup.value = CelebrationPopupState.Milestone(
                        badge = "RACE JOINED",
                        title = challenge.title,
                        subtitle = "You're on the starting line! Log a ${challenge.activityType.lowercase()} session to move up the board.",
                        pointsEarned = 15L,
                        accentHex = 0xFF00E5FF
                    )
                }
                .onFailure { emitMessage(it.localizedMessage ?: "Could not join challenge.") }
        }
    }

    fun createClub(name: String, description: String) {
        val athleteName = currentProfileOrDefault().displayName
        if (useLocalGuest()) {
            emitMessage("Sign in with Google to create private invite-code clubs.")
            return
        }
        val repo = repository ?: return
        viewModelScope.launch {
            repo.createClub(name, description, athleteName)
                .onSuccess { code ->
                    _celebrationPopup.value = CelebrationPopupState.Milestone(
                        badge = "CLUB CODE: $code",
                        title = name.trim().ifBlank { "Vektor Crew" },
                        subtitle = "Share invite code $code with friends so they can join your private club!",
                        pointsEarned = 20L,
                        accentHex = 0xFF9C7BFF
                    )
                }
                .onFailure { emitMessage(it.localizedMessage ?: "Could not create club.") }
        }
    }

    fun joinClubByCode(rawCode: String) {
        val athleteName = currentProfileOrDefault().displayName
        if (useLocalGuest()) {
            emitMessage("Sign in with Google to join private clubs.")
            return
        }
        val repo = repository ?: return
        viewModelScope.launch {
            repo.joinClubByCode(rawCode, athleteName)
                .onSuccess { clubName ->
                    _celebrationPopup.value = CelebrationPopupState.Milestone(
                        badge = "WELCOME TO THE CREW",
                        title = clubName,
                        subtitle = "You joined the club! Compare weekly scores and push each other further.",
                        pointsEarned = 20L,
                        accentHex = 0xFF22E39B
                    )
                }
                .onFailure { emitMessage(it.localizedMessage ?: "Could not join club.") }
        }
    }

    fun publishActivityAsGhost(activity: ActivityRecord) {
        val athleteName = currentProfileOrDefault().displayName
        if (useLocalGuest()) {
            emitMessage("Sign in with Google to publish your ghost run for others to race.")
            return
        }
        val repo = repository ?: return
        viewModelScope.launch {
            repo.publishGhostRun(activity, athleteName)
                .onSuccess {
                    emitMessage("Published '${activity.title}' as a community ghost pacer!")
                }
                .onFailure { emitMessage(it.localizedMessage ?: "Could not publish ghost run.") }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        locationJob?.cancel()
        workoutTimerJob?.cancel()
        restTimerJob?.cancel()
        quoteJob?.cancel()
    }
}
