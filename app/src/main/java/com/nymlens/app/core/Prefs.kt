package com.nymlens.app.core

import android.content.Context
import androidx.core.content.edit

class Prefs(ctx: Context) {
    private val sp = ctx.getSharedPreferences("nymlens", Context.MODE_PRIVATE)

    /** Ask before text is sent to a website (search, web translation). On by default. */
    var confirmOnline: Boolean
        get() = sp.getBoolean("confirm_upload", true)
        set(v) = sp.edit { putBoolean("confirm_upload", v) }

    var script: Script
        get() = Script.of(sp.getString("script", null))
        set(v) = sp.edit { putString("script", v.name) }

    var engine: SearchEngine
        get() = SearchEngine.of(sp.getString("engine", null))
        set(v) = sp.edit { putString("engine", v.name) }

    var from: String
        get() = sp.getString("from", Langs.AUTO) ?: Langs.AUTO
        set(v) = sp.edit { putString("from", v) }

    var to: String?
        get() = sp.getString("to", null)
        set(v) = sp.edit { putString("to", v) }

    /** Removes what older versions kept (history, old settings). */
    fun cleanUpOldVersions(ctx: Context) {
        if (sp.getBoolean("cleaned_v3", false)) return
        sp.edit { remove("history"); remove("ocr_script"); putBoolean("cleaned_v3", true) }
        runCatching { java.io.File(ctx.filesDir, "history.tsv").delete() }
        runCatching { java.io.File(ctx.noBackupFilesDir, "tess").deleteRecursively() }
        runCatching { java.io.File(ctx.dataDir, "app_webview").deleteRecursively() } // old in-app image search
    }
}
