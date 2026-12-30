package com.nymlens.app

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.nymlens.app.ml.Images
import com.nymlens.app.ml.Modules
import com.nymlens.app.ui.Actions
import com.nymlens.app.ui.AppRoot
import com.nymlens.app.ui.AppState
import com.nymlens.app.ui.NymTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    private val state = AppState()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(SystemBarStyle.dark(0), SystemBarStyle.dark(0))
        super.onCreate(savedInstanceState)
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (!state.goBack()) { isEnabled = false; onBackPressedDispatcher.onBackPressed(); isEnabled = true }
            }
        })
        setContent { NymTheme { AppRoot(state, application as NymLensApp) } }
        if (savedInstanceState == null) handleShare(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleShare(intent)
    }

    /** Opens an image shared from another app (single or the first of several). Decoded off the main thread. */
    private fun handleShare(intent: Intent?) {
        val action = intent?.action
        if (action != Intent.ACTION_SEND && action != Intent.ACTION_SEND_MULTIPLE) return
        if (intent.type?.startsWith("image/") != true) return
        val uri: Uri = sharedUri(intent) ?: return
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) { runCatching { Images.load(this@MainActivity, uri) } }
            result.onSuccess { state.open(it) }
                .onFailure { Actions.toast(this@MainActivity, Modules.message(it, "That photo couldn't be opened.")) }
        }
    }

    private fun sharedUri(intent: Intent): Uri? {
        if (intent.action == Intent.ACTION_SEND) {
            val u = if (Build.VERSION.SDK_INT >= 33) intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
            else @Suppress("DEPRECATION") intent.getParcelableExtra(Intent.EXTRA_STREAM)
            if (u != null) return u
        } else {
            val list = if (Build.VERSION.SDK_INT >= 33) intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri::class.java)
            else @Suppress("DEPRECATION") intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM)
            list?.firstOrNull()?.let { return it }
        }
        return intent.clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.uri
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isFinishing) (application as NymLensApp).ocr.close()
    }
}
