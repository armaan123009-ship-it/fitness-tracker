package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsBike
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.data.ActivityType
import com.example.data.AiRouteState
import com.example.data.GhostRun
import com.example.data.RouteWaypoint
import com.example.data.SavedRoute
import com.example.data.UnitSystem
import com.example.data.UserProfile
import com.example.platform.FitnessExportManager
import com.example.platform.formatDistance
import com.example.platform.formatDuration
import com.example.platform.formatPace
import com.example.ui.TrackingState
import com.example.ui.components.ArchBuddyHero
import com.example.ui.components.Bouncy3DButton
import com.example.ui.components.BrutalStickerTag
import com.example.ui.components.BuddyExpression
import com.example.ui.components.Chunky3DCard
import com.example.ui.components.GradientBuddyCard
import com.example.ui.components.RoundBuddyFace
import com.example.ui.components.TelemetryMetricTile
import com.example.ui.components.Terrain3DViewer
import com.example.ui.theme.BuddyLavenderGlow
import com.example.ui.theme.BuddyLavenderMid
import com.example.ui.theme.BuddyLavenderTop
import com.example.ui.theme.BuddyMintLight
import com.example.ui.theme.BuddyMintTop
import com.example.ui.theme.BuddyOrangeGlow
import com.example.ui.theme.BuddyOrangeMid
import com.example.ui.theme.BuddyOrangeTop
import com.example.ui.theme.BuddyPinkMid
import com.example.ui.theme.BuddyPinkTop
import com.example.ui.theme.CharcoalCanvas
import com.example.ui.theme.CharcoalHairline
import com.example.ui.theme.CharcoalInk
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CharcoalSurfaceHigh
import com.example.ui.theme.CozySansFamily
import com.example.ui.theme.ErrorContainerLight
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.MutedMist
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.PillLavender
import com.example.ui.theme.PillMint
import com.example.ui.theme.PlayfulDisplayFamily
import com.example.ui.theme.WarmSerifFamily
import com.example.ui.theme.WarmWhite
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapTrackScreen(
    profile: UserProfile,
    tracking: TrackingState,
    aiRouteState: AiRouteState,
    previewRoute: SavedRoute?,
    savedRoutes: List<SavedRoute>,
    onModeChange: (ActivityType) -> Unit,
    onFetchLocation: () -> Unit,
    onStartTracking: () -> Unit,
    onTogglePause: () -> Unit,
    onFinishSave: (String, String, Boolean) -> Unit,
    onDiscard: () -> Unit,
    onSuggestRoutes: (ActivityType, Double, String, String) -> Unit,
    onSelectPreviewRoute: (SavedRoute?) -> Unit,
    onSaveRoute: (SavedRoute) -> Unit,
    onDeleteRoute: (String) -> Unit,
    onEmitMessage: (String) -> Unit,
    activeGhost: GhostRun? = null,
    ghostDeltaMeters: Double = 0.0,
    onClearGhost: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val unit = UnitSystem.fromRaw(profile.unitSystem)

    var show3DMode by remember { mutableStateOf(false) }
    var showAiSheet by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        hasLocationPermission = granted
        if (granted) onFetchLocation()
        else onEmitMessage("Location permission denied. You can still plan routes and explore the 3D relief view.")
    }

    LaunchedEffect(Unit) {
        Configuration.getInstance().userAgentValue = context.packageName
        if (hasLocationPermission) onFetchLocation()
    }

    val currentPace = if (tracking.distanceMeters > 15.0 && tracking.elapsedSeconds > 0L) {
        tracking.elapsedSeconds / (tracking.distanceMeters / 1000.0)
    } else 0.0

    val active3DWaypoints = remember(tracking.points, previewRoute) {
        if (tracking.points.size >= 2) {
            tracking.points.map { RouteWaypoint(it.lat, it.lng, it.alt) }
        } else {
            previewRoute?.waypoints ?: emptyList()
        }
    }
    val active3DTitle = if (tracking.points.size >= 2) "Live ${tracking.mode.label} Relief" else previewRoute?.name.orEmpty()
    val active3DDistKm = if (tracking.points.size >= 2) tracking.distanceMeters / 1000.0 else (previewRoute?.distanceKm ?: 0.0)

    val darkFieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = CharcoalSurfaceHigh,
        unfocusedContainerColor = CharcoalCanvas,
        focusedBorderColor = BuddyLavenderMid,
        unfocusedBorderColor = CharcoalHairline,
        focusedTextColor = WarmWhite,
        unfocusedTextColor = WarmWhite,
        focusedLabelColor = BuddyLavenderMid,
        unfocusedLabelColor = MutedMist,
        cursorColor = BuddyPinkTop
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CharcoalCanvas)
            .padding(top = 12.dp, bottom = 92.dp), // clears floating nav capsule cleanly
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Warm Serif Header + circular 2D/3D Pill
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (tracking.active) "Live Session" else "Live GPS & 3D",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = CozySansFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = if (tracking.active) BuddyMintLight else BuddyLavenderMid
                    )
                    Text(
                        text = if (show3DMode) "3D Relief" else "Field Map",
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontFamily = WarmSerifFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 32.sp
                        ),
                        color = WarmWhite
                    )
                }
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .background(if (show3DMode) PillMint else CharcoalSurface)
                        .clickable { show3DMode = !show3DMode }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("toggle_3d_map_chip"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            if (show3DMode) Icons.Rounded.Terrain else Icons.Rounded.Layers,
                            contentDescription = "Toggle 3D relief",
                            tint = if (show3DMode) CharcoalInk else WarmWhite,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            if (show3DMode) "3D On" else "2D / 3D",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = CozySansFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (show3DMode) CharcoalInk else WarmWhite
                        )
                    }
                }
            }

            // Soft full-pill mode selector
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PlayfulModePill("Run", Icons.AutoMirrored.Rounded.DirectionsRun, tracking.mode == ActivityType.RUN) {
                    onModeChange(ActivityType.RUN)
                }
                PlayfulModePill("Walk", Icons.AutoMirrored.Rounded.DirectionsWalk, tracking.mode == ActivityType.WALK) {
                    onModeChange(ActivityType.WALK)
                }
                PlayfulModePill("Cycle", Icons.AutoMirrored.Rounded.DirectionsBike, tracking.mode == ActivityType.CYCLE) {
                    onModeChange(ActivityType.CYCLE)
                }
            }
        }

        // Compact Tangerine Arch Buddy Cheer Banner when actively tracking!
        if (tracking.active) {
            val goalKm = (activeGhost?.distanceKm ?: previewRoute?.distanceKm ?: 5.0).coerceAtLeast(1.0)
            val progress = ((tracking.distanceMeters / 1000.0) / goalKm).toFloat().coerceIn(0.08f, 1f)
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(CharcoalSurface)
                        .padding(start = 16.dp, end = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (tracking.paused) "Paused — catch your breath!" else "You're flying! Keep going",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = WarmSerifFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 17.sp
                            ),
                            color = WarmWhite,
                            maxLines = 1
                        )
                        Text(
                            text = "${(progress * 100).toInt()}% toward ${"%.1f".format(goalKm)} km target",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = CozySansFamily),
                            color = BuddyOrangeMid
                        )
                    }
                    ArchBuddyHero(
                        progress = progress,
                        topColor = BuddyOrangeTop,
                        midColor = BuddyOrangeMid,
                        glowColor = BuddyOrangeGlow,
                        excited = !tracking.paused,
                        showTicks = true,
                        modifier = Modifier.size(width = 96.dp, height = 66.dp)
                    )
                }
            }
        }

        // Ghost Pacer Pill HUD
        if (activeGhost != null) {
            val ahead = ghostDeltaMeters >= 0.0
            val hudBrush = if (ahead) {
                Brush.horizontalGradient(listOf(BuddyMintTop, BuddyMintLight))
            } else {
                Brush.horizontalGradient(listOf(BuddyPinkTop, BuddyPinkMid))
            }
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                GradientBuddyCard(
                    brush = hudBrush,
                    cornerRadius = 20.dp,
                    padding = 10.dp,
                    modifier = Modifier.fillMaxWidth().testTag("ghost_pacer_hud")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RoundBuddyFace(
                            topColor = if (ahead) BuddyMintTop else BuddyPinkTop,
                            bottomColor = if (ahead) BuddyMintLight else BuddyPinkMid,
                            expression = if (ahead) BuddyExpression.EXCITED else BuddyExpression.DETERMINED,
                            sizeDp = 34.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Racing ${activeGhost.displayName} · ${formatPace(activeGhost.avgPaceSecPerKm, unit)}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = PlayfulDisplayFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = CharcoalInk,
                                maxLines = 1
                            )
                            Text(
                                if (tracking.active) {
                                    val absM = abs(ghostDeltaMeters).toInt()
                                    if (ahead) "+${absM}m ahead of ghost" else "-${absM}m behind — push!"
                                } else {
                                    "Target ${"%.1f".format(activeGhost.distanceKm)} km · Tap Start to race"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = CozySansFamily),
                                color = CharcoalInk.copy(alpha = 0.85f),
                                maxLines = 1
                            )
                        }
                        IconButton(onClick = onClearGhost) {
                            Icon(Icons.Rounded.Close, contentDescription = "Dismiss ghost pacer", tint = CharcoalInk, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // Map / 3D Relief Container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 20.dp)
        ) {
            if (show3DMode) {
                Terrain3DViewer(
                    routeName = active3DTitle,
                    waypoints = active3DWaypoints,
                    totalDistanceKm = active3DDistKm,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(26.dp))
                        .background(CharcoalSurface)
                ) {
                    PlayfulOsmMapView(
                        centerLat = previewRoute?.waypoints?.firstOrNull()?.lat ?: tracking.lastLat,
                        centerLng = previewRoute?.waypoints?.firstOrNull()?.lng ?: tracking.lastLng,
                        livePoints = tracking.points.map { GeoPoint(it.lat, it.lng) },
                        previewWaypoints = previewRoute?.waypoints?.map { GeoPoint(it.lat, it.lng) } ?: emptyList(),
                        modifier = Modifier.fillMaxSize()
                    )

                    Row(
                        modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = {
                                if (hasLocationPermission) onFetchLocation()
                                else permissionLauncher.launch(
                                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                                )
                            },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(WarmWhite)
                                .testTag("recenter_gps_button")
                        ) {
                            Icon(Icons.Rounded.MyLocation, contentDescription = "Center on GPS", tint = CharcoalInk, modifier = Modifier.size(20.dp))
                        }
                        if (previewRoute != null && previewRoute.waypoints.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    FitnessExportManager.openRouteInGoogleMaps(context, previewRoute.waypoints)
                                        .onFailure { onEmitMessage("Could not open Google Maps.") }
                                },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(WarmWhite)
                            ) {
                                Icon(Icons.Rounded.OpenInNew, contentDescription = "Open in Google Maps", tint = CharcoalInk, modifier = Modifier.size(20.dp))
                            }
                        }
                    }

                    if (previewRoute != null) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(WarmWhite)
                                .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f, fill = false)) {
                                Text(
                                    previewRoute.name,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = PlayfulDisplayFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = CharcoalInk,
                                    maxLines = 1
                                )
                                Text(
                                    "${"%.1f".format(previewRoute.distanceKm)} km · +${"%.0f".format(previewRoute.elevationGainM)} m",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = CozySansFamily),
                                    color = MutedSlate
                                )
                            }
                            TextButton(onClick = { show3DMode = true }) {
                                Text(
                                    "3D",
                                    color = BuddyLavenderTop,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = PlayfulDisplayFamily,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // Crisp Plush Telemetry Strip
        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
            Chunky3DCard(surfaceColor = CharcoalSurface, cornerRadius = 22.dp, padding = 14.dp) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TelemetryMetricTile("Distance", formatDistance(tracking.distanceMeters, unit), WarmWhite, Modifier.weight(1f), onDark = true)
                    TelemetryMetricTile("Time", formatDuration(tracking.elapsedSeconds), WarmWhite, Modifier.weight(1f), onDark = true)
                    TelemetryMetricTile("Pace", formatPace(currentPace, unit), BuddyPinkMid, Modifier.weight(1f), onDark = true)
                    TelemetryMetricTile("Burn", "${"%.0f".format(tracking.caloriesBurned)}", BuddyOrangeMid, Modifier.weight(0.85f), onDark = true)
                }
            }
        }

        // Plush Full-Pill Action Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!tracking.active) {
                Bouncy3DButton(
                    text = "AI Routes",
                    icon = Icons.Rounded.AutoAwesome,
                    containerColor = BuddyLavenderMid,
                    contentColor = CharcoalInk,
                    height = 50.dp,
                    onClick = { showAiSheet = true },
                    modifier = Modifier.weight(1f).testTag("suggest_routes_button")
                )
                Bouncy3DButton(
                    text = "Start ${tracking.mode.label}",
                    icon = Icons.Rounded.PlayArrow,
                    containerColor = WarmWhite,
                    contentColor = CharcoalInk,
                    height = 50.dp,
                    onClick = {
                        if (!hasLocationPermission) {
                            permissionLauncher.launch(
                                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                            )
                        }
                        onStartTracking()
                    },
                    modifier = Modifier.weight(1f).testTag("start_tracking_button")
                )
            } else {
                Bouncy3DButton(
                    text = if (tracking.paused) "Resume" else "Pause",
                    icon = if (tracking.paused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                    containerColor = CharcoalSurface,
                    contentColor = WarmWhite,
                    height = 50.dp,
                    onClick = onTogglePause,
                    modifier = Modifier.weight(1f).testTag("pause_tracking_button")
                )
                Bouncy3DButton(
                    text = "Finish",
                    icon = Icons.Rounded.Stop,
                    containerColor = BuddyPinkTop,
                    contentColor = WarmWhite,
                    height = 50.dp,
                    onClick = { showSaveDialog = true },
                    modifier = Modifier.weight(1f).testTag("finish_tracking_button")
                )
            }
        }
    }

    if (showSaveDialog) {
        var title by remember { mutableStateOf("${tracking.mode.label} Session") }
        var notes by remember { mutableStateOf("") }
        var syncHealth by remember { mutableStateOf(true) }
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            containerColor = CharcoalSurface,
            shape = RoundedCornerShape(28.dp),
            title = {
                Text(
                    "Save ${tracking.mode.label}",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = WarmSerifFamily,
                        fontWeight = FontWeight.Medium
                    ),
                    color = WarmWhite
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    BrutalStickerTag(
                        text = "${formatDistance(tracking.distanceMeters, unit)} · ${formatDuration(tracking.elapsedSeconds)} · ${"%.0f".format(tracking.caloriesBurned)} kcal",
                        backgroundColor = PillMint,
                        textColor = CharcoalInk
                    )
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, colors = darkFieldColors, shape = RoundedCornerShape(16.dp), singleLine = true)
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes (optional)") }, colors = darkFieldColors, shape = RoundedCornerShape(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = syncHealth,
                            onCheckedChange = { syncHealth = it },
                            colors = CheckboxDefaults.colors(checkedColor = BuddyMintLight, checkmarkColor = CharcoalInk, uncheckedColor = MutedMist)
                        )
                        Text("Sync to Health Connect", style = MaterialTheme.typography.bodySmall.copy(fontFamily = CozySansFamily), color = WarmWhite)
                    }
                }
            },
            confirmButton = {
                Bouncy3DButton(
                    text = "Save",
                    containerColor = WarmWhite,
                    contentColor = CharcoalInk,
                    height = 48.dp,
                    onClick = { showSaveDialog = false; onFinishSave(title, notes, syncHealth) }
                )
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { showSaveDialog = false; onDiscard() }) { Text("Discard", color = ErrorCrimson, fontFamily = CozySansFamily) }
                    TextButton(onClick = { showSaveDialog = false }) { Text("Cancel", color = MutedMist, fontFamily = CozySansFamily) }
                }
            }
        )
    }

    if (showAiSheet) {
        var targetKm by remember { mutableDoubleStateOf(5.0) }
        var selectedVibe by remember { mutableStateOf("Scenic Loop") }
        var areaHint by remember { mutableStateOf("") }
        val vibes = listOf("Scenic Loop", "Flat Tempo", "Rolling Hills", "Waterfront", "Low Traffic")

        ModalBottomSheet(
            onDismissRequest = { showAiSheet = false },
            containerColor = CharcoalSurface,
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            BrutalStickerTag(
                                text = "Route Studio",
                                backgroundColor = PillLavender,
                                textColor = CharcoalInk
                            )
                            Text(
                                "Discover routes",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = WarmSerifFamily,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = WarmWhite
                            )
                            Text(
                                "Tailored ${tracking.mode.label.lowercase()} loops anchored near your GPS.",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = CozySansFamily),
                                color = MutedMist
                            )
                        }
                        RoundBuddyFace(
                            topColor = BuddyLavenderTop,
                            bottomColor = BuddyLavenderMid,
                            expression = BuddyExpression.EXCITED,
                            sizeDp = 50.dp
                        )
                    }
                }

                item {
                    Text(
                        "Target distance: ${"%.1f".format(targetKm)} km",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = PlayfulDisplayFamily, fontWeight = FontWeight.Bold),
                        color = WarmWhite
                    )
                    Slider(
                        value = targetKm.toFloat(),
                        onValueChange = { targetKm = it.toDouble() },
                        valueRange = 1.5f..25f,
                        colors = SliderDefaults.colors(
                            thumbColor = BuddyPinkMid,
                            activeTrackColor = BuddyLavenderMid,
                            inactiveTrackColor = CharcoalHairline
                        )
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(vibes) { vibe ->
                            val selected = selectedVibe == vibe
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .background(if (selected) WarmWhite else CharcoalCanvas)
                                    .clickable { selectedVibe = vibe }
                                    .padding(horizontal = 14.dp, vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    vibe,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = CozySansFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (selected) CharcoalInk else MutedMist
                                )
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = areaHint,
                        onValueChange = { areaHint = it },
                        label = { Text("Neighborhood or landmark (optional)") },
                        colors = darkFieldColors,
                        shape = RoundedCornerShape(18.dp),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("route_area_input")
                    )
                }

                item {
                    if (aiRouteState is AiRouteState.Loading) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clip(RoundedCornerShape(50))
                                .background(PillLavender),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = CharcoalInk, strokeWidth = 2.dp)
                            Spacer(Modifier.size(10.dp))
                            Text(
                                "Crafting routes...",
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = CozySansFamily, fontWeight = FontWeight.Bold),
                                color = CharcoalInk
                            )
                        }
                    } else {
                        Bouncy3DButton(
                            text = "Generate 3 routes",
                            icon = Icons.Rounded.AutoAwesome,
                            containerColor = WarmWhite,
                            contentColor = CharcoalInk,
                            height = 50.dp,
                            onClick = { onSuggestRoutes(tracking.mode, targetKm, selectedVibe, areaHint) },
                            modifier = Modifier.fillMaxWidth().testTag("generate_ai_routes_button")
                        )
                    }
                }

                when (aiRouteState) {
                    is AiRouteState.Error -> item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(ErrorContainerLight)
                                .padding(12.dp)
                        ) {
                            Text(aiRouteState.message, style = MaterialTheme.typography.bodySmall, color = ErrorCrimson)
                        }
                    }
                    is AiRouteState.Success -> {
                        item {
                            Text(
                                "Recommended",
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = CozySansFamily, fontWeight = FontWeight.Bold),
                                color = BuddyLavenderMid
                            )
                        }
                        items(aiRouteState.routes) { route ->
                            PlayfulRouteCandidateCard(
                                route = route,
                                isSelected = previewRoute?.name == route.name,
                                onLoadMap = { onSelectPreviewRoute(route); showAiSheet = false },
                                onLoad3D = { onSelectPreviewRoute(route); show3DMode = true; showAiSheet = false },
                                onSave = { onSaveRoute(route) }
                            )
                        }
                    }
                    else -> {}
                }

                if (savedRoutes.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Saved routes",
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = CozySansFamily, fontWeight = FontWeight.Bold),
                            color = MutedMist
                        )
                    }
                    items(savedRoutes, key = { it.id }) { route ->
                        Chunky3DCard(
                            surfaceColor = CharcoalCanvas,
                            cornerRadius = 20.dp,
                            padding = 12.dp,
                            modifier = Modifier.clickable { onSelectPreviewRoute(route); showAiSheet = false }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        route.name,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = PlayfulDisplayFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = WarmWhite
                                    )
                                    Text(
                                        "${"%.1f".format(route.distanceKm)} km · +${"%.0f".format(route.elevationGainM)} m · ${route.surface}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = CozySansFamily),
                                        color = MutedMist
                                    )
                                }
                                IconButton(onClick = { onDeleteRoute(route.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete saved route", tint = MutedMist, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayfulRouteCandidateCard(
    route: SavedRoute,
    isSelected: Boolean,
    onLoadMap: () -> Unit,
    onLoad3D: () -> Unit,
    onSave: () -> Unit
) {
    Chunky3DCard(
        surfaceColor = if (isSelected) PillMint else WarmWhite,
        cornerRadius = 22.dp,
        padding = 14.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    route.name,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = PlayfulDisplayFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = CharcoalInk,
                    modifier = Modifier.weight(1f)
                )
                BrutalStickerTag(
                    text = route.difficulty,
                    backgroundColor = BuddyLavenderGlow,
                    textColor = CharcoalInk
                )
            }
            Text(
                "${"%.1f".format(route.distanceKm)} km · +${"%.0f".format(route.elevationGainM)} m · ${route.terrainType} · ${route.surface}",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = CozySansFamily),
                color = MutedSlate
            )
            if (route.summary.isNotBlank()) {
                Text(route.summary, style = MaterialTheme.typography.bodySmall.copy(fontFamily = CozySansFamily), color = CharcoalInk)
            }
            if (route.safetyNotes.isNotBlank()) {
                Text("Tip: ${route.safetyNotes}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = CozySansFamily), color = MutedSlate)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Bouncy3DButton(
                    text = "Map",
                    containerColor = CharcoalSurfaceHigh,
                    contentColor = WarmWhite,
                    height = 48.dp,
                    onClick = onLoadMap,
                    modifier = Modifier.weight(1f)
                )
                Bouncy3DButton(
                    text = "3D Relief",
                    containerColor = BuddyLavenderMid,
                    contentColor = CharcoalInk,
                    height = 48.dp,
                    onClick = onLoad3D,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onSave) {
                    Icon(Icons.Rounded.Bookmark, contentDescription = "Save route", tint = CharcoalInk, modifier = Modifier.size(22.dp))
                }
            }
        }
    }
}

@Composable
private fun PlayfulModePill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .background(if (selected) WarmWhite else CharcoalSurface)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (selected) CharcoalInk else MutedMist,
                modifier = Modifier.size(16.dp)
            )
            Text(
                label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = CozySansFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = if (selected) CharcoalInk else MutedMist
            )
        }
    }
}

@Composable
private fun PlayfulOsmMapView(
    centerLat: Double,
    centerLng: Double,
    livePoints: List<GeoPoint>,
    previewWaypoints: List<GeoPoint>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(14.5)
            controller.setCenter(GeoPoint(centerLat, centerLng))
        }
    }

    DisposableEffect(mapView) {
        mapView.onResume()
        onDispose {
            mapView.onPause()
            mapView.onDetach()
        }
    }

    AndroidView(
        factory = { mapView },
        update = { mv ->
            mv.overlays.clear()
            if (previewWaypoints.size >= 2) {
                val previewLine = Polyline().apply {
                    setPoints(previewWaypoints)
                    outlinePaint.color = BuddyLavenderTop.toArgb()
                    outlinePaint.strokeWidth = 12f
                }
                mv.overlays.add(previewLine)
                val startMarker = Marker(mv).apply {
                    position = previewWaypoints.first()
                    title = "Route Start"
                }
                mv.overlays.add(startMarker)
            }
            if (livePoints.size >= 2) {
                val liveLine = Polyline().apply {
                    setPoints(livePoints)
                    outlinePaint.color = BuddyPinkTop.toArgb()
                    outlinePaint.strokeWidth = 13f
                }
                mv.overlays.add(liveLine)
                mv.controller.animateTo(livePoints.last())
            } else if (previewWaypoints.isNotEmpty()) {
                mv.controller.animateTo(previewWaypoints.first())
            } else {
                mv.controller.setCenter(GeoPoint(centerLat, centerLng))
            }
            mv.invalidate()
        },
        modifier = modifier
    )
}
