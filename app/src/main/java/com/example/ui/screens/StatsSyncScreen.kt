package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.health.connect.client.PermissionController
import com.example.data.ActivityRecord
import com.example.data.ActivityType
import com.example.data.FuelCategory
import com.example.data.FuelLog
import com.example.data.UnitSystem
import com.example.data.UserProfile
import com.example.data.VektorRepository
import com.example.data.WorkoutSession
import com.example.platform.FitnessExportManager
import com.example.platform.HealthConnectAvailability
import com.example.platform.HealthConnectManager
import com.example.platform.formatDistance
import com.example.platform.formatPace
import com.example.ui.components.ActivitySplitDonutChart
import com.example.ui.components.Bouncy3DButton
import com.example.ui.components.BrutalStickerTag
import com.example.ui.components.BuddyExpression
import com.example.ui.components.Chunky3DCard
import com.example.ui.components.Chunky3DIconBadge
import com.example.ui.components.CloudBuddyIllustration
import com.example.ui.components.GradientBuddyCard
import com.example.ui.components.RoundBuddyFace
import com.example.ui.components.TelemetryMetricTile
import com.example.ui.components.WeeklyVolumeBarChart
import com.example.ui.theme.BuddyBlueBottom
import com.example.ui.theme.BuddyBlueTop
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
import com.example.ui.theme.TelemetryNumberStyle
import com.example.ui.theme.WarmSerifFamily
import com.example.ui.theme.WarmWhite
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun StatsSyncScreen(
    profile: UserProfile,
    activities: List<ActivityRecord>,
    workouts: List<WorkoutSession>,
    fuelLogs: List<FuelLog>,
    healthConnected: Boolean,
    healthConnectManager: HealthConnectManager,
    onHealthPermissionsResult: () -> Unit,
    onSyncActivityToHealth: (ActivityRecord) -> Unit,
    onOpenScheduleDialog: () -> Unit,
    onEmitMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val unit = UnitSystem.fromRaw(profile.unitSystem)
    var rangeDays by remember { mutableIntStateOf(30) }

    val healthPermissionLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) {
        onHealthPermissionsResult()
        onEmitMessage("Updated Health Connect permissions.")
    }

    val filteredActivities = remember(activities, rangeDays) {
        if (rangeDays == 0) activities
        else {
            val cutoff = System.currentTimeMillis() - rangeDays.toLong() * 86_400_000L
            activities.filter { it.startedAtMillis >= cutoff }
        }
    }
    val filteredWorkouts = remember(workouts, rangeDays) {
        if (rangeDays == 0) workouts
        else {
            val cutoff = System.currentTimeMillis() - rangeDays.toLong() * 86_400_000L
            workouts.filter { (it.createdAt?.toDate()?.time ?: System.currentTimeMillis()) >= cutoff }
        }
    }

    val totalDistM = remember(filteredActivities) { filteredActivities.sumOf { it.distanceMeters } }
    val totalElevM = remember(filteredActivities) { filteredActivities.sumOf { it.elevationGainMeters } }
    val totalCal = remember(filteredActivities, filteredWorkouts) {
        filteredActivities.sumOf { it.caloriesBurned } + filteredWorkouts.sumOf { it.caloriesBurned }
    }
    val totalVolumeKg = remember(filteredWorkouts) { filteredWorkouts.sumOf { it.totalVolumeKg } }
    val longestRunM = remember(activities) {
        activities.filter { it.type == ActivityType.RUN.name }.maxOfOrNull { it.distanceMeters } ?: 0.0
    }
    val fastestPace = remember(activities) {
        activities.filter { it.avgPaceSecPerKm > 120.0 }.minOfOrNull { it.avgPaceSecPerKm } ?: 0.0
    }

    val runCount = remember(filteredActivities) { filteredActivities.count { it.type == ActivityType.RUN.name } }
    val walkCount = remember(filteredActivities) { filteredActivities.count { it.type == ActivityType.WALK.name } }
    val cycleCount = remember(filteredActivities) { filteredActivities.count { it.type == ActivityType.CYCLE.name } }
    val totalSessions = filteredActivities.size + filteredWorkouts.size

    val (dayLabels, dayValues) = remember(activities, unit) {
        val cal = Calendar.getInstance()
        val sdf = SimpleDateFormat("EEE", Locale.US)
        val dayFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val labels = mutableListOf<String>()
        val values = mutableListOf<Float>()
        for (i in 6 downTo 0) {
            val c = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -i) }
            val key = dayFmt.format(c.time)
            labels.add(sdf.format(c.time).take(3))
            val meters = activities.filter { dayFmt.format(Date(it.startedAtMillis)) == key }.sumOf { it.distanceMeters }
            val dist = if (unit == UnitSystem.IMPERIAL) (meters / 1000.0) * 0.621371 else meters / 1000.0
            values.add(dist.toFloat())
        }
        labels to values
    }

    // Monthly Activity Mood Calendar data (directly from right phone screen of reference!)
    val monthInfo = remember(activities, workouts) {
        val cal = Calendar.getInstance()
        val monthLabel = SimpleDateFormat("MMMM yyyy", Locale.US).format(cal.time)
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val todayDom = cal.get(Calendar.DAY_OF_MONTH)
        val firstCal = (cal.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, 1) }
        val leadingBlanks = firstCal.get(Calendar.DAY_OF_WEEK) - 1 // Sunday=1 -> 0
        val dayFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val monthPrefix = SimpleDateFormat("yyyy-MM-", Locale.US).format(cal.time)

        val dayTypes = mutableMapOf<Int, String>()
        activities.forEach { act ->
            val key = dayFmt.format(Date(act.startedAtMillis))
            if (key.startsWith(monthPrefix)) {
                val d = key.substringAfterLast("-").toIntOrNull()
                if (d != null) dayTypes[d] = act.type
            }
        }
        workouts.forEach { w ->
            val t = w.createdAt?.toDate() ?: return@forEach
            val key = dayFmt.format(t)
            if (key.startsWith(monthPrefix)) {
                val d = key.substringAfterLast("-").toIntOrNull()
                if (d != null && d !in dayTypes) dayTypes[d] = "WORKOUT"
            }
        }
        MonthCalendarData(monthLabel, daysInMonth, leadingBlanks, todayDom, dayTypes)
    }

    val consistencyPct = remember(monthInfo) {
        val elapsed = monthInfo.todayDay.coerceAtLeast(1)
        ((monthInfo.activeDayTypes.size.toFloat() / elapsed.toFloat()) * 100f).toInt().coerceIn(0, 100)
    }

    val todayKey = remember { VektorRepository.todayDateKey() }
    val todayWaterMl = remember(fuelLogs, todayKey) {
        fuelLogs.filter { it.dateKey == todayKey && it.category == FuelCategory.WATER.name }.sumOf { it.amount }
    }
    val todayProteinG = remember(fuelLogs, todayKey) {
        fuelLogs.filter { it.dateKey == todayKey && it.category == FuelCategory.PROTEIN.name }.sumOf { it.amount }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CharcoalCanvas),
        contentPadding = PaddingValues(top = 12.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Warm Serif Header + Range Pills
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "Insights & Sync",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = CozySansFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = BuddySkyLight
                        )
                        Text(
                            text = "Activity Insight",
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontFamily = WarmSerifFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 34.sp
                            ),
                            color = WarmWhite
                        )
                    }
                    RoundBuddyFace(
                        topColor = BuddyPinkTop,
                        bottomColor = BuddyPinkMid,
                        expression = BuddyExpression.EXCITED,
                        sizeDp = 46.dp,
                        showHair = true
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(7 to "7D", 30 to "30D", 90 to "90D", 0 to "All").forEach { (days, label) ->
                        val selected = rangeDays == days
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) WarmWhite else CharcoalSurface)
                                .clickable { rangeDays = days }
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
                }
            }
        }

        // Signature White Monthly Activity Calendar Card filled with Expressive Buddy Face Bubbles!
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Activity Calendar",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = CozySansFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = WarmWhite
                    )
                    BrutalStickerTag(
                        text = monthInfo.monthLabel,
                        backgroundColor = CharcoalSurface,
                        textColor = WarmWhite
                    )
                }

                Chunky3DCard(
                    surfaceColor = WarmWhite,
                    cornerRadius = 26.dp,
                    padding = 14.dp
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Day headers
                        Row(modifier = Modifier.fillMaxWidth()) {
                            listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { dow ->
                                Text(
                                    text = dow,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = CozySansFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    ),
                                    color = CharcoalInk,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        val totalCells = monthInfo.leadingBlanks + monthInfo.daysInMonth
                        val rows = (totalCells + 6) / 7
                        for (r in 0 until rows) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                for (c in 0 until 7) {
                                    val cellIdx = r * 7 + c
                                    val dayNum = cellIdx - monthInfo.leadingBlanks + 1
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (dayNum in 1..monthInfo.daysInMonth) {
                                            val actType = monthInfo.activeDayTypes[dayNum]
                                            if (actType != null) {
                                                val (top, bot, expr) = when (actType) {
                                                    ActivityType.RUN.name -> Triple(BuddyPinkTop, BuddyPinkMid, BuddyExpression.EXCITED)
                                                    ActivityType.WALK.name -> Triple(BuddySkyTop, BuddySkyLight, BuddyExpression.HAPPY)
                                                    ActivityType.CYCLE.name -> Triple(BuddyOrangeTop, BuddyOrangeMid, BuddyExpression.WINK)
                                                    else -> Triple(BuddyMintTop, BuddyMintLight, BuddyExpression.HAPPY)
                                                }
                                                RoundBuddyFace(
                                                    topColor = top,
                                                    bottomColor = bot,
                                                    expression = expr,
                                                    sizeDp = 34.dp
                                                )
                                            } else {
                                                val isToday = dayNum == monthInfo.todayDay
                                                Box(
                                                    modifier = Modifier
                                                        .size(32.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (isToday) PillLavender else Color(0xFFEEEEF3)
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = if (isToday) "$dayNum" else "—",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontFamily = CozySansFamily,
                                                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                                            fontSize = 10.sp
                                                        ),
                                                        color = if (isToday) CharcoalInk else MutedSlate.copy(alpha = 0.6f)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Signature Bubblegum Pink Cloud Buddy Summary Banner
        item {
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                GradientBuddyCard(
                    brush = Brush.horizontalGradient(listOf(BuddyPinkTop, BuddyPinkMid, BuddyPinkGlow)),
                    cornerRadius = 26.dp,
                    padding = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        CloudBuddyIllustration(
                            glowColor = BuddyPinkGlow,
                            midColor = BuddyPinkMid,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(width = 152.dp, height = 106.dp)
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(start = 20.dp, end = 154.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "Monthly activity summary",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = CozySansFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = CharcoalInk.copy(alpha = 0.72f)
                            )
                            Text(
                                text = if (totalSessions > 0) "Crushing it!" else "Let's roll!",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = WarmSerifFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = CharcoalInk
                            )
                            Text(
                                text = if (totalSessions > 0) "$totalSessions sessions logged this period." else "Start a quick run to light up your board.",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = CozySansFamily),
                                color = CharcoalInk.copy(alpha = 0.80f)
                            )
                        }
                    }
                }
            }
        }

        // Paired Crisp White Stat Tiles (straight from reference bottom cards!)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Chunky3DCard(
                    surfaceColor = WarmWhite,
                    cornerRadius = 24.dp,
                    padding = 16.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "Active days",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = CozySansFamily),
                            color = MutedSlate
                        )
                        Text(
                            "${monthInfo.activeDayTypes.size}/${monthInfo.daysInMonth}",
                            style = TelemetryNumberStyle.copy(fontSize = 26.sp, fontWeight = FontWeight.Bold),
                            color = CharcoalInk
                        )
                        Text(
                            formatDistance(totalDistM, unit) + " distance",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = CozySansFamily),
                            color = BuddyLavenderTop
                        )
                    }
                }

                Chunky3DCard(
                    surfaceColor = WarmWhite,
                    cornerRadius = 24.dp,
                    padding = 16.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "Consistency",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = CozySansFamily),
                            color = MutedSlate
                        )
                        Text(
                            "$consistencyPct%",
                            style = TelemetryNumberStyle.copy(fontSize = 26.sp, fontWeight = FontWeight.Bold),
                            color = CharcoalInk
                        )
                        Text(
                            "${"%.0f".format(totalCal)} kcal burned",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = CozySansFamily),
                            color = BuddyOrangeTop
                        )
                    }
                }
            }
        }

        // Electric Blue 7-Day Pill Bar Chart Card
        item {
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                GradientBuddyCard(
                    brush = Brush.verticalGradient(listOf(BuddyBlueTop, BuddyBlueBottom)),
                    cornerRadius = 26.dp,
                    padding = 18.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "7-day distance",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = WarmSerifFamily,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = WarmWhite
                            )
                            BrutalStickerTag(
                                text = "+${"%.0f".format(totalElevM)} m climb",
                                backgroundColor = WarmWhite.copy(alpha = 0.22f),
                                textColor = WarmWhite
                            )
                        }
                        WeeklyVolumeBarChart(
                            dayLabels = dayLabels,
                            values = dayValues,
                            unitSuffix = unit.distanceUnit,
                            onDark = true
                        )
                    }
                }
            }
        }

        // Discipline Mix & Personal Bests Card
        item {
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                Chunky3DCard(
                    surfaceColor = WarmWhite,
                    cornerRadius = 26.dp,
                    padding = 18.dp
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(
                            "Discipline mix & bests",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = WarmSerifFamily,
                                fontWeight = FontWeight.Medium
                            ),
                            color = CharcoalInk
                        )
                        ActivitySplitDonutChart(runCount, walkCount, cycleCount)
                        Row(modifier = Modifier.fillMaxWidth()) {
                            TelemetryMetricTile("Longest run", formatDistance(longestRunM, unit), CharcoalInk, Modifier.weight(1f))
                            TelemetryMetricTile("Fastest pace", formatPace(fastestPace, unit), BuddyPinkTop, Modifier.weight(1f))
                        }
                        Row(modifier = Modifier.fillMaxWidth()) {
                            TelemetryMetricTile("Strength volume", "${"%.0f".format(totalVolumeKg)} kg", BuddyLavenderTop, Modifier.weight(1f))
                            TelemetryMetricTile("Total sessions", "$totalSessions", BuddyMintTop, Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Soft Lavender/White Platforms, Calendar & Export Hub
        item {
            val availability = remember { healthConnectManager.checkAvailability() }
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                GradientBuddyCard(
                    brush = Brush.verticalGradient(listOf(PillLavender, WarmWhite)),
                    cornerRadius = 26.dp,
                    padding = 18.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Chunky3DIconBadge(
                                icon = Icons.Rounded.HealthAndSafety,
                                backgroundColor = CharcoalInk,
                                tint = BuddyMintLight,
                                sizeDp = 40.dp
                            )
                            Text(
                                "Platforms, calendar & mail",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = PlayfulDisplayFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = CharcoalInk
                            )
                        }

                        Bouncy3DButton(
                            text = if (healthConnected) "Sync Health Connect" else "Connect Health Connect",
                            icon = if (healthConnected) Icons.Rounded.CheckCircle else Icons.Rounded.Sync,
                            containerColor = if (healthConnected) BuddyMintTop else CharcoalInk,
                            contentColor = WarmWhite,
                            onClick = {
                                if (availability != HealthConnectAvailability.AVAILABLE) {
                                    onEmitMessage("Health Connect isn't installed on this device. Use GPX/CSV export below for Apple Health or Strava.")
                                } else if (!healthConnected) {
                                    healthPermissionLauncher.launch(healthConnectManager.requiredPermissions)
                                } else {
                                    val unsynced = activities.firstOrNull { !it.syncedToHealth }
                                    if (unsynced != null) onSyncActivityToHealth(unsynced)
                                    else onEmitMessage("All recorded activities are already synced to Health Connect.")
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("health_connect_sync_button")
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Bouncy3DButton(
                                text = "CSV",
                                icon = Icons.Rounded.Download,
                                containerColor = WarmWhite,
                                contentColor = CharcoalInk,
                                height = 48.dp,
                                onClick = {
                                    val csv = FitnessExportManager.createFullCsvFile(context, activities, workouts, fuelLogs)
                                    FitnessExportManager.shareFile(context, csv, "text/csv", "Vektor Full Export (CSV)")
                                        .onFailure { onEmitMessage("Export failed: ${it.localizedMessage}") }
                                },
                                modifier = Modifier.weight(1f).testTag("export_csv_button")
                            )
                            Bouncy3DButton(
                                text = "GPX export",
                                icon = Icons.Rounded.Share,
                                containerColor = BuddyLavenderTop,
                                contentColor = WarmWhite,
                                height = 48.dp,
                                onClick = {
                                    val latest = activities.firstOrNull()
                                    if (latest == null) {
                                        onEmitMessage("Record an activity first to export GPX for Apple Health / Strava.")
                                    } else {
                                        val gpx = FitnessExportManager.createActivityGpxFile(context, latest)
                                        FitnessExportManager.shareFile(context, gpx, "application/gpx+xml", "Vektor Route GPX (${latest.title})")
                                            .onFailure { onEmitMessage("GPX export failed: ${it.localizedMessage}") }
                                    }
                                },
                                modifier = Modifier.weight(1f).testTag("export_gpx_button")
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Bouncy3DButton(
                                text = "Calendar",
                                icon = Icons.Rounded.CalendarMonth,
                                containerColor = PillPeach,
                                contentColor = CharcoalInk,
                                height = 48.dp,
                                onClick = onOpenScheduleDialog,
                                modifier = Modifier.weight(1f).testTag("stats_calendar_button")
                            )
                            Bouncy3DButton(
                                text = "Email digest",
                                icon = Icons.Rounded.Email,
                                containerColor = BuddyPinkTop,
                                contentColor = WarmWhite,
                                height = 48.dp,
                                onClick = {
                                    FitnessExportManager.launchEmailSummaryDraft(
                                        context = context,
                                        recipientEmail = profile.email,
                                        activities = filteredActivities,
                                        workouts = filteredWorkouts,
                                        todayWaterMl = todayWaterMl,
                                        todayProteinG = todayProteinG,
                                        unitSystem = unit
                                    ).onFailure { onEmitMessage("No email client found.") }
                                },
                                modifier = Modifier.weight(1f).testTag("email_summary_button")
                            )
                        }

                        Text(
                            "GPX files import cleanly into Apple Health companions, Strava, and Garmin Connect.",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = CozySansFamily),
                            color = MutedSlate
                        )
                    }
                }
            }
        }

        if (filteredActivities.isNotEmpty()) {
            item {
                Text(
                    "Export individual sessions",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = WarmSerifFamily,
                        fontWeight = FontWeight.Medium
                    ),
                    color = WarmWhite,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
            items(filteredActivities.take(8), key = { it.id }) { act ->
                val typeIcon = when (act.type) {
                    ActivityType.RUN.name -> Icons.Rounded.DirectionsRun
                    ActivityType.WALK.name -> Icons.Rounded.DirectionsWalk
                    else -> Icons.Rounded.DirectionsBike
                }
                val badgeBg = when (act.type) {
                    ActivityType.RUN.name -> PillPink
                    ActivityType.WALK.name -> PillLavender
                    else -> PillPeach
                }
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Chunky3DCard(surfaceColor = WarmWhite, cornerRadius = 22.dp, padding = 12.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Chunky3DIconBadge(
                                    icon = typeIcon,
                                    backgroundColor = badgeBg,
                                    tint = CharcoalInk,
                                    sizeDp = 38.dp
                                )
                                Column {
                                    Text(
                                        act.title,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = PlayfulDisplayFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = CharcoalInk
                                    )
                                    Text(
                                        "${act.type} · ${formatDistance(act.distanceMeters, unit)} · ${if (act.syncedToHealth) "Synced" else "Local"}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = CozySansFamily),
                                        color = if (act.syncedToHealth) BuddyMintTop else MutedSlate
                                    )
                                }
                            }
                            Row {
                                IconButton(onClick = { onSyncActivityToHealth(act) }) {
                                    Icon(
                                        if (act.syncedToHealth) Icons.Rounded.CheckCircle else Icons.Rounded.Sync,
                                        contentDescription = "Sync to Health Connect",
                                        tint = if (act.syncedToHealth) BuddyMintTop else CharcoalInk,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(onClick = {
                                    val gpx = FitnessExportManager.createActivityGpxFile(context, act)
                                    FitnessExportManager.shareFile(context, gpx, "application/gpx+xml", "Export ${act.title}")
                                }) {
                                    Icon(Icons.Rounded.Share, contentDescription = "Share GPX", tint = CharcoalInk, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class MonthCalendarData(
    val monthLabel: String,
    val daysInMonth: Int,
    val leadingBlanks: Int,
    val todayDay: Int,
    val activeDayTypes: Map<Int, String>
)
