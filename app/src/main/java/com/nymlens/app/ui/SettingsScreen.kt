package com.nymlens.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.nymlens.app.BuildConfig
import com.nymlens.app.NymLensApp
import com.nymlens.app.core.Langs
import com.nymlens.app.core.SearchEngine
import com.nymlens.app.ml.Translator
import kotlinx.coroutines.launch

/** The developer's contact links. Opened only when the user taps one. */
object Contact {
    const val X_URL = "https://x.com/xos71"
    const val INSTAGRAM_URL = "https://www.instagram.com/_vexo69/"
    const val EMAIL = "xos71@hotmail.com"
    const val EMAIL_SUBJECT = "NymLens"
}

@Composable
fun SettingsScreen(state: AppState, app: NymLensApp) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var confirmOnline by remember { mutableStateOf(app.prefs.confirmOnline) }
    var engine by remember { mutableStateOf(app.prefs.engine) }
    var packs by remember { mutableStateOf<List<String>?>(null) }
    var reload by remember { mutableIntStateOf(0) }
    LaunchedEffect(reload) { packs = runCatching { Langs.sorted(Translator.downloaded() - "en") }.getOrDefault(emptyList()) }

    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        TopBar("Settings", onBack = { state.goBack() })
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Gap.l)) {
            SectionTitle("Privacy")
            Card {
                Row(Modifier.fillMaxWidth().clickable(role = Role.Switch) { confirmOnline = !confirmOnline; app.prefs.confirmOnline = confirmOnline }
                    .padding(vertical = Gap.s), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Ask before anything goes online", style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(2.dp))
                        Text("NymLens checks with you before your text is sent to a website for search or web translation.",
                            style = MaterialTheme.typography.bodySmall, color = NymColors.Muted)
                    }
                    Spacer(Modifier.width(Gap.m))
                    Switch(confirmOnline, { confirmOnline = it; app.prefs.confirmOnline = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = NymColors.Mint, checkedThumbColor = NymColors.OnMint))
                }
            }

            SectionTitle("Search with")
            Card {
                SearchEngine.entries.forEach { e ->
                    Row(Modifier.fillMaxWidth().height(48.dp).selectable(e == engine, role = Role.RadioButton) { engine = e; app.prefs.engine = e },
                        verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(e == engine, null, colors = RadioButtonDefaults.colors(selectedColor = NymColors.Mint))
                        Spacer(Modifier.width(Gap.m))
                        Text(e.title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        Text(e.domain, style = MaterialTheme.typography.bodySmall, color = NymColors.Muted)
                    }
                }
            }

            SectionTitle("Offline translation")
            Card {
                val list = packs
                when {
                    list == null -> Text("Checking…", style = MaterialTheme.typography.bodyMedium, color = NymColors.Muted)
                    list.isEmpty() -> Text("No language packs yet. NymLens asks before downloading one the first time you translate. English is built in.",
                        style = MaterialTheme.typography.bodyMedium, color = NymColors.Muted)
                    else -> {
                        Text("These languages translate without internet. English is built in.", style = MaterialTheme.typography.bodySmall, color = NymColors.Muted)
                        list.forEach { code ->
                            Row(Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(Langs.name(code), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                TextButton(onClick = {
                                    scope.launch { runCatching { Translator.delete(code) }; reload++ }
                                }) { Text("Delete") }
                            }
                        }
                    }
                }
            }

            SectionTitle("About")
            Card {
                Text("NymLens ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(Gap.xs))
                Text("No ads, no trackers, no account. Text is read and translated on your phone. " +
                    "The internet is only used to download readers and language packs once, and when you choose to search or translate on the web.",
                    style = MaterialTheme.typography.bodyMedium, color = NymColors.Muted)
                Spacer(Modifier.height(Gap.m))
                Text("Built with Google ML Kit and AndroidX.", style = MaterialTheme.typography.bodySmall, color = NymColors.Faint)
            }

            SectionTitle("Contact")
            Card {
                ContactRow(XLogoIcon, "X", "@xos71") { Actions.openWeb(ctx, Contact.X_URL) }
                HorizontalDivider(Modifier.padding(vertical = Gap.xs), color = NymColors.Outline.copy(alpha = 0.6f))
                ContactRow(InstagramIcon, "Instagram", "@_vexo69") { Actions.openWeb(ctx, Contact.INSTAGRAM_URL) }
                HorizontalDivider(Modifier.padding(vertical = Gap.xs), color = NymColors.Outline.copy(alpha = 0.6f))
                ContactRow(Icons.Outlined.Email, "Email", Contact.EMAIL) { Actions.email(ctx, Contact.EMAIL, Contact.EMAIL_SUBJECT) }
            }
            Spacer(Modifier.height(Gap.xl))
        }
    }
}

@Composable
private fun ContactRow(icon: ImageVector, title: String, sub: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(role = Role.Button, onClick = onClick).padding(vertical = Gap.s),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)).background(NymColors.Mint.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
            Icon(icon, null, Modifier.size(20.dp), tint = NymColors.Mint)
        }
        Spacer(Modifier.width(Gap.m))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(sub, style = MaterialTheme.typography.bodySmall, color = NymColors.Muted)
        }
    }
}
