package com.nymlens.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nymlens.app.NymLensApp

@Composable
fun AppRoot(state: AppState, app: NymLensApp) {
    // Surface sets the default text colour (onBackground) for everything below it.
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background, contentColor = MaterialTheme.colorScheme.onBackground) {
        AnimatedContent(
            targetState = state.screen,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
            label = "screen",
        ) { s ->
            when (s) {
                Screen.Camera -> CameraScreen(state)
                Screen.Result -> if (state.image != null) ResultScreen(state, app) else CameraScreen(state)
                Screen.Settings -> SettingsScreen(state, app)
            }
        }
    }
}
