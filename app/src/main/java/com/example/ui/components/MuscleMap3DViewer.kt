package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MuscleGroup
import com.example.ui.theme.BuddyLavenderMid
import com.example.ui.theme.BuddyLavenderTop
import com.example.ui.theme.BuddyMintLight
import com.example.ui.theme.BuddyMintTop
import com.example.ui.theme.BuddyOrangeMid
import com.example.ui.theme.BuddyOrangeTop
import com.example.ui.theme.BuddyPinkGlow
import com.example.ui.theme.BuddyPinkMid
import com.example.ui.theme.BuddyPinkTop
import com.example.ui.theme.BuddySkyLight
import com.example.ui.theme.BuddyYellowLight
import com.example.ui.theme.CharcoalCanvas
import com.example.ui.theme.CharcoalInk
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CozySansFamily
import com.example.ui.theme.MutedMist
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.PillLavender
import com.example.ui.theme.PillMint
import com.example.ui.theme.PlayfulDisplayFamily
import com.example.ui.theme.SkyStageBottom
import com.example.ui.theme.SkyStageTop
import com.example.ui.theme.TelemetryNumberStyle
import com.example.ui.theme.WarmSerifFamily
import com.example.ui.theme.WarmWhite
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private data class BuddyVec3(val x: Float, val y: Float, val z: Float)

private data class ProjPt(val x: Float, val y: Float, val z: Float, val p: Float)

private enum class ClayRole {
    BODY,
    SHORTS,
    ACCENT_BAND,
    SKIN,
    SHOE_UPPER,
    SHOE_SOLE,
    MUSCLE
}

private data class ClayCapsule(
    val a: BuddyVec3,
    val b: BuddyVec3,
    val rA: Float,
    val rB: Float,
    val muscle: MuscleGroup? = null,
    val role: ClayRole = ClayRole.BODY,
    val isArm: Boolean = false
)

/**
 * Playful, funky, smooth matte-clay / vinyl-toy 3D athletic buddy matching Vektor's joyful blob vibe.
 * Replaces stiff metallic wireframe segments with soft rounded proportions, blinking googly eyes,
 * animated smiling mouth, sporty headband, swaying doodle hair curl, chunky sneakers,
 * soft pulsing muscle heat halos, idle groove bounce, floating sparkles, and tap ripple bursts!
 */
@Composable
fun MuscleMap3DViewer(
    muscleLoad: Map<String, Double>,
    selectedMuscle: MuscleGroup,
    onMuscleSelected: (MuscleGroup) -> Unit,
    modifier: Modifier = Modifier
) {
    var targetYaw by remember { mutableFloatStateOf(0.14f) }
    var autoSpin by remember { mutableStateOf(false) }
    var hitTargets by remember { mutableStateOf<List<Pair<MuscleGroup, Rect>>>(emptyList()) }
    var tapRipplePos by remember { mutableStateOf<Offset?>(null) }
    val tapRippleAnim = remember { Animatable(0f) }

    val animatedYaw by animateFloatAsState(
        targetValue = targetYaw,
        animationSpec = spring(stiffness = 220f, dampingRatio = 0.78f),
        label = "buddyYaw"
    )

    val inf = rememberInfiniteTransition(label = "vinylBuddyAnim")
    val groove by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "groovePhase"
    )
    val breath by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "buddyBreath"
    )
    val blinkCycle by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "buddyBlink"
    )
    val haloPulse by inf.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.78f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "haloPulse"
    )

    LaunchedEffect(tapRipplePos) {
        if (tapRipplePos != null) {
            tapRippleAnim.snapTo(0f)
            tapRippleAnim.animateTo(1f, animationSpec = tween(560, easing = FastOutSlowInEasing))
        }
    }

    LaunchedEffect(autoSpin) {
        if (!autoSpin) return@LaunchedEffect
        var lastNs = 0L
        while (true) {
            withFrameNanos { ns ->
                if (lastNs != 0L) {
                    val dt = ((ns - lastNs) / 1_000_000_000f).coerceAtMost(0.05f)
                    targetYaw += dt * 0.68f
                }
                lastNs = ns
            }
        }
    }

    val normalizedDeg = (((animatedYaw * 57.2958f) % 360f + 360f) % 360f).toInt()
    val viewLabel = when {
        normalizedDeg in 45..135 -> "Side R"
        normalizedDeg in 136..225 -> "Back View"
        normalizedDeg in 226..315 -> "Side L"
        else -> "Front View"
    }
    val showingBack = cos(animatedYaw) < -0.2f
    val showingSide = abs(cos(animatedYaw)) <= 0.25f

    val selectedLoad = (muscleLoad[selectedMuscle.label] ?: 0.0).coerceIn(0.0, 1.0)
    val readinessLabel = when {
        selectedLoad >= 0.72 -> "Peak load · Recover 48h"
        selectedLoad >= 0.40 -> "Active · Good for light sets"
        selectedLoad > 0.05 -> "Warmed up · Ready to jam"
        else -> "Fresh · Ready to crush it!"
    }

    // Friendly, well-proportioned sculpted vinyl-toy athletic body!
    val capsules = remember {
        listOf(
            // Smooth neck tucked into chest
            ClayCapsule(BuddyVec3(0f, -0.60f, 0f), BuddyVec3(0f, -0.47f, 0f), 0.072f, 0.088f, role = ClayRole.SKIN),

            // Seamless athletic core torso (broad upper chest -> cozy athletic waist -> rounded hips)
            ClayCapsule(BuddyVec3(0f, -0.43f, 0f), BuddyVec3(0f, -0.22f, 0f), 0.172f, 0.146f, role = ClayRole.BODY),
            ClayCapsule(BuddyVec3(0f, -0.22f, 0f), BuddyVec3(0f, -0.02f, 0f), 0.146f, 0.158f, role = ClayRole.BODY),
            // Sporty shorts pelvis & waistband
            ClayCapsule(BuddyVec3(0f, -0.01f, 0f), BuddyVec3(0f, 0.14f, 0f), 0.168f, 0.172f, role = ClayRole.SHORTS),
            ClayCapsule(BuddyVec3(0f, -0.025f, 0f), BuddyVec3(0f, 0.015f, 0f), 0.171f, 0.171f, role = ClayRole.ACCENT_BAND),

            // Front sculpted soft muscle pads (Chest & Abs)
            ClayCapsule(BuddyVec3(-0.088f, -0.37f, 0.095f), BuddyVec3(-0.032f, -0.36f, 0.118f), 0.074f, 0.074f, MuscleGroup.CHEST, ClayRole.MUSCLE),
            ClayCapsule(BuddyVec3(0.088f, -0.37f, 0.095f), BuddyVec3(0.032f, -0.36f, 0.118f), 0.074f, 0.074f, MuscleGroup.CHEST, ClayRole.MUSCLE),
            ClayCapsule(BuddyVec3(-0.044f, -0.24f, 0.098f), BuddyVec3(-0.040f, -0.07f, 0.090f), 0.058f, 0.054f, MuscleGroup.ABS, ClayRole.MUSCLE),
            ClayCapsule(BuddyVec3(0.044f, -0.24f, 0.098f), BuddyVec3(0.040f, -0.07f, 0.090f), 0.058f, 0.054f, MuscleGroup.ABS, ClayRole.MUSCLE),

            // Back sculpted soft muscle pads (Lats & Glutes)
            ClayCapsule(BuddyVec3(-0.105f, -0.39f, -0.085f), BuddyVec3(-0.055f, -0.17f, -0.072f), 0.082f, 0.068f, MuscleGroup.BACK, ClayRole.MUSCLE),
            ClayCapsule(BuddyVec3(0.105f, -0.39f, -0.085f), BuddyVec3(0.055f, -0.17f, -0.072f), 0.082f, 0.068f, MuscleGroup.BACK, ClayRole.MUSCLE),
            ClayCapsule(BuddyVec3(-0.086f, 0.06f, -0.088f), BuddyVec3(-0.092f, 0.18f, -0.084f), 0.090f, 0.086f, MuscleGroup.GLUTES, ClayRole.MUSCLE),
            ClayCapsule(BuddyVec3(0.086f, 0.06f, -0.088f), BuddyVec3(0.092f, 0.18f, -0.084f), 0.090f, 0.086f, MuscleGroup.GLUTES, ClayRole.MUSCLE),

            // Plump friendly rounded shoulders (Delts)
            ClayCapsule(BuddyVec3(-0.16f, -0.43f, 0.0f), BuddyVec3(-0.235f, -0.41f, 0.0f), 0.086f, 0.088f, MuscleGroup.SHOULDERS, ClayRole.MUSCLE, true),
            ClayCapsule(BuddyVec3(0.16f, -0.43f, 0.0f), BuddyVec3(0.235f, -0.41f, 0.0f), 0.086f, 0.088f, MuscleGroup.SHOULDERS, ClayRole.MUSCLE, true),

            // LEFT ARM: smooth upper arm (Biceps/Triceps), forearm, wristband & cute mitten hand
            ClayCapsule(BuddyVec3(-0.245f, -0.39f, 0.022f), BuddyVec3(-0.295f, -0.17f, 0.028f), 0.072f, 0.066f, MuscleGroup.BICEPS, ClayRole.MUSCLE, true),
            ClayCapsule(BuddyVec3(-0.245f, -0.39f, -0.028f), BuddyVec3(-0.295f, -0.17f, -0.026f), 0.068f, 0.060f, MuscleGroup.TRICEPS, ClayRole.MUSCLE, true),
            ClayCapsule(BuddyVec3(-0.298f, -0.16f, 0.002f), BuddyVec3(-0.340f, 0.06f, 0.048f), 0.060f, 0.052f, role = ClayRole.SKIN, isArm = true),
            ClayCapsule(BuddyVec3(-0.334f, 0.02f, 0.040f), BuddyVec3(-0.342f, 0.062f, 0.048f), 0.056f, 0.056f, role = ClayRole.ACCENT_BAND, isArm = true),
            ClayCapsule(BuddyVec3(-0.344f, 0.07f, 0.050f), BuddyVec3(-0.352f, 0.135f, 0.062f), 0.056f, 0.048f, role = ClayRole.SKIN, isArm = true),

            // RIGHT ARM: smooth upper arm (Biceps/Triceps), forearm, wristband & cute mitten hand
            ClayCapsule(BuddyVec3(0.245f, -0.39f, 0.022f), BuddyVec3(0.295f, -0.17f, 0.028f), 0.072f, 0.066f, MuscleGroup.BICEPS, ClayRole.MUSCLE, true),
            ClayCapsule(BuddyVec3(0.245f, -0.39f, -0.028f), BuddyVec3(0.295f, -0.17f, -0.026f), 0.068f, 0.060f, MuscleGroup.TRICEPS, ClayRole.MUSCLE, true),
            ClayCapsule(BuddyVec3(0.298f, -0.16f, 0.002f), BuddyVec3(0.340f, 0.06f, 0.048f), 0.060f, 0.052f, role = ClayRole.SKIN, isArm = true),
            ClayCapsule(BuddyVec3(0.334f, 0.02f, 0.040f), BuddyVec3(0.342f, 0.062f, 0.048f), 0.056f, 0.056f, role = ClayRole.ACCENT_BAND, isArm = true),
            ClayCapsule(BuddyVec3(0.344f, 0.07f, 0.050f), BuddyVec3(0.352f, 0.135f, 0.062f), 0.056f, 0.048f, role = ClayRole.SKIN, isArm = true),

            // LEFT LEG: rounded shorts cuff, Quads/Hamstrings, shin, Calves, chunky cute sneaker!
            ClayCapsule(BuddyVec3(-0.105f, 0.11f, 0.005f), BuddyVec3(-0.112f, 0.25f, 0.005f), 0.098f, 0.094f, role = ClayRole.SHORTS),
            ClayCapsule(BuddyVec3(-0.108f, 0.21f, 0.030f), BuddyVec3(-0.116f, 0.49f, 0.032f), 0.090f, 0.072f, MuscleGroup.QUADS, ClayRole.MUSCLE),
            ClayCapsule(BuddyVec3(-0.108f, 0.21f, -0.032f), BuddyVec3(-0.116f, 0.49f, -0.032f), 0.084f, 0.066f, MuscleGroup.HAMSTRINGS, ClayRole.MUSCLE),
            ClayCapsule(BuddyVec3(-0.116f, 0.49f, 0.004f), BuddyVec3(-0.122f, 0.84f, -0.008f), 0.066f, 0.054f, role = ClayRole.SKIN),
            ClayCapsule(BuddyVec3(-0.118f, 0.54f, -0.036f), BuddyVec3(-0.122f, 0.74f, -0.028f), 0.066f, 0.048f, MuscleGroup.CALVES, ClayRole.MUSCLE),
            // Chunky two-tone sneaker
            ClayCapsule(BuddyVec3(-0.122f, 0.875f, -0.025f), BuddyVec3(-0.124f, 0.895f, 0.125f), 0.068f, 0.064f, role = ClayRole.SHOE_UPPER),
            ClayCapsule(BuddyVec3(-0.122f, 0.922f, -0.030f), BuddyVec3(-0.124f, 0.928f, 0.140f), 0.062f, 0.058f, role = ClayRole.SHOE_SOLE),

            // RIGHT LEG: rounded shorts cuff, Quads/Hamstrings, shin, Calves, chunky cute sneaker!
            ClayCapsule(BuddyVec3(0.105f, 0.11f, 0.005f), BuddyVec3(0.112f, 0.25f, 0.005f), 0.098f, 0.094f, role = ClayRole.SHORTS),
            ClayCapsule(BuddyVec3(0.108f, 0.21f, 0.030f), BuddyVec3(0.116f, 0.49f, 0.032f), 0.090f, 0.072f, MuscleGroup.QUADS, ClayRole.MUSCLE),
            ClayCapsule(BuddyVec3(0.108f, 0.21f, -0.032f), BuddyVec3(0.116f, 0.49f, -0.032f), 0.084f, 0.066f, MuscleGroup.HAMSTRINGS, ClayRole.MUSCLE),
            ClayCapsule(BuddyVec3(0.116f, 0.49f, 0.004f), BuddyVec3(0.122f, 0.84f, -0.008f), 0.066f, 0.054f, role = ClayRole.SKIN),
            ClayCapsule(BuddyVec3(0.118f, 0.54f, -0.036f), BuddyVec3(0.122f, 0.74f, -0.028f), 0.066f, 0.048f, MuscleGroup.CALVES, ClayRole.MUSCLE),
            // Chunky two-tone sneaker
            ClayCapsule(BuddyVec3(0.122f, 0.875f, -0.025f), BuddyVec3(0.124f, 0.895f, 0.125f), 0.068f, 0.064f, role = ClayRole.SHOE_UPPER),
            ClayCapsule(BuddyVec3(0.122f, 0.922f, -0.030f), BuddyVec3(0.124f, 0.928f, 0.140f), 0.062f, 0.058f, role = ClayRole.SHOE_SOLE)
        )
    }

    Chunky3DCard(
        modifier = modifier,
        surfaceColor = CharcoalSurface,
        cornerRadius = 26.dp,
        padding = 14.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Chunky3DIconBadge(
                        icon = Icons.Rounded.AccessibilityNew,
                        backgroundColor = PillLavender,
                        tint = CharcoalInk,
                        sizeDp = 40.dp
                    )
                    Column {
                        Text(
                            "3D Buddy Lab",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = CozySansFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp
                            ),
                            color = BuddyLavenderMid
                        )
                        Text(
                            viewLabel,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = WarmSerifFamily,
                                fontWeight = FontWeight.Medium
                            ),
                            color = WarmWhite
                        )
                    }
                }
                IconButton(
                    onClick = { autoSpin = !autoSpin },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (autoSpin) PillMint else CharcoalCanvas)
                        .testTag("muscle_autospin_button")
                ) {
                    Icon(
                        imageVector = if (autoSpin) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (autoSpin) "Pause turntable" else "Auto-rotate buddy",
                        tint = if (autoSpin) CharcoalInk else WarmWhite,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AnatomyViewPill("Front", !showingBack && !showingSide, Modifier.testTag("muscle_front_chip")) {
                    autoSpin = false; targetYaw = 0f
                }
                AnatomyViewPill("Side", showingSide, Modifier.testTag("muscle_side_chip")) {
                    autoSpin = false; targetYaw = (Math.PI / 2.0).toFloat()
                }
                AnatomyViewPill("Back", showingBack && !showingSide, Modifier.testTag("muscle_back_chip")) {
                    autoSpin = false; targetYaw = Math.PI.toFloat()
                }
            }

            Spacer(Modifier.height(10.dp))

            // Cozy twilight-pastel rounded studio turntable stage
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(362.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.verticalGradient(listOf(SkyStageTop, SkyStageBottom)))
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { _, dragAmount ->
                            autoSpin = false
                            targetYaw += dragAmount * 0.015f
                        }
                    }
                    .pointerInput(hitTargets) {
                        detectTapGestures { tap ->
                            val hit = hitTargets.lastOrNull { (_, rect) -> rect.contains(tap) }
                            if (hit != null) {
                                tapRipplePos = tap
                                onMuscleSelected(hit.first)
                            }
                        }
                    }
                    .testTag("muscle_3d_canvas")
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val stageBottomY = size.height * 0.885f
                    val scale = size.height * 0.375f
                    val idleBobY = -abs(sin(groove)) * 0.022f
                    val grooveSwayX = sin(groove * 0.5f) * 0.012f
                    val centerY = stageBottomY - scale * 0.96f
                    val cosY = cos(animatedYaw)
                    val sinY = sin(animatedYaw)
                    val isBlinking = blinkCycle in 0.90f..0.955f

                    fun project(v: BuddyVec3, applyArmBob: Boolean = false): ProjPt {
                        val armLift = if (applyArmBob) -sin(groove).coerceAtLeast(-0.4f) * 0.018f else 0f
                        val chestSwell = if (v.y < -0.05f && v.y > -0.46f) breath * 0.018f else 0f
                        val px = (v.x + grooveSwayX) * (1f + chestSwell)
                        val py = v.y + idleBobY + armLift
                        val pz = v.z * (1f + chestSwell)
                        val rx = px * cosY + pz * sinY
                        val rz = -px * sinY + pz * cosY
                        val persp = 3.2f / (3.2f - rz)
                        return ProjPt(
                            x = cx + rx * scale * persp,
                            y = centerY + py * scale * persp,
                            z = rz,
                            p = persp
                        )
                    }

                    // 1. Soft pastel glowing halo behind our athletic buddy
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                BuddyLavenderMid.copy(alpha = 0.36f),
                                BuddyPinkGlow.copy(alpha = 0.14f),
                                Color.Transparent
                            ),
                            center = Offset(cx, centerY - scale * 0.14f),
                            radius = scale * 1.24f
                        ),
                        radius = scale * 1.24f,
                        center = Offset(cx, centerY - scale * 0.14f)
                    )

                    // 2. Twinkling floating background sparkles & soft pastel bokeh orbs!
                    val sp1 = sin(groove) * 0.5f + 0.5f
                    drawStageSparkle(Offset(cx - scale * 0.68f, centerY - scale * 0.56f - sp1 * 10f), 8f + sp1 * 6f, BuddyYellowLight, 0.85f)
                    drawStageSparkle(Offset(cx + scale * 0.66f, centerY - scale * 0.36f + sp1 * 8f), 7f + (1f - sp1) * 6f, BuddyMintLight, 0.90f)
                    drawStageSparkle(Offset(cx - scale * 0.58f, centerY + scale * 0.24f + sp1 * 6f), 6f + sp1 * 4f, BuddyPinkGlow, 0.72f)
                    drawCircle(BuddySkyLight.copy(alpha = 0.28f), 6.dp.toPx(), Offset(cx + scale * 0.56f, centerY - scale * 0.76f - sp1 * 6f))
                    drawCircle(BuddyPinkMid.copy(alpha = 0.26f), 4.5.dp.toPx(), Offset(cx - scale * 0.74f, centerY - scale * 0.08f + sp1 * 5f))

                    // 3. Cute glowing pastel vinyl turntable plinth
                    val pedRx = scale * 0.58f
                    val pedRy = scale * 0.115f
                    drawOval(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF433B59), Color(0xFF1F1A2E)),
                            center = Offset(cx, stageBottomY + 4f),
                            radius = pedRx * 1.05f
                        ),
                        topLeft = Offset(cx - pedRx, stageBottomY - pedRy),
                        size = Size(pedRx * 2f, pedRy * 2f)
                    )
                    drawOval(
                        color = BuddyLavenderMid.copy(alpha = 0.75f),
                        topLeft = Offset(cx - pedRx, stageBottomY - pedRy),
                        size = Size(pedRx * 2f, pedRy * 2f),
                        style = Stroke(width = 2.6f)
                    )
                    for (deg in 0 until 360 step 45) {
                        val a = Math.toRadians(deg.toDouble()).toFloat() + animatedYaw
                        val tx0 = cx + sin(a) * pedRx * 0.87f
                        val ty0 = stageBottomY + cos(a) * pedRy * 0.87f
                        val tx1 = cx + sin(a) * pedRx * 1.01f
                        val ty1 = stageBottomY + cos(a) * pedRy * 1.01f
                        drawLine(
                            color = if (deg % 90 == 0) BuddyMintLight else BuddyPinkMid.copy(alpha = 0.5f),
                            start = Offset(tx0, ty0),
                            end = Offset(tx1, ty1),
                            strokeWidth = if (deg % 90 == 0) 3.6f else 1.8f,
                            cap = StrokeCap.Round
                        )
                    }

                    // Dynamic soft contact shadow directly under the buddy's sneakers
                    val shadowScale = (1f + idleBobY * 6.5f).coerceIn(0.84f, 1.04f)
                    drawOval(
                        color = Color(0xFF0E0B18).copy(alpha = 0.45f),
                        topLeft = Offset(cx - scale * 0.34f * shadowScale, stageBottomY - scale * 0.055f),
                        size = Size(scale * 0.68f * shadowScale, scale * 0.11f * shadowScale)
                    )

                    // Depth-sorted rendering list
                    data class RenderClay(
                        val cap: ClayCapsule,
                        val pa: ProjPt,
                        val pb: ProjPt,
                        val midZ: Float
                    )
                    val sorted = capsules.map { c ->
                        val pa = project(c.a, c.isArm)
                        val pb = project(c.b, c.isArm)
                        RenderClay(c, pa, pb, (pa.z + pb.z) / 2f)
                    }.sortedBy { it.midZ }

                    val newHits = mutableListOf<Pair<MuscleGroup, Rect>>()
                    val headCenter = project(BuddyVec3(0f, -0.78f, 0f))
                    val headDrawnLate = headCenter.z >= -0.02f

                    // Color helper for soft matte vinyl clay look!
                    fun resolveClayColor(c: ClayCapsule): Color {
                        return when (c.role) {
                            ClayRole.SKIN -> Color(0xFFEDE8F8) // Warm soft cream-lavender vinyl
                            ClayRole.BODY -> Color(0xFFDAD3EC) // Smooth matte sporty top
                            ClayRole.SHORTS -> Color(0xFF4C4663) // Cozy dark plum athletic shorts
                            ClayRole.ACCENT_BAND -> BuddyMintLight
                            ClayRole.SHOE_UPPER -> BuddyMintTop
                            ClayRole.SHOE_SOLE -> WarmWhite
                            ClayRole.MUSCLE -> {
                                val load = c.muscle?.let { (muscleLoad[it.label] ?: 0.0).toFloat().coerceIn(0f, 1f) } ?: 0f
                                when {
                                    load >= 0.72f -> lerp(BuddyPinkTop, BuddyOrangeTop, (load - 0.72f) / 0.28f)
                                    load >= 0.38f -> lerp(BuddyLavenderTop, BuddyPinkTop, (load - 0.38f) / 0.34f)
                                    load > 0.04f -> lerp(Color(0xFFD0C7E6), BuddyLavenderTop, load / 0.38f)
                                    else -> Color(0xFFD2C9E8)
                                }
                            }
                        }
                    }

                    // Helper to draw our adorable plump vinyl-toy 3D athletic buddy head!
                    fun drawFriendlyHead() {
                        val hr = scale * 0.195f * headCenter.p
                        val earL = project(BuddyVec3(-0.188f, -0.77f, 0f))
                        val earR = project(BuddyVec3(0.188f, -0.77f, 0f))
                        val earColorBack = Color(0xFFC6BDD9)
                        val earColorFront = Color(0xFFEDE8F8)

                        // Draw ears behind or beside head cleanly
                        drawCircle(if (earL.z < headCenter.z) earColorBack else earColorFront, radius = hr * 0.24f, center = Offset(earL.x, earL.y))
                        drawCircle(if (earR.z < headCenter.z) earColorBack else earColorFront, radius = hr * 0.24f, center = Offset(earR.x, earR.y))

                        // Main plump matte vinyl head sphere
                        val headW = hr * 2.12f
                        val headH = hr * 1.98f
                        drawOval(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFFFAF7FF), Color(0xFFE7E1F5), Color(0xFFC3B8D9)),
                                center = Offset(headCenter.x - hr * 0.36f, headCenter.y - hr * 0.38f),
                                radius = hr * 1.9f
                            ),
                            topLeft = Offset(headCenter.x - headW / 2f, headCenter.y - headH / 2f),
                            size = Size(headW, headH)
                        )

                        // Sporty pastel-mint headband wrapping smoothly around the forehead!
                        val bandY = headCenter.y - headH * 0.19f
                        drawOval(
                            brush = Brush.horizontalGradient(
                                listOf(BuddyMintTop, BuddyMintLight, BuddyMintTop)
                            ),
                            topLeft = Offset(headCenter.x - headW * 0.50f, bandY - headH * 0.105f),
                            size = Size(headW * 1.00f, headH * 0.21f)
                        )
                        // Cute little pink stripe across headband
                        drawLine(
                            color = BuddyPinkMid.copy(alpha = 0.85f),
                            start = Offset(headCenter.x - headW * 0.44f, bandY + headH * 0.02f),
                            end = Offset(headCenter.x + headW * 0.44f, bandY + headH * 0.02f),
                            strokeWidth = hr * 0.09f,
                            cap = StrokeCap.Round
                        )

                        // Cute swaying black doodle hair swirl on top!
                        val hairSway = sin(groove) * hr * 0.11f
                        val hairPath = Path().apply {
                            moveTo(headCenter.x - hr * 0.26f, headCenter.y - headH * 0.46f)
                            cubicTo(
                                headCenter.x - hr * 0.06f + hairSway, headCenter.y - headH * 0.86f,
                                headCenter.x + hr * 0.58f + hairSway, headCenter.y - headH * 0.72f,
                                headCenter.x + hr * 0.28f + hairSway * 0.5f, headCenter.y - headH * 0.48f
                            )
                        }
                        drawPath(hairPath, color = CharcoalInk, style = Stroke(width = (hr * 0.13f).coerceAtLeast(3f), cap = StrokeCap.Round))

                        // Face features rotate naturally in 3D when turning!
                        if (cosY > -0.18f) {
                            val faceShift = -sinY * hr * 0.56f
                            val faceAlpha = ((cosY + 0.18f) / 0.55f).coerceIn(0f, 1f)
                            val fX = headCenter.x + faceShift
                            val eyeY = headCenter.y + hr * 0.07f
                            val eyeGap = hr * 0.36f * cosY.coerceAtLeast(0.45f)
                            val eyeW = hr * 0.32f * cosY.coerceAtLeast(0.50f)
                            val eyeH = hr * 0.38f

                            // Soft rosy blushing cheeks
                            drawOval(
                                color = Color(0xFFFF82B2).copy(alpha = 0.42f * faceAlpha),
                                topLeft = Offset(fX - eyeGap - eyeW * 1.1f, eyeY + eyeH * 0.42f),
                                size = Size(eyeW * 0.95f, eyeH * 0.42f)
                            )
                            drawOval(
                                color = Color(0xFFFF82B2).copy(alpha = 0.42f * faceAlpha),
                                topLeft = Offset(fX + eyeGap + eyeW * 0.15f, eyeY + eyeH * 0.42f),
                                size = Size(eyeW * 0.95f, eyeH * 0.42f)
                            )

                            // Blinking glossy googly eyes!
                            if (isBlinking) {
                                val lArc = Path().apply {
                                    moveTo(fX - eyeGap - eyeW * 0.5f, eyeY)
                                    quadraticTo(fX - eyeGap, eyeY + eyeH * 0.42f, fX - eyeGap + eyeW * 0.5f, eyeY)
                                }
                                val rArc = Path().apply {
                                    moveTo(fX + eyeGap - eyeW * 0.5f, eyeY)
                                    quadraticTo(fX + eyeGap, eyeY + eyeH * 0.42f, fX + eyeGap + eyeW * 0.5f, eyeY)
                                }
                                drawPath(lArc, color = CharcoalInk.copy(alpha = faceAlpha), style = Stroke(3.2f, cap = StrokeCap.Round))
                                drawPath(rArc, color = CharcoalInk.copy(alpha = faceAlpha), style = Stroke(3.2f, cap = StrokeCap.Round))
                            } else {
                                drawOval(WarmWhite.copy(alpha = faceAlpha), Offset(fX - eyeGap - eyeW / 2f, eyeY - eyeH / 2f), Size(eyeW, eyeH))
                                drawOval(WarmWhite.copy(alpha = faceAlpha), Offset(fX + eyeGap - eyeW / 2f, eyeY - eyeH / 2f), Size(eyeW, eyeH))
                                val pLook = sin(groove * 0.5f) * eyeW * 0.16f
                                val pR = eyeW * 0.34f
                                drawCircle(CharcoalInk.copy(alpha = faceAlpha), radius = pR, center = Offset(fX - eyeGap + pLook, eyeY + eyeH * 0.05f))
                                drawCircle(CharcoalInk.copy(alpha = faceAlpha), radius = pR, center = Offset(fX + eyeGap + pLook, eyeY + eyeH * 0.05f))
                                drawCircle(WarmWhite.copy(alpha = faceAlpha), radius = pR * 0.38f, center = Offset(fX - eyeGap + pLook - pR * 0.25f, eyeY - pR * 0.22f))
                                drawCircle(WarmWhite.copy(alpha = faceAlpha), radius = pR * 0.38f, center = Offset(fX + eyeGap + pLook - pR * 0.25f, eyeY - pR * 0.22f))
                            }

                            // Animated joyful / determined mouth matching muscle readiness!
                            val mY = eyeY + eyeH * 0.72f
                            val mSmileDepth = if (selectedLoad >= 0.72) hr * 0.09f else hr * (0.20f + 0.06f * sin(groove))
                            val mouth = Path().apply {
                                moveTo(fX - eyeGap * 0.58f, mY)
                                quadraticTo(fX, mY + mSmileDepth, fX + eyeGap * 0.58f, mY)
                            }
                            drawPath(mouth, color = CharcoalInk.copy(alpha = faceAlpha), style = Stroke(width = (hr * 0.095f).coerceAtLeast(2.4f), cap = StrokeCap.Round))
                        } else {
                            // Back of head cute little headband knot tie!
                            val knotX = headCenter.x + sinY * hr * 0.25f
                            drawCircle(BuddyPinkMid, radius = hr * 0.12f, center = Offset(knotX, bandY))
                            val ribbon1 = Path().apply {
                                moveTo(knotX, bandY)
                                quadraticTo(knotX - hr * 0.20f, bandY + hr * 0.28f, knotX - hr * 0.28f + hairSway * 0.5f, bandY + hr * 0.42f)
                            }
                            val ribbon2 = Path().apply {
                                moveTo(knotX, bandY)
                                quadraticTo(knotX + hr * 0.18f, bandY + hr * 0.26f, knotX + hr * 0.26f - hairSway * 0.5f, bandY + hr * 0.40f)
                            }
                            drawPath(ribbon1, color = BuddyMintLight, style = Stroke(hr * 0.09f, cap = StrokeCap.Round))
                            drawPath(ribbon2, color = BuddyMintLight, style = Stroke(hr * 0.09f, cap = StrokeCap.Round))
                        }
                    }

                    // FIRST PASS: Soft glowing halo UNDER selected muscle ONLY (zero harsh wireframe rings!)
                    sorted.forEach { item ->
                        val c = item.cap
                        if (c.muscle != null && c.muscle == selectedMuscle && item.midZ >= -0.25f) {
                            val pa = Offset(item.pa.x, item.pa.y)
                            val pb = Offset(item.pb.x, item.pb.y)
                            val rA = c.rA * scale * item.pa.p * 1.48f
                            val rB = c.rB * scale * item.pb.p * 1.48f
                            val glowColor = BuddyMintLight.copy(alpha = haloPulse * 0.52f)
                            drawLine(
                                color = glowColor,
                                start = pa,
                                end = pb,
                                strokeWidth = maxOf(rA, rB) * 1.55f,
                                cap = StrokeCap.Round
                            )
                            drawCircle(glowColor, radius = rA, center = pa)
                            drawCircle(glowColor, radius = rB, center = pb)
                        }
                    }

                    if (!headDrawnLate) drawFriendlyHead()

                    // SECOND PASS: Smooth matte clay capsules with soft depth shading & zero metal stripes!
                    sorted.forEach { item ->
                        val c = item.cap
                        val pa = item.pa
                        val pb = item.pb
                        val rA = c.rA * scale * pa.p
                        val rB = c.rB * scale * pb.p
                        val base = resolveClayColor(c)
                        val isSelected = c.muscle != null && c.muscle == selectedMuscle
                        val depthShade = ((item.midZ + 0.40f) / 0.72f).coerceIn(0.68f, 1.0f)
                        val shaded = lerp(Color(0xFF423A58), base, depthShade)

                        drawSmoothClayCapsule(
                            p1 = Offset(pa.x, pa.y),
                            p2 = Offset(pb.x, pb.y),
                            r1 = rA,
                            r2 = rB,
                            fill = shaded,
                            isSelected = isSelected,
                            isShoeUpper = c.role == ClayRole.SHOE_UPPER
                        )

                        if (c.muscle != null && item.midZ >= -0.10f) {
                            val pad = maxOf(rA, rB) + 10f
                            newHits.add(
                                c.muscle to Rect(
                                    minOf(pa.x, pb.x) - pad,
                                    minOf(pa.y, pb.y) - pad,
                                    maxOf(pa.x, pb.x) + pad,
                                    maxOf(pa.y, pb.y) + pad
                                )
                            )
                        }
                    }

                    if (headDrawnLate) drawFriendlyHead()

                    // Cute expanding tap ripple + twinkle sparkle when the user taps a muscle!
                    val ripplePos = tapRipplePos
                    val rp = tapRippleAnim.value
                    if (ripplePos != null && rp in 0.01f..0.99f) {
                        val ringAlpha = (1f - rp) * 0.85f
                        drawCircle(
                            color = BuddyMintLight.copy(alpha = ringAlpha),
                            radius = 12f + rp * 52f,
                            center = ripplePos,
                            style = Stroke(width = 3.2f * (1f - rp * 0.6f))
                        )
                        drawStageSparkle(
                            center = Offset(ripplePos.x + rp * 24f, ripplePos.y - rp * 28f),
                            radius = 10f * (1f - rp * 0.4f),
                            color = WarmWhite,
                            alpha = ringAlpha
                        )
                    }

                    hitTargets = newHits
                }

                // Soft pill legend HUD
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(CharcoalCanvas.copy(alpha = 0.80f))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AnatomyLegendDot("Fresh", Color(0xFFD2C9E8))
                    AnatomyLegendDot("Load", BuddyLavenderMid)
                    AnatomyLegendDot("Hot", BuddyPinkMid)
                    AnatomyLegendDot("Peak", BuddyOrangeMid)
                }

                Text(
                    text = "${normalizedDeg.toString().padStart(3, '0')}°",
                    style = TelemetryNumberStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                    color = CharcoalInk,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(WarmWhite)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(CharcoalCanvas.copy(alpha = 0.82f))
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Rounded.RotateRight, contentDescription = null, tint = BuddyMintLight, modifier = Modifier.size(13.dp))
                    Text(
                        "Drag 360° · Tap any muscle",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontFamily = CozySansFamily, fontWeight = FontWeight.Bold),
                        color = WarmWhite
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Plush crisp white readiness readout card with waving expressive buddy mood!
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(WarmWhite)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    val (bTop, bBot, bExpr) = when {
                        selectedLoad >= 0.72 -> Triple(BuddyOrangeTop, BuddyOrangeMid, BuddyExpression.FOCUSED)
                        selectedLoad >= 0.40 -> Triple(BuddyPinkTop, BuddyPinkMid, BuddyExpression.DETERMINED)
                        else -> Triple(BuddyMintTop, BuddyMintLight, BuddyExpression.EXCITED)
                    }
                    RoundBuddyFace(
                        topColor = bTop,
                        bottomColor = bBot,
                        expression = bExpr,
                        sizeDp = 40.dp,
                        showWave = selectedLoad < 0.40
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            selectedMuscle.label,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = PlayfulDisplayFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = CharcoalInk
                        )
                        Text(
                            readinessLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = CozySansFamily),
                            color = MutedSlate
                        )
                    }
                }
                Text(
                    text = "${(selectedLoad * 100).toInt()}%",
                    style = TelemetryNumberStyle.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold),
                    color = CharcoalInk
                )
            }
        }
    }
}

/**
 * Draws a soft, seamless matte clay/vinyl capsule with ZERO metallic stripe artifacts and ZERO harsh rings!
 */
private fun DrawScope.drawSmoothClayCapsule(
    p1: Offset,
    p2: Offset,
    r1: Float,
    r2: Float,
    fill: Color,
    isSelected: Boolean,
    isShoeUpper: Boolean
) {
    val dx = p2.x - p1.x
    val dy = p2.y - p1.y
    val dist = hypot(dx, dy).coerceAtLeast(0.001f)
    val nx = -dy / dist
    val ny = dx / dist

    val path = Path().apply {
        moveTo(p1.x + nx * r1, p1.y + ny * r1)
        lineTo(p2.x + nx * r2, p2.y + ny * r2)
        lineTo(p2.x - nx * r2, p2.y - ny * r2)
        lineTo(p1.x - nx * r1, p1.y - ny * r1)
        close()
    }

    val topTint = if (isSelected) lerp(fill, WarmWhite, 0.36f) else lerp(fill, WarmWhite, 0.22f)
    val botTint = lerp(fill, Color(0xFF39324D), 0.16f)
    val brush = Brush.verticalGradient(
        colors = listOf(topTint, fill, botTint),
        startY = minOf(p1.y - r1, p2.y - r2),
        endY = maxOf(p1.y + r1, p2.y + r2)
    )

    drawPath(path, brush = brush)
    drawCircle(brush = brush, radius = r1, center = p1)
    drawCircle(brush = brush, radius = r2, center = p2)

    // Tiny playful white highlight sheen on the upper-left matte surface
    val hRadius = minOf(r1, r2) * 0.28f
    drawCircle(
        color = WarmWhite.copy(alpha = if (isSelected) 0.42f else 0.22f),
        radius = hRadius,
        center = Offset(p1.x - r1 * 0.26f, p1.y - r1 * 0.24f)
    )

    // Tiny pink sporty stripe accent on sneakers!
    if (isShoeUpper) {
        drawLine(
            color = BuddyPinkMid.copy(alpha = 0.85f),
            start = Offset(p1.x, p1.y + r1 * 0.18f),
            end = Offset(p2.x, p2.y + r2 * 0.18f),
            strokeWidth = (minOf(r1, r2) * 0.20f).coerceAtLeast(2.2f),
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawStageSparkle(center: Offset, radius: Float, color: Color, alpha: Float) {
    val r = radius.coerceAtLeast(1f)
    val inner = r * 0.26f
    val path = Path().apply {
        moveTo(center.x, center.y - r)
        quadraticTo(center.x + inner, center.y - inner, center.x + r, center.y)
        quadraticTo(center.x + inner, center.y + inner, center.x, center.y + r)
        quadraticTo(center.x - inner, center.y + inner, center.x - r, center.y)
        quadraticTo(center.x - inner, center.y - inner, center.x, center.y - r)
        close()
    }
    drawPath(path, color = color.copy(alpha = alpha))
}

@Composable
private fun AnatomyViewPill(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .background(if (selected) WarmWhite else CharcoalCanvas)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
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

@Composable
private fun AnatomyLegendDot(label: String, color: Color) {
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
