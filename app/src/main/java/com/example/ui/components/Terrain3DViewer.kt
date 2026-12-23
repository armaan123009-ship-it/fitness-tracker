package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.RouteWaypoint
import com.example.ui.theme.BuddyLavenderMid
import com.example.ui.theme.BuddyLavenderTop
import com.example.ui.theme.BuddyMintLight
import com.example.ui.theme.BuddyOrangeMid
import com.example.ui.theme.BuddyPinkMid
import com.example.ui.theme.BuddyPinkTop
import com.example.ui.theme.CharcoalCanvas
import com.example.ui.theme.CharcoalHairline
import com.example.ui.theme.CharcoalInk
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CozySansFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.PillMint
import com.example.ui.theme.SkyStageBottom
import com.example.ui.theme.SkyStageTop
import com.example.ui.theme.TelemetryNumberStyle
import com.example.ui.theme.WarmSerifFamily
import com.example.ui.theme.WarmWhite
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt

private data class Vec3(val x: Float, val y: Float, val z: Float)

@Composable
fun Terrain3DViewer(
    routeName: String,
    waypoints: List<RouteWaypoint>,
    totalDistanceKm: Double,
    modifier: Modifier = Modifier
) {
    var yaw by remember { mutableFloatStateOf(0.58f) }
    var pitch by remember { mutableFloatStateOf(0.54f) }
    var zoom by remember { mutableFloatStateOf(1.04f) }
    var progress by remember { mutableFloatStateOf(0.38f) }
    var autoOrbit by remember { mutableStateOf(true) }

    val infinite = rememberInfiniteTransition(label = "dioramaAnim")
    val floatBob by infinite.animateFloat(
        initialValue = -0.025f,
        targetValue = 0.025f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "modelFloat"
    )

    LaunchedEffect(autoOrbit) {
        if (!autoOrbit) return@LaunchedEffect
        var lastNs = 0L
        while (true) {
            withFrameNanos { ns ->
                if (lastNs != 0L) {
                    val dt = ((ns - lastNs) / 1_000_000_000f).coerceAtMost(0.05f)
                    yaw += dt * 0.28f
                }
                lastNs = ns
            }
        }
    }

    val normalizedPoints = remember(waypoints) {
        if (waypoints.size < 2) {
            emptyList()
        } else {
            val minLat = waypoints.minOf { it.lat }
            val maxLat = waypoints.maxOf { it.lat }
            val minLng = waypoints.minOf { it.lng }
            val maxLng = waypoints.maxOf { it.lng }
            val minAlt = waypoints.minOf { it.alt }
            val maxAlt = waypoints.maxOf { it.alt }
            val latSpan = (maxLat - minLat).coerceAtLeast(0.0005)
            val lngSpan = (maxLng - minLng).coerceAtLeast(0.0005)
            val span = maxOf(latSpan, lngSpan)
            val altSpan = (maxAlt - minAlt).coerceAtLeast(8.0)
            val midLat = (minLat + maxLat) / 2.0
            val midLng = (minLng + maxLng) / 2.0

            waypoints.map { wp ->
                Vec3(
                    x = (((wp.lng - midLng) / span) * 1.68).toFloat(),
                    y = ((((wp.alt - minAlt) / altSpan) * 0.72) + 0.04).toFloat(),
                    z = (((midLat - wp.lat) / span) * 1.68).toFloat()
                )
            }
        }
    }

    val terrainMesh = remember(normalizedPoints) {
        val grid = 10
        val half = 1.18f
        Array(grid + 1) { ix ->
            Array(grid + 1) { iz ->
                val x = -half + (ix / grid.toFloat()) * (half * 2f)
                val z = -half + (iz / grid.toFloat()) * (half * 2f)
                val distCenter = sqrt(x * x + z * z)
                val h = if (normalizedPoints.size >= 2) {
                    var sumW = 0f
                    var sumY = 0f
                    for (p in normalizedPoints) {
                        val dx = x - p.x
                        val dz = z - p.z
                        val d2 = dx * dx + dz * dz
                        val w = exp(-d2 * 3.8f)
                        sumW += w
                        sumY += (p.y - 0.06f) * w
                    }
                    val blended = if (sumW > 0.01f) sumY / (sumW + 0.35f) else 0f
                    blended.coerceIn(-0.02f, 0.60f)
                } else {
                    (exp(-distCenter * distCenter * 2.1f) * 0.36f).coerceIn(0f, 0.40f)
                }
                Vec3(x, h, z)
            }
        }
    }

    val scrubIndex = remember(progress, normalizedPoints.size) {
        if (normalizedPoints.isEmpty()) 0
        else (progress * (normalizedPoints.size - 1)).toInt().coerceIn(0, normalizedPoints.lastIndex)
    }

    val currentAlt = waypoints.getOrNull(scrubIndex)?.alt ?: 0.0
    val prevAlt = waypoints.getOrNull((scrubIndex - 1).coerceAtLeast(0))?.alt ?: currentAlt
    val segmentDistM = ((totalDistanceKm * 1000.0) / (waypoints.size.coerceAtLeast(2) - 1)).coerceAtLeast(10.0)
    val gradePct = ((currentAlt - prevAlt) / segmentDistM) * 100.0

    Chunky3DCard(
        modifier = modifier,
        surfaceColor = CharcoalSurface,
        cornerRadius = 26.dp,
        padding = 14.dp
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Chunky3DIconBadge(
                        icon = Icons.Rounded.Terrain,
                        backgroundColor = PillMint,
                        tint = CharcoalInk,
                        sizeDp = 40.dp
                    )
                    Column {
                        Text(
                            "3D Topography",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = CozySansFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp
                            ),
                            color = BuddyMintLight
                        )
                        Text(
                            routeName.ifBlank { "Elevation Relief Study" },
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = WarmSerifFamily,
                                fontWeight = FontWeight.Medium
                            ),
                            color = WarmWhite,
                            maxLines = 1
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = { autoOrbit = !autoOrbit },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (autoOrbit) PillMint else CharcoalCanvas)
                            .testTag("auto_orbit_3d_terrain_button")
                    ) {
                        Icon(
                            imageVector = if (autoOrbit) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (autoOrbit) "Pause 3D orbit" else "Auto-orbit 3D terrain",
                            tint = if (autoOrbit) CharcoalInk else WarmWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = { yaw = 0.58f; pitch = 0.54f; zoom = 1.04f },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(CharcoalCanvas)
                            .testTag("reset_3d_terrain_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Reset 3D camera",
                            tint = WarmWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Cozy twilight-indigo rounded diorama stage
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .height(256.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.verticalGradient(listOf(SkyStageTop, SkyStageBottom)))
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, gestureZoom, _ ->
                            autoOrbit = false
                            yaw += pan.x * 0.009f
                            pitch = (pitch + pan.y * 0.006f).coerceIn(0.24f, 1.25f)
                            zoom = (zoom * gestureZoom).coerceIn(0.68f, 1.9f)
                        }
                    }
                    .testTag("terrain_3d_canvas")
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height * 0.54f
                    val scale = minOf(size.width, size.height) * 0.36f * zoom
                    val cosY = cos(yaw)
                    val sinY = sin(yaw)
                    val cosP = cos(pitch)
                    val sinP = sin(pitch)

                    fun project(p: Vec3): Offset {
                        val py = p.y + floatBob
                        val rx = p.x * cosY - p.z * sinY
                        val rz = p.x * sinY + p.z * cosY
                        val ry = py * cosP - rz * sinP
                        val rz2 = py * sinP + rz * cosP
                        val perspective = 3.4f / (3.4f + rz2)
                        return Offset(cx + rx * scale * perspective, cy - ry * scale * perspective)
                    }

                    // Soft lavender ambient glow under relief slab
                    val shadowScale = 1f - floatBob * 1.8f
                    drawOval(
                        color = BuddyLavenderTop.copy(alpha = 0.30f),
                        topLeft = Offset(cx - scale * 1.18f * shadowScale, size.height * 0.82f),
                        size = androidx.compose.ui.geometry.Size(scale * 2.36f * shadowScale, 20f)
                    )

                    val half = 1.18f
                    val soilTopY = -0.02f
                    val soilBotY = -0.32f
                    val cornersTop = listOf(
                        Vec3(-half, soilTopY, -half),
                        Vec3(half, soilTopY, -half),
                        Vec3(half, soilTopY, half),
                        Vec3(-half, soilTopY, half)
                    )
                    val cornersBot = cornersTop.map { Vec3(it.x, soilBotY, it.z) }
                    val slabLight = Color(0xFF39324A)
                    val slabDark = Color(0xFF231E30)
                    val sideFaces = listOf(
                        Triple(0, 1, slabLight),
                        Triple(1, 2, slabDark),
                        Triple(2, 3, slabLight),
                        Triple(3, 0, slabDark)
                    )
                    sideFaces.sortedByDescending { (a, b, _) ->
                        val midX = (cornersTop[a].x + cornersTop[b].x) / 2f
                        val midZ = (cornersTop[a].z + cornersTop[b].z) / 2f
                        midX * sinY + midZ * cosY
                    }.forEach { (a, b, col) ->
                        val face = Path().apply {
                            val t0 = project(cornersTop[a])
                            val t1 = project(cornersTop[b])
                            val b1 = project(cornersBot[b])
                            val b0 = project(cornersBot[a])
                            moveTo(t0.x, t0.y); lineTo(t1.x, t1.y); lineTo(b1.x, b1.y); lineTo(b0.x, b0.y); close()
                        }
                        drawPath(face, color = col)
                        drawPath(face, color = BuddyLavenderMid.copy(alpha = 0.25f), style = Stroke(1.3f))
                    }

                    val gridCount = terrainMesh.lastIndex
                    val quads = ArrayList<Pair<Float, () -> Unit>>(gridCount * gridCount)
                    for (ix in 0 until gridCount) {
                        for (iz in 0 until gridCount) {
                            val p00 = terrainMesh[ix][iz]
                            val p10 = terrainMesh[ix + 1][iz]
                            val p11 = terrainMesh[ix + 1][iz + 1]
                            val p01 = terrainMesh[ix][iz + 1]
                            val midX = (p00.x + p11.x) * 0.5f
                            val midZ = (p00.z + p11.z) * 0.5f
                            val depth = midX * sinY + midZ * cosY
                            val avgH = (p00.y + p10.y + p11.y + p01.y) * 0.25f
                            val tileCol = when {
                                avgH > 0.28f -> Color(0xFF5C4E78)
                                avgH > 0.14f -> Color(0xFF423859)
                                (ix + iz) % 2 == 0 -> Color(0xFF2D273D)
                                else -> Color(0xFF252032)
                            }
                            quads.add(depth to {
                                val path = Path().apply {
                                    val s0 = project(p00); val s1 = project(p10)
                                    val s2 = project(p11); val s3 = project(p01)
                                    moveTo(s0.x, s0.y); lineTo(s1.x, s1.y); lineTo(s2.x, s2.y); lineTo(s3.x, s3.y); close()
                                }
                                drawPath(path, color = tileCol)
                                drawPath(path, color = WarmWhite.copy(alpha = 0.10f), style = Stroke(0.8f))
                            })
                        }
                    }
                    quads.sortByDescending { it.first }
                    quads.forEach { it.second() }

                    val pinSpots = listOf(Vec3(-0.78f, 0.02f, -0.70f), Vec3(0.72f, 0.02f, 0.68f), Vec3(-0.72f, 0.02f, 0.66f))
                    pinSpots.forEach { tp ->
                        val base = project(tp)
                        val tip = project(Vec3(tp.x, tp.y + 0.18f, tp.z))
                        drawLine(WarmWhite.copy(alpha = 0.7f), base, tip, strokeWidth = 1.6f, cap = StrokeCap.Round)
                        drawCircle(BuddyOrangeMid, radius = 4.2f * zoom, center = tip)
                    }

                    if (normalizedPoints.size >= 2) {
                        for (i in 0 until normalizedPoints.lastIndex) {
                            val s0 = project(normalizedPoints[i])
                            val s1 = project(normalizedPoints[i + 1])
                            drawLine(CharcoalCanvas.copy(alpha = 0.85f), s0, s1, strokeWidth = 9.0f, cap = StrokeCap.Round)
                        }
                        for (i in 0 until normalizedPoints.lastIndex) {
                            val p0 = normalizedPoints[i]
                            val p1 = normalizedPoints[i + 1]
                            val s0 = project(p0)
                            val s1 = project(p1)
                            val dz = p1.y - p0.y
                            val segLen = sqrt((p1.x - p0.x) * (p1.x - p0.x) + (p1.z - p0.z) * (p1.z - p0.z)).coerceAtLeast(0.01f)
                            val slope = dz / segLen
                            val segColor = when {
                                slope > 0.20f -> BuddyPinkTop
                                slope > 0.04f -> BuddyOrangeMid
                                else -> BuddyMintLight
                            }
                            drawLine(segColor, s0, s1, strokeWidth = 5.4f, cap = StrokeCap.Round)
                        }

                        val startPos = project(normalizedPoints.first())
                        val endPos = project(normalizedPoints.last())
                        drawCircle(WarmWhite, radius = 6.5f, center = startPos)
                        drawCircle(BuddyMintLight, radius = 3.2f, center = startPos)
                        drawCircle(WarmWhite, radius = 7.5f, center = endPos)
                        drawCircle(BuddyPinkTop, radius = 3.8f, center = endPos)

                        val activePt = normalizedPoints[scrubIndex]
                        val activePos = project(Vec3(activePt.x, activePt.y + 0.05f, activePt.z))
                        drawCircle(WarmWhite, radius = 10f, center = activePos)
                        drawCircle(BuddyPinkTop, radius = 6.2f, center = activePos)
                    } else {
                        val loopPath = Path()
                        for (s in 0..32) {
                            val a = (s / 32f) * (Math.PI * 2.0).toFloat()
                            val rx = cos(a) * 0.62f
                            val rz = sin(a) * 0.62f
                            val rh = (exp(-(rx * rx + rz * rz) * 2.1f) * 0.36f) + 0.05f
                            val pt = project(Vec3(rx, rh, rz))
                            if (s == 0) loopPath.moveTo(pt.x, pt.y) else loopPath.lineTo(pt.x, pt.y)
                        }
                        drawPath(loopPath, color = CharcoalCanvas, style = Stroke(width = 7.5f, cap = StrokeCap.Round))
                        drawPath(loopPath, color = BuddyMintLight, style = Stroke(width = 4.0f, cap = StrokeCap.Round))
                    }
                }

                // Soft circular compass badge (top-right)
                Canvas(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .size(40.dp)
                ) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val r = size.minDimension * 0.36f
                    val cosY = cos(yaw); val sinY = sin(yaw)
                    val cosP = cos(pitch); val sinP = sin(pitch)
                    fun projAxis(x: Float, y: Float, z: Float): Offset {
                        val rx = x * cosY - z * sinY
                        val rz = x * sinY + z * cosY
                        val ry = y * cosP - rz * sinP
                        return Offset(cx + rx * r, cy - ry * r)
                    }
                    drawCircle(CharcoalCanvas.copy(alpha = 0.85f), radius = size.minDimension * 0.48f, center = Offset(cx, cy))
                    drawLine(BuddyOrangeMid, Offset(cx, cy), projAxis(1f, 0f, 0f), strokeWidth = 2.4f, cap = StrokeCap.Round)
                    drawLine(BuddyPinkMid, Offset(cx, cy), projAxis(0f, 1f, 0f), strokeWidth = 2.6f, cap = StrokeCap.Round)
                    drawLine(BuddyMintLight, Offset(cx, cy), projAxis(0f, 0f, 1f), strokeWidth = 2.8f, cap = StrokeCap.Round)
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(CharcoalCanvas.copy(alpha = 0.82f))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TerrainPillLegend("Flat", BuddyMintLight)
                    TerrainPillLegend("Climb", BuddyOrangeMid)
                    TerrainPillLegend("Steep", BuddyPinkMid)
                }

                Text(
                    text = if (normalizedPoints.size < 2) "Drag to spin model" else "Yaw ${(((yaw * 57.3f) % 360f + 360f) % 360f).toInt()}° · Drag to orbit",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontFamily = CozySansFamily, fontWeight = FontWeight.Bold),
                    color = WarmWhite,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(CharcoalCanvas.copy(alpha = 0.82f))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }

            if (normalizedPoints.size >= 2) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(WarmWhite)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IslandReadout("Distance", "${"%.2f".format(totalDistanceKm * progress)} km", CharcoalInk)
                    IslandReadout("Altitude", "${"%.0f".format(currentAlt)} m", BuddyLavenderTop)
                    IslandReadout("Grade", "${if (gradePct >= 0) "+" else ""}${"%.1f".format(gradePct)}%", if (abs(gradePct) > 4.0) BuddyPinkTop else CharcoalInk)
                }
                Slider(
                    value = progress,
                    onValueChange = { progress = it },
                    colors = SliderDefaults.colors(
                        thumbColor = BuddyPinkMid,
                        activeTrackColor = BuddyMintLight,
                        inactiveTrackColor = CharcoalHairline
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("terrain_3d_scrubber")
                )
            }
        }
    }
}

@Composable
private fun TerrainPillLegend(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontFamily = CozySansFamily, fontWeight = FontWeight.Bold), color = WarmWhite)
    }
}

@Composable
private fun IslandReadout(label: String, value: String, accent: Color) {
    Column {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = CozySansFamily,
                fontSize = 10.sp
            ),
            color = MutedSlate
        )
        Text(value, style = TelemetryNumberStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold), color = accent)
    }
}
