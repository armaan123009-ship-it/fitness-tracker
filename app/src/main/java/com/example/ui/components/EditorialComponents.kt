package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BerryInk
import com.example.ui.theme.CardBevel
import com.example.ui.theme.CardRim
import com.example.ui.theme.CloudWhite
import com.example.ui.theme.CoralBevel
import com.example.ui.theme.CoralPop
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.CreamWarm
import com.example.ui.theme.TelemetryNumberStyle

fun Modifier.editorialFlowLines(
    @Suppress("UNUSED_PARAMETER") strokeColor: Color = Color.Transparent
): Modifier = this

@Composable
fun EditorialLimeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    height: Dp = 54.dp
) {
    Bouncy3DButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        containerColor = CoralPop,
        bevelColor = CoralBevel,
        contentColor = CloudWhite,
        icon = icon,
        height = height,
        enabled = enabled
    )
}

@Composable
fun EditorialOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER") onDark: Boolean = false,
    icon: ImageVector? = null,
    height: Dp = 50.dp,
    @Suppress("UNUSED_PARAMETER") tonal: Boolean = false
) {
    Bouncy3DButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        containerColor = CloudWhite,
        bevelColor = CardBevel,
        contentColor = BerryInk,
        icon = icon,
        height = height
    )
}

@Composable
fun LabsPanel(
    modifier: Modifier = Modifier,
    innerPadding: Dp = 18.dp,
    borderColor: Color = CardRim,
    content: @Composable () -> Unit
) {
    Chunky3DCard(
        modifier = modifier,
        surfaceColor = CloudWhite,
        bevelColor = CardBevel,
        borderColor = borderColor,
        padding = innerPadding,
        content = content
    )
}

@Composable
fun LimeFramedPanel(
    modifier: Modifier = Modifier,
    innerPadding: Dp = 18.dp,
    content: @Composable () -> Unit
) {
    LabsPanel(modifier = modifier, innerPadding = innerPadding, content = content)
}

@Composable
fun EditorialDarkCard(
    modifier: Modifier = Modifier,
    borderColor: Color = CardRim,
    padding: Dp = 16.dp,
    content: @Composable () -> Unit
) {
    Chunky3DCard(
        modifier = modifier,
        surfaceColor = CloudWhite,
        bevelColor = CardBevel,
        borderColor = borderColor,
        padding = padding,
        content = content
    )
}

@Composable
fun EditorialLightCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = CreamWarm,
    borderColor: Color = CardRim,
    padding: Dp = 16.dp,
    content: @Composable () -> Unit
) {
    Chunky3DCard(
        modifier = modifier,
        surfaceColor = backgroundColor,
        bevelColor = CardBevel,
        borderColor = borderColor,
        padding = padding,
        content = content
    )
}

@Composable
fun EditorialSectionHeader(
    indexLabel: String,
    title: String,
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER") onDark: Boolean = false,
    trailing: @Composable (() -> Unit)? = null
) {
    PlayfulSectionHeader(
        badgeText = indexLabel.uppercase(),
        title = title,
        badgeColor = CoralPop,
        badgeBg = CoralSoft,
        trailing = trailing,
        modifier = modifier
    )
}

@Composable
fun EditorialIndexTag(
    label: String,
    accent: String,
    @Suppress("UNUSED_PARAMETER") onDark: Boolean = false,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(CloudWhite.copy(alpha = 0.94f))
            .padding(horizontal = 12.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = BerryInk)
        Text(
            text = accent,
            style = TelemetryNumberStyle.copy(fontSize = MaterialTheme.typography.labelSmall.fontSize),
            color = CoralPop
        )
    }
}

@Composable
fun VektorLimeSignature(
    @Suppress("UNUSED_PARAMETER") color: Color = Color.Transparent,
    @Suppress("UNUSED_PARAMETER") modifier: Modifier = Modifier
) {}
