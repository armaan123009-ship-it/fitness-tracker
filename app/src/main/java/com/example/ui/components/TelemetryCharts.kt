package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.RoutePoint
import com.example.ui.theme.BuddyBlueTop
import com.example.ui.theme.BuddyLavenderTop
import com.example.ui.theme.BuddyMintLight
import com.example.ui.theme.BuddyMintTop
import com.example.ui.theme.BuddyOrangeTop
import com.example.ui.theme.BuddyPinkTop
import com.example.ui.theme.CharcoalHairline
import com.example.ui.theme.CharcoalInk
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CozySansFamily
import com.example.ui.theme.MutedMist
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.TelemetryNumberStyle
import com.example.ui.theme.WarmWhite

@Composable
fun TelemetryCard(
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER") borderColor: Color = Color.Transparent,
    content: @Composable () -> Unit
) {
    Chunky3DCard(
        modifier = modifier,
        surfaceColor = CharcoalSurface,
        cornerRadius = 24.dp,
        padding = 16.dp,
        content = content
    )
}

@Composable
fun TelemetryMetricTile(
    label: String,
    value: String,
    accent: Color = CharcoalInk,
    modifier: Modifier = Modifier,
    onDark: Boolean = false
) {
    val valColor = if (onDark && accent == CharcoalInk) WarmWhite else accent
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = CozySansFamily,
                fontSize = 11.sp
            ),
            color = if (onDark) MutedMist else MutedSlate
        )
        Text(
            text = value,
            style = TelemetryNumberStyle.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold),
            color = valColor,
            maxLines = 1
        )
    }
}

@Composable
fun CircularTelemetryRing(
    progress: Float,
    accent: Color = BuddyPinkTop,
    label: String,
    valueText: String,
    sizeDp: Dp = 88.dp,
    onDark: Boolean = false,
    modifier: Modifier = Modifier
) {
    val animatedSweep by animateFloatAsState(
        targetValue = (progress.coerceIn(0f, 1f) * 360f),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
        label = "ringSweep"
    )
    val track = if (onDark) CharcoalHairline else Color(0xFFEEEEF3)
    val textInk = if (onDark) WarmWhite else CharcoalInk
    Box(modifier = modifier.size(sizeDp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(sizeDp)) {
            val stroke = 8.dp.toPx()
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = track,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            if (progress > 0f) {
                drawArc(
                    color = accent,
                    startAngle = -90f,
                    sweepAngle = animatedSweep.coerceAtLeast(12f),
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = valueText,
                style = TelemetryNumberStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                color = textInk
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = CozySansFamily,
                    fontSize = 10.sp
                ),
                color = if (onDark) MutedMist else MutedSlate
            )
        }
    }
}

/**
 * Soft full-pill rounded bar chart matching the Electric Blue duration card from the reference!
 */
@Composable
fun WeeklyVolumeBarChart(
    dayLabels: List<String>,
    values: List<Float>,
    unitSuffix: String,
    @Suppress("UNUSED_PARAMETER") accent: Color = BuddyPinkTop,
    onDark: Boolean = false,
    modifier: Modifier = Modifier
) {
    val maxVal = (values.maxOrNull() ?: 1f).coerceAtLeast(1f)
    val maxIndex = values.indices.maxByOrNull { values[it] } ?: -1
    val spectrum = listOf(BuddyPinkTop, BuddyLavenderTop, BuddyOrangeTop, BuddyBlueTop)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            val count = values.size.coerceAtLeast(1)
            val slotW = size.width / count
            val barW = slotW * 0.44f
            val baseline = size.height - 8f

            values.forEachIndexed { index, v ->
                val ratio = if (v > 0f) (v / maxVal).coerceIn(0.16f, 1f) else 0.14f
                val barH = (baseline - 10f) * ratio
                val x = index * slotW + (slotW - barW) / 2f
                val barColor = if (onDark) {
                    when {
                        v <= 0f -> WarmWhite.copy(alpha = 0.25f)
                        index == maxIndex -> WarmWhite
                        else -> WarmWhite.copy(alpha = 0.72f)
                    }
                } else {
                    when {
                        v <= 0f -> Color(0xFFECECF2)
                        index == maxIndex -> BuddyMintTop
                        else -> spectrum[index % spectrum.size]
                    }
                }
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(x, baseline - barH),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            dayLabels.forEachIndexed { idx, day ->
                val v = values.getOrElse(idx) { 0f }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (v > 0f) "${"%.1f".format(v)}$unitSuffix" else "—",
                        style = TelemetryNumberStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = if (onDark) WarmWhite else if (v > 0f) CharcoalInk else MutedSlate
                    )
                    Text(
                        day,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = CozySansFamily,
                            fontSize = 10.sp
                        ),
                        color = if (onDark) WarmWhite.copy(alpha = 0.78f) else MutedSlate
                    )
                }
            }
        }
    }
}

@Composable
fun ActivitySplitDonutChart(
    runCount: Int,
    walkCount: Int,
    cycleCount: Int,
    modifier: Modifier = Modifier
) {
    val total = (runCount + walkCount + cycleCount).coerceAtLeast(1)
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Box(modifier = Modifier.size(104.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(104.dp)) {
                val stroke = 14.dp.toPx()
                val inset = stroke / 2f
                val arcSize = Size(size.width - stroke, size.height - stroke)
                if (runCount + walkCount + cycleCount == 0) {
                    drawArc(Color(0xFFEEEEF3), 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
                } else {
                    var start = -90f
                    val segments = listOf(
                        runCount to BuddyPinkTop,
                        walkCount to BuddyLavenderTop,
                        cycleCount to BuddyOrangeTop
                    )
                    segments.forEach { (count, color) ->
                        if (count > 0) {
                            val sweep = (count.toFloat() / total) * 360f
                            drawArc(
                                color = color,
                                startAngle = start,
                                sweepAngle = (sweep - 6f).coerceAtLeast(10f),
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(stroke, cap = StrokeCap.Round)
                            )
                            start += sweep
                        }
                    }
                }
            }
            Text(
                "${runCount + walkCount + cycleCount}",
                style = TelemetryNumberStyle.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold),
                color = CharcoalInk
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SplitLegendRow("Running", runCount, BuddyPinkTop)
            SplitLegendRow("Walking", walkCount, BuddyLavenderTop)
            SplitLegendRow("Cycling", cycleCount, BuddyOrangeTop)
        }
    }
}

@Composable
private fun SplitLegendRow(label: String, count: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .size(11.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = CozySansFamily, fontSize = 12.sp),
            color = MutedSlate
        )
        Text(
            "$count",
            style = TelemetryNumberStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
            color = CharcoalInk
        )
    }
}

/**
 * Glowing rounded route sparkline crafted for warm charcoal session cards.
 */
@Composable
fun MiniRouteSparkline(
    points: List<RoutePoint>,
    accent: Color = BuddyMintLight,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (points.size < 2) {
            drawLine(
                color = accent.copy(alpha = 0.65f),
                start = Offset(10f, size.height / 2f),
                end = Offset(size.width - 10f, size.height / 2f),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )
            return@Canvas
        }
        val minLat = points.minOf { it.lat }
        val maxLat = points.maxOf { it.lat }
        val minLng = points.minOf { it.lng }
        val maxLng = points.maxOf { it.lng }
        val latSpan = (maxLat - minLat).coerceAtLeast(0.0001)
        val lngSpan = (maxLng - minLng).coerceAtLeast(0.0001)
        val pad = 10f
        val path = Path()
        points.forEachIndexed { idx, pt ->
            val x = pad + ((pt.lng - minLng) / lngSpan).toFloat() * (size.width - 2 * pad)
            val y = pad + (1f - ((pt.lat - minLat) / latSpan).toFloat()) * (size.height - 2 * pad)
            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, color = accent, style = Stroke(width = 4.2f, cap = StrokeCap.Round))
        val endPt = points.last()
        val ex = pad + ((endPt.lng - minLng) / lngSpan).toFloat() * (size.width - 2 * pad)
        val ey = pad + (1f - ((endPt.lat - minLat) / latSpan).toFloat()) * (size.height - 2 * pad)
        drawCircle(color = BuddyPinkTop, radius = 6.5f, center = Offset(ex, ey))
        drawCircle(color = WarmWhite, radius = 2.8f, center = Offset(ex, ey))
    }
}
