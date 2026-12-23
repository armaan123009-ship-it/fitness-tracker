package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.ActivityRecord
import com.example.data.RouteWaypoint
import com.example.data.SavedRoute
import com.example.data.ScheduledRun
import com.example.data.SmartRouteAiService
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.VektorRepository
import com.example.data.configureAppCheck
import com.example.data.isFirebaseInitialized
import com.example.platform.FitnessExportManager
import com.example.platform.HealthConnectManager
import com.example.platform.LocationTracker
import com.example.platform.RunReminderScheduler
import com.example.platform.signOutUser
import com.example.ui.VektorViewModel
import com.example.ui.components.Bouncy3DButton
import com.example.ui.components.CelebrationPopupHost
import com.example.ui.screens.ArenaScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.MapTrackScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.PulseScreen
import com.example.ui.screens.StatsSyncScreen
import com.example.ui.screens.TrainFuelScreen
import com.example.ui.theme.BuddyMintLight
import com.example.ui.theme.BuddyOrangeTop
import com.example.ui.theme.BuddyPinkTop
import com.example.ui.theme.CharcoalCanvas
import com.example.ui.theme.CharcoalHairline
import com.example.ui.theme.CharcoalInk
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CharcoalSurfaceHigh
import com.example.ui.theme.CozySansFamily
import com.example.ui.theme.MutedMist
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.PillPeach
import com.example.ui.theme.PlayfulDisplayFamily
import com.example.ui.theme.VektorTheme
import com.example.ui.theme.WarmWhite
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

enum class VektorTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    PULSE(R.string.nav_pulse, Icons.Rounded.Home, Icons.Outlined.Home, "nav_pulse"),
    MAP(R.string.nav_map, Icons.Rounded.Map, Icons.Outlined.Map, "nav_map"),
    ARENA(R.string.nav_arena, Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents, "nav_arena"),
    TRAIN(R.string.nav_train, Icons.Rounded.FitnessCenter, Icons.Outlined.FitnessCenter, "nav_train"),
    STATS(R.string.nav_stats, Icons.Rounded.Analytics, Icons.Outlined.Analytics, "nav_stats")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#19191C")),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#19191C"))
        )

        setContent {
            VektorTheme(darkTheme = true) {
                VektorRootApp()
            }
        }
    }
}

@Composable
private fun VektorRootApp() {
    val context = LocalContext.current
    val firebaseReady = remember(context) { isFirebaseInitialized(context) }
    var currentUser by remember(firebaseReady) {
        mutableStateOf(
            if (firebaseReady) {
                try { Firebase.auth.currentUser } catch (_: Exception) { null }
            } else null
        )
    }
    var isGuestMode by remember { mutableStateOf(false) }

    DisposableEffect(firebaseReady) {
        if (!firebaseReady) {
            return@DisposableEffect onDispose {}
        }
        val auth = try { Firebase.auth } catch (_: Exception) { return@DisposableEffect onDispose {} }
        val listener = FirebaseAuth.AuthStateListener { a ->
            currentUser = a.currentUser
            if (a.currentUser != null) {
                isGuestMode = false
            }
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    when {
        currentUser != null -> {
            val user = currentUser!!
            key(user.uid) {
                AuthenticatedVektorShell(
                    uid = user.uid,
                    displayName = user.displayName.orEmpty(),
                    email = user.email,
                    isGuestMode = false,
                    onExitGuestMode = {}
                )
            }
        }

        isGuestMode -> {
            key("guest") {
                AuthenticatedVektorShell(
                    uid = "guest",
                    displayName = "Guest Athlete",
                    email = null,
                    isGuestMode = true,
                    onExitGuestMode = { isGuestMode = false }
                )
            }
        }

        else -> {
            AuthScreen(
                onAuthSuccess = {
                    isGuestMode = false
                    currentUser = if (firebaseReady) {
                        try { Firebase.auth.currentUser } catch (_: Exception) { null }
                    } else null
                },
                onContinueAsGuest = { isGuestMode = true }
            )
        }
    }
}

@Composable
private fun AuthenticatedVektorShell(
    uid: String,
    displayName: String,
    email: String?,
    isGuestMode: Boolean,
    onExitGuestMode: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val healthConnectManager = remember(context) { HealthConnectManager(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val vm: VektorViewModel = viewModel(
        key = if (isGuestMode) "guest" else uid,
        factory = viewModelFactory {
            initializer {
                VektorViewModel(
                    uid = uid,
                    displayName = displayName,
                    email = email,
                    repository = if (isGuestMode) null else VektorRepository(context.applicationContext),
                    aiService = SmartRouteAiService(),
                    locationTracker = LocationTracker(context.applicationContext),
                    healthConnect = healthConnectManager,
                    isGuestMode = isGuestMode
                )
            }
        }
    )

    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val activitiesState by vm.activitiesState.collectAsStateWithLifecycle()
    val savedRoutesState by vm.savedRoutesState.collectAsStateWithLifecycle()
    val workoutsState by vm.workoutsState.collectAsStateWithLifecycle()
    val fuelLogsState by vm.fuelLogsState.collectAsStateWithLifecycle()
    val scheduledState by vm.scheduledRunsState.collectAsStateWithLifecycle()

    val leaderboardState by vm.leaderboardState.collectAsStateWithLifecycle()
    val challengesState by vm.challengesState.collectAsStateWithLifecycle()
    val myClubsState by vm.myClubsState.collectAsStateWithLifecycle()
    val ghostRunsState by vm.ghostRunsState.collectAsStateWithLifecycle()

    val tracking by vm.tracking.collectAsStateWithLifecycle()
    val aiRouteState by vm.aiRouteState.collectAsStateWithLifecycle()
    val previewRoute by vm.previewRoute.collectAsStateWithLifecycle()
    val activeWorkout by vm.activeWorkout.collectAsStateWithLifecycle()
    val selectedMuscle by vm.selectedMuscle.collectAsStateWithLifecycle()
    val healthConnected by vm.healthConnected.collectAsStateWithLifecycle()
    val activeGhost by vm.activeGhost.collectAsStateWithLifecycle()
    val ghostDeltaMeters by vm.ghostDeltaMeters.collectAsStateWithLifecycle()
    val celebrationPopup by vm.celebrationPopup.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(VektorTab.PULSE) }
    var showProfile by remember { mutableStateOf(false) }
    var showScheduleDialog by remember { mutableStateOf(false) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {}

    LaunchedEffect(vm) {
        vm.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val profile = (profileState as? UiState.Success)?.data ?: UserProfile(
        userId = uid,
        displayName = displayName.ifBlank { "Athlete" },
        email = email
    )
    val activities = (activitiesState as? UiState.Success)?.data ?: emptyList()
    val savedRoutes = (savedRoutesState as? UiState.Success)?.data ?: emptyList()
    val workouts = (workoutsState as? UiState.Success)?.data ?: emptyList()
    val fuelLogs = (fuelLogsState as? UiState.Success)?.data ?: emptyList()
    val scheduledRuns = (scheduledState as? UiState.Success)?.data ?: emptyList()
    val leaderboard = (leaderboardState as? UiState.Success)?.data ?: emptyList()
    val challenges = (challengesState as? UiState.Success)?.data ?: emptyList()
    val clubs = (myClubsState as? UiState.Success)?.data ?: emptyList()
    val ghostRuns = (ghostRunsState as? UiState.Success)?.data ?: emptyList()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(CharcoalCanvas)
    ) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = CharcoalCanvas,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CharcoalCanvas)
                    .padding(innerPadding)
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (useNavRail) {
                        NavigationRail(
                            containerColor = CharcoalSurface,
                            contentColor = WarmWhite
                        ) {
                            Spacer(Modifier.size(16.dp))
                            VektorTab.entries.forEach { tab ->
                                val selected = !showProfile && currentTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { showProfile = false; currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            stringResource(tab.labelRes),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = CharcoalInk,
                                        selectedTextColor = WarmWhite,
                                        indicatorColor = BuddyMintLight,
                                        unselectedIconColor = MutedMist,
                                        unselectedTextColor = MutedMist
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .background(CharcoalCanvas)
                    ) {
                        if (isGuestMode) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(PillPeach)
                                    .padding(start = 16.dp, end = 6.dp, top = 2.dp, bottom = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Guest mode · Local session",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = CozySansFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = CharcoalInk,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = onExitGuestMode,
                                    modifier = Modifier.testTag("guest_banner_sign_in_button")
                                ) {
                                    Text(
                                        text = "Sign in",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            textDecoration = TextDecoration.Underline
                                        ),
                                        color = CharcoalInk
                                    )
                                }
                            }
                        }

                        if (showProfile) {
                            ProfileScreen(
                                profile = profile,
                                healthConnected = healthConnected,
                                isGuestMode = isGuestMode,
                                onSaveProfile = vm::saveProfile,
                                onSignOut = {
                                    showProfile = false
                                    if (isGuestMode) onExitGuestMode() else signOutUser(credentialManager, scope)
                                },
                                onBack = { showProfile = false }
                            )
                        } else when (currentTab) {
                            VektorTab.PULSE -> PulseScreen(
                                profile = profile,
                                activities = activities,
                                workouts = workouts,
                                fuelLogs = fuelLogs,
                                scheduledRuns = scheduledRuns,
                                onQuickStartActivity = { mode ->
                                    vm.setTrackingMode(mode)
                                    currentTab = VektorTab.MAP
                                },
                                onOpenTrain = { currentTab = VektorTab.TRAIN },
                                onOpenArena = { currentTab = VektorTab.ARENA },
                                onOpenStats = { currentTab = VektorTab.STATS },
                                onOpenProfile = { showProfile = true },
                                onOpenScheduleDialog = { showScheduleDialog = true },
                                onDeleteSchedule = vm::deleteScheduledRun,
                                onOpenActivity3D = { act: ActivityRecord ->
                                    vm.selectPreviewRoute(
                                        SavedRoute(
                                            name = act.title,
                                            activityType = act.type,
                                            distanceKm = (act.distanceMeters / 1000.0).coerceAtLeast(0.1),
                                            elevationGainM = act.elevationGainMeters,
                                            waypoints = act.routePoints.map { RouteWaypoint(it.lat, it.lng, it.alt) },
                                            aiSuggested = false
                                        )
                                    )
                                    currentTab = VektorTab.MAP
                                }
                            )

                            VektorTab.MAP -> MapTrackScreen(
                                profile = profile,
                                tracking = tracking,
                                aiRouteState = aiRouteState,
                                previewRoute = previewRoute,
                                savedRoutes = savedRoutes,
                                onModeChange = vm::setTrackingMode,
                                onFetchLocation = vm::fetchInitialLocation,
                                onStartTracking = vm::startTracking,
                                onTogglePause = vm::togglePauseTracking,
                                onFinishSave = vm::finishAndSaveTracking,
                                onDiscard = vm::discardTracking,
                                onSuggestRoutes = vm::requestAiRoutes,
                                onSelectPreviewRoute = vm::selectPreviewRoute,
                                onSaveRoute = vm::saveSuggestedRoute,
                                onDeleteRoute = vm::deleteSavedRoute,
                                onEmitMessage = vm::emitMessage,
                                activeGhost = activeGhost,
                                ghostDeltaMeters = ghostDeltaMeters,
                                onClearGhost = vm::clearGhostRace
                            )

                            VektorTab.ARENA -> ArenaScreen(
                                uid = vm.currentUserId(),
                                isGuestMode = isGuestMode,
                                weekKey = vm.currentWeekKey,
                                leaderboard = leaderboard,
                                challenges = challenges,
                                clubs = clubs,
                                ghostRuns = ghostRuns,
                                myActivities = activities,
                                onCreateChallenge = vm::createChallenge,
                                onJoinChallenge = vm::joinChallenge,
                                onCreateClub = vm::createClub,
                                onJoinClubByCode = vm::joinClubByCode,
                                onRaceGhost = { ghost ->
                                    vm.startGhostRace(ghost)
                                    currentTab = VektorTab.MAP
                                },
                                onPublishGhost = vm::publishActivityAsGhost,
                                onRequestSignIn = {
                                    if (isGuestMode) onExitGuestMode()
                                }
                            )

                            VektorTab.TRAIN -> TrainFuelScreen(
                                profile = profile,
                                workouts = workouts,
                                fuelLogs = fuelLogs,
                                activeWorkout = activeWorkout,
                                selectedMuscle = selectedMuscle,
                                estimatedCalories = vm.estimateActiveWorkoutCalories(),
                                onSelectMuscle = vm::selectMuscleGroup,
                                onLoadTemplate = vm::loadTemplate,
                                onAddExercise = vm::addExerciseToActive,
                                onRemoveExercise = vm::removeExercise,
                                onAddSet = vm::addSetToExercise,
                                onToggleSetDone = vm::toggleSetDone,
                                onUpdateSetValues = vm::updateSetValues,
                                onStartRest = vm::startRestTimer,
                                onFinishWorkout = vm::finishWorkoutSession,
                                onLogFuel = vm::logFuel,
                                onDeleteFuel = vm::deleteFuelLog
                            )

                            VektorTab.STATS -> StatsSyncScreen(
                                profile = profile,
                                activities = activities,
                                workouts = workouts,
                                fuelLogs = fuelLogs,
                                healthConnected = healthConnected,
                                healthConnectManager = healthConnectManager,
                                onHealthPermissionsResult = vm::refreshHealthConnectStatus,
                                onSyncActivityToHealth = vm::syncActivityToHealth,
                                onOpenScheduleDialog = { showScheduleDialog = true },
                                onEmitMessage = vm::emitMessage
                            )
                        }
                    }
                }

                // Floating sleek dark glassmorphic pill navigation bar (straight from the reference!)
                if (!useNavRail) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(horizontal = 24.dp, vertical = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xF025252A))
                                .border(1.dp, WarmWhite.copy(alpha = 0.14f), RoundedCornerShape(50))
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            VektorTab.entries.forEach { tab ->
                                val selected = !showProfile && currentTab == tab
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(if (selected) WarmWhite else Color.Transparent)
                                        .clickable { showProfile = false; currentTab = tab }
                                        .testTag(tab.testTag),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes),
                                        tint = if (selected) CharcoalInk else MutedMist,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    CelebrationPopupHost(
        state = celebrationPopup,
        onRetryQuote = vm::retryCoachQuote,
        onOpen3DRoute = {
            val act = (celebrationPopup as? com.example.data.CelebrationPopupState.PostRun)?.activity
            vm.dismissCelebration()
            if (act != null && act.routePoints.size >= 2) {
                vm.selectPreviewRoute(
                    SavedRoute(
                        name = act.title,
                        activityType = act.type,
                        distanceKm = (act.distanceMeters / 1000.0).coerceAtLeast(0.1),
                        elevationGainM = act.elevationGainMeters,
                        waypoints = act.routePoints.map { RouteWaypoint(it.lat, it.lng, it.alt) },
                        aiSuggested = false
                    )
                )
            }
            showProfile = false
            currentTab = VektorTab.MAP
        },
        onDismiss = vm::dismissCelebration
    )

    if (showScheduleDialog) {
        var title by remember { mutableStateOf("Morning Tempo Run") }
        var actType by remember { mutableStateOf("RUN") }
        var targetKm by remember { mutableStateOf("5.0") }
        var hoursFromNow by remember { mutableStateOf("24") }
        var addToCalendar by remember { mutableStateOf(true) }
        var scheduleNotif by remember { mutableStateOf(true) }

        val dialogFieldColors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = CharcoalSurfaceHigh,
            unfocusedContainerColor = CharcoalSurfaceHigh,
            focusedBorderColor = BuddyMintLight,
            unfocusedBorderColor = CharcoalHairline,
            focusedTextColor = WarmWhite,
            unfocusedTextColor = WarmWhite,
            focusedLabelColor = BuddyMintLight,
            unfocusedLabelColor = MutedMist,
            cursorColor = BuddyPinkTop
        )

        AlertDialog(
            onDismissRequest = { showScheduleDialog = false },
            containerColor = CharcoalSurface,
            shape = RoundedCornerShape(26.dp),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = BuddyOrangeTop)
                    Text(
                        "Schedule Session",
                        style = MaterialTheme.typography.headlineSmall.copy(fontFamily = PlayfulDisplayFamily),
                        color = WarmWhite
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Session title") },
                        shape = RoundedCornerShape(16.dp),
                        colors = dialogFieldColors,
                        singleLine = true
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("RUN", "WALK", "CYCLE", "GYM", "HOME")) { type ->
                            val selected = actType == type
                            FilterChip(
                                selected = selected,
                                onClick = { actType = type },
                                label = { Text(type, style = MaterialTheme.typography.labelSmall) },
                                shape = RoundedCornerShape(50),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = CharcoalSurfaceHigh,
                                    labelColor = MutedMist,
                                    selectedContainerColor = BuddyPinkTop,
                                    selectedLabelColor = WarmWhite
                                ),
                                border = null
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = targetKm,
                            onValueChange = { targetKm = it },
                            label = { Text("Target km") },
                            shape = RoundedCornerShape(16.dp),
                            colors = dialogFieldColors,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = hoursFromNow,
                            onValueChange = { hoursFromNow = it },
                            label = { Text("In (hours)") },
                            shape = RoundedCornerShape(16.dp),
                            colors = dialogFieldColors,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = addToCalendar,
                            onCheckedChange = { addToCalendar = it },
                            colors = CheckboxDefaults.colors(checkedColor = BuddyMintLight, checkmarkColor = CharcoalInk)
                        )
                        Text("Open Android Calendar to save event", style = MaterialTheme.typography.bodySmall, color = MutedMist)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = scheduleNotif,
                            onCheckedChange = { scheduleNotif = it },
                            colors = CheckboxDefaults.colors(checkedColor = BuddyMintLight, checkmarkColor = CharcoalInk)
                        )
                        Text("Set local reminder alert", style = MaterialTheme.typography.bodySmall, color = MutedMist)
                    }
                }
            },
            confirmButton = {
                Bouncy3DButton(
                    text = "Schedule",
                    containerColor = BuddyMintLight,
                    contentColor = CharcoalInk,
                    height = 48.dp,
                    onClick = {
                        val hrs = (hoursFromNow.toLongOrNull() ?: 24L).coerceIn(1L, 720L)
                        val scheduledTime = System.currentTimeMillis() + hrs * 3_600_000L
                        val run = ScheduledRun(
                            title = title.ifBlank { "Scheduled $actType" },
                            activityType = actType,
                            targetDistanceKm = targetKm.toDoubleOrNull() ?: 0.0,
                            scheduledTimeMillis = scheduledTime,
                            reminderMinutesBefore = 30L,
                            calendarAdded = addToCalendar,
                            notificationScheduled = scheduleNotif
                        )
                        if (scheduleNotif) {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            ) {
                                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            val trigger = scheduledTime - 30L * 60_000L
                            RunReminderScheduler.scheduleReminder(
                                context = context,
                                requestCode = (System.currentTimeMillis() % 100000).toInt(),
                                title = "Upcoming: ${run.title}",
                                body = "Starting in 30 minutes (${run.activityType}). Lace up!",
                                triggerAtMillis = trigger
                            )
                        }
                        vm.saveScheduledRun(run)
                        if (addToCalendar) {
                            FitnessExportManager.launchCalendarEventIntent(context, run)
                                .onFailure { vm.emitMessage("Could not launch Calendar app.") }
                        }
                        showScheduleDialog = false
                    },
                    modifier = Modifier.testTag("confirm_schedule_button")
                )
            },
            dismissButton = {
                TextButton(onClick = { showScheduleDialog = false }) { Text("Cancel", color = MutedMist) }
            }
        )
    }
}
