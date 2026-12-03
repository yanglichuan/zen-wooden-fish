package com.zenfish.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zenfish.app.domain.model.AmbientSound
import com.zenfish.app.domain.model.AppPreferences
import com.zenfish.app.domain.model.WoodenFishState
import com.zenfish.app.ui.navigation.AppNavHost
import com.zenfish.app.ui.theme.ZenFishTheme
import com.zenfish.app.ui.theme.rememberIsDarkTheme

/**
 * Single-activity Compose host providing edge-to-edge system bars, theme synchronization,
 * ambient audio lifecycle management, and global haptic configuration.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val appContainer = (application as MainApplication).container
        setContent {
            val preferences by appContainer.preferencesRepository.preferencesFlow
                .collectAsStateWithLifecycle(initialValue = AppPreferences())
            val fishState by appContainer.woodenFishRepository.stateFlow
                .collectAsStateWithLifecycle(initialValue = WoodenFishState())
            val isDarkTheme = rememberIsDarkTheme(preferences.themeMode)

            LaunchedEffect(isDarkTheme) {
                val barStyle = if (isDarkTheme) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }

            LaunchedEffect(
                fishState.selectedAmbient,
                preferences.ambientVolume,
                preferences.isSoundEnabled
            ) {
                val effectiveAmbient = if (preferences.isSoundEnabled) {
                    fishState.selectedAmbient
                } else {
                    AmbientSound.NONE
                }
                appContainer.soundEngine.setAmbientSound(
                    sound = effectiveAmbient,
                    volume = preferences.ambientVolume
                )
            }

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_STOP -> appContainer.soundEngine.pauseAmbient()
                        Lifecycle.Event.ON_START -> appContainer.soundEngine.resumeAmbient()
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
            }

            val systemHaptics = LocalHapticFeedback.current
            val effectiveHaptics = if (preferences.isHapticsEnabled) {
                systemHaptics
            } else {
                NoOpHapticFeedback
            }

            CompositionLocalProvider(LocalHapticFeedback provides effectiveHaptics) {
                ZenFishTheme(themeMode = preferences.themeMode) {
                    AppNavHost(appContainer = appContainer)
                }
            }
        }
    }
}

private object NoOpHapticFeedback : HapticFeedback {
    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) = Unit
}
