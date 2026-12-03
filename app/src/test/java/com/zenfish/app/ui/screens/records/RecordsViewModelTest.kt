package com.zenfish.app.ui.screens.records

import com.zenfish.app.domain.model.DailyQuestType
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
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RecordsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `claiming completed daily quest and submitting wish update merit balance`() = runTest {
        val timeProvider = FakeTimeProvider()
        val fishRepo = FakeWoodenFishRepository(
            initialState = WoodenFishState(
                totalMerit = 35,
                meritBalance = 35,
                todayTapCount = 30,
                lastActiveDateKey = "2026-12-03"
            ),
            timeProvider = timeProvider
        )
        val viewModel = RecordsViewModel(
            woodenFishRepository = fishRepo,
            preferencesRepository = FakePreferencesRepository(),
            soundEngine = FakeSoundEngine(),
            hapticEngine = FakeHapticEngine(),
            timeProvider = timeProvider,
            dispatchers = TestDispatcherProvider(mainDispatcherRule.testDispatcher)
        )
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val questRow = viewModel.uiState.value.dailyQuests.first {
            it.quest == DailyQuestType.TAP_COUNT_30
        }
        assertTrue(questRow.canClaim)

        viewModel.onClaimQuest(DailyQuestType.TAP_COUNT_30)
        assertEquals(55, viewModel.uiState.value.meritBalance)

        viewModel.onWishDraftChanged("希望测试全部一次性通过")
        viewModel.onSelectWishTag("无Bug")
        viewModel.onSubmitWish()

        assertEquals(35, viewModel.uiState.value.meritBalance)
        assertEquals(1, viewModel.uiState.value.wishes.size)
        assertEquals("无Bug", viewModel.uiState.value.wishes.first().tag)
        collectJob.cancel()
    }
}
