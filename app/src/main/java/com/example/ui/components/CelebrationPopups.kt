package com.example.ui.components

import android.content.Intent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CelebrationPopupState
import com.example.data.UnitSystem
import com.example.platform.formatDistance
import com.example.platform.formatDuration
import com.example.ui.theme.BuddyLavenderMid
import com.example.ui.theme.BuddyLavenderTop
import com.example.ui.theme.BuddyMintLight
import com.example.ui.theme.BuddyMintTop
import com.example.ui.theme.BuddyOrangeGlow
import com.example.ui.theme.BuddyOrangeMid
import com.example.ui.theme.BuddyOrangeTop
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
import com.example.ui.theme.PillPeach
import com.example.ui.theme.PillPink
import com.example.ui.theme.PlayfulDisplayFamily
import com.example.ui.theme.WarmSerifFamily
import com.example.ui.theme.WarmWhite
import kotlin.math.sin
import kotlin.random.Random

private data class BuddyConfettiDot(
    val xFrac: Float,
    val startY: Float,
    val speed: Float,
    val drift: Float,
    val radius: Float,
    val color: Color,
    val phase: Float
)

@Composable
fun CelebrationPopupHost(
    state: CelebrationPopupState,
    onRetryQuote: () -> Unit,
    onOpen3DRoute: () -> Unit,
    onDismiss: () -> Unit
) {
    when (state) {
        CelebrationPopupState.Hidden -> Unit
        is CelebrationPopupState.PostRun -> PostRunCelebrationDialog(
            state = state,
            onRetryQuote = onRetryQuote,
            onOpen3DRoute = onOpen3DRoute,
            onDismiss = onDismiss
        )
        is CelebrationPopupState.Milestone -> MilestonePopupDialog(
            state = state,
            onDismiss = onDismiss
        )
    }
}

@Composable
private fun PostRunCelebrationDialog(
    state: CelebrationPopupState.PostRun,
    onRetryQuote: () -> Unit,
    onOpen3DRoute: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val popScale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "celebrationPop"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CharcoalCanvas.copy(alpha = 0.86f)),
            contentAlignment = Alignment.Center
        ) {
            PlayfulConfettiCanvas(modifier = Modifier.fillMaxSize())

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 24.dp)
                    .scale(popScale)
                    .clip(RoundedCornerShape(32.dp))
                    .background(CharcoalCanvas)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    // Cozy dark stage featuring the giant glowing tangerine Arch Buddy with radial dial ticks!
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(CharcoalSurface, CharcoalCanvas)
                                )
                            )
                            .padding(top = 20.dp, start = 20.dp, end = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BrutalStickerTag(
                            text = state.milestoneBadge,
                            backgroundColor = PillPeach,
                            textColor = CharcoalInk
                        )

                        Text(
                            text = state.activity.title,
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = WarmSerifFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 30.sp
                            ),
                            color = WarmWhite,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = "+${state.score.total} pts · ${formatDistance(state.activity.distanceMeters, UnitSystem.METRIC)} in ${formatDuration(state.activity.durationSeconds)} · ${state.streakDays}d streak",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = CozySansFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = BuddyOrangeMid,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(6.dp))

                        ArchBuddyHero(
                            progress = 1f,
                            topColor = BuddyOrangeTop,
                            midColor = BuddyOrangeMid,
                            glowColor = BuddyOrangeGlow,
                            excited = true,
                            showTicks = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(168.dp)
                        )
                    }

                    // Cozy body details & AI coach pull-quote
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (state.beatGhost != null && state.ghostName != null) {
                            val deltaM = kotlin.math.abs(state.ghostDeltaMeters ?: 0.0).toInt()
                            val bg = if (state.beatGhost) PillMint else PillPink
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(50))
                                    .background(bg)
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (state.beatGhost) "Ghost defeated!" else "Pacer result",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = PlayfulDisplayFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = CharcoalInk
                                )
                                Text(
                                    text = if (state.beatGhost) "+${deltaM}m ahead of ${state.ghostName}" else "${deltaM}m behind ${state.ghostName}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = CozySansFamily,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = CharcoalInk
                                )
                            }
                        }

                        // Pastel pill score breakdown row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ScorePillBadge("Distance", "+${state.score.distancePoints}", PillMint, Modifier.weight(1f))
                            ScorePillBadge("Pace", "+${state.score.paceBonus}", PillLavender, Modifier.weight(1f))
                            ScorePillBadge("Climb", "+${state.score.elevationBonus}", PillPeach, Modifier.weight(1f))
                            ScorePillBadge("Streak", "+${state.score.streakBonus}", PillPink, Modifier.weight(1f))
                        }

                        // Cozy crisp white AI Coach note card
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(WarmWhite)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BrutalStickerTag(
                                text = "Coach note",
                                backgroundColor = PillLavender,
                                textColor = CharcoalInk
                            )

                            when {
                                state.quote.isNotBlank() -> {
                                    Text(
                                        text = "“${state.quote.trim()}”",
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontFamily = WarmSerifFamily,
                                            fontStyle = FontStyle.Italic,
                                            fontWeight = FontWeight.Medium,
                                            lineHeight = 23.sp
                                        ),
                                        color = CharcoalInk
                                    )
                                    if (state.quoteLoading) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 1.8.dp, color = BuddyLavenderTop)
                                            Text("Writing...", style = MaterialTheme.typography.labelSmall.copy(fontFamily = CozySansFamily), color = MutedSlate)
                                        }
                                    }
                                }
                                state.quoteLoading -> {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = BuddyLavenderTop)
                                        Text(
                                            "Composing your post-run reflection...",
                                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = CozySansFamily),
                                            color = MutedSlate
                                        )
                                    }
                                }
                                state.quoteError != null -> {
                                    Text(state.quoteError, style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                                    TextButton(onClick = onRetryQuote) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = CharcoalInk, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.size(6.dp))
                                        Text("Retry quote", color = CharcoalInk, fontFamily = CozySansFamily)
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Bouncy3DButton(
                                text = "3D Route",
                                containerColor = CharcoalSurface,
                                contentColor = WarmWhite,
                                onClick = onOpen3DRoute,
                                modifier = Modifier.weight(1f).testTag("celebration_3d_route_button")
                            )
                            Bouncy3DButton(
                                text = "Share",
                                icon = Icons.Rounded.Share,
                                containerColor = BuddyPinkTop,
                                contentColor = WarmWhite,
                                enabled = state.quote.isNotBlank(),
                                onClick = {
                                    val shareText = "Finished ${state.activity.title} (${formatDistance(state.activity.distanceMeters, UnitSystem.METRIC)}) — +${state.score.total} pts on Vektor.\n\n\"${state.quote.trim()}\""
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Share session quote"))
                                },
                                modifier = Modifier.weight(1f).testTag("celebration_share_button")
                            )
                        }

                        Bouncy3DButton(
                            text = "Done",
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            containerColor = WarmWhite,
                            contentColor = CharcoalInk,
                            onClick = onDismiss,
                            modifier = Modifier.fillMaxWidth().testTag("celebration_done_button")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScorePillBadge(
    label: String,
    value: String,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = PlayfulDisplayFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            ),
            color = CharcoalInk,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = CozySansFamily,
                fontSize = 9.sp
            ),
            color = CharcoalInk.copy(alpha = 0.72f),
            maxLines = 1
        )
    }
}

@Composable
private fun MilestonePopupDialog(
    state: CelebrationPopupState.Milestone,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(30.dp))
                .background(CharcoalSurface)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BrutalStickerTag(
                text = state.badge,
                backgroundColor = PillLavender,
                textColor = CharcoalInk
            )
            RoundBuddyFace(
                topColor = BuddyPinkTop,
                bottomColor = BuddyPinkMid,
                expression = BuddyExpression.EXCITED,
                sizeDp = 76.dp,
                showHair = true
            )
            Text(
                text = state.title,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = WarmSerifFamily,
                    fontWeight = FontWeight.Medium
                ),
                color = WarmWhite,
                textAlign = TextAlign.Center
            )
            Text(
                text = state.subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = CozySansFamily),
                color = MutedMist,
                textAlign = TextAlign.Center
            )
            if (state.pointsEarned > 0L) {
                BrutalStickerTag(
                    text = "+${state.pointsEarned} pts awarded",
                    backgroundColor = PillMint,
                    textColor = CharcoalInk
                )
            }
            Spacer(Modifier.height(4.dp))
            Bouncy3DButton(
                text = "Continue",
                containerColor = WarmWhite,
                contentColor = CharcoalInk,
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().testTag("milestone_dismiss_button")
            )
        }
    }
}

@Composable
private fun PlayfulConfettiCanvas(modifier: Modifier = Modifier) {
    val dots = remember {
        val palette = listOf(
            BuddyOrangeMid,
            BuddyPinkMid,
            BuddyLavenderMid,
            BuddyMintLight,
            BuddySkyLight,
            BuddyYellowLight
        )
        List(38) {
            BuddyConfettiDot(
                xFrac = Random.nextFloat(),
                startY = Random.nextFloat(),
                speed = 0.14f + Random.nextFloat() * 0.24f,
                drift = (Random.nextFloat() - 0.5f) * 44f,
                radius = 5f + Random.nextFloat() * 9f,
                color = palette[Random.nextInt(palette.size)],
                phase = Random.nextFloat() * 6.28f
            )
        }
    }
    val inf = rememberInfiniteTransition(label = "buddyConfetti")
    val t by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(5600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dotTime"
    )
    Canvas(modifier = modifier) {
        dots.forEach { dot ->
            val yFrac = (dot.startY + t * (1f + dot.speed)) % 1.15f - 0.08f
            val x = dot.xFrac * size.width + sin(t * 6.28f + dot.phase) * dot.drift
            val y = yFrac * size.height
            drawCircle(
                color = dot.color.copy(alpha = 0.72f),
                radius = dot.radius,
                center = Offset(x, y)
            )
        }
    }
}
