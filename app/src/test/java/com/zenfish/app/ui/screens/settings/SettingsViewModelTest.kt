package com.zenfish.app.ui.screens.settings

import com.zenfish.app.domain.model.HapticStrength
import com.zenfish.app.domain.model.ThemeMode
import com.zenfish.app.domain.model.WoodenFishState
import com.zenfish.app.testutil.FakePreferencesRepository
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `theme, audio, haptic strength, and reset confirmation update state`() = runTest {
        val prefsRepo = FakePreferencesRepository()
        val fishRepo = FakeWoodenFishRepository(
            initialState = WoodenFishState(totalMerit = 200, lastActiveDateKey = "2026-12-03"),
            timeProvider = FakeTimeProvider()
        )
        val viewModel = SettingsViewModel(
            preferencesRepository = prefsRepo,
            woodenFishRepository = fishRepo,
            dispatchers = TestDispatcherProvider(mainDispatcherRule.testDispatcher)
        )
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.onThemeModeSelected(ThemeMode.DARK)
        viewModel.onHapticStrengthSelected(HapticStrength.STRONG)
        viewModel.onSoundToggled(false)
        viewModel.onAutoTapBpmChanged(240)

        assertEquals(ThemeMode.DARK, viewModel.uiState.value.themeMode)
        assertEquals(HapticStrength.STRONG, viewModel.uiState.value.hapticStrength)
        assertFalse(viewModel.uiState.value.isSoundEnabled)
        assertEquals(240, viewModel.uiState.value.autoTapBpm)

        viewModel.onRequestResetProgress()
        assertTrue(viewModel.uiState.value.isResetConfirmVisible)
        viewModel.onConfirmResetProgress()
        assertFalse(viewModel.uiState.value.isResetConfirmVisible)
        assertNotNull(viewModel.uiState.value.statusMessage)
        collectJob.cancel()
    }

    @Test
    fun `storage failure surfaces error message and can be dismissed`() = runTest {
        val prefsRepo = FakePreferencesRepository().apply { shouldThrowOnWrite = true }
        val viewModel = SettingsViewModel(
            preferencesRepository = prefsRepo,
            woodenFishRepository = FakeWoodenFishRepository(),
            dispatchers = TestDispatcherProvider(mainDispatcherRule.testDispatcher)
        )
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.onThemeModeSelected(ThemeMode.LIGHT)
        assertNotNull(viewModel.uiState.value.errorMessage)

        viewModel.onDismissError()
        assertNull(viewModel.uiState.value.errorMessage)
        collectJob.cancel()
    }
}
