package com.example.ui.components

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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BuddyBlueBottom
import com.example.ui.theme.BuddyBlueTop
import com.example.ui.theme.BuddyCoralLight
import com.example.ui.theme.BuddyCoralTop
import com.example.ui.theme.BuddyLavenderGlow
import com.example.ui.theme.BuddyLavenderMid
import com.example.ui.theme.BuddyLavenderTop
import com.example.ui.theme.BuddyMintLight
import com.example.ui.theme.BuddyMintTop
import com.example.ui.theme.BuddyOrangeGlow
import com.example.ui.theme.BuddyOrangeMid
import com.example.ui.theme.BuddyOrangeTop
import com.example.ui.theme.BuddyPinkGlow
import com.example.ui.theme.BuddyPinkMid
import com.example.ui.theme.BuddyPinkTop
import com.example.ui.theme.BuddySkyLight
import com.example.ui.theme.BuddySkyTop
import com.example.ui.theme.BuddyYellowLight
import com.example.ui.theme.BuddyYellowTop
import com.example.ui.theme.CharcoalCanvas
import com.example.ui.theme.CharcoalHairline
import com.example.ui.theme.CharcoalInk
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CozySansFamily
import com.example.ui.theme.MutedMist
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.PlayfulDisplayFamily
import com.example.ui.theme.WarmSerifFamily
import com.example.ui.theme.WarmWhite
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class BuddyExpression { HAPPY, EXCITED, FOCUSED, DETERMINED, CHILL, WINK }

enum class MascotMood { RUNNING, CHEERING, HYDRATING, LIFTING }

/**
 * Subtle helper modifier retained for API compatibility.
 */
fun Modifier.brutalShadow(
    @Suppress("UNUSED_PARAMETER") offsetX: Dp = 0.dp,
    @Suppress("UNUSED_PARAMETER") offsetY: Dp = 0.dp,
    @Suppress("UNUSED_PARAMETER") cornerRadius: Dp = 24.dp,
    @Suppress("UNUSED_PARAMETER") shadowColor: Color = Color.Transparent
): Modifier = this

/**
 * Helper to draw a cute 4-point twinkling sparkle star.
 */
private fun DrawScope.drawSparkleStar(center: Offset, radius: Float, color: Color, alpha: Float = 1f) {
    val r = radius.coerceAtLeast(1f)
    val inner = r * 0.28f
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

/**
 * Helper to draw a cute miniature puffy heart.
 */
private fun DrawScope.drawMiniHeart(center: Offset, sizePx: Float, color: Color, alpha: Float = 1f) {
    val s = sizePx
    val path = Path().apply {
        moveTo(center.x, center.y + s * 0.48f)
        cubicTo(
            center.x - s * 0.72f, center.y + s * 0.04f,
            center.x - s * 0.68f, center.y - s * 0.56f,
            center.x, center.y - s * 0.14f
        )
        cubicTo(
            center.x + s * 0.68f, center.y - s * 0.56f,
            center.x + s * 0.72f, center.y + s * 0.04f,
            center.x, center.y + s * 0.48f
        )
        close()
    }
    drawPath(path, color = color.copy(alpha = alpha))
}

/**
 * Helper to draw cute waving doodle arms/hands.
 */
private fun DrawScope.drawWavingArm(
    shoulder: Offset,
    dirX: Float, // -1f left, +1f right
    length: Float,
    waveAngleDeg: Float,
    strokeW: Float,
    handColor: Color,
    outlineColor: Color = CharcoalInk
) {
    val rad = Math.toRadians(waveAngleDeg.toDouble())
    val elbow = Offset(
        shoulder.x + dirX * length * 0.55f,
        shoulder.y + sin(rad).toFloat() * length * 0.28f
    )
    val hand = Offset(
        elbow.x + dirX * cos(rad).toFloat() * length * 0.42f,
        elbow.y - length * 0.52f + sin(rad).toFloat() * length * 0.22f
    )
    val armPath = Path().apply {
        moveTo(shoulder.x, shoulder.y)
        quadraticTo(elbow.x, elbow.y, hand.x, hand.y)
    }
    drawPath(armPath, color = outlineColor, style = Stroke(width = strokeW, cap = StrokeCap.Round))
    drawCircle(handColor, radius = strokeW * 0.85f, center = hand)
    drawCircle(outlineColor, radius = strokeW * 0.85f, center = hand, style = Stroke(width = (strokeW * 0.36f).coerceAtLeast(1.5f)))
}

/**
 * Animated circular soft-gradient buddy face with expressive blinking googly eyes,
 * talking/smiling mouth motion, rosy cheeks, swaying hair curl, and optional waving hand!
 */
@Composable
fun RoundBuddyFace(
    topColor: Color,
    bottomColor: Color,
    expression: BuddyExpression = BuddyExpression.HAPPY,
    sizeDp: Dp = 36.dp,
    lookAngle: Float = 0f,
    showHair: Boolean = false,
    showWave: Boolean = false,
    modifier: Modifier = Modifier
) {
    val inf = rememberInfiniteTransition(label = "buddyFace_${expression.name}")
    val blinkCycle by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200 + (expression.ordinal * 420), easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "blink"
    )
    val bob by inf.animateFloat(
        initialValue = -0.04f,
        targetValue = 0.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500 + (expression.ordinal * 180), easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eyeBob"
    )
    val talkPhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200 + (expression.ordinal * 140), easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mouthWave"
    )
    val waveDeg by inf.animateFloat(
        initialValue = -22f,
        targetValue = 22f,
        animationSpec = infiniteRepeatable(
            animation = tween(720, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "handWave"
    )
    val isBlinking = (blinkCycle in 0.89f..0.95f) || (expression == BuddyExpression.EXCITED && blinkCycle in 0.44f..0.48f)

    Canvas(modifier = modifier.size(sizeDp)) {
        val w = this.size.width
        val h = this.size.height
        val r = minOf(w, h) * (if (showWave) 0.42f else 0.50f)
        val cx = w / 2f
        val cy = h / 2f + r * bob * 0.65f

        if (showWave) {
            drawWavingArm(
                shoulder = Offset(cx + r * 0.78f, cy + r * 0.12f),
                dirX = 1f,
                length = r * 0.62f,
                waveAngleDeg = waveDeg,
                strokeW = (r * 0.13f).coerceAtLeast(2f),
                handColor = bottomColor
            )
        }

        // Squash-and-stretch airbrushed soft gradient sphere body
        val squashX = 1f - bob * 0.38f
        val squashY = 1f + bob * 0.38f
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(bottomColor, topColor),
                center = Offset(cx - r * 0.25f, cy - r * 0.30f),
                radius = r * 1.45f
            ),
            topLeft = Offset(cx - r * squashX, cy - r * squashY),
            size = Size(r * 2f * squashX, r * 2f * squashY)
        )

        val ink = CharcoalInk
        val eyeY = cy - r * 0.08f + r * bob * 0.5f
        val eyeOffset = r * 0.27f
        val eyeR = r * 0.23f
        val pupilShiftX = cos(lookAngle.toDouble()).toFloat() * eyeR * 0.22f + sin(talkPhase * PI).toFloat() * eyeR * 0.10f
        val pupilShiftY = sin(lookAngle.toDouble()).toFloat() * eyeR * 0.14f

        // Optional playful swaying doodle hair
        if (showHair) {
            val hairSway = r * 0.10f * sin(talkPhase * PI).toFloat()
            val hairPath = Path().apply {
                moveTo(cx - r * 0.55f, cy - r * 0.62f)
                quadraticTo(cx - r * 0.12f + hairSway, cy - r * 0.96f, cx + r * 0.18f + hairSway, cy - r * 0.62f)
                quadraticTo(cx + r * 0.44f, cy - r * 0.42f, cx + r * 0.58f, cy - r * 0.70f - hairSway * 0.5f)
            }
            drawPath(hairPath, color = ink, style = Stroke(width = (r * 0.11f).coerceAtLeast(1.8f), cap = StrokeCap.Round))
        }

        // Cute soft rosy cheeks
        val cheekAlpha = 0.28f + 0.12f * talkPhase
        drawOval(
            color = Color(0xFFFF6D9D).copy(alpha = cheekAlpha),
            topLeft = Offset(cx - r * 0.66f, cy + r * 0.12f),
            size = Size(r * 0.30f, r * 0.17f)
        )
        drawOval(
            color = Color(0xFFFF6D9D).copy(alpha = cheekAlpha),
            topLeft = Offset(cx + r * 0.36f, cy + r * 0.12f),
            size = Size(r * 0.30f, r * 0.17f)
        )

        // Expressive eyes with lively blinking
        if (isBlinking || expression == BuddyExpression.CHILL) {
            val strokeW = (r * 0.12f).coerceAtLeast(1.6f)
            val leftArc = Path().apply {
                moveTo(cx - eyeOffset - eyeR * 0.7f, eyeY)
                quadraticTo(cx - eyeOffset, eyeY + eyeR * 0.58f, cx - eyeOffset + eyeR * 0.7f, eyeY)
            }
            val rightArc = Path().apply {
                moveTo(cx + eyeOffset - eyeR * 0.7f, eyeY)
                quadraticTo(cx + eyeOffset, eyeY + eyeR * 0.58f, cx + eyeOffset + eyeR * 0.7f, eyeY)
            }
            drawPath(leftArc, color = ink, style = Stroke(strokeW, cap = StrokeCap.Round))
            drawPath(rightArc, color = ink, style = Stroke(strokeW, cap = StrokeCap.Round))
        } else {
            drawCircle(WarmWhite, radius = eyeR, center = Offset(cx - eyeOffset, eyeY))
            if (expression == BuddyExpression.WINK) {
                val wink = Path().apply {
                    moveTo(cx + eyeOffset - eyeR * 0.68f, eyeY + eyeR * 0.08f)
                    quadraticTo(cx + eyeOffset, eyeY - eyeR * 0.48f, cx + eyeOffset + eyeR * 0.68f, eyeY + eyeR * 0.08f)
                }
                drawPath(wink, color = ink, style = Stroke((r * 0.13f).coerceAtLeast(1.6f), cap = StrokeCap.Round))
            } else {
                drawCircle(WarmWhite, radius = eyeR, center = Offset(cx + eyeOffset, eyeY))
            }

            val pR = eyeR * 0.52f
            drawCircle(ink, radius = pR, center = Offset(cx - eyeOffset + pupilShiftX, eyeY + pupilShiftY))
            drawCircle(WarmWhite, radius = pR * 0.36f, center = Offset(cx - eyeOffset + pupilShiftX - pR * 0.28f, eyeY + pupilShiftY - pR * 0.28f))
            if (expression != BuddyExpression.WINK) {
                drawCircle(ink, radius = pR, center = Offset(cx + eyeOffset + pupilShiftX, eyeY + pupilShiftY))
                drawCircle(WarmWhite, radius = pR * 0.36f, center = Offset(cx + eyeOffset + pupilShiftX - pR * 0.28f, eyeY + pupilShiftY - pR * 0.28f))
            }
        }

        // Expressive animated brows for determined moods
        if (expression == BuddyExpression.DETERMINED) {
            val bw = (r * 0.11f).coerceAtLeast(1.5f)
            val browLift = talkPhase * r * 0.06f
            drawLine(ink, Offset(cx - eyeOffset - eyeR * 0.7f, eyeY - eyeR * 1.1f - browLift), Offset(cx - eyeOffset + eyeR * 0.55f, eyeY - eyeR * 0.7f), bw, StrokeCap.Round)
            drawLine(ink, Offset(cx + eyeOffset + eyeR * 0.7f, eyeY - eyeR * 1.1f - browLift), Offset(cx + eyeOffset - eyeR * 0.55f, eyeY - eyeR * 0.7f), bw, StrokeCap.Round)
        }

        // Animated moving / smiling / talking mouths!
        val mouthY = cy + r * 0.34f
        val mw = (r * 0.11f).coerceAtLeast(1.6f)
        when (expression) {
            BuddyExpression.EXCITED -> {
                val openAmt = 0.28f + 0.18f * talkPhase
                val smile = Path().apply {
                    moveTo(cx - r * 0.33f, mouthY - r * 0.04f)
                    quadraticTo(cx, mouthY + r * openAmt, cx + r * 0.33f, mouthY - r * 0.04f)
                    close()
                }
                drawPath(smile, color = ink)
                drawCircle(Color(0xFFFF88A8), radius = r * (0.09f + 0.03f * talkPhase), center = Offset(cx, mouthY + r * (openAmt * 0.38f)))
            }
            BuddyExpression.FOCUSED -> {
                val oH = r * (0.20f + 0.10f * talkPhase)
                drawOval(
                    color = ink,
                    topLeft = Offset(cx - r * 0.11f, mouthY - oH * 0.35f),
                    size = Size(r * 0.22f, oH)
                )
            }
            BuddyExpression.DETERMINED -> {
                val tilt = (talkPhase - 0.5f) * r * 0.08f
                drawLine(ink, Offset(cx - r * 0.22f, mouthY + r * 0.03f + tilt), Offset(cx + r * 0.22f, mouthY - r * 0.02f - tilt), mw, StrokeCap.Round)
            }
            else -> {
                val smileDepth = r * (0.20f + 0.12f * talkPhase)
                val smile = Path().apply {
                    moveTo(cx - r * 0.27f, mouthY - r * 0.02f)
                    quadraticTo(cx, mouthY + smileDepth, cx + r * 0.27f, mouthY - r * 0.02f)
                }
                drawPath(smile, color = ink, style = Stroke(mw, cap = StrokeCap.Round))
            }
        }
    }
}

/**
 * Cute puffy glowing lavender HEART buddy with eyes positioned cleanly ABOVE the bottom play button zone,
 * live blinking eyes, moving smile, rosy cheeks, waving little arms, and floating sparkles!
 */
@Composable
fun HeartBuddyIllustration(
    modifier: Modifier = Modifier,
    topColor: Color = WarmWhite,
    tintColor: Color = BuddyLavenderMid
) {
    val inf = rememberInfiniteTransition(label = "heartBuddy")
    val pulse by inf.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heartPulse"
    )
    val eyeX by inf.animateFloat(
        initialValue = -0.22f,
        targetValue = 0.22f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eyeLook"
    )
    val blinkCycle by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "heartBlink"
    )
    val wave by inf.animateFloat(
        initialValue = -26f,
        targetValue = 26f,
        animationSpec = infiniteRepeatable(
            animation = tween(820, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heartWave"
    )
    val spark by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "heartSpark"
    )
    val isBlinking = blinkCycle in 0.90f..0.96f

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val baseY = h * 0.99f
        val lobeR = minOf(w * 0.34f, h * 0.38f) * pulse

        // Twinkling little sparkles floating playfully around the heart lobes!
        val sp1Y = h * (0.24f - 0.14f * spark)
        drawSparkleStar(
            center = Offset(cx - lobeR * 1.18f, sp1Y),
            radius = lobeR * 0.14f * (0.6f + 0.4f * sin(spark * PI).toFloat()),
            color = WarmWhite,
            alpha = (sin(spark * PI).toFloat() * 0.95f).coerceIn(0f, 1f)
        )
        val spark2 = (spark + 0.5f) % 1f
        val sp2Y = h * (0.28f - 0.16f * spark2)
        drawMiniHeart(
            center = Offset(cx + lobeR * 1.16f, sp2Y),
            sizePx = lobeR * 0.22f,
            color = BuddyPinkGlow,
            alpha = (sin(spark2 * PI).toFloat() * 0.95f).coerceIn(0f, 1f)
        )

        // Cute waving cheer-up little arms!
        drawWavingArm(
            shoulder = Offset(cx - lobeR * 1.18f, baseY - lobeR * 1.15f),
            dirX = -1f,
            length = lobeR * 0.62f,
            waveAngleDeg = wave,
            strokeW = (lobeR * 0.11f).coerceAtLeast(3f),
            handColor = WarmWhite,
            outlineColor = CharcoalInk.copy(alpha = 0.85f)
        )
        drawWavingArm(
            shoulder = Offset(cx + lobeR * 1.18f, baseY - lobeR * 1.15f),
            dirX = 1f,
            length = lobeR * 0.62f,
            waveAngleDeg = -wave,
            strokeW = (lobeR * 0.11f).coerceAtLeast(3f),
            handColor = WarmWhite,
            outlineColor = CharcoalInk.copy(alpha = 0.85f)
        )

        // Soft glowing heart-lobe silhouette peeking from bottom
        val heartBrush = Brush.verticalGradient(
            colors = listOf(topColor, tintColor.copy(alpha = 0.92f), tintColor),
            startY = h * 0.08f,
            endY = h
        )
        drawCircle(heartBrush, radius = lobeR, center = Offset(cx - lobeR * 0.60f, baseY - lobeR * 1.46f))
        drawCircle(heartBrush, radius = lobeR, center = Offset(cx + lobeR * 0.60f, baseY - lobeR * 1.46f))
        drawRect(
            brush = heartBrush,
            topLeft = Offset(cx - lobeR * 1.60f, baseY - lobeR * 1.46f),
            size = Size(lobeR * 3.20f, lobeR * 1.56f)
        )

        // Cute rosy cheeks
        val eyeY = baseY - lobeR * 1.54f
        val gap = lobeR * 0.42f
        val eyeR = lobeR * 0.30f
        drawOval(
            color = Color(0xFFFF86B4).copy(alpha = 0.45f),
            topLeft = Offset(cx - gap - eyeR * 1.38f, eyeY + eyeR * 0.66f),
            size = Size(eyeR * 1.0f, eyeR * 0.56f)
        )
        drawOval(
            color = Color(0xFFFF86B4).copy(alpha = 0.45f),
            topLeft = Offset(cx + gap + eyeR * 0.38f, eyeY + eyeR * 0.66f),
            size = Size(eyeR * 1.0f, eyeR * 0.56f)
        )

        // Raised blinking googly eyes sitting cleanly ABOVE the Play button!
        if (isBlinking) {
            val lArc = Path().apply {
                moveTo(cx - gap - eyeR * 0.72f, eyeY)
                quadraticTo(cx - gap, eyeY + eyeR * 0.65f, cx - gap + eyeR * 0.72f, eyeY)
            }
            val rArc = Path().apply {
                moveTo(cx + gap - eyeR * 0.72f, eyeY)
                quadraticTo(cx + gap, eyeY + eyeR * 0.65f, cx + gap + eyeR * 0.72f, eyeY)
            }
            drawPath(lArc, color = CharcoalInk, style = Stroke(4.5f, cap = StrokeCap.Round))
            drawPath(rArc, color = CharcoalInk, style = Stroke(4.5f, cap = StrokeCap.Round))
        } else {
            drawOval(WarmWhite, Offset(cx - gap - eyeR, eyeY - eyeR * 1.15f), Size(eyeR * 2f, eyeR * 2.30f))
            drawOval(WarmWhite, Offset(cx + gap - eyeR, eyeY - eyeR * 1.15f), Size(eyeR * 2f, eyeR * 2.30f))
            val pR = eyeR * 0.54f
            val shift = eyeX * eyeR
            drawCircle(CharcoalInk, radius = pR, center = Offset(cx - gap + shift, eyeY + eyeR * 0.08f))
            drawCircle(CharcoalInk, radius = pR, center = Offset(cx + gap + shift, eyeY + eyeR * 0.08f))
            drawCircle(WarmWhite, radius = pR * 0.36f, center = Offset(cx - gap + shift - pR * 0.28f, eyeY - pR * 0.20f))
            drawCircle(WarmWhite, radius = pR * 0.36f, center = Offset(cx + gap + shift - pR * 0.28f, eyeY - pR * 0.20f))
        }

        // Animated smiling mouth positioned right between eyes & play button!
        val mouthWave = sin(blinkCycle * PI * 6.0).toFloat()
        val mouthY = eyeY + eyeR * 1.38f
        val smile = Path().apply {
            moveTo(cx - eyeR * 0.68f, mouthY)
            quadraticTo(cx, mouthY + eyeR * (0.58f + 0.24f * mouthWave), cx + eyeR * 0.68f, mouthY)
        }
        drawPath(smile, color = CharcoalInk, style = Stroke(width = (lobeR * 0.09f).coerceAtLeast(3f), cap = StrokeCap.Round))
    }
}

/**
 * Cheerful fluffy pink CLOUD buddy with lively CHEER-UP animations:
 * blinking eyes, rosy cheeks, animated happy cheer smile, waving little arms,
 * drifting baby mini-clouds, sparkles & tiny floating heart puffs!
 */
@Composable
fun CloudBuddyIllustration(
    modifier: Modifier = Modifier,
    glowColor: Color = BuddyPinkGlow,
    midColor: Color = BuddyPinkMid
) {
    val inf = rememberInfiniteTransition(label = "cloudBuddy")
    val floatY by inf.animateFloat(
        initialValue = -6f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cloudFloat"
    )
    val wave by inf.animateFloat(
        initialValue = -28f,
        targetValue = 28f,
        animationSpec = infiniteRepeatable(
            animation = tween(680, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cloudWave"
    )
    val blink by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3300, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cloudBlink"
    )
    val cheer by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cloudCheer"
    )
    val isBlinking = blink in 0.89f..0.95f

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val r = h * 0.34f
        val baseY = h * 0.64f + floatY

        // Mini cheering satellite puff cloud drifting happily on the left!
        val miniX = w * 0.14f + sin(cheer * PI * 2.0).toFloat() * 5f
        val miniY = h * (0.28f - 0.08f * sin(cheer * PI).toFloat())
        val mr = h * 0.10f
        drawCircle(WarmWhite.copy(alpha = 0.88f), mr, Offset(miniX - mr * 0.65f, miniY))
        drawCircle(WarmWhite.copy(alpha = 0.92f), mr * 1.18f, Offset(miniX, miniY - mr * 0.35f))
        drawCircle(WarmWhite.copy(alpha = 0.88f), mr * 0.90f, Offset(miniX + mr * 0.72f, miniY))
        // Tiny eyes on the little cloud too!
        drawCircle(CharcoalInk, mr * 0.22f, Offset(miniX - mr * 0.28f, miniY - mr * 0.15f))
        drawCircle(CharcoalInk, mr * 0.22f, Offset(miniX + mr * 0.28f, miniY - mr * 0.15f))

        // Twinkling cheer-up stars & tiny floating heart puff
        drawSparkleStar(
            center = Offset(w * 0.30f, h * (0.18f - 0.08f * cheer)),
            radius = h * 0.07f * (0.5f + 0.5f * sin(cheer * PI).toFloat()),
            color = WarmWhite,
            alpha = sin(cheer * PI).toFloat().coerceIn(0.2f, 1f)
        )
        val c2 = (cheer + 0.5f) % 1f
        drawMiniHeart(
            center = Offset(w * 0.88f, h * (0.24f - 0.14f * c2)),
            sizePx = h * 0.12f,
            color = WarmWhite,
            alpha = sin(c2 * PI).toFloat().coerceIn(0f, 1f)
        )

        // Cute waving cheer-up arm waving to the user!
        drawWavingArm(
            shoulder = Offset(w * 0.26f, baseY + r * 0.08f),
            dirX = -1f,
            length = r * 0.78f,
            waveAngleDeg = wave,
            strokeW = (r * 0.12f).coerceAtLeast(3f),
            handColor = WarmWhite,
            outlineColor = CharcoalInk.copy(alpha = 0.80f)
        )
        drawWavingArm(
            shoulder = Offset(w * 0.90f, baseY + r * 0.04f),
            dirX = 1f,
            length = r * 0.62f,
            waveAngleDeg = -wave,
            strokeW = (r * 0.12f).coerceAtLeast(3f),
            handColor = WarmWhite,
            outlineColor = CharcoalInk.copy(alpha = 0.80f)
        )

        val brush = Brush.verticalGradient(
            colors = listOf(WarmWhite, glowColor, midColor),
            startY = 0f,
            endY = h
        )
        drawCircle(brush, radius = r * 0.94f, center = Offset(w * 0.34f, baseY + r * 0.05f))
        drawCircle(brush, radius = r * 1.22f, center = Offset(w * 0.60f, baseY - r * 0.22f))
        drawCircle(brush, radius = r * 0.96f, center = Offset(w * 0.86f, baseY + r * 0.05f))
        drawCircle(brush, radius = r * 0.88f, center = Offset(w * 0.48f, baseY + r * 0.46f))
        drawCircle(brush, radius = r * 0.88f, center = Offset(w * 0.78f, baseY + r * 0.46f))

        // Rosy blushing cheeks
        val eyeY = baseY - r * 0.08f
        val eyeR = r * 0.28f
        drawOval(
            color = BuddyPinkTop.copy(alpha = 0.40f),
            topLeft = Offset(w * 0.34f, eyeY + eyeR * 0.78f),
            size = Size(eyeR * 1.15f, eyeR * 0.62f)
        )
        drawOval(
            color = BuddyPinkTop.copy(alpha = 0.40f),
            topLeft = Offset(w * 0.72f, eyeY + eyeR * 0.78f),
            size = Size(eyeR * 1.15f, eyeR * 0.62f)
        )

        // Blinking joyful eyes
        if (isBlinking) {
            val lArc = Path().apply {
                moveTo(w * 0.46f - eyeR * 0.75f, eyeY)
                quadraticTo(w * 0.46f, eyeY + eyeR * 0.55f, w * 0.46f + eyeR * 0.75f, eyeY)
            }
            val rArc = Path().apply {
                moveTo(w * 0.69f - eyeR * 0.75f, eyeY)
                quadraticTo(w * 0.69f, eyeY + eyeR * 0.55f, w * 0.69f + eyeR * 0.75f, eyeY)
            }
            drawPath(lArc, color = CharcoalInk, style = Stroke(3.6f, cap = StrokeCap.Round))
            drawPath(rArc, color = CharcoalInk, style = Stroke(3.6f, cap = StrokeCap.Round))
        } else {
            val lookX = sin(cheer * PI * 2.0).toFloat() * eyeR * 0.24f
            drawOval(WarmWhite, Offset(w * 0.46f - eyeR, eyeY - eyeR * 1.18f), Size(eyeR * 2f, eyeR * 2.36f))
            drawOval(WarmWhite, Offset(w * 0.69f - eyeR, eyeY - eyeR * 1.18f), Size(eyeR * 2f, eyeR * 2.36f))
            drawCircle(CharcoalInk, radius = eyeR * 0.55f, center = Offset(w * 0.46f + lookX, eyeY + eyeR * 0.08f))
            drawCircle(CharcoalInk, radius = eyeR * 0.55f, center = Offset(w * 0.69f + lookX, eyeY + eyeR * 0.08f))
            drawCircle(WarmWhite, radius = eyeR * 0.20f, center = Offset(w * 0.46f + lookX - eyeR * 0.16f, eyeY - eyeR * 0.14f))
            drawCircle(WarmWhite, radius = eyeR * 0.20f, center = Offset(w * 0.69f + lookX - eyeR * 0.16f, eyeY - eyeR * 0.14f))
        }

        // Animated opening/closing cheerful mouth!
        val mouthOpen = 0.35f + 0.30f * sin(cheer * PI * 2.0).toFloat()
        val mCx = w * 0.575f
        val mY = eyeY + eyeR * 1.12f
        val smile = Path().apply {
            moveTo(mCx - eyeR * 0.85f, mY)
            quadraticTo(mCx, mY + eyeR * (0.95f + mouthOpen), mCx + eyeR * 0.85f, mY)
            close()
        }
        drawPath(smile, color = CharcoalInk)
        drawCircle(BuddyPinkTop, radius = eyeR * 0.28f, center = Offset(mCx, mY + eyeR * 0.44f))
    }
}

/**
 * Giant glowing warm tangerine ARCH/DOME buddy with blinking googly eyes, animated smile mouth,
 * rosy cheeks, waving side arms & radial dial ticks!
 */
@Composable
fun ArchBuddyHero(
    progress: Float = 0.65f,
    topColor: Color = BuddyOrangeTop,
    midColor: Color = BuddyOrangeMid,
    glowColor: Color = BuddyOrangeGlow,
    excited: Boolean = false,
    showTicks: Boolean = true,
    modifier: Modifier = Modifier
) {
    val inf = rememberInfiniteTransition(label = "archBuddy")
    val breath by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (excited) 850 else 2100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "archBreath"
    )
    val look by inf.animateFloat(
        initialValue = -0.28f,
        targetValue = 0.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(2900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "archLook"
    )
    val blink by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "archBlink"
    )
    val wave by inf.animateFloat(
        initialValue = -24f,
        targetValue = 24f,
        animationSpec = infiniteRepeatable(
            animation = tween(640, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "archWave"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val domeR = minOf(w * 0.38f, h * 0.66f) * (1f + breath * 0.03f)
        val baseY = h * 0.98f

        if (showTicks) {
            val tickOuterR = domeR * 1.24f
            val tickInnerR = domeR * 1.11f
            val tickCenterY = baseY - domeR * 0.16f
            val totalTicks = 36
            for (i in 0..totalTicks) {
                val deg = 180f + (i.toFloat() / totalTicks) * 180f
                val rad = deg * (PI / 180.0).toFloat()
                val sx = cx + cos(rad) * tickInnerR
                val sy = tickCenterY + sin(rad) * tickInnerR
                val ex = cx + cos(rad) * tickOuterR
                val ey = tickCenterY + sin(rad) * tickOuterR
                drawLine(
                    color = WarmWhite.copy(alpha = if (i % 6 == 0) 0.65f else 0.22f),
                    start = Offset(sx, sy),
                    end = Offset(ex, ey),
                    strokeWidth = if (i % 6 == 0) 2.5.dp.toPx() else 1.4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            val sweep = progress.coerceIn(0f, 1f) * 180f
            val arcR = domeR * 1.32f
            drawArc(
                color = topColor,
                startAngle = 180f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(cx - arcR, tickCenterY - arcR),
                size = Size(arcR * 2f, arcR * 2f),
                style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
            )
            val endRad = (180f + sweep) * (PI / 180.0).toFloat()
            val knobPos = Offset(cx + cos(endRad) * arcR, tickCenterY + sin(endRad) * arcR)
            drawCircle(WarmWhite, radius = 5.5.dp.toPx(), center = knobPos)
        }

        if (excited) {
            drawWavingArm(
                shoulder = Offset(cx - domeR * 0.88f, baseY - domeR * 0.48f),
                dirX = -1f,
                length = domeR * 0.56f,
                waveAngleDeg = wave,
                strokeW = (domeR * 0.09f).coerceAtLeast(3f),
                handColor = glowColor
            )
            drawWavingArm(
                shoulder = Offset(cx + domeR * 0.88f, baseY - domeR * 0.48f),
                dirX = 1f,
                length = domeR * 0.56f,
                waveAngleDeg = -wave,
                strokeW = (domeR * 0.09f).coerceAtLeast(3f),
                handColor = glowColor
            )
        }

        // Giant glowing dome buddy body
        val domeBrush = Brush.verticalGradient(
            colors = listOf(glowColor, midColor, topColor),
            startY = baseY - domeR * 1.35f,
            endY = baseY
        )
        drawRoundRect(
            brush = domeBrush,
            topLeft = Offset(cx - domeR, baseY - domeR * 1.18f),
            size = Size(domeR * 2f, domeR * 2.1f),
            cornerRadius = CornerRadius(domeR, domeR)
        )

        val eyeY = baseY - domeR * 0.58f - breath * 3.5f
        val eyeW = domeR * 0.42f
        val eyeH = domeR * 0.54f
        val gap = domeR * 0.27f

        // Rosy cheeks
        drawOval(
            color = BuddyPinkTop.copy(alpha = 0.34f),
            topLeft = Offset(cx - domeR * 0.68f, eyeY + eyeH * 0.40f),
            size = Size(domeR * 0.30f, domeR * 0.16f)
        )
        drawOval(
            color = BuddyPinkTop.copy(alpha = 0.34f),
            topLeft = Offset(cx + domeR * 0.38f, eyeY + eyeH * 0.40f),
            size = Size(domeR * 0.30f, domeR * 0.16f)
        )

        if (blink > 0.92f) {
            drawLine(CharcoalInk, Offset(cx - gap - eyeW * 0.35f, eyeY), Offset(cx - gap + eyeW * 0.35f, eyeY), 4.dp.toPx(), StrokeCap.Round)
            drawLine(CharcoalInk, Offset(cx + gap - eyeW * 0.35f, eyeY), Offset(cx + gap + eyeW * 0.35f, eyeY), 4.dp.toPx(), StrokeCap.Round)
        } else {
            drawOval(WarmWhite, Offset(cx - gap - eyeW / 2f, eyeY - eyeH / 2f), Size(eyeW, eyeH))
            drawOval(WarmWhite, Offset(cx + gap - eyeW / 2f, eyeY - eyeH / 2f), Size(eyeRAdjusted(eyeW), eyeH))
            val pR = eyeW * 0.30f
            val px = look * eyeW * 0.30f
            val py = if (excited) -eyeH * 0.08f else 0f
            drawCircle(CharcoalInk, radius = pR, center = Offset(cx - gap + px, eyeY + py))
            drawCircle(CharcoalInk, radius = pR, center = Offset(cx + gap + px, eyeY + py))
            drawCircle(WarmWhite, radius = pR * 0.34f, center = Offset(cx - gap + px - pR * 0.26f, eyeY + py - pR * 0.26f))
            drawCircle(WarmWhite, radius = pR * 0.34f, center = Offset(cx + gap + px - pR * 0.26f, eyeY + py - pR * 0.26f))
        }

        // Animated smiling cheer mouth!
        val mouthY = eyeY + eyeH * 0.60f
        if (excited) {
            val open = domeR * (0.20f + 0.08f * breath)
            val mPath = Path().apply {
                moveTo(cx - domeR * 0.28f, mouthY - open * 0.1f)
                quadraticTo(cx, mouthY + open, cx + domeR * 0.28f, mouthY - open * 0.1f)
                close()
            }
            drawPath(mPath, color = CharcoalInk)
            drawCircle(BuddyPinkMid, radius = domeR * 0.09f, center = Offset(cx, mouthY + open * 0.42f))
        } else {
            val mPath = Path().apply {
                moveTo(cx - domeR * 0.22f, mouthY)
                quadraticTo(cx, mouthY + domeR * (0.14f + 0.06f * breath), cx + domeR * 0.22f, mouthY)
            }
            drawPath(mPath, color = CharcoalInk, style = Stroke(width = (domeR * 0.07f).coerceAtLeast(2.5f), cap = StrokeCap.Round))
        }
    }
}

private fun eyeRAdjusted(w: Float): Float = w

/**
 * 100% live 60fps Animated Onboarding Blob Crew Canvas!
 * Six joyful characters with blinking eyes, winking, heart eyes, moving/laughing mouths,
 * swaying doodle hair curls, waving arms, hopping motion lines, swirling ribbons, and bouncing 'Let's move!' speech bubble!
 */
@Composable
fun AnimatedBlobCrewHero(modifier: Modifier = Modifier) {
    val inf = rememberInfiniteTransition(label = "blobCrew")
    val t by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "crewPhase"
    )
    val fast by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(920, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "crewFast"
    )

    Box(modifier = modifier.background(Color(0xFFEBF6FF))) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val ink = Color(0xFF141418)
            val strokeThin = (w * 0.0085f).coerceAtLeast(2.4f)

            // 1. Gently swaying black doodle swirl ribbons connecting the crew
            val sway = sin(t) * w * 0.015f
            val topRibbon = Path().apply {
                moveTo(w * 0.26f, h * 0.28f)
                cubicTo(w * 0.42f, h * 0.16f + sway, w * 0.56f, h * 0.36f - sway, w * 0.72f, h * 0.23f)
            }
            drawPath(topRibbon, color = ink, style = Stroke(strokeThin, cap = StrokeCap.Round))

            val leftRibbon = Path().apply {
                moveTo(w * 0.09f, h * 0.42f)
                cubicTo(w * 0.05f - sway * 0.6f, h * 0.52f, w * 0.18f, h * 0.50f, w * 0.12f, h * 0.64f)
            }
            drawPath(leftRibbon, color = ink, style = Stroke(strokeThin, cap = StrokeCap.Round))

            val rightRibbon = Path().apply {
                moveTo(w * 0.90f, h * 0.38f)
                cubicTo(w * 0.96f + sway * 0.6f, h * 0.50f, w * 0.80f, h * 0.49f, w * 0.87f, h * 0.64f)
            }
            drawPath(rightRibbon, color = ink, style = Stroke(strokeThin, cap = StrokeCap.Round))

            val botRibbon = Path().apply {
                moveTo(w * 0.32f, h * 0.76f)
                cubicTo(w * 0.46f, h * 0.63f + sway, w * 0.56f, h * 0.82f - sway, w * 0.70f, h * 0.70f)
            }
            drawPath(botRibbon, color = ink, style = Stroke(strokeThin, cap = StrokeCap.Round))

            // 2. TOP-LEFT: Lime Wink Buddy (winks, bounces, sways curly hair & waves!)
            val limeR = w * 0.22f
            val limeCenter = Offset(w * 0.13f, h * 0.26f + sin(t) * h * 0.018f)
            val limeBlink = sin(t * 2.0) > 0.88
            drawWavingArm(
                shoulder = Offset(limeCenter.x + limeR * 0.82f, limeCenter.y + limeR * 0.16f),
                dirX = 1f,
                length = limeR * 0.55f,
                waveAngleDeg = -28f + fast * 56f,
                strokeW = strokeThin * 1.4f,
                handColor = Color(0xFFBDF268),
                outlineColor = ink
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFD9FF8C), Color(0xFF9BE64B)),
                    center = Offset(limeCenter.x - limeR * 0.28f, limeCenter.y - limeR * 0.28f),
                    radius = limeR * 1.4f
                ),
                radius = limeR,
                center = limeCenter
            )
            // Swaying curly doodle hair
            val lh = sin(t * 1.5f) * limeR * 0.08f
            val limeHair = Path().apply {
                moveTo(limeCenter.x - limeR * 0.52f, limeCenter.y - limeR * 0.72f)
                quadraticTo(limeCenter.x - limeR * 0.1f + lh, limeCenter.y - limeR * 1.12f, limeCenter.x + limeR * 0.24f, limeCenter.y - limeR * 0.72f)
                quadraticTo(limeCenter.x + limeR * 0.62f + lh, limeCenter.y - limeR * 0.42f, limeCenter.x + limeR * 0.88f, limeCenter.y - limeR * 0.84f)
            }
            drawPath(limeHair, color = ink, style = Stroke(strokeThin * 1.4f, cap = StrokeCap.Round))
            // Left dot eye + right playful winking eye
            if (limeBlink) {
                drawLine(ink, Offset(limeCenter.x - limeR * 0.28f, limeCenter.y - limeR * 0.04f), Offset(limeCenter.x - limeR * 0.04f, limeCenter.y - limeR * 0.04f), strokeThin * 1.4f, StrokeCap.Round)
            } else {
                drawCircle(ink, limeR * 0.09f, Offset(limeCenter.x - limeR * 0.16f, limeCenter.y - limeR * 0.06f))
            }
            val winkP = Path().apply {
                moveTo(limeCenter.x + limeR * 0.18f, limeCenter.y - limeR * 0.18f)
                lineTo(limeCenter.x + limeR * 0.02f, limeCenter.y - limeR * 0.04f)
                lineTo(limeCenter.x + limeR * 0.22f, limeCenter.y + limeR * 0.06f)
            }
            drawPath(winkP, color = ink, style = Stroke(strokeThin * 1.35f, cap = StrokeCap.Round))
            val limeSmile = Path().apply {
                moveTo(limeCenter.x - limeR * 0.30f, limeCenter.y + limeR * 0.22f)
                quadraticTo(limeCenter.x, limeCenter.y + limeR * (0.48f + 0.14f * fast), limeCenter.x + limeR * 0.30f, limeCenter.y + limeR * 0.18f)
            }
            drawPath(limeSmile, color = ink, style = Stroke(strokeThin * 1.4f, cap = StrokeCap.Round))

            // 3. TOP-CENTER: Cute Pink Floating Pill-Eyes Buddy (blinks & floats!)
            val pinkR = w * 0.088f
            val pinkCenter = Offset(w * 0.50f + sin(t * 0.9f) * w * 0.015f, h * 0.14f + cos(t * 1.4f) * h * 0.022f)
            val pinkBlink = sin(t * 2.5 + 1.0) > 0.86
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFCBE4), Color(0xFFFF8CC3)),
                    center = Offset(pinkCenter.x - pinkR * 0.2f, pinkCenter.y - pinkR * 0.25f),
                    radius = pinkR * 1.4f
                ),
                radius = pinkR,
                center = pinkCenter
            )
            if (pinkBlink) {
                drawLine(ink, Offset(pinkCenter.x - pinkR * 0.34f, pinkCenter.y), Offset(pinkCenter.x - pinkR * 0.08f, pinkCenter.y), strokeThin * 1.1f, StrokeCap.Round)
                drawLine(ink, Offset(pinkCenter.x + pinkR * 0.08f, pinkCenter.y), Offset(pinkCenter.x + pinkR * 0.34f, pinkCenter.y), strokeThin * 1.1f, StrokeCap.Round)
            } else {
                drawRoundRect(WarmWhite, Offset(pinkCenter.x - pinkR * 0.34f, pinkCenter.y - pinkR * 0.30f), Size(pinkR * 0.28f, pinkR * 0.56f), CornerRadius(pinkR, pinkR))
                drawRoundRect(WarmWhite, Offset(pinkCenter.x + pinkR * 0.06f, pinkCenter.y - pinkR * 0.30f), Size(pinkR * 0.28f, pinkR * 0.56f), CornerRadius(pinkR, pinkR))
                drawRoundRect(ink, Offset(pinkCenter.x - pinkR * 0.25f, pinkCenter.y - pinkR * 0.20f), Size(pinkR * 0.12f, pinkR * 0.34f), CornerRadius(pinkR, pinkR))
                drawRoundRect(ink, Offset(pinkCenter.x + pinkR * 0.14f, pinkCenter.y - pinkR * 0.20f), Size(pinkR * 0.12f, pinkR * 0.34f), CornerRadius(pinkR, pinkR))
            }

            // 4. TOP-RIGHT: Coral Laughing Buddy (squints happily, moving laugh mouth & curly hair!)
            val coralR = w * 0.21f
            val coralCenter = Offset(w * 0.87f, h * 0.24f + cos(t) * h * 0.02f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFB2A8), Color(0xFFFF6D6D)),
                    center = Offset(coralCenter.x - coralR * 0.28f, coralCenter.y - coralR * 0.28f),
                    radius = coralR * 1.45f
                ),
                radius = coralR,
                center = coralCenter
            )
            // Loop-de-loop hair curls
            val ch = cos(t * 1.6f) * coralR * 0.07f
            drawCircle(ink, coralR * 0.20f, Offset(coralCenter.x - coralR * 0.42f + ch, coralCenter.y - coralR * 0.82f), style = Stroke(strokeThin * 1.15f))
            drawCircle(ink, coralR * 0.22f, Offset(coralCenter.x - coralR * 0.04f, coralCenter.y - coralR * 0.96f + ch), style = Stroke(strokeThin * 1.15f))
            drawCircle(ink, coralR * 0.18f, Offset(coralCenter.x + coralR * 0.30f - ch, coralCenter.y - coralR * 0.84f), style = Stroke(strokeThin * 1.15f))
            // Happy squinting arcs
            val lc = Path().apply {
                moveTo(coralCenter.x - coralR * 0.44f, coralCenter.y - coralR * 0.02f)
                quadraticTo(coralCenter.x - coralR * 0.26f, coralCenter.y - coralR * 0.26f, coralCenter.x - coralR * 0.08f, coralCenter.y - coralR * 0.02f)
            }
            val rc = Path().apply {
                moveTo(coralCenter.x + coralR * 0.06f, coralCenter.y - coralR * 0.04f)
                quadraticTo(coralCenter.x + coralR * 0.24f, coralCenter.y - coralR * 0.28f, coralCenter.x + coralR * 0.42f, coralCenter.y - coralR * 0.04f)
            }
            drawPath(lc, color = ink, style = Stroke(strokeThin * 1.45f, cap = StrokeCap.Round))
            drawPath(rc, color = ink, style = Stroke(strokeThin * 1.45f, cap = StrokeCap.Round))
            // Animated opening/closing laugh mouth!
            val laughOpen = coralR * (0.28f + 0.14f * fast)
            val laugh = Path().apply {
                moveTo(coralCenter.x - coralR * 0.34f, coralCenter.y + coralR * 0.12f)
                quadraticTo(coralCenter.x + coralR * 0.02f, coralCenter.y + coralR * 0.12f + laughOpen * 1.55f, coralCenter.x + coralR * 0.36f, coralCenter.y + coralR * 0.08f)
                close()
            }
            drawPath(laugh, color = ink)
            drawCircle(Color(0xFFFF88A8), coralR * 0.13f, Offset(coralCenter.x + coralR * 0.02f, coralCenter.y + coralR * 0.12f + laughOpen * 0.72f))

            // 5. BOTTOM-LEFT: Sky-Blue Googly Buddy (roving pupils, animated eyebrows & waving arm!)
            val skyR = w * 0.23f
            val skyCenter = Offset(w * 0.13f, h * 0.80f + sin(t + 1.1f) * h * 0.02f)
            val skyBlink = sin(t * 2.0 + 2.2) > 0.89
            drawWavingArm(
                shoulder = Offset(skyCenter.x + skyR * 0.86f, skyCenter.y - skyR * 0.12f),
                dirX = 1f,
                length = skyR * 0.48f,
                waveAngleDeg = 22f - fast * 48f,
                strokeW = strokeThin * 1.35f,
                handColor = Color(0xFF8FD0FF),
                outlineColor = ink
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFC2E6FF), Color(0xFF5FB4FF)),
                    center = Offset(skyCenter.x - skyR * 0.25f, skyCenter.y - skyR * 0.28f),
                    radius = skyR * 1.45f
                ),
                radius = skyR,
                center = skyCenter
            )
            // Bouncing expressive eyebrows
            val browBounce = fast * skyR * 0.08f
            drawLine(ink, Offset(skyCenter.x - skyR * 0.26f, skyCenter.y - skyR * 0.56f - browBounce), Offset(skyCenter.x + skyR * 0.06f, skyCenter.y - skyR * 0.62f - browBounce), strokeThin * 1.9f, StrokeCap.Round)
            drawLine(ink, Offset(skyCenter.x + skyR * 0.20f, skyCenter.y - skyR * 0.58f - browBounce), Offset(skyCenter.x + skyR * 0.54f, skyCenter.y - skyR * 0.44f - browBounce), strokeThin * 1.9f, StrokeCap.Round)
            if (skyBlink) {
                drawLine(ink, Offset(skyCenter.x - skyR * 0.26f, skyCenter.y - skyR * 0.16f), Offset(skyCenter.x + skyR * 0.10f, skyCenter.y - skyR * 0.16f), strokeThin * 1.5f, StrokeCap.Round)
                drawLine(ink, Offset(skyCenter.x + skyR * 0.20f, skyCenter.y - skyR * 0.16f), Offset(skyCenter.x + skyR * 0.56f, skyCenter.y - skyR * 0.16f), strokeThin * 1.5f, StrokeCap.Round)
            } else {
                val pShiftX = cos(t) * skyR * 0.07f
                val pShiftY = sin(t * 2f) * skyR * 0.05f
                drawCircle(WarmWhite, skyR * 0.22f, Offset(skyCenter.x - skyR * 0.06f, skyCenter.y - skyR * 0.14f))
                drawCircle(WarmWhite, skyR * 0.22f, Offset(skyCenter.x + skyR * 0.36f, skyCenter.y - skyR * 0.16f))
                drawCircle(ink, skyR * 0.105f, Offset(skyCenter.x - skyR * 0.04f + pShiftX, skyCenter.y - skyR * 0.14f + pShiftY))
                drawCircle(ink, skyR * 0.105f, Offset(skyCenter.x + skyR * 0.38f + pShiftX, skyCenter.y - skyR * 0.16f + pShiftY))
                drawCircle(WarmWhite, skyR * 0.035f, Offset(skyCenter.x - skyR * 0.07f + pShiftX, skyCenter.y - skyR * 0.18f + pShiftY))
                drawCircle(WarmWhite, skyR * 0.035f, Offset(skyCenter.x + skyR * 0.35f + pShiftX, skyCenter.y - skyR * 0.20f + pShiftY))
            }
            val skySmile = Path().apply {
                moveTo(skyCenter.x - skyR * 0.32f, skyCenter.y + skyR * 0.16f)
                quadraticTo(skyCenter.x + skyR * 0.06f, skyCenter.y + skyR * (0.50f + 0.10f * fast), skyCenter.x + skyR * 0.44f, skyCenter.y + skyR * 0.22f)
            }
            drawPath(skySmile, color = ink, style = Stroke(strokeThin * 1.5f, cap = StrokeCap.Round))

            // 6. BOTTOM-CENTER: Hopping Peach Surprised Buddy (motion wave lines + pulsing 'O' mouth!)
            val peachR = w * 0.095f
            val hop = kotlin.math.abs(sin(t * 2.0f)) * h * 0.042f
            val peachCenter = Offset(w * 0.50f, h * 0.85f - hop)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFD8BA), Color(0xFFFF9B66)),
                    center = Offset(peachCenter.x - peachR * 0.2f, peachCenter.y - peachR * 0.25f),
                    radius = peachR * 1.45f
                ),
                radius = peachR,
                center = peachCenter
            )
            // Little bouncing motion waves beside peach buddy
            val mwAlpha = (0.4f + 0.6f * fast).coerceIn(0f, 1f)
            drawArc(
                color = ink.copy(alpha = mwAlpha),
                startAngle = 140f,
                sweepAngle = 45f,
                useCenter = false,
                topLeft = Offset(peachCenter.x - peachR * 1.45f, peachCenter.y - peachR * 0.6f),
                size = Size(peachR * 2.9f, peachR * 1.9f),
                style = Stroke(strokeThin * 0.9f, cap = StrokeCap.Round)
            )
            drawArc(
                color = ink.copy(alpha = mwAlpha),
                startAngle = -5f,
                sweepAngle = 45f,
                useCenter = false,
                topLeft = Offset(peachCenter.x - peachR * 1.45f, peachCenter.y - peachR * 0.6f),
                size = Size(peachR * 2.9f, peachR * 1.9f),
                style = Stroke(strokeThin * 0.9f, cap = StrokeCap.Round)
            )
            drawCircle(ink, peachR * 0.11f, Offset(peachCenter.x - peachR * 0.26f, peachCenter.y - peachR * 0.22f))
            drawCircle(ink, peachR * 0.11f, Offset(peachCenter.x + peachR * 0.24f, peachCenter.y - peachR * 0.16f))
            val oScale = 0.85f + 0.35f * fast
            drawOval(
                color = ink,
                topLeft = Offset(peachCenter.x - peachR * 0.14f * oScale, peachCenter.y + peachR * 0.10f),
                size = Size(peachR * 0.28f * oScale, peachR * 0.34f * oScale)
            )

            // 7. BOTTOM-RIGHT: Golden Yellow Heart-Eyes Buddy (pulsing heart eyes & swaying bangs!)
            val yelR = w * 0.22f
            val yelCenter = Offset(w * 0.87f, h * 0.80f + cos(t + 0.7f) * h * 0.02f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFF2A6), Color(0xFFFFCC33)),
                    center = Offset(yelCenter.x - yelR * 0.26f, yelCenter.y - yelR * 0.26f),
                    radius = yelR * 1.45f
                ),
                radius = yelR,
                center = yelCenter
            )
            // Swaying wispy bangs
            val yh = sin(t * 1.8f) * yelR * 0.06f
            listOf(-0.34f, -0.10f, 0.14f).forEachIndexed { idx, xOff ->
                val bang = Path().apply {
                    moveTo(yelCenter.x + yelR * xOff, yelCenter.y - yelR * 0.78f)
                    quadraticTo(
                        yelCenter.x + yelR * (xOff - 0.10f) + yh,
                        yelCenter.y - yelR * 0.42f,
                        yelCenter.x + yelR * (xOff - 0.20f) + yh,
                        yelCenter.y - yelR * (0.28f + idx * 0.04f)
                    )
                }
                drawPath(bang, color = ink, style = Stroke(strokeThin * 1.25f, cap = StrokeCap.Round))
            }
            // Pulsing heart eyes!
            val heartPulse = 0.88f + 0.22f * fast
            drawMiniHeart(
                center = Offset(yelCenter.x - yelR * 0.34f, yelCenter.y - yelR * 0.06f),
                sizePx = yelR * 0.38f * heartPulse,
                color = ink
            )
            drawMiniHeart(
                center = Offset(yelCenter.x + yelR * 0.18f, yelCenter.y - yelR * 0.10f),
                sizePx = yelR * 0.38f * heartPulse,
                color = ink
            )
            val yelSmile = Path().apply {
                moveTo(yelCenter.x - yelR * 0.34f, yelCenter.y + yelR * 0.24f)
                quadraticTo(yelCenter.x - yelR * 0.04f, yelCenter.y + yelR * (0.50f + 0.10f * fast), yelCenter.x + yelR * 0.24f, yelCenter.y + yelR * 0.22f)
            }
            drawPath(yelSmile, color = ink, style = Stroke(strokeThin * 1.45f, cap = StrokeCap.Round))

            // 8. Animated sparkles twinkling around the crew
            drawSparkleStar(Offset(w * 0.34f, h * 0.46f), w * 0.025f * (0.6f + 0.5f * fast), BuddyPinkTop, 0.85f)
            drawSparkleStar(Offset(w * 0.68f, h * 0.44f), w * 0.022f * (1.1f - 0.45f * fast), BuddyOrangeTop, 0.85f)
            drawSparkleStar(Offset(w * 0.62f, h * 0.72f), w * 0.020f * (0.6f + 0.5f * fast), BuddyLavenderTop, 0.80f)
        }

        // Bouncing glossy black 'Let's move!' speech bubble right in the heart of the crew!
        val bubbleScale by inf.animateFloat(
            initialValue = 0.96f,
            targetValue = 1.04f,
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bubbleScale"
        )
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .scale(bubbleScale)
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF2B2B32), Color(0xFF0E0E12))
                    )
                )
                .padding(horizontal = 26.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Let's move!",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = PlayfulDisplayFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp
                ),
                color = WarmWhite
            )
        }
    }
}

/**
 * Friendly animated buddy avatar wrapper keeping existing CartoonRunnerMascot signature working everywhere.
 */
@Composable
fun CartoonRunnerMascot(
    mood: MascotMood = MascotMood.RUNNING,
    sizeDp: Dp = 46.dp,
    modifier: Modifier = Modifier
) {
    val (top, bottom, expr) = when (mood) {
        MascotMood.CHEERING -> Triple(BuddyPinkTop, BuddyPinkMid, BuddyExpression.EXCITED)
        MascotMood.HYDRATING -> Triple(BuddySkyTop, BuddySkyLight, BuddyExpression.CHILL)
        MascotMood.LIFTING -> Triple(BuddyOrangeTop, BuddyOrangeMid, BuddyExpression.DETERMINED)
        MascotMood.RUNNING -> Triple(BuddyMintTop, BuddyMintLight, BuddyExpression.HAPPY)
    }
    RoundBuddyFace(
        topColor = top,
        bottomColor = bottom,
        expression = expr,
        sizeDp = sizeDp,
        showHair = mood == MascotMood.CHEERING || mood == MascotMood.RUNNING,
        showWave = mood == MascotMood.CHEERING,
        modifier = modifier
    )
}

/**
 * Lush rounded plush card matching the warm dark bento aesthetic (no harsh wireframe outlines!).
 */
@Composable
fun Chunky3DCard(
    modifier: Modifier = Modifier,
    surfaceColor: Color = CharcoalSurface,
    @Suppress("UNUSED_PARAMETER") bevelColor: Color = Color.Transparent,
    borderColor: Color = Color.Transparent,
    @Suppress("UNUSED_PARAMETER") bevelDepth: Dp = 0.dp,
    cornerRadius: Dp = 24.dp,
    padding: Dp = 16.dp,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(surfaceColor)
            .then(
                if (borderColor != Color.Transparent && borderColor != CharcoalInk) {
                    Modifier.border(1.dp, borderColor, shape)
                } else {
                    Modifier
                }
            )
            .padding(padding)
    ) {
        content()
    }
}

/**
 * Soft glowing gradient Bento card container for vibrant character tiles.
 */
@Composable
fun GradientBuddyCard(
    brush: Brush,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    padding: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(brush)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(padding)
    ) {
        content()
    }
}

/**
 * Plush bouncy full-pill CTA button with soft spring scale feedback.
 */
@Composable
fun Bouncy3DButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = WarmWhite,
    @Suppress("UNUSED_PARAMETER") bevelColor: Color = Color.Transparent,
    contentColor: Color? = null,
    icon: ImageVector? = null,
    height: Dp = 50.dp,
    enabled: Boolean = true,
    outlined: Boolean = false
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 600f),
        label = "bouncyPillScale"
    )

    val fill = when {
        !enabled -> CharcoalHairline
        outlined -> CharcoalSurface
        else -> containerColor
    }
    val autoInk = if (fill.luminance() > 0.45f) CharcoalInk else WarmWhite
    val fgColor = if (enabled) (contentColor ?: autoInk) else MutedMist

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .scale(scale)
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(fill)
            .then(
                if (outlined && enabled) Modifier.border(1.5.dp, CharcoalHairline, RoundedCornerShape(50))
                else Modifier
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = fgColor, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = CozySansFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = fgColor,
                maxLines = 1
            )
        }
    }
}

/**
 * Cute circular soft icon badge.
 */
@Composable
fun Chunky3DIconBadge(
    icon: ImageVector,
    backgroundColor: Color,
    @Suppress("UNUSED_PARAMETER") bevelColor: Color = Color.Transparent,
    tint: Color? = null,
    sizeDp: Dp = 42.dp,
    modifier: Modifier = Modifier
) {
    val autoTint = tint ?: if (backgroundColor.luminance() > 0.45f) CharcoalInk else WarmWhite
    Box(
        modifier = modifier
            .size(sizeDp)
            .clip(CircleShape)
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = autoTint,
            modifier = Modifier.size(sizeDp * 0.50f)
        )
    }
}

@Composable
fun Floating3DShapesLayer(@Suppress("UNUSED_PARAMETER") modifier: Modifier = Modifier) {
    // Cozy clean dark stage lets our glowing gradient blob cards shine.
}

/**
 * Soft chunky full-pill progress track.
 */
@Composable
fun PlayfulProgressPill(
    progress: Float,
    color: Color = BuddyMintLight,
    trackColor: Color = WarmWhite.copy(alpha = 0.25f),
    height: Dp = 8.dp,
    modifier: Modifier = Modifier
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(trackColor)
    ) {
        if (clamped > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped.coerceAtLeast(0.06f))
                    .height(height)
                    .clip(RoundedCornerShape(50))
                    .background(color)
            )
        }
    }
}

/**
 * Soft rounded pill badge tag (straight from the joyful reference cards).
 */
@Composable
fun BrutalStickerTag(
    text: String,
    backgroundColor: Color = BuddyLavenderMid,
    textColor: Color = CharcoalInk,
    @Suppress("UNUSED_PARAMETER") rotationDeg: Float = 0f,
    @Suppress("UNUSED_PARAMETER") borderColor: Color = Color.Transparent,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(backgroundColor)
            .padding(horizontal = 11.dp, vertical = 5.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = CozySansFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            ),
            color = textColor,
            maxLines = 1
        )
    }
}

/**
 * Cozy warm section header with Newsreader serif headline + soft rounded badge pill.
 */
@Composable
fun PlayfulSectionHeader(
    badgeText: String,
    title: String,
    @Suppress("UNUSED_PARAMETER") badgeColor: Color = CharcoalInk,
    badgeBg: Color = BuddyLavenderMid,
    onDark: Boolean = true,
    trailing: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val autoBadgeText = if (badgeBg.luminance() > 0.45f) CharcoalInk else WarmWhite
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            if (badgeText.isNotBlank()) {
                BrutalStickerTag(
                    text = badgeText,
                    backgroundColor = badgeBg,
                    textColor = autoBadgeText
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = WarmSerifFamily,
                    fontWeight = FontWeight.Medium
                ),
                color = if (onDark) WarmWhite else CharcoalInk
            )
        }
        if (trailing != null) trailing()
    }
}

/**
 * Cozy top stage block blending seamlessly into the warm charcoal canvas.
 */
@Composable
fun BrutalDarkHeroStage(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(CharcoalCanvas)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        content()
    }
}

@Composable
fun TwoToneEditorialText(
    lead: String,
    rest: String,
    style: TextStyle = MaterialTheme.typography.headlineSmall.copy(fontFamily = WarmSerifFamily),
    onDark: Boolean = true,
    modifier: Modifier = Modifier
) {
    val leadColor = if (onDark) WarmWhite else CharcoalInk
    val restColor = if (onDark) MutedMist else MutedSlate
    val annotated = remember(lead, rest, onDark) {
        buildAnnotatedString {
            withStyle(SpanStyle(color = leadColor, fontWeight = FontWeight.Bold)) { append(lead) }
            if (rest.isNotBlank()) {
                append(" ")
                withStyle(SpanStyle(color = restColor, fontWeight = FontWeight.Normal)) { append(rest) }
            }
        }
    }
    Text(text = annotated, style = style, modifier = modifier)
}

@Composable
fun MetadataPair(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = WarmWhite,
    labelColor: Color = MutedMist
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = CozySansFamily,
                fontSize = 11.sp
            ),
            color = labelColor
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = PlayfulDisplayFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            ),
            color = valueColor,
            maxLines = 1
        )
    }
}

@Composable
fun CollinsHairlineRule(modifier: Modifier = Modifier, color: Color = CharcoalHairline) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(color)
    )
}
