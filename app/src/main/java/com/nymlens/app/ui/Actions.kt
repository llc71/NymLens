package com.nymlens.app.ui

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.core.net.toUri

object Actions {
    fun toast(ctx: Context, msg: String) = Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()

    fun copy(ctx: Context, text: String) {
        val cm = ctx.getSystemService(ClipboardManager::class.java)
        cm.setPrimaryClip(ClipData.newPlainText("NymLens", text))
        if (Build.VERSION.SDK_INT < 33) toast(ctx, "Copied")
    }

    fun share(ctx: Context, text: String) {
        val i = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
        start(ctx, Intent.createChooser(i, "Share text"))
    }

    fun start(ctx: Context, i: Intent): Boolean = try {
        if (ctx !is android.app.Activity) i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(i); true
    } catch (_: ActivityNotFoundException) { toast(ctx, "No app found to open this"); false }
    catch (_: SecurityException) { toast(ctx, "No app found to open this"); false }

    /** Opens a web page in the user's browser. */
    fun openWeb(ctx: Context, url: String) = start(ctx, Intent(Intent.ACTION_VIEW, url.toUri()).addCategory(Intent.CATEGORY_BROWSABLE))

    fun email(ctx: Context, to: String, subject: String) =
        start(ctx, Intent(Intent.ACTION_SENDTO, "mailto:$to?subject=${android.net.Uri.encode(subject)}".toUri())
            .putExtra(Intent.EXTRA_EMAIL, arrayOf(to)).putExtra(Intent.EXTRA_SUBJECT, subject))
}
