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
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ActivityRecord
import com.example.data.ActivityType
import com.example.data.GhostRun
import com.example.data.GroupChallenge
import com.example.data.LeaderboardEntry
import com.example.data.RunningClub
import com.example.data.UnitSystem
import com.example.platform.formatPace
import com.example.ui.components.Bouncy3DButton
import com.example.ui.components.BrutalStickerTag
import com.example.ui.components.BuddyExpression
import com.example.ui.components.Chunky3DCard
import com.example.ui.components.Chunky3DIconBadge
import com.example.ui.components.CloudBuddyIllustration
import com.example.ui.components.GradientBuddyCard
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
import com.example.ui.theme.CharcoalSurfaceHigh
import com.example.ui.theme.CozySansFamily
import com.example.ui.theme.MutedMist
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.PillLavender
import com.example.ui.theme.PillMint
import com.example.ui.theme.PillPeach
import com.example.ui.theme.PillPink
import com.example.ui.theme.PillYellow
import com.example.ui.theme.PlayfulDisplayFamily
import com.example.ui.theme.TelemetryNumberStyle
import com.example.ui.theme.WarmSerifFamily
import com.example.ui.theme.WarmWhite

@Composable
fun ArenaScreen(
    uid: String,
    isGuestMode: Boolean,
    weekKey: String,
    leaderboard: List<LeaderboardEntry>,
    challenges: List<GroupChallenge>,
    clubs: List<RunningClub>,
    ghostRuns: List<GhostRun>,
    myActivities: List<ActivityRecord>,
    onCreateChallenge: (String, String, ActivityType, Double, Int) -> Unit,
    onJoinChallenge: (GroupChallenge) -> Unit,
    onCreateClub: (String, String) -> Unit,
    onJoinClubByCode: (String) -> Unit,
    onRaceGhost: (GhostRun) -> Unit,
    onPublishGhost: (ActivityRecord) -> Unit,
    onRequestSignIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSection by remember { mutableIntStateOf(0) } // 0 Board, 1 Challenges, 2 Clubs, 3 Ghosts
    var showCreateChallenge by remember { mutableStateOf(false) }
    var showCreateClub by remember { mutableStateOf(false) }
    var showJoinClub by remember { mutableStateOf(false) }
    var showScoringInfo by remember { mutableStateOf(false) }
    var selectedClubFilter by remember { mutableStateOf<RunningClub?>(null) }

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

    val displayedBoard = remember(leaderboard, selectedClubFilter) {
        if (selectedClubFilter == null) leaderboard
        else leaderboard.filter { it.userId in selectedClubFilter!!.memberUids }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CharcoalCanvas),
        contentPadding = PaddingValues(top = 12.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Warm Serif Header + Score Rules circular button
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
                        text = "Community · $weekKey",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = CozySansFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = BuddyPinkMid
                    )
                    Text(
                        text = "Arena",
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontFamily = WarmSerifFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 36.sp
                        ),
                        color = WarmWhite
                    )
                }
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .background(CharcoalSurface)
                        .clickable { showScoringInfo = true }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Info,
                            contentDescription = "Score rules",
                            tint = BuddyYellowLight,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            "Rules",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = CozySansFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = WarmWhite
                        )
                    }
                }
            }
        }

        // Playful Pink Cloud Buddy Arena Hero Banner
        item {
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                GradientBuddyCard(
                    brush = Brush.horizontalGradient(
                        listOf(BuddyPinkTop, BuddyPinkMid, BuddyPinkGlow)
                    ),
                    cornerRadius = 26.dp,
                    padding = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        CloudBuddyIllustration(
                            glowColor = BuddyPinkGlow,
                            midColor = BuddyPinkMid,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(width = 148.dp, height = 102.dp)
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(start = 18.dp, end = 150.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            BrutalStickerTag(
                                text = when (selectedSection) {
                                    0 -> "${displayedBoard.size} runners active"
                                    1 -> "${challenges.size} live races"
                                    2 -> "${clubs.size} joined clubs"
                                    else -> "${ghostRuns.size} ghost pacers"
                                },
                                backgroundColor = WarmWhite.copy(alpha = 0.85f),
                                textColor = CharcoalInk
                            )
                            Text(
                                text = when (selectedSection) {
                                    0 -> "Climb together!"
                                    1 -> "Join a group race"
                                    2 -> "Run with your crew"
                                    else -> "Chase a fast ghost"
                                },
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = WarmSerifFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 21.sp
                                ),
                                color = CharcoalInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Full-Pill Tab Selector
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val tabs = listOf("Leaderboard", "Challenges", "Clubs", "Ghost Race")
                itemsIndexed(tabs) { idx, label ->
                    val selected = selectedSection == idx
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) WarmWhite else CharcoalSurface)
                            .clickable { selectedSection = idx }
                            .padding(horizontal = 18.dp, vertical = 11.dp)
                            .testTag("arena_tab_$idx"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = CozySansFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            ),
                            color = if (selected) CharcoalInk else MutedMist
                        )
                    }
                }
            }
        }

        if (isGuestMode) {
            item {
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Chunky3DCard(
                        surfaceColor = PillPeach,
                        cornerRadius = 22.dp,
                        padding = 14.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Chunky3DIconBadge(
                                icon = Icons.Rounded.Lock,
                                backgroundColor = CharcoalInk,
                                tint = WarmWhite,
                                sizeDp = 38.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Guest preview mode",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = PlayfulDisplayFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = CharcoalInk
                                )
                                Text(
                                    "Sign in with Google to join clubs, races & weekly boards.",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = CozySansFamily),
                                    color = CharcoalInk.copy(alpha = 0.85f)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .background(CharcoalInk)
                                    .clickable { onRequestSignIn() }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Sign in",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = CozySansFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = WarmWhite
                                )
                            }
                        }
                    }
                }
            }
        }

        when (selectedSection) {
            0 -> {
                if (clubs.isNotEmpty()) {
                    item {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                val selected = selectedClubFilter == null
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50))
                                        .background(if (selected) PillLavender else CharcoalSurface)
                                        .clickable { selectedClubFilter = null }
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "Global",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = CozySansFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (selected) CharcoalInk else MutedMist
                                    )
                                }
                            }
                            items(clubs, key = { it.code }) { club ->
                                val selected = selectedClubFilter?.code == club.code
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50))
                                        .background(if (selected) PillMint else CharcoalSurface)
                                        .clickable { selectedClubFilter = club }
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        club.name,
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

                if (displayedBoard.isEmpty()) {
                    item {
                        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                            EmptyArenaCard(
                                topColor = BuddyYellowTop,
                                bottomColor = BuddyYellowLight,
                                title = "Be first on the podium",
                                subtitle = "Finish a run, walk, or ride to earn your Vektor Score and claim #1 this week."
                            )
                        }
                    }
                } else {
                    item {
                        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                            PodiumRow(displayedBoard.take(3))
                        }
                    }

                    itemsIndexed(displayedBoard) { index, entry ->
                        val isMe = entry.userId == uid
                        val (bTop, bBot, bExpr) = buddyPaletteForRank(index)
                        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                            Chunky3DCard(
                                surfaceColor = if (isMe) WarmWhite else CharcoalSurface,
                                cornerRadius = 22.dp,
                                padding = 14.dp
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "#${index + 1}",
                                        style = TelemetryNumberStyle.copy(
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (isMe) BuddyLavenderTop else MutedMist,
                                        modifier = Modifier.width(26.dp),
                                        textAlign = TextAlign.Center
                                    )
                                    RoundBuddyFace(
                                        topColor = bTop,
                                        bottomColor = bBot,
                                        expression = if (index == 0 || isMe) BuddyExpression.EXCITED else bExpr,
                                        sizeDp = 40.dp,
                                        showHair = index < 3
                                    )
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = entry.displayName + if (isMe) " (You)" else "",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = PlayfulDisplayFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp
                                            ),
                                            color = if (isMe) CharcoalInk else WarmWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                "${"%.1f".format(entry.distanceKm)} km",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = CozySansFamily,
                                                    fontSize = 11.sp
                                                ),
                                                color = if (isMe) MutedSlate else MutedMist
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Icon(
                                                    Icons.Rounded.LocalFireDepartment,
                                                    contentDescription = null,
                                                    tint = BuddyOrangeTop,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Text(
                                                    "${entry.streakDays}d",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = CozySansFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.sp
                                                    ),
                                                    color = if (isMe) CharcoalInk else WarmWhite
                                                )
                                            }
                                            Text(
                                                "${entry.activityCount} runs",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = CozySansFamily,
                                                    fontSize = 11.sp
                                                ),
                                                color = if (isMe) MutedSlate else MutedMist
                                            )
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            "${entry.score}",
                                            style = TelemetryNumberStyle.copy(
                                                fontSize = 19.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = if (isMe) CharcoalInk else WarmWhite
                                        )
                                        Text(
                                            "pts",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = CozySansFamily,
                                                fontSize = 10.sp
                                            ),
                                            color = if (isMe) MutedSlate else MutedMist
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                item {
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        Bouncy3DButton(
                            text = "Host group challenge",
                            icon = Icons.Rounded.Add,
                            containerColor = WarmWhite,
                            contentColor = CharcoalInk,
                            onClick = { if (isGuestMode) onRequestSignIn() else showCreateChallenge = true },
                            modifier = Modifier.fillMaxWidth().testTag("create_challenge_button")
                        )
                    }
                }
                if (challenges.isEmpty()) {
                    item {
                        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                            EmptyArenaCard(
                                topColor = BuddyLavenderTop,
                                bottomColor = BuddyLavenderMid,
                                title = "Launch the first race",
                                subtitle = "Create a 5K Tempo Dash or Weekly Distance challenge anyone can join."
                            )
                        }
                    }
                } else {
                    itemsIndexed(challenges, key = { _, it -> it.id }) { idx, ch ->
                        val joined = uid in ch.memberUids
                        val myKm = ch.memberProgressKm[uid] ?: 0.0
                        val daysLeft = ((ch.endsAtMillis - System.currentTimeMillis()) / 86_400_000L).coerceAtLeast(0L)
                        val gradColors = when (idx % 4) {
                            0 -> listOf(BuddyLavenderTop, BuddyLavenderMid)
                            1 -> listOf(BuddyBlueTop, BuddySkyLight)
                            2 -> listOf(BuddyOrangeTop, BuddyOrangeMid)
                            else -> listOf(BuddyMintTop, BuddyMintLight)
                        }
                        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                            GradientBuddyCard(
                                brush = Brush.linearGradient(gradColors),
                                cornerRadius = 24.dp,
                                padding = 16.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Chunky3DIconBadge(
                                            icon = modeIcon(ch.activityType),
                                            backgroundColor = WarmWhite.copy(alpha = 0.88f),
                                            tint = CharcoalInk,
                                            sizeDp = 42.dp
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                ch.title,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontFamily = PlayfulDisplayFamily,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = CharcoalInk
                                            )
                                            Text(
                                                "${ch.memberUids.size} racing · ${daysLeft}d left · ${"%.0f".format(ch.targetKm)} km goal",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = CozySansFamily,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 11.sp
                                                ),
                                                color = CharcoalInk.copy(alpha = 0.80f)
                                            )
                                        }
                                        if (joined) {
                                            BrutalStickerTag(
                                                text = "Joined",
                                                backgroundColor = WarmWhite,
                                                textColor = CharcoalInk
                                            )
                                        }
                                    }
                                    if (ch.description.isNotBlank()) {
                                        Text(
                                            ch.description,
                                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = CozySansFamily),
                                            color = CharcoalInk.copy(alpha = 0.88f)
                                        )
                                    }
                                    if (joined) {
                                        PlayfulProgressPill(
                                            progress = (myKm / ch.targetKm.coerceAtLeast(1.0)).toFloat(),
                                            color = WarmWhite,
                                            trackColor = CharcoalInk.copy(alpha = 0.20f),
                                            height = 10.dp
                                        )
                                        Text(
                                            "${"%.2f".format(myKm)} / ${"%.1f".format(ch.targetKm)} km logged",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = CozySansFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = CharcoalInk
                                        )
                                    } else {
                                        Bouncy3DButton(
                                            text = "Join challenge",
                                            containerColor = CharcoalInk,
                                            contentColor = WarmWhite,
                                            height = 48.dp,
                                            onClick = { if (isGuestMode) onRequestSignIn() else onJoinChallenge(ch) },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Bouncy3DButton(
                            text = "Create club",
                            icon = Icons.Rounded.Add,
                            containerColor = BuddyLavenderMid,
                            contentColor = CharcoalInk,
                            height = 48.dp,
                            onClick = { if (isGuestMode) onRequestSignIn() else showCreateClub = true },
                            modifier = Modifier.weight(1f).testTag("create_club_button")
                        )
                        Bouncy3DButton(
                            text = "Join code",
                            icon = Icons.Rounded.Groups,
                            containerColor = CharcoalSurface,
                            contentColor = WarmWhite,
                            height = 48.dp,
                            onClick = { if (isGuestMode) onRequestSignIn() else showJoinClub = true },
                            modifier = Modifier.weight(1f).testTag("join_club_button")
                        )
                    }
                }
                if (clubs.isEmpty()) {
                    item {
                        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                            EmptyArenaCard(
                                topColor = BuddyPinkTop,
                                bottomColor = BuddyPinkMid,
                                title = "Build your crew",
                                subtitle = "Create a private running club for a 6-character invite code, or join a friend's crew."
                            )
                        }
                    }
                } else {
                    itemsIndexed(clubs, key = { _, it -> it.code }) { idx, club ->
                        val pillBg = when (idx % 3) {
                            0 -> PillLavender
                            1 -> PillPeach
                            else -> PillMint
                        }
                        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                            Chunky3DCard(
                                surfaceColor = WarmWhite,
                                cornerRadius = 24.dp,
                                padding = 16.dp
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                            val (t, b, e) = buddyPaletteForRank(idx + 1)
                                            RoundBuddyFace(t, b, e, sizeDp = 40.dp)
                                            Column {
                                                Text(
                                                    club.name,
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        fontFamily = PlayfulDisplayFamily,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = CharcoalInk
                                                )
                                                Text(
                                                    "${club.memberUids.size} members",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = CozySansFamily),
                                                    color = MutedSlate
                                                )
                                            }
                                        }
                                        BrutalStickerTag(
                                            text = club.code,
                                            backgroundColor = pillBg,
                                            textColor = CharcoalInk
                                        )
                                    }
                                    if (club.description.isNotBlank()) {
                                        Text(
                                            club.description,
                                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = CozySansFamily),
                                            color = CharcoalInk.copy(alpha = 0.85f)
                                        )
                                    }
                                    Text(
                                        "Share code ${club.code} with friends to compare weekly scores together.",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = CozySansFamily, fontSize = 11.sp),
                                        color = MutedSlate
                                    )
                                }
                            }
                        }
                    }
                }
            }

            3 -> {
                val latestRun = myActivities.firstOrNull { it.distanceMeters >= 300.0 }
                if (latestRun != null) {
                    item {
                        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                            GradientBuddyCard(
                                brush = Brush.horizontalGradient(
                                    listOf(BuddyMintLight, PillMint)
                                ),
                                cornerRadius = 24.dp,
                                padding = 16.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    RoundBuddyFace(
                                        topColor = BuddyMintTop,
                                        bottomColor = BuddyMintLight,
                                        expression = BuddyExpression.EXCITED,
                                        sizeDp = 42.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "Publish latest pace",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = CozySansFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = CharcoalInk.copy(alpha = 0.72f)
                                        )
                                        Text(
                                            "${latestRun.title} · ${"%.2f".format(latestRun.distanceMeters / 1000.0)} km",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = PlayfulDisplayFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = CharcoalInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Bouncy3DButton(
                                        text = "Publish",
                                        containerColor = CharcoalInk,
                                        contentColor = WarmWhite,
                                        height = 48.dp,
                                        onClick = { if (isGuestMode) onRequestSignIn() else onPublishGhost(latestRun) }
                                    )
                                }
                            }
                        }
                    }
                }

                if (ghostRuns.isEmpty()) {
                    item {
                        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                            EmptyArenaCard(
                                topColor = BuddyOrangeTop,
                                bottomColor = BuddyOrangeMid,
                                title = "No ghost pacers yet",
                                subtitle = "Save a run and tap Publish to drop an anonymized ghost pace anyone can race live."
                            )
                        }
                    }
                } else {
                    itemsIndexed(ghostRuns, key = { _, it -> it.id }) { idx, ghost ->
                        val (t, b, _) = buddyPaletteForRank(idx + 2)
                        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                            Chunky3DCard(
                                surfaceColor = CharcoalSurface,
                                cornerRadius = 22.dp,
                                padding = 14.dp
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    RoundBuddyFace(
                                        topColor = t,
                                        bottomColor = b,
                                        expression = BuddyExpression.DETERMINED,
                                        sizeDp = 42.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            ghost.title,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = PlayfulDisplayFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = WarmWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            "${ghost.displayName} · ${"%.1f".format(ghost.distanceKm)} km · ${formatPace(ghost.avgPaceSecPerKm, UnitSystem.METRIC)}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = CozySansFamily,
                                                fontSize = 11.sp
                                            ),
                                            color = MutedMist,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Bouncy3DButton(
                                        text = "Race",
                                        icon = Icons.Rounded.PlayArrow,
                                        containerColor = BuddyPinkTop,
                                        contentColor = WarmWhite,
                                        height = 48.dp,
                                        onClick = { onRaceGhost(ghost) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showScoringInfo) {
        AlertDialog(
            onDismissRequest = { showScoringInfo = false },
            containerColor = CharcoalSurface,
            shape = RoundedCornerShape(28.dp),
            title = {
                Text(
                    "Balanced Vektor Score",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = WarmSerifFamily,
                        fontWeight = FontWeight.Medium
                    ),
                    color = WarmWhite
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Every activity awards points so walkers, runners, and cyclists compete fairly:",
                        color = MutedMist,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = CozySansFamily)
                    )
                    Text("· Distance: 100 pts/km (Run), 115 (Walk), 50 (Cycle)", color = WarmWhite, style = MaterialTheme.typography.bodySmall.copy(fontFamily = CozySansFamily))
                    Text("· Pace bonus: Consistent speed vs mode baseline", color = WarmWhite, style = MaterialTheme.typography.bodySmall.copy(fontFamily = CozySansFamily))
                    Text("· Elevation climb: +0.5 pt per meter climbed", color = WarmWhite, style = MaterialTheme.typography.bodySmall.copy(fontFamily = CozySansFamily))
                    Text("· Active streak: +25 pts per consecutive day", color = BuddyMintLight, style = MaterialTheme.typography.bodySmall.copy(fontFamily = CozySansFamily, fontWeight = FontWeight.Bold))
                }
            },
            confirmButton = {
                Bouncy3DButton(
                    text = "Got it",
                    containerColor = WarmWhite,
                    contentColor = CharcoalInk,
                    height = 48.dp,
                    onClick = { showScoringInfo = false }
                )
            }
        )
    }

    if (showCreateChallenge) {
        var title by remember { mutableStateOf("Weekly 15K Surge") }
        var desc by remember { mutableStateOf("Push together and stack your score before Sunday.") }
        var target by remember { mutableStateOf("15") }
        var days by remember { mutableStateOf("7") }
        var actType by remember { mutableStateOf(ActivityType.RUN) }
        AlertDialog(
            onDismissRequest = { showCreateChallenge = false },
            containerColor = CharcoalSurface,
            shape = RoundedCornerShape(28.dp),
            title = {
                Text(
                    "Host group challenge",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = WarmSerifFamily,
                        fontWeight = FontWeight.Medium
                    ),
                    color = WarmWhite
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, colors = darkFieldColors, shape = RoundedCornerShape(16.dp), singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, colors = darkFieldColors, shape = RoundedCornerShape(16.dp), maxLines = 2)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ActivityType.entries.forEach { t ->
                            val selected = actType == t
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .background(if (selected) PillLavender else CharcoalCanvas)
                                    .clickable { actType = t }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    t.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = CozySansFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (selected) CharcoalInk else MutedMist
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = target, onValueChange = { target = it }, label = { Text("Goal km") }, colors = darkFieldColors, shape = RoundedCornerShape(16.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = days, onValueChange = { days = it }, label = { Text("Days") }, colors = darkFieldColors, shape = RoundedCornerShape(16.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                Bouncy3DButton(
                    text = "Launch",
                    containerColor = BuddyPinkTop,
                    contentColor = WarmWhite,
                    height = 48.dp,
                    onClick = {
                        onCreateChallenge(title, desc, actType, target.toDoubleOrNull() ?: 15.0, days.toIntOrNull() ?: 7)
                        showCreateChallenge = false
                    }
                )
            },
            dismissButton = { TextButton(onClick = { showCreateChallenge = false }) { Text("Cancel", color = MutedMist, fontFamily = CozySansFamily) } }
        )
    }

    if (showCreateClub) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateClub = false },
            containerColor = CharcoalSurface,
            shape = RoundedCornerShape(28.dp),
            title = {
                Text(
                    "Create private club",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = WarmSerifFamily,
                        fontWeight = FontWeight.Medium
                    ),
                    color = WarmWhite
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Club name") }, colors = darkFieldColors, shape = RoundedCornerShape(16.dp), singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Crew motto / details") }, colors = darkFieldColors, shape = RoundedCornerShape(16.dp), maxLines = 2)
                }
            },
            confirmButton = {
                Bouncy3DButton(
                    text = "Create",
                    containerColor = BuddyLavenderMid,
                    contentColor = CharcoalInk,
                    height = 48.dp,
                    onClick = {
                        onCreateClub(name, desc)
                        showCreateClub = false
                    }
                )
            },
            dismissButton = { TextButton(onClick = { showCreateClub = false }) { Text("Cancel", color = MutedMist, fontFamily = CozySansFamily) } }
        )
    }

    if (showJoinClub) {
        var code by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showJoinClub = false },
            containerColor = CharcoalSurface,
            shape = RoundedCornerShape(28.dp),
            title = {
                Text(
                    "Join club by code",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = WarmSerifFamily,
                        fontWeight = FontWeight.Medium
                    ),
                    color = WarmWhite
                )
            },
            text = {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it.uppercase().take(6) },
                    label = { Text("6-character invite code") },
                    colors = darkFieldColors,
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true
                )
            },
            confirmButton = {
                Bouncy3DButton(
                    text = "Join",
                    containerColor = PillMint,
                    contentColor = CharcoalInk,
                    height = 48.dp,
                    onClick = {
                        onJoinClubByCode(code)
                        showJoinClub = false
                    }
                )
            },
            dismissButton = { TextButton(onClick = { showJoinClub = false }) { Text("Cancel", color = MutedMist, fontFamily = CozySansFamily) } }
        )
    }
}

@Composable
private fun PodiumRow(topThree: List<LeaderboardEntry>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        val ordered = when (topThree.size) {
            3 -> listOf(1 to topThree[1], 0 to topThree[0], 2 to topThree[2])
            else -> topThree.mapIndexed { i, e -> i to e }
        }
        ordered.forEach { (rankIdx, entry) ->
            val grad = when (rankIdx) {
                0 -> Brush.verticalGradient(listOf(BuddyPinkTop, BuddyPinkMid))
                1 -> Brush.verticalGradient(listOf(BuddyLavenderTop, BuddyLavenderMid))
                else -> Brush.verticalGradient(listOf(BuddyOrangeTop, BuddyOrangeMid))
            }
            val (bTop, bBot, bExpr) = buddyPaletteForRank(rankIdx)
            val cardHeight = when (rankIdx) {
                0 -> 158.dp
                1 -> 136.dp
                else -> 124.dp
            }
            GradientBuddyCard(
                brush = grad,
                cornerRadius = 26.dp,
                padding = 10.dp,
                modifier = Modifier
                    .weight(1f)
                    .height(cardHeight)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(WarmWhite.copy(alpha = 0.90f))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            "#${rankIdx + 1}",
                            style = TelemetryNumberStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                            color = CharcoalInk
                        )
                    }
                    RoundBuddyFace(
                        topColor = bTop,
                        bottomColor = bBot,
                        expression = if (rankIdx == 0) BuddyExpression.EXCITED else bExpr,
                        sizeDp = if (rankIdx == 0) 52.dp else 44.dp,
                        showHair = true
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            entry.displayName,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = PlayfulDisplayFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            ),
                            color = CharcoalInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "${entry.score} pts",
                            style = TelemetryNumberStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                            color = CharcoalInk.copy(alpha = 0.80f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyArenaCard(
    topColor: Color,
    bottomColor: Color,
    title: String,
    subtitle: String
) {
    Chunky3DCard(surfaceColor = CharcoalSurface, cornerRadius = 26.dp, padding = 24.dp) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RoundBuddyFace(
                topColor = topColor,
                bottomColor = bottomColor,
                expression = BuddyExpression.HAPPY,
                sizeDp = 58.dp,
                showHair = true
            )
            Text(
                title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = WarmSerifFamily,
                    fontWeight = FontWeight.Medium
                ),
                color = WarmWhite
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = CozySansFamily),
                color = MutedMist,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun buddyPaletteForRank(index: Int): Triple<Color, Color, BuddyExpression> = when (index % 5) {
    0 -> Triple(BuddyPinkTop, BuddyPinkMid, BuddyExpression.EXCITED)
    1 -> Triple(BuddyLavenderTop, BuddyLavenderMid, BuddyExpression.HAPPY)
    2 -> Triple(BuddyOrangeTop, BuddyOrangeMid, BuddyExpression.WINK)
    3 -> Triple(BuddyMintTop, BuddyMintLight, BuddyExpression.HAPPY)
    else -> Triple(BuddySkyTop, BuddySkyLight, BuddyExpression.CHILL)
}

private fun modeIcon(typeRaw: String): ImageVector = when (typeRaw) {
    ActivityType.WALK.name -> Icons.Rounded.DirectionsWalk
    ActivityType.CYCLE.name -> Icons.Rounded.DirectionsBike
    else -> Icons.Rounded.DirectionsRun
}
