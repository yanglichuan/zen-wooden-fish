package com.zenfish.app.ui.screens.records

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zenfish.app.domain.model.AchievementType
import com.zenfish.app.domain.model.DailyQuestStatus
import com.zenfish.app.domain.model.DailyQuestType
import com.zenfish.app.domain.model.DedicationWish
import com.zenfish.app.domain.model.WoodenFishState
import com.zenfish.app.ui.components.AppSectionCard
import com.zenfish.app.ui.components.MeritHistoryChart
import com.zenfish.app.ui.theme.LocalAppColors

private val WISH_TAGS = listOf("无Bug", "暴富", "安康", "上岸", "顺遂")

/**
 * Cultivation records screen displaying rank progression, 7-day merit chart,
 * daily quests, achievement badges, and the wish dedication wall.
 */
@Composable
fun RecordsScreen(
    viewModel: RecordsViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    RecordsScaffold(
        uiState = uiState,
        onClaimQuest = viewModel::onClaimQuest,
        onWishDraftChange = viewModel::onWishDraftChanged,
        onSelectWishTag = viewModel::onSelectWishTag,
        onSubmitWish = viewModel::onSubmitWish,
        onDismissFeedback = viewModel::onDismissFeedback,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecordsScaffold(
    uiState: RecordsUiState,
    onClaimQuest: (DailyQuestType) -> Unit,
    onWishDraftChange: (String) -> Unit,
    onSelectWishTag: (String) -> Unit,
    onSubmitWish: () -> Unit,
    onDismissFeedback: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.canvasBackground,
        topBar = {
            TopAppBar(
                title = { Text(text = "功德簿") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.canvasBackground,
                    titleContentColor = colors.inkPrimary
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (uiState.feedbackMessage != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.accentSoft,
                    border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = uiState.feedbackMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.inkPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onDismissFeedback) {
                            Text(text = "关闭")
                        }
                    }
                }
            }

            RankHeroCard(uiState = uiState)
            DailyTrendCard(uiState = uiState)
            DailyQuestsCard(quests = uiState.dailyQuests, onClaimQuest = onClaimQuest)
            AchievementsGridCard(unlocked = uiState.unlockedAchievements)
            WishDedicationCard(
                uiState = uiState,
                onWishDraftChange = onWishDraftChange,
                onSelectWishTag = onSelectWishTag,
                onSubmitWish = onSubmitWish
            )
        }
    }
}

@Composable
private fun RankHeroCard(uiState: RecordsUiState) {
    val colors = LocalAppColors.current
    AppSectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Lv.${uiState.rank.level} · ${uiState.rank.title}",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.accent
                )
                Text(
                    text = uiState.rank.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSecondary
                )
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.accentSoft
            ) {
                Text(
                    text = "总功德 ${uiState.totalMerit}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.accent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        LinearProgressIndicator(
            progress = { uiState.rankProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
            color = colors.accent,
            trackColor = colors.elevatedSurface
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (uiState.nextRank != null) {
                val needed = (uiState.nextRank.requiredTotalMerit - uiState.totalMerit).coerceAtLeast(0)
                "距离「${uiState.nextRank.title}」还需 $needed 功德"
            } else {
                "已达至高修行境界"
            },
            style = MaterialTheme.typography.labelSmall,
            color = colors.inkMuted
        )

        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricMiniTile(label = "可用余额", value = "${uiState.meritBalance}", modifier = Modifier.weight(1f))
            MetricMiniTile(label = "总敲击", value = "${uiState.totalTaps}", modifier = Modifier.weight(1f))
            MetricMiniTile(label = "最高连击", value = "${uiState.bestCombo}", modifier = Modifier.weight(1f))
            MetricMiniTile(label = "圆满轮次", value = "${uiState.completedGoalRounds}", modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun MetricMiniTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = colors.elevatedSurface
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.inkPrimary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.inkSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DailyTrendCard(uiState: RecordsUiState) {
    val colors = LocalAppColors.current
    AppSectionCard {
        Text(
            text = "近 7 日功德走势",
            style = MaterialTheme.typography.titleMedium,
            color = colors.inkPrimary
        )
        Spacer(modifier = Modifier.height(10.dp))
        MeritHistoryChart(points = uiState.recentDailyPoints)
    }
}

@Composable
private fun DailyQuestsCard(
    quests: List<DailyQuestStatus>,
    onClaimQuest: (DailyQuestType) -> Unit
) {
    val colors = LocalAppColors.current
    AppSectionCard {
        Text(
            text = "每日修行日课",
            style = MaterialTheme.typography.titleMedium,
            color = colors.inkPrimary
        )
        Spacer(modifier = Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            quests.forEach { status ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.elevatedSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${status.quest.title} (+${status.quest.rewardMerit} 功德)",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = colors.inkPrimary
                            )
                            Text(
                                text = "${status.quest.description} (${status.currentProgress}/${status.quest.targetCount})",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkSecondary
                            )
                        }
                        Spacer(modifier = Modifier.size(8.dp))
                        when {
                            status.isClaimed -> Text(
                                text = "已领取",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.inkMuted
                            )
                            status.canClaim -> Button(onClick = { onClaimQuest(status.quest) }) {
                                Text(text = "领取")
                            }
                            else -> OutlinedButton(onClick = {}, enabled = false) {
                                Text(text = "进行中")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AchievementsGridCard(unlocked: Set<AchievementType>) {
    val colors = LocalAppColors.current
    AppSectionCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = colors.goldGlow
            )
            Text(
                text = "成就勋章 (${unlocked.size}/${AchievementType.entries.size})",
                style = MaterialTheme.typography.titleMedium,
                color = colors.inkPrimary
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        AchievementType.entries.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pair.forEach { badge ->
                    val isEarned = badge in unlocked
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isEarned) colors.accentSoft else colors.elevatedSurface,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isEarned) colors.goldGlow.copy(alpha = 0.6f) else colors.cardBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isEarned) {
                                        Icons.Rounded.CheckCircle
                                    } else {
                                        Icons.Rounded.Lock
                                    },
                                    contentDescription = null,
                                    tint = if (isEarned) colors.goldGlow else colors.inkMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = badge.title,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (isEarned) colors.inkPrimary else colors.inkMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = badge.description,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkSecondary
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WishDedicationCard(
    uiState: RecordsUiState,
    onWishDraftChange: (String) -> Unit,
    onSelectWishTag: (String) -> Unit,
    onSubmitWish: () -> Unit
) {
    val colors = LocalAppColors.current
    AppSectionCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = colors.lotusTint
            )
            Text(
                text = "祈愿回向墙（消耗 ${WoodenFishState.WISH_DEDICATION_COST} 功德）",
                style = MaterialTheme.typography.titleMedium,
                color = colors.inkPrimary
            )
        }
        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            WISH_TAGS.forEach { tag ->
                FilterChip(
                    selected = tag == uiState.selectedWishTag,
                    onClick = { onSelectWishTag(tag) },
                    label = { Text(text = tag) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = uiState.wishDraft,
            onValueChange = onWishDraftChange,
            placeholder = { Text(text = "写下心愿，如：愿本次版本零 Bug 丝滑上线") },
            maxLines = 2,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onSubmitWish,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "点亮愿力灯 (${WoodenFishState.WISH_DEDICATION_COST} 功德)")
        }

        if (uiState.wishes.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                uiState.wishes.take(6).forEach { wish ->
                    WishLanternItem(wish = wish)
                }
            }
        }
    }
}

@Composable
private fun WishLanternItem(wish: DedicationWish) {
    val colors = LocalAppColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colors.elevatedSurface,
        border = BorderStroke(1.dp, colors.goldGlow.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = colors.accentSoft
            ) {
                Text(
                    text = wish.tag,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.accent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Text(
                text = wish.text,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkPrimary,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
