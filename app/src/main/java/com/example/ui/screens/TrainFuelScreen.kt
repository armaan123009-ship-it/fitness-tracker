package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ExerciseCatalog
import com.example.data.FuelCategory
import com.example.data.FuelLog
import com.example.data.MuscleGroup
import com.example.data.UserProfile
import com.example.data.VektorRepository
import com.example.data.WorkoutEnvironment
import com.example.data.WorkoutSession
import com.example.data.WorkoutTemplate
import com.example.platform.formatDuration
import com.example.ui.ActiveWorkoutState
import com.example.ui.components.Bouncy3DButton
import com.example.ui.components.BrutalStickerTag
import com.example.ui.components.BuddyExpression
import com.example.ui.components.Chunky3DCard
import com.example.ui.components.Chunky3DIconBadge
import com.example.ui.components.GradientBuddyCard
import com.example.ui.components.MuscleMap3DViewer
import com.example.ui.components.PlayfulProgressPill
import com.example.ui.components.RoundBuddyFace
import com.example.ui.theme.BuddyBlueBottom
import com.example.ui.theme.BuddyBlueTop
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
import com.example.ui.theme.BuddySkyTop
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
import com.example.ui.theme.WarmOffWhite
import com.example.ui.theme.WarmSerifFamily
import com.example.ui.theme.WarmWhite

@Composable
fun TrainFuelScreen(
    profile: UserProfile,
    workouts: List<WorkoutSession>,
    fuelLogs: List<FuelLog>,
    activeWorkout: ActiveWorkoutState,
    selectedMuscle: MuscleGroup,
    estimatedCalories: Double,
    onSelectMuscle: (MuscleGroup) -> Unit,
    onLoadTemplate: (WorkoutTemplate) -> Unit,
    onAddExercise: (String, MuscleGroup) -> Unit,
    onRemoveExercise: (Int) -> Unit,
    onAddSet: (Int) -> Unit,
    onToggleSetDone: (Int, Int) -> Unit,
    onUpdateSetValues: (Int, Int, Long, Double) -> Unit,
    onStartRest: (Int) -> Unit,
    onFinishWorkout: () -> Unit,
    onLogFuel: (FuelCategory, String, Double, Double) -> Unit,
    onDeleteFuel: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var envFilter by remember { mutableStateOf<WorkoutEnvironment?>(null) }
    var showAddExerciseDialog by remember { mutableStateOf(false) }
    var showCustomProteinDialog by remember { mutableStateOf(false) }
    var showCustomWaterDialog by remember { mutableStateOf(false) }

    val todayKey = remember { VektorRepository.todayDateKey() }
    val todayLogs = remember(fuelLogs, todayKey) { fuelLogs.filter { it.dateKey == todayKey } }
    val waterMl = remember(todayLogs) { todayLogs.filter { it.category == FuelCategory.WATER.name }.sumOf { it.amount } }
    val proteinG = remember(todayLogs) { todayLogs.filter { it.category == FuelCategory.PROTEIN.name }.sumOf { it.amount } }

    val muscleHeatmap = remember(workouts, activeWorkout.exercises) {
        val sevenDaysAgo = System.currentTimeMillis() - 7L * 86_400_000L
        val totals = mutableMapOf<String, Double>()
        workouts.filter { (it.createdAt?.toDate()?.time ?: 0L) >= sevenDaysAgo }.forEach { session ->
            session.muscleGroupLoad.forEach { (muscle, load) ->
                totals[muscle] = ((totals[muscle] ?: 0.0) + load * 0.65).coerceAtMost(1.0)
            }
        }
        activeWorkout.exercises.forEach { ex ->
            val doneSets = ex.sets.count { it.done }
            if (doneSets > 0) {
                totals[ex.muscleGroup] = ((totals[ex.muscleGroup] ?: 0.0) + doneSets * 0.14).coerceAtMost(1.0)
            }
        }
        totals
    }

    val filteredTemplates = remember(envFilter) {
        if (envFilter == null) ExerciseCatalog.templates
        else ExerciseCatalog.templates.filter { it.environment == envFilter }
    }

    val lightFieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = WarmOffWhite,
        unfocusedContainerColor = WarmOffWhite,
        focusedBorderColor = BuddyLavenderTop,
        unfocusedBorderColor = Color(0xFFE2E2E8),
        focusedTextColor = CharcoalInk,
        unfocusedTextColor = CharcoalInk,
        focusedLabelColor = BuddyLavenderTop,
        unfocusedLabelColor = MutedSlate,
        cursorColor = BuddyLavenderTop
    )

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

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CharcoalCanvas),
        contentPadding = PaddingValues(top = 12.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Warm Serif Header + Burn Pill + Lifting Buddy
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "Strength & Fuel",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = CozySansFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = BuddyOrangeMid
                    )
                    Text(
                        text = "Train",
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontFamily = WarmSerifFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 36.sp
                        ),
                        color = WarmWhite
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(CharcoalSurface)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            Icons.Rounded.LocalFireDepartment,
                            contentDescription = "Estimated workout burn",
                            tint = BuddyOrangeTop,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            "${"%.0f".format(estimatedCalories)} kcal",
                            style = TelemetryNumberStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                            color = WarmWhite
                        )
                    }
                    RoundBuddyFace(
                        topColor = BuddyOrangeTop,
                        bottomColor = BuddyOrangeMid,
                        expression = BuddyExpression.DETERMINED,
                        sizeDp = 46.dp,
                        showHair = true
                    )
                }
            }
        }

        // Vibrant Glowing Gradient Water & Protein Bento Cards
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GradientBuddyCard(
                    brush = Brush.verticalGradient(listOf(BuddyBlueTop, BuddySkyLight)),
                    cornerRadius = 26.dp,
                    padding = 14.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = WarmWhite, modifier = Modifier.size(17.dp))
                                Text(
                                    "Water",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = PlayfulDisplayFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = WarmWhite
                                )
                            }
                            RoundBuddyFace(
                                topColor = BuddySkyTop,
                                bottomColor = WarmWhite,
                                expression = BuddyExpression.CHILL,
                                sizeDp = 28.dp
                            )
                        }
                        Text(
                            "${"%.0f".format(waterMl)} / ${profile.dailyWaterGoalMl} ml",
                            style = TelemetryNumberStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                            color = WarmWhite
                        )
                        PlayfulProgressPill(
                            progress = (waterMl / profile.dailyWaterGoalMl.coerceAtLeast(1L)).toFloat(),
                            color = WarmWhite,
                            trackColor = WarmWhite.copy(alpha = 0.28f),
                            height = 9.dp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            PlayfulQuickAddPill(
                                label = "+250",
                                bgColor = WarmWhite,
                                textColor = CharcoalInk,
                                modifier = Modifier.weight(1f).testTag("add_water_250")
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onLogFuel(FuelCategory.WATER, "Glass of Water", 250.0, 0.0)
                            }
                            PlayfulQuickAddPill(
                                label = "+500",
                                bgColor = CharcoalInk.copy(alpha = 0.22f),
                                textColor = WarmWhite,
                                modifier = Modifier.weight(1f).testTag("add_water_500")
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onLogFuel(FuelCategory.WATER, "Bottle", 500.0, 0.0)
                            }
                            PlayfulQuickAddPill(
                                label = "+",
                                bgColor = CharcoalInk,
                                textColor = WarmWhite,
                                modifier = Modifier.testTag("add_water_custom")
                            ) {
                                showCustomWaterDialog = true
                            }
                        }
                    }
                }

                GradientBuddyCard(
                    brush = Brush.verticalGradient(listOf(BuddyOrangeTop, BuddyOrangeMid)),
                    cornerRadius = 26.dp,
                    padding = 14.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = WarmWhite, modifier = Modifier.size(17.dp))
                                Text(
                                    "Protein",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = PlayfulDisplayFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = WarmWhite
                                )
                            }
                            RoundBuddyFace(
                                topColor = BuddyOrangeTop,
                                bottomColor = BuddyOrangeGlow,
                                expression = BuddyExpression.HAPPY,
                                sizeDp = 28.dp
                            )
                        }
                        Text(
                            "${"%.0f".format(proteinG)} / ${profile.dailyProteinGoalG} g",
                            style = TelemetryNumberStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                            color = WarmWhite
                        )
                        PlayfulProgressPill(
                            progress = (proteinG / profile.dailyProteinGoalG.coerceAtLeast(1L)).toFloat(),
                            color = WarmWhite,
                            trackColor = WarmWhite.copy(alpha = 0.28f),
                            height = 9.dp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            PlayfulQuickAddPill(
                                label = "+25g",
                                bgColor = WarmWhite,
                                textColor = CharcoalInk,
                                modifier = Modifier.weight(1f).testTag("add_protein_25")
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onLogFuel(FuelCategory.PROTEIN, "Protein Shake", 25.0, 140.0)
                            }
                            PlayfulQuickAddPill(
                                label = "+30g",
                                bgColor = CharcoalInk.copy(alpha = 0.22f),
                                textColor = WarmWhite,
                                modifier = Modifier.weight(1f).testTag("add_protein_30")
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onLogFuel(FuelCategory.PROTEIN, "High-Protein Meal", 30.0, 320.0)
                            }
                            PlayfulQuickAddPill(
                                label = "+",
                                bgColor = CharcoalInk,
                                textColor = WarmWhite,
                                modifier = Modifier.testTag("add_protein_custom")
                            ) {
                                showCustomProteinDialog = true
                            }
                        }
                    }
                }
            }
        }

        // Sculpted Interactive 3D Anatomy Viewer
        item {
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                MuscleMap3DViewer(
                    muscleLoad = muscleHeatmap,
                    selectedMuscle = selectedMuscle,
                    onMuscleSelected = onSelectMuscle
                )
            }
        }

        // Quick-add pills for selected muscle
        item {
            val suggestions = ExerciseCatalog.libraryByMuscle[selectedMuscle].orEmpty()
            if (suggestions.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Quick-add for ${selectedMuscle.label}",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = WarmSerifFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 18.sp
                        ),
                        color = WarmWhite,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(suggestions) { (exName, env) ->
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .background(CharcoalSurface)
                                    .clickable { onAddExercise(exName, selectedMuscle) }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "+ $exName · ${env.label}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = CozySansFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = BuddyLavenderMid
                                )
                            }
                        }
                    }
                }
            }
        }

        // Home vs Gym Template Picker
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PlayfulEnvPill("All", null, envFilter == null) { envFilter = null }
                    PlayfulEnvPill("Gym", Icons.Rounded.FitnessCenter, envFilter == WorkoutEnvironment.GYM) { envFilter = WorkoutEnvironment.GYM }
                    PlayfulEnvPill("Home", Icons.Rounded.Home, envFilter == WorkoutEnvironment.HOME) { envFilter = WorkoutEnvironment.HOME }
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(filteredTemplates, key = { _, it -> it.id }) { idx, tpl ->
                        val isSelected = activeWorkout.title == tpl.title
                        val grad = when {
                            isSelected -> listOf(BuddyMintLight, PillMint)
                            idx % 3 == 0 -> listOf(BuddyLavenderTop, BuddyLavenderMid)
                            idx % 3 == 1 -> listOf(BuddyPinkTop, BuddyPinkMid)
                            else -> listOf(BuddyBlueBottom, PillSky)
                        }
                        GradientBuddyCard(
                            brush = Brush.verticalGradient(grad),
                            cornerRadius = 22.dp,
                            padding = 14.dp,
                            onClick = { onLoadTemplate(tpl) },
                            modifier = Modifier.width(188.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                BrutalStickerTag(
                                    text = tpl.environment.label,
                                    backgroundColor = WarmWhite.copy(alpha = 0.85f),
                                    textColor = CharcoalInk
                                )
                                Text(
                                    tpl.title,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = PlayfulDisplayFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = CharcoalInk,
                                    maxLines = 1
                                )
                                Text(
                                    "${tpl.estimatedMinutes} min · ${tpl.exercises.size} moves",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = CozySansFamily),
                                    color = CharcoalInk.copy(alpha = 0.78f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Cozy Elevated Active Workout Card with Buddy + Rest Timer Pill
        item {
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                Chunky3DCard(
                    surfaceColor = CharcoalSurface,
                    cornerRadius = 26.dp,
                    padding = 16.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            RoundBuddyFace(
                                topColor = BuddyLavenderTop,
                                bottomColor = BuddyLavenderMid,
                                expression = BuddyExpression.EXCITED,
                                sizeDp = 44.dp
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                BrutalStickerTag(
                                    text = "Active · ${activeWorkout.environment.label}",
                                    backgroundColor = PillPink,
                                    textColor = CharcoalInk
                                )
                                Text(
                                    activeWorkout.title,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = WarmSerifFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 20.sp
                                    ),
                                    color = WarmWhite,
                                    maxLines = 1
                                )
                                Text(
                                    formatDuration(activeWorkout.elapsedSeconds),
                                    style = TelemetryNumberStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
                                    color = BuddyMintLight
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            PlayfulQuickAddPill(
                                label = if (activeWorkout.restSecondsRemaining > 0) "${activeWorkout.restSecondsRemaining}s" else "60s rest",
                                bgColor = PillMint,
                                textColor = CharcoalInk,
                                icon = Icons.Rounded.Timer,
                                modifier = Modifier.testTag("rest_timer_button")
                            ) {
                                onStartRest(60)
                            }
                            IconButton(
                                onClick = { showAddExerciseDialog = true },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(WarmWhite)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Add custom exercise", tint = CharcoalInk)
                            }
                        }
                    }
                }
            }
        }

        // Plush White Exercise Set Logger Cards
        itemsIndexed(activeWorkout.exercises) { exIdx, exercise ->
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                Chunky3DCard(surfaceColor = WarmWhite, cornerRadius = 24.dp, padding = 14.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    exercise.name,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = PlayfulDisplayFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    ),
                                    color = CharcoalInk
                                )
                                BrutalStickerTag(
                                    text = exercise.muscleGroup,
                                    backgroundColor = PillLavender,
                                    textColor = CharcoalInk
                                )
                            }
                            IconButton(onClick = { onRemoveExercise(exIdx) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove exercise", tint = MutedSlate, modifier = Modifier.size(20.dp))
                            }
                        }
                        exercise.sets.forEachIndexed { setIdx, setItem ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (setItem.done) PillMint.copy(alpha = 0.55f) else WarmOffWhite)
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(if (setItem.done) BuddyMintTop else CharcoalInk),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "${setIdx + 1}",
                                        style = TelemetryNumberStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                                        color = WarmWhite
                                    )
                                }
                                OutlinedTextField(
                                    value = if (setItem.reps == 0L) "" else setItem.reps.toString(),
                                    onValueChange = { txt -> onUpdateSetValues(exIdx, setIdx, txt.toLongOrNull() ?: 0L, setItem.weightKg) },
                                    label = { Text("Reps") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = lightFieldColors,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = if (setItem.weightKg == 0.0) "" else "%.0f".format(setItem.weightKg),
                                    onValueChange = { txt -> onUpdateSetValues(exIdx, setIdx, setItem.reps, txt.toDoubleOrNull() ?: 0.0) },
                                    label = { Text("kg") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = lightFieldColors,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onToggleSetDone(exIdx, setIdx)
                                    },
                                    modifier = Modifier.testTag("toggle_set_${exIdx}_${setIdx}")
                                ) {
                                    Icon(
                                        if (setItem.done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = if (setItem.done) "Set completed" else "Mark set complete",
                                        tint = if (setItem.done) BuddyMintTop else MutedSlate,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                        }
                        TextButton(onClick = { onAddSet(exIdx) }) {
                            Text(
                                "+ Add another set",
                                color = BuddyLavenderTop,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = CozySansFamily,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }
        }

        item {
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                Bouncy3DButton(
                    text = "Save workout",
                    icon = Icons.Rounded.CheckCircle,
                    containerColor = WarmWhite,
                    contentColor = CharcoalInk,
                    onClick = onFinishWorkout,
                    modifier = Modifier.fillMaxWidth().testTag("finish_workout_button")
                )
            }
        }

        if (todayLogs.isNotEmpty()) {
            item {
                Text(
                    "Today's fuel log",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = WarmSerifFamily,
                        fontWeight = FontWeight.Medium
                    ),
                    color = WarmWhite,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
            items(todayLogs.take(8), key = { it.id }) { log ->
                val cat = FuelCategory.fromRaw(log.category)
                val isWater = cat == FuelCategory.WATER
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Chunky3DCard(
                        surfaceColor = WarmWhite,
                        cornerRadius = 22.dp,
                        padding = 12.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Chunky3DIconBadge(
                                    icon = if (isWater) Icons.Rounded.WaterDrop else Icons.Rounded.Restaurant,
                                    backgroundColor = if (isWater) PillSky else PillPeach,
                                    tint = CharcoalInk,
                                    sizeDp = 38.dp
                                )
                                Column {
                                    Text(
                                        log.label,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = PlayfulDisplayFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = CharcoalInk
                                    )
                                    Text(
                                        "${"%.0f".format(log.amount)} ${cat.unit}${if (log.calories > 0) " · ${"%.0f".format(log.calories)} kcal" else ""}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = CozySansFamily),
                                        color = MutedSlate
                                    )
                                }
                            }
                            IconButton(onClick = { onDeleteFuel(log.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete fuel log", tint = MutedSlate, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddExerciseDialog) {
        var name by remember { mutableStateOf("") }
        var group by remember { mutableStateOf(selectedMuscle) }
        AlertDialog(
            onDismissRequest = { showAddExerciseDialog = false },
            containerColor = CharcoalSurface,
            shape = RoundedCornerShape(28.dp),
            title = {
                Text(
                    "Add custom exercise",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = WarmSerifFamily,
                        fontWeight = FontWeight.Medium
                    ),
                    color = WarmWhite
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Exercise name") },
                        shape = RoundedCornerShape(16.dp),
                        colors = darkFieldColors,
                        singleLine = true
                    )
                    Text("Target: ${group.label}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = CozySansFamily, fontWeight = FontWeight.Bold), color = BuddyLavenderMid)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(MuscleGroup.entries) { mg ->
                            val selected = group == mg
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .background(if (selected) PillLavender else CharcoalCanvas)
                                    .clickable { group = mg }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    mg.label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = CozySansFamily, fontWeight = FontWeight.Bold),
                                    color = if (selected) CharcoalInk else MutedMist
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Bouncy3DButton(
                    text = "Add",
                    containerColor = WarmWhite,
                    contentColor = CharcoalInk,
                    height = 48.dp,
                    onClick = { onAddExercise(name, group); showAddExerciseDialog = false }
                )
            },
            dismissButton = { TextButton(onClick = { showAddExerciseDialog = false }) { Text("Cancel", color = MutedMist, fontFamily = CozySansFamily) } }
        )
    }

    if (showCustomWaterDialog) {
        var amount by remember { mutableStateOf("350") }
        AlertDialog(
            onDismissRequest = { showCustomWaterDialog = false },
            containerColor = CharcoalSurface,
            shape = RoundedCornerShape(28.dp),
            title = {
                Text(
                    "Log water (ml)",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = WarmSerifFamily,
                        fontWeight = FontWeight.Medium
                    ),
                    color = WarmWhite
                )
            },
            text = {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Milliliters") },
                    shape = RoundedCornerShape(16.dp),
                    colors = darkFieldColors,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            },
            confirmButton = {
                Bouncy3DButton(
                    text = "Log",
                    containerColor = BuddyBlueBottom,
                    contentColor = WarmWhite,
                    height = 48.dp,
                    onClick = {
                        val ml = amount.toDoubleOrNull() ?: 0.0
                        if (ml > 0) onLogFuel(FuelCategory.WATER, "Water", ml, 0.0)
                        showCustomWaterDialog = false
                    }
                )
            },
            dismissButton = { TextButton(onClick = { showCustomWaterDialog = false }) { Text("Cancel", color = MutedMist, fontFamily = CozySansFamily) } }
        )
    }

    if (showCustomProteinDialog) {
        var label by remember { mutableStateOf("Chicken Bowl") }
        var grams by remember { mutableStateOf("40") }
        var kcal by remember { mutableStateOf("480") }
        AlertDialog(
            onDismissRequest = { showCustomProteinDialog = false },
            containerColor = CharcoalSurface,
            shape = RoundedCornerShape(28.dp),
            title = {
                Text(
                    "Log protein entry",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = WarmSerifFamily,
                        fontWeight = FontWeight.Medium
                    ),
                    color = WarmWhite
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Meal / Shake") }, shape = RoundedCornerShape(16.dp), colors = darkFieldColors, singleLine = true)
                    OutlinedTextField(value = grams, onValueChange = { grams = it }, label = { Text("Protein (g)") }, shape = RoundedCornerShape(16.dp), colors = darkFieldColors, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                    OutlinedTextField(value = kcal, onValueChange = { kcal = it }, label = { Text("Calories (optional)") }, shape = RoundedCornerShape(16.dp), colors = darkFieldColors, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                }
            },
            confirmButton = {
                Bouncy3DButton(
                    text = "Save fuel",
                    containerColor = BuddyOrangeTop,
                    contentColor = WarmWhite,
                    height = 48.dp,
                    onClick = {
                        val g = grams.toDoubleOrNull() ?: 0.0
                        if (g > 0) onLogFuel(FuelCategory.PROTEIN, label, g, kcal.toDoubleOrNull() ?: 0.0)
                        showCustomProteinDialog = false
                    }
                )
            },
            dismissButton = { TextButton(onClick = { showCustomProteinDialog = false }) { Text("Cancel", color = MutedMist, fontFamily = CozySansFamily) } }
        )
    }
}

@Composable
private fun PlayfulEnvPill(
    label: String,
    icon: ImageVector?,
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
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (icon != null) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = if (selected) CharcoalInk else MutedMist,
                    modifier = Modifier.size(16.dp)
                )
            }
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
private fun PlayfulQuickAddPill(
    label: String,
    bgColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(34.dp)
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .clickable { onClick() }
            .padding(horizontal = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = textColor, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(
            text = label,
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
