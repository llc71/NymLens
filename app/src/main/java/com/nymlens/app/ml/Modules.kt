package com.nymlens.app.ml

import android.content.Context
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.OptionalModuleApi
import com.google.android.gms.common.moduleinstall.ModuleInstall
import com.google.android.gms.common.moduleinstall.ModuleInstallRequest
import kotlinx.coroutines.tasks.await

/** A recognition step failed for a reason the user can act on. */
class FriendlyException(message: String, cause: Throwable? = null) : Exception(message, cause)

/**
 * The text readers and language detection are provided by Google Play services instead of being
 * packed into the app. They are fetched once, then work offline.
 */
object Modules {
    @Volatile private var ready = HashSet<String>()

    fun playServicesOk(ctx: Context): Boolean =
        GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(ctx) == ConnectionResult.SUCCESS

    /** Makes sure the model behind [api] is on the phone. [onDownload] is called only if a download is needed. */
    suspend fun ensure(ctx: Context, key: String, api: OptionalModuleApi, onDownload: () -> Unit = {}) {
        if (key in ready) return
        if (!playServicesOk(ctx)) throw FriendlyException("This needs Google Play services, which is missing or turned off on this phone.")
        val client = ModuleInstall.getClient(ctx)
        try {
            val available = client.areModulesAvailable(api).await().areModulesAvailable()
            if (!available) {
                onDownload()
                client.installModules(ModuleInstallRequest.newBuilder().addApi(api).build()).await()
            }
            synchronized(this) { ready = HashSet(ready).apply { add(key) } }
        } catch (e: ApiException) {
            throw FriendlyException("Couldn't get this ready. Check your internet connection and try again.", e)
        }
    }

    /** Turns any recognition error into a short sentence for the screen. */
    fun message(e: Throwable, fallback: String): String = when {
        e is FriendlyException -> e.message ?: fallback
        e is ImageOpenException -> e.message ?: fallback
        (e.message ?: "").contains("download", ignoreCase = true) || (e.message ?: "").contains("module", ignoreCase = true) ->
            "This feature is still being set up by Google Play services. Check your connection and try again in a minute."
        else -> fallback
    }
}
