package com.nymlens.app.ui

import android.graphics.Bitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class Screen { Camera, Result, Settings }

/** App-wide UI state, kept by the activity (rotation does not recreate it: configChanges). */
class AppState {
    var screen by mutableStateOf(Screen.Camera)
    var image by mutableStateOf<Bitmap?>(null)
    /** Increases each time a new image arrives, so the result screen starts fresh. */
    var imageVersion by mutableIntStateOf(0)
    /** 0 = Text, 1 = Translate. */
    var tab by mutableIntStateOf(0)
    private var back = Screen.Camera

    fun open(bmp: Bitmap) {
        image = bmp
        imageVersion++
        tab = 0
        screen = Screen.Result
    }

    fun go(s: Screen) { back = screen; screen = s }

    /** Returns false when there is nowhere to go back to (let the system finish). */
    fun goBack(): Boolean = when (screen) {
        Screen.Camera -> false
        Screen.Result -> { screen = Screen.Camera; true }
        Screen.Settings -> { screen = if (back == Screen.Result && image != null) Screen.Result else Screen.Camera; true }
    }
}
