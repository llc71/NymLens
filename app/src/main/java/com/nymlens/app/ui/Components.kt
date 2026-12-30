package com.nymlens.app.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** Spacing scale used everywhere, so screens line up. */
object Gap {
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val xl = 24.dp
}

/** Back arrow, title and optional actions; the same on every full screen. */
@Composable
fun TopBar(title: String, onBack: (() -> Unit)?, backIcon: ImageVector = Icons.AutoMirrored.Outlined.ArrowBack, actions: @Composable () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().statusBarsPadding().heightIn(min = 56.dp).padding(horizontal = Gap.xs), verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) IconButton(onClick = onBack) { Icon(backIcon, "Back") } else Spacer(Modifier.width(Gap.m))
        Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f).padding(start = Gap.xs), maxLines = 1)
        actions()
    }
}

@Composable
fun Pill(text: String, selected: Boolean, onClick: () -> Unit) {
    val bg by animateColorAsState(if (selected) NymColors.Mint else NymColors.Surface2, label = "pill")
    Box(Modifier.clip(RoundedCornerShape(50)).background(bg).clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 8.dp)) {
        Text(text, color = if (selected) NymColors.OnMint else NymColors.Text, style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium)
    }
}

/** A tonal button with an icon; used for every action under a result. */
@Composable
fun ActionButton(text: String, onClick: () -> Unit, icon: ImageVector? = null, enabled: Boolean = true) {
    FilledTonalButton(onClick = onClick, enabled = enabled, contentPadding = PaddingValues(start = if (icon != null) 12.dp else 16.dp, end = 16.dp),
        colors = ButtonDefaults.filledTonalButtonColors(containerColor = NymColors.Surface3, contentColor = NymColors.Text)) {
        if (icon != null) { Icon(icon, null, Modifier.size(18.dp), tint = NymColors.Mint); Spacer(Modifier.width(Gap.s)) }
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

/** A row of actions that scrolls sideways when it does not fit. */
@Composable
fun ActionRow(content: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Gap.s)) { content() }
}

@Composable
fun Card(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().clip(MaterialTheme.shapes.large).background(NymColors.Surface2).padding(Gap.l), content = content)
}

@Composable
fun Hint(text: String, modifier: Modifier = Modifier) = Text(text, color = NymColors.Muted, style = MaterialTheme.typography.bodySmall, modifier = modifier)

@Composable
fun SectionTitle(text: String) {
    Text(text, color = NymColors.Lavender, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = Gap.xl, bottom = Gap.s, start = Gap.xs))
}

/** Spinner with a short line of text. */
@Composable
fun BusyRow(text: String) {
    Row(Modifier.padding(vertical = Gap.s), verticalAlignment = Alignment.CenterVertically) {
        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = NymColors.Mint)
        Spacer(Modifier.width(Gap.m))
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

/** Empty and error states: icon, short title, one helpful sentence, optional action. */
@Composable
fun StatusMessage(icon: ImageVector, title: String, body: String, isError: Boolean = false, action: Pair<String, () -> Unit>? = null) {
    Column(Modifier.fillMaxWidth().padding(vertical = Gap.l), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(48.dp).clip(CircleShape).background(if (isError) Color(0x33FF8A94) else NymColors.Surface3), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = if (isError) NymColors.Danger else NymColors.Mint, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.height(Gap.m))
        Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(Gap.xs))
        Text(body, style = MaterialTheme.typography.bodyMedium, color = NymColors.Muted, textAlign = TextAlign.Center)
        action?.let { (label, onClick) -> Spacer(Modifier.height(Gap.m)); TextButton(onClick = onClick) { Text(label) } }
    }
}

/** Two-option row like a segmented control; fixed height so nothing below it moves. */
@Composable
fun Segmented(options: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.clip(RoundedCornerShape(50)).background(NymColors.Surface2).padding(4.dp)) {
        options.forEachIndexed { i, label ->
            val on = i == selected
            Box(Modifier.weight(1f).height(36.dp).clip(RoundedCornerShape(50)).background(if (on) NymColors.Mint else Color.Transparent)
                .clickable { onSelect(i) }, contentAlignment = Alignment.Center) {
                Text(label, color = if (on) NymColors.OnMint else NymColors.Text, style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium)
            }
        }
    }
}
