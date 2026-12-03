package com.zenfish.app.ui.screens.workshop

import com.zenfish.app.domain.model.MantraCategory
import com.zenfish.app.domain.model.SoundTimbre
import com.zenfish.app.domain.model.WoodenFishSkin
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WorkshopViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `unlocking skin deducts merit while insufficient balance shows message`() = runTest {
        val timeProvider = FakeTimeProvider()
        val fishRepo = FakeWoodenFishRepository(
            initialState = WoodenFishState(meritBalance = 40, lastActiveDateKey = "2026-12-03"),
            timeProvider = timeProvider
        )
        val viewModel = WorkshopViewModel(
            woodenFishRepository = fishRepo,
            preferencesRepository = FakePreferencesRepository(),
            soundEngine = FakeSoundEngine(),
            hapticEngine = FakeHapticEngine(),
            timeProvider = timeProvider,
            dispatchers = TestDispatcherProvider(mainDispatcherRule.testDispatcher),
            fortuneSeedProvider = { 0 }
        )
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        // JADE_LOTUS costs 30
        viewModel.onSkinClicked(WoodenFishSkin.JADE_LOTUS)
        assertEquals(WoodenFishSkin.JADE_LOTUS, viewModel.uiState.value.selectedSkin)
        assertEquals(10, viewModel.uiState.value.meritBalance)

        // IMPERIAL_GOLD costs 80 -> rejected
        viewModel.onSkinClicked(WoodenFishSkin.IMPERIAL_GOLD)
        assertEquals(WoodenFishSkin.JADE_LOTUS, viewModel.uiState.value.selectedSkin)
        assertTrue(viewModel.uiState.value.feedbackMessage?.contains("不足") == true)
        collectJob.cancel()
    }

    @Test
    fun `selecting timbre plays preview and fortune draw consumes free daily slot`() = runTest {
        val timeProvider = FakeTimeProvider()
        val soundEngine = FakeSoundEngine()
        val viewModel = WorkshopViewModel(
            woodenFishRepository = FakeWoodenFishRepository(timeProvider = timeProvider),
            preferencesRepository = FakePreferencesRepository(),
            soundEngine = soundEngine,
            hapticEngine = FakeHapticEngine(),
            timeProvider = timeProvider,
            dispatchers = TestDispatcherProvider(mainDispatcherRule.testDispatcher),
            fortuneSeedProvider = { 2 }
        )
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.onSelectTimbre(SoundTimbre.ZEN_BOWL)
        assertEquals(SoundTimbre.ZEN_BOWL, viewModel.uiState.value.selectedTimbre)
        assertEquals(SoundTimbre.ZEN_BOWL to false, soundEngine.playedTaps.single())

        assertTrue(viewModel.uiState.value.isFreeFortuneAvailable)
        viewModel.onDrawFortune()
        assertFalse(viewModel.uiState.value.isFreeFortuneAvailable)
        assertNotNull(viewModel.uiState.value.activeFortuneDialogSlip)
        assertEquals(1, soundEngine.fortuneRattlesPlayed)

        viewModel.onCustomMantraInputChanged("早睡早起")
        viewModel.onAddCustomMantra()
        assertEquals(MantraCategory.CUSTOM, viewModel.uiState.value.selectedMantraCategory)
        assertTrue("早睡早起" in viewModel.uiState.value.customMantras)
        collectJob.cancel()
    }
}
