package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsBike
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ActivityRecord
import com.example.data.ActivityType
import com.example.data.CommunityScoringEngine
import com.example.data.FuelCategory
import com.example.data.FuelLog
import com.example.data.ScheduledRun
import com.example.data.UnitSystem
import com.example.data.UserProfile
import com.example.data.VektorRepository
import com.example.data.WorkoutSession
import com.example.platform.formatDistance
import com.example.platform.formatDuration
import com.example.platform.formatPace
import com.example.ui.components.BuddyExpression
import com.example.ui.components.CloudBuddyIllustration
import com.example.ui.components.GradientBuddyCard
import com.example.ui.components.HeartBuddyIllustration
import com.example.ui.components.MiniRouteSparkline
import com.example.ui.components.PlayfulProgressPill
import com.example.ui.components.RoundBuddyFace
import com.example.ui.theme.BuddyBlueBottom
import com.example.ui.theme.BuddyBlueTop
import com.example.ui.theme.BuddyCoralLight
import com.example.ui.theme.BuddyCoralTop
import com.example.ui.theme.BuddyLavenderGlow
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
import com.example.ui.theme.BuddySkyTop
import com.example.ui.theme.BuddyYellowLight
import com.example.ui.theme.BuddyYellowTop
import com.example.ui.theme.CharcoalCanvas
import com.example.ui.theme.CharcoalHairline
import com.example.ui.theme.CharcoalInk
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CharcoalSurfaceHigh
import com.example.ui.theme.CozySansFamily
import com.example.ui.theme.MutedMist
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.PillLavender
import com.example.ui.theme.PillMint
import com.example.ui.theme.PillPeach
import com.example.ui.theme.PillPink
import com.example.ui.theme.PillSky
import com.example.ui.theme.PlayfulDisplayFamily
import com.example.ui.theme.TelemetryNumberStyle
import com.example.ui.theme.WarmSerifFamily
import com.example.ui.theme.WarmWhite
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun PulseScreen(
    profile: UserProfile,
    activities: List<ActivityRecord>,
    workouts: List<WorkoutSession>,
    fuelLogs: List<FuelLog>,
    scheduledRuns: List<ScheduledRun>,
    onQuickStartActivity: (ActivityType) -> Unit,
    onOpenTrain: () -> Unit,
    onOpenArena: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenScheduleDialog: () -> Unit,
    onDeleteSchedule: (String) -> Unit,
    onOpenActivity3D: (ActivityRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    val unit = UnitSystem.fromRaw(profile.unitSystem)
    val todayKey = remember { VektorRepository.todayDateKey() }
    val todayWater = remember(fuelLogs, todayKey) {
        fuelLogs.filter { it.dateKey == todayKey && it.category == FuelCategory.WATER.name }.sumOf { it.amount }
    }
    val todayProtein = remember(fuelLogs, todayKey) {
        fuelLogs.filter { it.dateKey == todayKey && it.category == FuelCategory.PROTEIN.name }.sumOf { it.amount }
    }
    val weekStartMillis = remember { System.currentTimeMillis() - 7L * 86_400_000L }
    val weeklyDistanceM = remember(activities, weekStartMillis) {
        activities.filter { it.startedAtMillis >= weekStartMillis }.sumOf { it.distanceMeters }
    }
    val totalBurnToday = remember(activities, workouts) {
        val dayAgo = System.currentTimeMillis() - 86_400_000L
        val actCal = activities.filter { it.startedAtMillis >= dayAgo }.sumOf { it.caloriesBurned }
        val woCal = workouts.filter { (it.createdAt?.toDate()?.time ?: 0L) >= dayAgo }.sumOf { it.caloriesBurned }
        actCal + woCal
    }
    val streakDays = remember(activities, workouts) {
        CommunityScoringEngine.computeStreakDays(activities, workouts)
    }

    val firstName = profile.displayName.substringBefore(' ').ifBlank { "Champ" }
    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Good morning"
            in 12..17 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    // Last 7 days activity flags for the cheerful white pill buddy streak strip
    val weekBuddyDays = remember(activities, workouts) {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        val actDays = activities.map { fmt.format(Date(it.startedAtMillis)) }.toSet()
        val woDays = workouts.mapNotNull { it.createdAt?.toDate()?.let { d -> fmt.format(d) } }.toSet()
        val allActive = actDays + woDays
        val palettes = listOf(
            Triple(BuddyPinkTop, BuddyPinkMid, BuddyExpression.EXCITED),
            Triple(BuddySkyTop, BuddySkyLight, BuddyExpression.HAPPY),
            Triple(BuddyMintTop, BuddyMintLight, BuddyExpression.WINK),
            Triple(BuddyOrangeTop, BuddyOrangeMid, BuddyExpression.DETERMINED),
            Triple(BuddyYellowTop, BuddyYellowLight, BuddyExpression.CHILL),
            Triple(BuddyLavenderTop, BuddyLavenderMid, BuddyExpression.HAPPY),
            Triple(BuddyCoralTop, BuddyCoralLight, BuddyExpression.EXCITED)
        )
        (6 downTo 0).mapIndexed { idx, daysAgo ->
            val c = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -daysAgo) }
            val key = fmt.format(c.time)
            val label = SimpleDateFormat("EEE", Locale.US).format(c.time).take(3)
            val active = key in allActive
            Triple(label, active, palettes[idx % palettes.size])
        }
    }

    val weeklyBarValues = remember(activities) {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        (6 downTo 0).map { daysAgo ->
            val c = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -daysAgo) }
            val key = fmt.format(c.time)
            activities.filter { fmt.format(Date(it.startedAtMillis)) == key }.sumOf { it.distanceMeters }.toFloat() / 1000f
        }
    }

    val pulseInf = rememberInfiniteTransition(label = "pulseHome")
    val barWavePhase by pulseInf.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * kotlin.math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "barWavePhase"
    )
    val sleepyBreath by pulseInf.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sleepyBreath"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CharcoalCanvas),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Minimal circular top bar (Calendar + animated Buddy avatar)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(CharcoalSurface)
                        .clickable { onOpenScheduleDialog() }
                        .testTag("pulse_schedule_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.CalendarMonth,
                        contentDescription = "Schedule run",
                        tint = WarmWhite,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(46.dp)
                        .clip(CircleShape)
                        .clickable { onOpenProfile() }
                        .testTag("pulse_profile_avatar_button"),
                    contentAlignment = Alignment.Center
                ) {
                    RoundBuddyFace(
                        topColor = BuddyPinkTop,
                        bottomColor = BuddyPinkMid,
                        expression = BuddyExpression.WINK,
                        sizeDp = 42.dp,
                        showHair = true
                    )
                }
            }
        }

        // 2. Warm Newsreader serif greeting with inline pastel highlight pills (straight from reference!)
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "$greeting, $firstName!",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = WarmSerifFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 27.sp
                    ),
                    color = WarmWhite,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = buildAnnotatedString {
                        append("You've crushed ")
                        withStyle(
                            SpanStyle(
                                background = PillPeach,
                                color = CharcoalInk,
                                fontWeight = FontWeight.SemiBold
                            )
                        ) { append(" ${formatDistance(weeklyDistanceM, unit)} ") }
                        append("\nand built a ")
                        withStyle(
                            SpanStyle(
                                background = PillLavender,
                                color = CharcoalInk,
                                fontWeight = FontWeight.SemiBold
                            )
                        ) { append(" ${streakDays}-day streak ") }
                    },
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = WarmSerifFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 20.sp,
                        lineHeight = 33.sp
                    ),
                    color = WarmWhite.copy(alpha = 0.90f),
                    textAlign = TextAlign.Center
                )
            }
        }

        // 3. Signature 7-day vertical WHITE pill streak strip with colorful expressive buddy faces!
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                weekBuddyDays.forEachIndexed { idx, (label, isActive, buddy) ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50))
                            .background(WarmWhite)
                            .padding(top = 6.dp, bottom = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isActive) {
                            RoundBuddyFace(
                                topColor = buddy.first,
                                bottomColor = buddy.second,
                                expression = buddy.third,
                                sizeDp = 32.dp
                            )
                        } else {
                            Canvas(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFECEAE6))
                            ) {
                                val r = size.minDimension * 0.5f * sleepyBreath
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val tint = Color(0xFF9F9B94)
                                // Tiny sleepy closed-eye arcs with soft rosy dots
                                val eyeOff = r * 0.30f
                                val eyeY = cy - r * 0.04f
                                val ew = r * 0.17f
                                drawArc(
                                    color = tint,
                                    startAngle = 15f,
                                    sweepAngle = 150f,
                                    useCenter = false,
                                    topLeft = Offset(cx - eyeOff - ew, eyeY - ew * 0.55f),
                                    size = Size(ew * 2f, ew * 1.4f),
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                                        width = 2.0.dp.toPx(),
                                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                                    )
                                )
                                drawArc(
                                    color = tint,
                                    startAngle = 15f,
                                    sweepAngle = 150f,
                                    useCenter = false,
                                    topLeft = Offset(cx + eyeOff - ew, eyeY - ew * 0.55f),
                                    size = Size(ew * 2f, ew * 1.4f),
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                                        width = 2.0.dp.toPx(),
                                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                                    )
                                )
                                // Soft sleepy little smile dot
                                drawCircle(
                                    color = tint.copy(alpha = 0.65f),
                                    radius = r * 0.075f,
                                    center = Offset(cx, cy + r * 0.28f)
                                )
                            }
                        }
                        Text(
                            text = "${idx + 1}",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = CozySansFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            ),
                            color = CharcoalInk
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = MutedSlate
                        )
                    }
                }
            }
        }

        // 4. Asymmetric Glowing Bento Grid (Lavender Heart Buddy LEFT + Blue Bars & Pink Burn RIGHT)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(276.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // LEFT: Tall Glowing Lavender Card with peeking animated HEART BUDDY!
                GradientBuddyCard(
                    brush = Brush.verticalGradient(
                        listOf(BuddyLavenderTop, BuddyLavenderMid, BuddyLavenderGlow)
                    ),
                    onClick = { onQuickStartActivity(ActivityType.RUN) },
                    modifier = Modifier
                        .weight(1.05f)
                        .fillMaxSize()
                        .testTag("quick_start_run"),
                    padding = 0.dp
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Quick Run",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = PlayfulDisplayFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp
                                ),
                                color = WarmWhite
                            )
                            Text(
                                text = "Tap to start GPS\nwith your buddy!",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = WarmWhite.copy(alpha = 0.90f)
                            )
                        }

                        // Adorable puffy glowing heart buddy peeking up with eyes & smile safely above the button!
                        HeartBuddyIllustration(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 8.dp)
                                .fillMaxWidth()
                                .height(186.dp)
                        )

                        // Circular Play action cleanly below the smiling mouth!
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 10.dp)
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(CharcoalInk)
                                .border(2.dp, WarmWhite.copy(alpha = 0.85f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.PlayArrow,
                                contentDescription = "Start run",
                                tint = WarmWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // RIGHT: Two stacked glowing gradient stat cards
                Column(
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Electric Blue Distance Bar Card
                    GradientBuddyCard(
                        brush = Brush.verticalGradient(listOf(BuddyBlueTop, BuddyBlueBottom)),
                        onClick = onOpenStats,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.DirectionsRun, contentDescription = null, tint = WarmWhite, modifier = Modifier.size(16.dp))
                                Text(
                                    "Weekly km",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = WarmWhite
                                )
                            }
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(34.dp)
                            ) {
                                val maxV = (weeklyBarValues.maxOrNull() ?: 1f).coerceAtLeast(1f)
                                val gap = 6.dp.toPx()
                                val barW = (size.width - gap * 6f) / 7f
                                weeklyBarValues.forEachIndexed { idx, v ->
                                    val idleWave = 0.22f + 0.16f * (0.5f + 0.5f * kotlin.math.sin(barWavePhase + idx * 0.72f))
                                    val ratio = if (v > 0f) (v / maxV).coerceIn(0.24f, 1f) else idleWave
                                    val barH = size.height * ratio
                                    drawRoundRect(
                                        color = if (v > 0f) WarmWhite else WarmWhite.copy(alpha = 0.34f + 0.18f * idleWave),
                                        topLeft = Offset(idx * (barW + gap), size.height - barH),
                                        size = Size(barW, barH),
                                        cornerRadius = CornerRadius(50f, 50f)
                                    )
                                }
                            }
                            Text(
                                text = formatDistance(weeklyDistanceM, unit),
                                style = TelemetryNumberStyle.copy(fontSize = 18.sp),
                                color = WarmWhite
                            )
                        }
                    }

                    // Bubblegum Pink Burn & Fuel Card
                    GradientBuddyCard(
                        brush = Brush.verticalGradient(listOf(BuddyPinkMid, BuddyPinkGlow)),
                        onClick = onOpenTrain,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = BuddyPinkTop, modifier = Modifier.size(16.dp))
                                    Text(
                                        "Daily energy",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = CharcoalInk
                                    )
                                }
                                RoundBuddyFace(
                                    topColor = BuddyOrangeTop,
                                    bottomColor = BuddyYellowLight,
                                    expression = if (totalBurnToday > 50.0) BuddyExpression.EXCITED else BuddyExpression.HAPPY,
                                    sizeDp = 24.dp
                                )
                            }
                            PlayfulProgressPill(
                                progress = (totalBurnToday / profile.dailyCalorieBurnGoal.coerceAtLeast(1L)).toFloat(),
                                color = BuddyPinkTop,
                                trackColor = WarmWhite.copy(alpha = 0.7f),
                                height = 10.dp
                            )
                            Text(
                                text = "${"%.0f".format(totalBurnToday)} kcal",
                                style = TelemetryNumberStyle.copy(fontSize = 18.sp),
                                color = CharcoalInk
                            )
                        }
                    }
                }
            }
        }

        // 5. Fluffy Pink Cloud Community Arena Banner (straight from right screen of reference!)
        item {
            GradientBuddyCard(
                brush = Brush.horizontalGradient(listOf(BuddyPinkTop, BuddyPinkMid, BuddyPinkGlow)),
                onClick = onOpenArena,
                padding = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(114.dp)
                    .testTag("pulse_arena_card")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    CloudBuddyIllustration(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .width(156.dp)
                            .height(108.dp)
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 20.dp, end = 158.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Community Arena",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = WarmWhite.copy(alpha = 0.92f)
                        )
                        Text(
                            text = "Race friends!",
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontFamily = WarmSerifFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 25.sp
                            ),
                            color = WarmWhite,
                            maxLines = 1
                        )
                        Text(
                            text = "Clubs, races & ghost pacers",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmWhite.copy(alpha = 0.92f),
                            maxLines = 2
                        )
                    }
                }
            }
        }

        // 6. Crisp Daily Fuel Pills (Water & Protein side-by-side white cards)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(WarmWhite)
                        .clickable { onOpenTrain() }
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = BuddyBlueTop, modifier = Modifier.size(16.dp))
                        Text("Hydration", style = MaterialTheme.typography.labelMedium, color = MutedSlate)
                    }
                    Text(
                        "${"%.1f".format(todayWater / 1000.0)} L",
                        style = TelemetryNumberStyle.copy(fontSize = 22.sp),
                        color = CharcoalInk
                    )
                    PlayfulProgressPill(
                        progress = (todayWater / profile.dailyWaterGoalMl.coerceAtLeast(1L)).toFloat(),
                        color = BuddyBlueTop,
                        trackColor = PillSky,
                        height = 7.dp
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(WarmWhite)
                        .clickable { onOpenTrain() }
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = BuddyOrangeTop, modifier = Modifier.size(16.dp))
                        Text("Protein", style = MaterialTheme.typography.labelMedium, color = MutedSlate)
                    }
                    Text(
                        "${"%.0f".format(todayProtein)} g",
                        style = TelemetryNumberStyle.copy(fontSize = 22.sp),
                        color = CharcoalInk
                    )
                    PlayfulProgressPill(
                        progress = (todayProtein / profile.dailyProteinGoalG.coerceAtLeast(1L)).toFloat(),
                        color = BuddyOrangeTop,
                        trackColor = PillPeach,
                        height = 7.dp
                    )
                }
            }
        }

        // 7. Daily Routine Quick-Start List (clean white pill rows matching reference bottom!)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Daily Routine",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = CozySansFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = WarmWhite
                    )
                    Text(
                        "Pick a vibe",
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedMist
                    )
                }

                RoutineBuddyRow(
                    title = "Outdoor Walk",
                    subtitle = "Easy steps & fresh air",
                    pill = "Walk",
                    icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                    badgeBg = PillMint,
                    iconTint = BuddyMintTop,
                    tag = "quick_start_walk"
                ) { onQuickStartActivity(ActivityType.WALK) }

                RoutineBuddyRow(
                    title = "3D Relief Ride",
                    subtitle = "Explore hills & elevation",
                    pill = "Cycle",
                    icon = Icons.AutoMirrored.Rounded.DirectionsBike,
                    badgeBg = PillSky,
                    iconTint = BuddyBlueTop,
                    tag = "quick_start_cycle"
                ) { onQuickStartActivity(ActivityType.CYCLE) }

                RoutineBuddyRow(
                    title = "Gym & 3D Body",
                    subtitle = "Log sets & muscle heat",
                    pill = "Train",
                    icon = Icons.Rounded.FitnessCenter,
                    badgeBg = PillLavender,
                    iconTint = BuddyLavenderTop,
                    tag = "quick_start_gym"
                ) { onOpenTrain() }
            }
        }

        // 8. Upcoming Scheduled Runs
        if (scheduledRuns.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Upcoming Plans",
                        style = MaterialTheme.typography.headlineSmall,
                        color = WarmWhite
                    )
                    scheduledRuns.take(3).forEach { run ->
                        val dateLabel = SimpleDateFormat("EEE, MMM d · h:mm a", Locale.getDefault())
                            .format(Date(run.scheduledTimeMillis))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .background(CharcoalSurface)
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(run.title, style = MaterialTheme.typography.titleMedium, color = WarmWhite)
                                Text(
                                    "${run.activityType} · $dateLabel${if (run.targetDistanceKm > 0) " · ${"%.1f".format(run.targetDistanceKm)} km" else ""}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedMist
                                )
                            }
                            IconButton(onClick = { onDeleteSchedule(run.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete schedule", tint = MutedMist, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        // 9. Recent Activity Logs with glowing sparklines
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Recent Sessions",
                    style = MaterialTheme.typography.headlineSmall,
                    color = WarmWhite
                )
                if (activities.isEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(CharcoalSurface)
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RoundBuddyFace(
                            topColor = BuddyOrangeTop,
                            bottomColor = BuddyOrangeMid,
                            expression = BuddyExpression.EXCITED,
                            sizeDp = 44.dp
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Ready for your first session!", style = MaterialTheme.typography.titleSmall, color = WarmWhite)
                            Text(
                                "Tap Quick Run above to unlock sparklines & 3D replays.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedMist
                            )
                        }
                    }
                } else {
                    activities.take(6).forEach { act ->
                        val typeEnum = ActivityType.fromRaw(act.type)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .background(CharcoalSurface)
                                .clickable { onOpenActivity3D(act) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            MiniRouteSparkline(
                                points = act.routePoints,
                                accent = BuddyMintLight,
                                modifier = Modifier
                                    .size(width = 64.dp, height = 46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(CharcoalSurfaceHigh)
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(act.title, style = MaterialTheme.typography.titleSmall, color = WarmWhite, maxLines = 1)
                                Text(
                                    "${typeEnum.label} · ${formatDuration(act.durationSeconds)} · ${formatPace(act.avgPaceSecPerKm, unit)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedMist
                                )
                            }
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    formatDistance(act.distanceMeters, unit),
                                    style = TelemetryNumberStyle.copy(fontSize = 14.sp),
                                    color = WarmWhite
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(PillPink)
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text("3D", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = CharcoalInk)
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
private fun RoutineBuddyRow(
    title: String,
    subtitle: String,
    pill: String,
    icon: ImageVector,
    badgeBg: Color,
    iconTint: Color,
    tag: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
            .clip(RoundedCornerShape(22.dp))
            .background(WarmWhite)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(badgeBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = CharcoalInk)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MutedSlate)
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(Color(0xFFF3F2F0))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(pill, style = MaterialTheme.typography.labelSmall, color = CharcoalInk)
        }
    }
}
