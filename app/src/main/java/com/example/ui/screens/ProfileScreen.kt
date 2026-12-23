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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UnitSystem
import com.example.data.UserProfile
import com.example.ui.components.Bouncy3DButton
import com.example.ui.components.BuddyExpression
import com.example.ui.components.RoundBuddyFace
import com.example.ui.theme.BuddyLavenderMid
import com.example.ui.theme.BuddyMintLight
import com.example.ui.theme.BuddyMintTop
import com.example.ui.theme.BuddyOrangeMid
import com.example.ui.theme.BuddyOrangeTop
import com.example.ui.theme.BuddyPinkMid
import com.example.ui.theme.BuddyPinkTop
import com.example.ui.theme.CharcoalCanvas
import com.example.ui.theme.CharcoalInk
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CozySansFamily
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.MutedMist
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.PillMint
import com.example.ui.theme.PlayfulDisplayFamily
import com.example.ui.theme.WarmOffWhite
import com.example.ui.theme.WarmSerifFamily
import com.example.ui.theme.WarmWhite

@Composable
fun ProfileScreen(
    profile: UserProfile,
    healthConnected: Boolean,
    isGuestMode: Boolean = false,
    onSaveProfile: (String, Double, Double, UnitSystem, Long, Long, Long, Boolean) -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var name by remember(profile.displayName) { mutableStateOf(profile.displayName) }
    var weight by remember(profile.weightKg) { mutableStateOf("%.0f".format(profile.weightKg)) }
    var height by remember(profile.heightCm) { mutableStateOf("%.0f".format(profile.heightCm)) }
    var unit by remember(profile.unitSystem) { mutableStateOf(UnitSystem.fromRaw(profile.unitSystem)) }
    var waterGoal by remember(profile.dailyWaterGoalMl) { mutableStateOf(profile.dailyWaterGoalMl.toString()) }
    var proteinGoal by remember(profile.dailyProteinGoalG) { mutableStateOf(profile.dailyProteinGoalG.toString()) }
    var calGoal by remember(profile.dailyCalorieBurnGoal) { mutableStateOf(profile.dailyCalorieBurnGoal.toString()) }
    var reminders by remember(profile.remindersEnabled) { mutableStateOf(profile.remindersEnabled) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = WarmOffWhite,
        unfocusedContainerColor = WarmOffWhite,
        focusedBorderColor = CharcoalInk,
        unfocusedBorderColor = Color(0xFFE4E2DE),
        focusedTextColor = CharcoalInk,
        unfocusedTextColor = CharcoalInk,
        focusedLabelColor = CharcoalInk,
        unfocusedLabelColor = MutedSlate,
        cursorColor = BuddyPinkTop
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CharcoalCanvas),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(CharcoalSurface)
                        .clickable { onBack() }
                        .testTag("profile_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = WarmWhite, modifier = Modifier.size(20.dp))
                }
                Text(
                    "Profile",
                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = WarmSerifFamily, fontWeight = FontWeight.Medium),
                    color = WarmWhite
                )
                Spacer(Modifier.size(44.dp))
            }
        }

        // Playful expressive buddy portrait stage
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RoundBuddyFace(
                    topColor = BuddyPinkTop,
                    bottomColor = BuddyPinkMid,
                    expression = BuddyExpression.EXCITED,
                    sizeDp = 96.dp,
                    showHair = true
                )
                Text(
                    profile.displayName.ifBlank { "Athlete" },
                    style = MaterialTheme.typography.displaySmall.copy(fontFamily = WarmSerifFamily, fontWeight = FontWeight.SemiBold),
                    color = WarmWhite
                )
                Text(
                    if (isGuestMode) "Local guest profile · Sign in to sync" else profile.email ?: "Synced with Google",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedMist
                )
            }
        }

        // Health status pill
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(if (healthConnected) PillMint else CharcoalSurface)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    if (healthConnected) Icons.Rounded.CheckCircle else Icons.Rounded.HealthAndSafety,
                    contentDescription = null,
                    tint = if (healthConnected) BuddyMintTop else BuddyOrangeMid
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (healthConnected) "Health Connect linked" else "Health Connect ready",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (healthConnected) CharcoalInk else WarmWhite
                    )
                    Text(
                        if (healthConnected) "Activities sync automatically" else "Connect from the Stats tab",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (healthConnected) MutedSlate else MutedMist
                    )
                }
            }
        }

        // Crisp white settings form card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(WarmWhite)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Personal Details",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = PlayfulDisplayFamily),
                    color = CharcoalInk
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Display name") },
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = weight,
                        onValueChange = { weight = it },
                        label = { Text("Weight (kg)") },
                        shape = RoundedCornerShape(16.dp),
                        colors = fieldColors,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = height,
                        onValueChange = { height = it },
                        label = { Text("Height (cm)") },
                        shape = RoundedCornerShape(16.dp),
                        colors = fieldColors,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text("Units", style = MaterialTheme.typography.labelMedium, color = MutedSlate)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    UnitSystem.entries.forEach { sys ->
                        val selected = unit == sys
                        FilterChip(
                            selected = selected,
                            onClick = { unit = sys },
                            label = { Text(sys.name.lowercase().replaceFirstChar { it.uppercase() }) },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = WarmOffWhite,
                                labelColor = MutedSlate,
                                selectedContainerColor = CharcoalInk,
                                selectedLabelColor = WarmWhite
                            ),
                            border = null
                        )
                    }
                }

                Text("Daily Goals", style = MaterialTheme.typography.labelMedium, color = MutedSlate)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = waterGoal,
                        onValueChange = { waterGoal = it },
                        label = { Text("Water ml") },
                        shape = RoundedCornerShape(16.dp),
                        colors = fieldColors,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = proteinGoal,
                        onValueChange = { proteinGoal = it },
                        label = { Text("Protein g") },
                        shape = RoundedCornerShape(16.dp),
                        colors = fieldColors,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = calGoal,
                    onValueChange = { calGoal = it },
                    label = { Text("Calorie burn goal") },
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Workout reminders", style = MaterialTheme.typography.titleSmall, color = CharcoalInk)
                        Text("Daily nudges to keep your streak glowing", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                    }
                    Switch(
                        checked = reminders,
                        onCheckedChange = { reminders = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = WarmWhite,
                            checkedTrackColor = BuddyMintTop
                        )
                    )
                }

                Spacer(Modifier.height(4.dp))
                Bouncy3DButton(
                    text = "Save Profile",
                    icon = Icons.Rounded.Save,
                    containerColor = CharcoalInk,
                    contentColor = WarmWhite,
                    onClick = {
                        onSaveProfile(
                            name,
                            weight.toDoubleOrNull() ?: profile.weightKg,
                            height.toDoubleOrNull() ?: profile.heightCm,
                            unit,
                            waterGoal.toLongOrNull() ?: profile.dailyWaterGoalMl,
                            proteinGoal.toLongOrNull() ?: profile.dailyProteinGoalG,
                            calGoal.toLongOrNull() ?: profile.dailyCalorieBurnGoal,
                            reminders
                        )
                    },
                    modifier = Modifier.fillMaxWidth().testTag("save_profile_button")
                )
            }
        }

        item {
            Bouncy3DButton(
                text = if (isGuestMode) "Exit Guest Mode" else "Sign Out",
                icon = Icons.AutoMirrored.Rounded.Logout,
                containerColor = CharcoalSurface,
                contentColor = if (isGuestMode) BuddyMintLight else ErrorCrimson,
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth().testTag("sign_out_button")
            )
        }
    }
}
