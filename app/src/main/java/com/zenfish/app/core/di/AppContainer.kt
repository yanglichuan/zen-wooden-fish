package com.zenfish.app.core.di

import android.content.Context
import com.zenfish.app.core.common.DefaultDispatcherProvider
import com.zenfish.app.core.common.DispatcherProvider
import com.zenfish.app.core.common.SystemTimeProvider
import com.zenfish.app.core.common.TimeProvider
import com.zenfish.app.data.audio.SynthesizedAudioEngine
import com.zenfish.app.data.haptics.AndroidHapticEngine
import com.zenfish.app.data.preferences.DataStorePreferencesRepository
import com.zenfish.app.data.preferences.DataStoreWoodenFishRepository
import com.zenfish.app.domain.repository.PreferencesRepository
import com.zenfish.app.domain.repository.WoodenFishRepository
import com.zenfish.app.domain.service.HapticEngine
import com.zenfish.app.domain.service.SoundEngine

/**
 * Application-scoped dependency graph contract for manual dependency injection.
 */
interface AppContainer {
    val dispatchers: DispatcherProvider
    val timeProvider: TimeProvider
    val preferencesRepository: PreferencesRepository
    val woodenFishRepository: WoodenFishRepository
    val soundEngine: SoundEngine
    val hapticEngine: HapticEngine
}

/**
 * Default production [AppContainer] instantiating application-scoped singletons lazily.
 */
class DefaultAppContainer(context: Context) : AppContainer {

    private val appContext: Context = context.applicationContext

    override val dispatchers: DispatcherProvider by lazy {
        DefaultDispatcherProvider()
    }

    override val timeProvider: TimeProvider by lazy {
        SystemTimeProvider()
    }

    override val preferencesRepository: PreferencesRepository by lazy {
        DataStorePreferencesRepository(appContext)
    }

    override val woodenFishRepository: WoodenFishRepository by lazy {
        DataStoreWoodenFishRepository(appContext, timeProvider)
    }

    override val soundEngine: SoundEngine by lazy {
        SynthesizedAudioEngine()
    }

    override val hapticEngine: HapticEngine by lazy {
        AndroidHapticEngine(appContext)
    }
}
