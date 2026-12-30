package com.nymlens.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SelectAll
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nymlens.app.NymLensApp
import com.nymlens.app.core.Langs
import com.nymlens.app.core.OcrResult
import com.nymlens.app.core.Script
import com.nymlens.app.core.Web
import com.nymlens.app.core.Words
import com.nymlens.app.ml.Modules
import com.nymlens.app.ml.Translator
import kotlinx.coroutines.launch
import java.util.Locale

private const val ONE_TIME_SETUP = "Getting ready. This happens only the first time."

/** Text sent online needs the user's OK (unless they turned that off). Holds what is waiting. */
private data class OnlineAsk(val title: String, val body: String, val confirm: String, val url: String)

@Composable
fun ResultScreen(state: AppState, app: NymLensApp) {
    val bitmap = state.image ?: return
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val version = state.imageVersion

    // ---- text recognition ----
    var script by remember { mutableStateOf(app.prefs.script) }
    var ocr by remember(version, script) { mutableStateOf<OcrResult?>(null) }
    var ocrBusy by remember(version, script) { mutableStateOf(true) }
    var ocrNote by remember(version, script) { mutableStateOf<String?>(null) }
    var ocrError by remember(version, script) { mutableStateOf<String?>(null) }
    var retry by remember { mutableIntStateOf(0) }
    var selected by remember(version, script) { mutableStateOf(setOf<Int>()) }
    LaunchedEffect(version, script, retry) {
        if (ocr != null) return@LaunchedEffect
        ocrBusy = true; ocrError = null; ocrNote = null
        try {
            ocr = app.ocr.recognize(bitmap, script) { ocrNote = ONE_TIME_SETUP }
        } catch (e: Exception) {
            ocrError = Modules.message(e, "The text couldn't be read. Please try again.")
        } finally { ocrBusy = false; ocrNote = null }
    }
    val ready = ocr?.takeIf { !it.isEmpty }
    val text = ready?.let { r -> Words.join(r.words, selected).ifEmpty { r.text } } ?: ""

    // ---- translation (kept while switching tabs) ----
    var from by remember { mutableStateOf(app.prefs.from) }
    var to by remember { mutableStateOf(app.prefs.to ?: Langs.defaultTarget(Locale.getDefault().language, Translator.languages)) }
    var detected by remember(text) { mutableStateOf<String?>(null) }
    var translated by remember(text, from, to) { mutableStateOf<String?>(null) }
    var trBusy by remember { mutableStateOf<String?>(null) }
    var trError by remember(text, from, to) { mutableStateOf<String?>(null) }
    var askDownload by remember { mutableStateOf<Pair<String, List<String>>?>(null) }
    var picking by remember { mutableStateOf<String?>(null) } // "from" or "to"
    var online by remember { mutableStateOf<OnlineAsk?>(null) }

    fun goOnline(a: OnlineAsk) { if (app.prefs.confirmOnline) online = a else Actions.openWeb(ctx, a.url) }
    fun search(q: String) {
        val e = app.prefs.engine
        val clean = Web.cleanQuery(q)
        goOnline(OnlineAsk("Search on ${e.title}?", "\u201C${clean.take(90)}${if (clean.length > 90) "…" else ""}\u201D\n\nThis text is sent to ${e.domain}. " +
            "You can pick another search site in Settings.", "Search", e.url(clean)))
    }
    fun webTranslate() = goOnline(OnlineAsk("Translate on the web?",
        "The text is sent to Google Translate (translate.google.com). On your phone, NymLens translates without sending anything.",
        "Open website", Web.translateUrl(text, if (from == Langs.AUTO) detected ?: Langs.AUTO else from, to)))

    fun runTranslate(src: String) = scope.launch {
        try {
            trBusy = "Translating…"
            translated = Translator.translate(text, src, to)
        } catch (e: Exception) { trError = Modules.message(e, "The text couldn't be translated. Please try again.") }
        finally { trBusy = null }
    }
    fun startTranslate() = scope.launch {
        trError = null; translated = null
        var src = from
        if (src == Langs.AUTO) {
            trBusy = "Finding the language…"
            src = Translator.identify(ctx, text) ?: run {
                trBusy = null
                trError = "NymLens couldn't tell which language this is. Pick it under \u201CFrom\u201D."
                return@launch
            }
            detected = src
        }
        if (src == to) { trBusy = null; translated = text; return@launch }
        val missing = runCatching { Langs.missing(src, to, Translator.downloaded()) }.getOrElse { listOf(src, to).filter { it != "en" } }
        trBusy = null
        if (missing.isNotEmpty()) askDownload = src to missing else runTranslate(src)
    }

    Column(Modifier.fillMaxSize().background(NymColors.Bg)) {
        TopBar("Text from photo", onBack = { state.screen = Screen.Camera }) {
            IconButton(onClick = { state.go(Screen.Settings) }) { Icon(Icons.Outlined.Settings, "Settings") }
        }
        ImageCanvas(
            bitmap = bitmap, words = if (state.tab == 0) ready?.words.orEmpty() else emptyList(), selected = selected,
            onToggleWord = { i -> selected = if (i in selected) selected - i else selected + i },
            modifier = Modifier.fillMaxWidth().weight(0.4f).padding(horizontal = Gap.s, vertical = Gap.xs),
        )
        // Fixed-size sheet: only its middle part scrolls, so nothing jumps or resizes.
        Column(Modifier.fillMaxWidth().weight(0.6f).clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .background(NymColors.Surface).navigationBarsPadding()) {
            Segmented(listOf("Text", "Translate"), state.tab, { state.tab = it },
                Modifier.fillMaxWidth().padding(start = Gap.l, end = Gap.l, top = Gap.m, bottom = Gap.s))
            Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = Gap.l, vertical = Gap.s)) {
                if (state.tab == 0) {
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Script.entries.forEach { s -> Pill(s.label, s == script) { script = s; app.prefs.script = s } }
                    }
                    Spacer(Modifier.height(6.dp))
                    Hint(if (script == Script.AUTO) "Reads ${app.ocr.resolve(Script.AUTO).label} text, picked from your phone's language." else script.note)
                    Spacer(Modifier.height(Gap.m))
                    when {
                        ocrBusy -> BusyRow(ocrNote ?: "Reading text…")
                        ocrError != null -> StatusMessage(Icons.Outlined.ErrorOutline, "Couldn't read the text", ocrError!!, isError = true,
                            action = "Try again" to { retry++ })
                        ready == null -> StatusMessage(Icons.Outlined.TextFields, "No text found",
                            "Move closer, add light, or pick another script above.")
                        else -> {
                            Hint(if (selected.isEmpty()) "Tap words on the photo to pick just those, or press and hold the text to select."
                                else "${selected.size} ${if (selected.size == 1) "word" else "words"} picked")
                            Spacer(Modifier.height(Gap.s))
                            Card { SelectionContainer { Text(text, style = MaterialTheme.typography.bodyLarge) } }
                        }
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LangButton("From", if (from == Langs.AUTO && detected != null) "${Langs.name(detected!!)} (detected)" else Langs.name(from),
                            Modifier.weight(1f)) { picking = "from" }
                        IconButton(onClick = {
                            val newFrom = to; to = if (from == Langs.AUTO) (detected ?: "en") else from; from = newFrom
                            app.prefs.from = from; app.prefs.to = to
                        }) { Icon(Icons.Outlined.SwapHoriz, "Swap languages", tint = NymColors.Mint) }
                        LangButton("To", Langs.name(to), Modifier.weight(1f)) { picking = "to" }
                    }
                    Spacer(Modifier.height(Gap.m))
                    Button(onClick = { startTranslate() }, enabled = ready != null && trBusy == null, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Outlined.Translate, null, Modifier.size(18.dp)); Spacer(Modifier.width(Gap.s)); Text("Translate")
                    }
                    Spacer(Modifier.height(Gap.m))
                    when {
                        ocrBusy -> BusyRow(ocrNote ?: "Reading text…")
                        ready == null -> Hint("There is no text to translate yet. Check the Text tab.")
                        trBusy != null -> BusyRow(trBusy!!)
                        trError != null -> StatusMessage(Icons.Outlined.ErrorOutline, "Couldn't translate", trError!!, isError = true,
                            action = "Translate on the web" to { webTranslate() })
                        translated != null -> {
                            Card {
                                Text(Langs.name(to), color = NymColors.Mint, style = MaterialTheme.typography.labelMedium)
                                Spacer(Modifier.height(Gap.xs))
                                SelectionContainer { Text(translated!!, style = MaterialTheme.typography.bodyLarge) }
                            }
                        }
                        else -> Hint(if (selected.isEmpty()) "Translates all the text on your phone. Language packs download once, then work offline."
                            else "Translates the ${selected.size} picked ${if (selected.size == 1) "word" else "words"} on your phone.")
                    }
                }
            }
            // Fixed action bar.
            HorizontalDivider(color = NymColors.Outline.copy(alpha = 0.5f))
            Box(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = Gap.l), contentAlignment = Alignment.CenterStart) {
                if (state.tab == 0) ActionRow {
                    ActionButton("Copy", { Actions.copy(ctx, text) }, Icons.Outlined.ContentCopy, enabled = ready != null)
                    ActionButton("Share", { Actions.share(ctx, text) }, Icons.Outlined.Share, enabled = ready != null)
                    ActionButton("Search", { search(text) }, Icons.Outlined.Search, enabled = ready != null)
                    if (selected.isEmpty()) ActionButton("Select all", { selected = ready?.words?.indices?.toSet() ?: emptySet() }, Icons.Outlined.SelectAll, enabled = ready != null)
                    else ActionButton("Clear", { selected = emptySet() }, Icons.Outlined.Close)
                } else ActionRow {
                    val t = translated
                    ActionButton("Copy", { Actions.copy(ctx, t ?: "") }, Icons.Outlined.ContentCopy, enabled = t != null)
                    ActionButton("Share", { Actions.share(ctx, t ?: "") }, Icons.Outlined.Share, enabled = t != null)
                    ActionButton("On the web", { webTranslate() }, Icons.AutoMirrored.Outlined.OpenInNew, enabled = ready != null)
                }
            }
        }
    }

    picking?.let { which ->
        LanguageDialog(
            title = if (which == "from") "Translate from" else "Translate to",
            includeAuto = which == "from",
            current = if (which == "from") from else to,
            onPick = { code ->
                if (which == "from") { from = code; app.prefs.from = code } else { to = code; app.prefs.to = code }
                picking = null
            },
            onDismiss = { picking = null },
        )
    }
    askDownload?.let { (src, missing) ->
        val names = missing.joinToString(" and ") { Langs.name(it) }
        val n = missing.size
        AlertDialog(onDismissRequest = { askDownload = null },
            title = { Text(if (n == 1) "Download $names?" else "Download language packs?") },
            text = {
                Text("To translate on your phone, NymLens needs the $names language ${if (n == 1) "pack" else "packs"} " +
                    "(about ${Translator.PACK_MB * n} MB from Google). This happens once; after that translation works offline. " +
                    "Your text is not sent.")
            },
            confirmButton = {
                TextButton(onClick = {
                    askDownload = null
                    scope.launch {
                        try {
                            trBusy = "Downloading $names… This happens only once."
                            Translator.download(src, to)
                            runTranslate(src)
                        } catch (e: Exception) {
                            trBusy = null
                            trError = Modules.message(e, "The language pack couldn't be downloaded. Check your internet connection and try again.")
                        }
                    }
                }) { Text("Download") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { askDownload = null; webTranslate() }) { Text("Use the web") }
                    TextButton(onClick = { askDownload = null }) { Text("Cancel") }
                }
            })
    }
    online?.let { a ->
        AlertDialog(onDismissRequest = { online = null }, title = { Text(a.title) }, text = { Text(a.body) },
            confirmButton = { TextButton(onClick = { online = null; Actions.openWeb(ctx, a.url) }) { Text(a.confirm) } },
            dismissButton = { TextButton(onClick = { online = null }) { Text("Cancel") } })
    }
}

@Composable
private fun LangButton(label: String, value: String, modifier: Modifier, onClick: () -> Unit) {
    Column(modifier.clip(MaterialTheme.shapes.medium).background(NymColors.Surface2).clickable(onClick = onClick)
        .padding(horizontal = Gap.m, vertical = Gap.s)) {
        Text(label, color = NymColors.Muted, style = MaterialTheme.typography.labelMedium)
        Text(value, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Language list; packs already on the phone are marked "Offline". */
@Composable
private fun LanguageDialog(title: String, includeAuto: Boolean, current: String, onPick: (String) -> Unit, onDismiss: () -> Unit) {
    var offline by remember { mutableStateOf<Set<String>>(emptySet()) }
    LaunchedEffect(Unit) { offline = runCatching { Translator.downloaded() }.getOrDefault(emptySet()) + "en" }
    val codes = remember(includeAuto) { (if (includeAuto) listOf(Langs.AUTO) else emptyList()) + Translator.languages }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(title) },
        text = {
            LazyColumn(Modifier.fillMaxWidth().height(420.dp)) {
                items(codes, key = { it }) { code ->
                    Row(Modifier.fillMaxWidth().height(48.dp).clip(MaterialTheme.shapes.small).clickable { onPick(code) }.padding(horizontal = Gap.s),
                        verticalAlignment = Alignment.CenterVertically) {
                        Text(Langs.name(code), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f),
                            color = if (code == current) NymColors.Mint else NymColors.Text)
                        if (code != Langs.AUTO && code in offline) Text("Offline", style = MaterialTheme.typography.labelMedium, color = NymColors.Muted)
                    }
                }
            }
        },
        confirmButton = {}, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}
