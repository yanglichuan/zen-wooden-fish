package com.zenfish.app.ui.screens.tap

import com.zenfish.app.domain.model.AppPreferences
import com.zenfish.app.domain.model.SoundTimbre
import com.zenfish.app.domain.model.TapMode
import com.zenfish.app.domain.model.WoodenFishState
import com.zenfish.app.testutil.FakeHapticEngine
import com.zenfish.app.testutil.FakePreferencesRepository
import com.zenfish.app.testutil.FakeSoundEngine
import com.zenfish.app.testutil.FakeTimeProvider
import com.zenfish.app.testutil.FakeWoodenFishRepository
import com.zenfish.app.testutil.MainDispatcherRule
import com.zenfish.app.testutil.TestDispatcherProvider
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TapViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `tap increments merit, triggers sound and haptics, and spawns floating popup`() = runTest {
        val timeProvider = FakeTimeProvider()
        val fishRepo = FakeWoodenFishRepository(timeProvider = timeProvider)
        val prefsRepo = FakePreferencesRepository()
        val soundEngine = FakeSoundEngine()
        val hapticEngine = FakeHapticEngine()

        val viewModel = TapViewModel(
            woodenFishRepository = fishRepo,
            preferencesRepository = prefsRepo,
            soundEngine = soundEngine,
            hapticEngine = hapticEngine,
            timeProvider = timeProvider,
            dispatchers = TestDispatcherProvider(mainDispatcherRule.testDispatcher),
            randomProvider = { 0.9f }
        )

        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.onTap()
        viewModel.onTap()

        assertEquals(2, viewModel.uiState.value.todayTapCount)
        assertEquals(2, viewModel.uiState.value.comboCount)
        assertEquals(2, soundEngine.playedTaps.size)
        assertEquals(SoundTimbre.TEMPLE_WOOD to false, soundEngine.playedTaps.first())
        assertEquals(2, hapticEngine.emittedPulses.size)
        assertEquals(2, viewModel.uiState.value.floatingPopups.size)
        collectJob.cancel()
    }

    @Test
    fun `muting sound suppresses audio engine calls while preserving merit counting`() = runTest {
        val timeProvider = FakeTimeProvider()
        val fishRepo = FakeWoodenFishRepository(timeProvider = timeProvider)
        val prefsRepo = FakePreferencesRepository(AppPreferences(isSoundEnabled = false))
        val soundEngine = FakeSoundEngine()

        val viewModel = TapViewModel(
            woodenFishRepository = fishRepo,
            preferencesRepository = prefsRepo,
            soundEngine = soundEngine,
            hapticEngine = FakeHapticEngine(),
            timeProvider = timeProvider,
            dispatchers = TestDispatcherProvider(mainDispatcherRule.testDispatcher),
            randomProvider = { 0.9f }
        )
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.onTap()
        assertEquals(1, viewModel.uiState.value.totalMerit)
        assertTrue(soundEngine.playedTaps.isEmpty())
        collectJob.cancel()
    }

    @Test
    fun `completing goal round plays bell and displays celebration banner`() = runTest {
        val timeProvider = FakeTimeProvider()
        val fishRepo = FakeWoodenFishRepository(
            initialState = WoodenFishState(
                goalTarget = 27,
                goalProgress = 26,
                lastActiveDateKey = "2026-12-03"
            ),
            timeProvider = timeProvider
        )
        val soundEngine = FakeSoundEngine()

        val viewModel = TapViewModel(
            woodenFishRepository = fishRepo,
            preferencesRepository = FakePreferencesRepository(),
            soundEngine = soundEngine,
            hapticEngine = FakeHapticEngine(),
            timeProvider = timeProvider,
            dispatchers = TestDispatcherProvider(mainDispatcherRule.testDispatcher),
            randomProvider = { 0.9f }
        )
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.onSelectTapMode(TapMode.GOAL_108)
        viewModel.onTap()

        assertEquals(1, soundEngine.goalBellsPlayed)
        assertEquals(0, viewModel.uiState.value.goalProgress)
        assertTrue(viewModel.uiState.value.celebrationBanner?.contains("珠圆玉润") == true)
        collectJob.cancel()
    }

    @Test
    fun `switching away from auto mode cancels auto tap cleanly`() = runTest {
        val timeProvider = FakeTimeProvider()
        val viewModel = TapViewModel(
            woodenFishRepository = FakeWoodenFishRepository(timeProvider = timeProvider),
            preferencesRepository = FakePreferencesRepository(),
            soundEngine = FakeSoundEngine(),
            hapticEngine = FakeHapticEngine(),
            timeProvider = timeProvider,
            dispatchers = TestDispatcherProvider(mainDispatcherRule.testDispatcher),
            randomProvider = { 0.9f }
        )
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.onSelectTapMode(TapMode.AUTO)
        viewModel.onToggleAutoTap()
        assertTrue(viewModel.uiState.value.isAutoTapping)

        viewModel.onSelectTapMode(TapMode.FREE)
        assertFalse(viewModel.uiState.value.isAutoTapping)
        assertEquals(TapMode.FREE, viewModel.uiState.value.tapMode)
        collectJob.cancel()
    }
}
