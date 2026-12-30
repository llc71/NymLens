package com.nymlens.app

import android.app.Application
import com.nymlens.app.core.Prefs
import com.nymlens.app.ml.Ocr

class NymLensApp : Application() {
    val prefs by lazy { Prefs(this) }
    val ocr by lazy { Ocr(this) }

    override fun onCreate() {
        super.onCreate()
        Thread { prefs.cleanUpOldVersions(this) }.start()
    }
}
