package com.zenfish.app.ui.screens.workshop

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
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
import com.zenfish.app.domain.model.AmbientSound
import com.zenfish.app.domain.model.FortuneSlip
import com.zenfish.app.domain.model.MantraCategory
import com.zenfish.app.domain.model.SoundTimbre
import com.zenfish.app.domain.model.WoodenFishSkin
import com.zenfish.app.domain.model.WoodenFishState
import com.zenfish.app.ui.components.AppSectionCard
import com.zenfish.app.ui.components.FortuneSlipDialog
import com.zenfish.app.ui.components.WoodenFishCanvasPreview
import com.zenfish.app.ui.theme.LocalAppColors

/**
 * Workshop screen for unlocking/equipping skins, previewing acoustic timbres,
 * customizing floating mantras, and drawing daily fortune slips.
 */
@Composable
fun WorkshopScreen(
    viewModel: WorkshopViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    WorkshopScaffold(
        uiState = uiState,
        onSkinClick = viewModel::onSkinClicked,
        onTimbreClick = viewModel::onSelectTimbre,
        onAmbientClick = viewModel::onSelectAmbient,
        onAmbientVolumeChange = viewModel::onAmbientVolumeChanged,
        onMantraCategoryClick = viewModel::onSelectMantraCategory,
        onCustomMantraInputChange = viewModel::onCustomMantraInputChanged,
        onAddCustomMantra = viewModel::onAddCustomMantra,
        onRemoveCustomMantra = viewModel::onRemoveCustomMantra,
        onDrawFortune = viewModel::onDrawFortune,
        onInspectFortune = viewModel::onInspectFortuneSlip,
        onDismissFeedback = viewModel::onDismissFeedback,
        modifier = modifier
    )

    uiState.activeFortuneDialogSlip?.let { slip ->
        FortuneSlipDialog(
            slip = slip,
            onDismiss = viewModel::onDismissFortuneDialog
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WorkshopScaffold(
    uiState: WorkshopUiState,
    onSkinClick: (WoodenFishSkin) -> Unit,
    onTimbreClick: (SoundTimbre) -> Unit,
    onAmbientClick: (AmbientSound) -> Unit,
    onAmbientVolumeChange: (Float) -> Unit,
    onMantraCategoryClick: (MantraCategory) -> Unit,
    onCustomMantraInputChange: (String) -> Unit,
    onAddCustomMantra: () -> Unit,
    onRemoveCustomMantra: (String) -> Unit,
    onDrawFortune: () -> Unit,
    onInspectFortune: (FortuneSlip) -> Unit,
    onDismissFeedback: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.canvasBackground,
        topBar = {
            TopAppBar(
                title = { Text(text = "法器工坊") },
                actions = {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = colors.accentSoft,
                        modifier = Modifier.padding(end = 16.dp)
                    ) {
                        Text(
                            text = "可用功德 ${uiState.meritBalance}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.accent,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                },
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
                FeedbackBannerCard(
                    message = uiState.feedbackMessage,
                    onDismiss = onDismissFeedback
                )
            }

            DailyFortuneCard(
                isFreeAvailable = uiState.isFreeFortuneAvailable,
                recentSlips = uiState.fortuneHistory.take(3),
                onDrawFortune = onDrawFortune,
                onInspectSlip = onInspectFortune
            )

            SkinsGalleryCard(
                selectedSkin = uiState.selectedSkin,
                unlockedSkins = uiState.unlockedSkins,
                meritBalance = uiState.meritBalance,
                onSkinClick = onSkinClick
            )

            TimbreSelectorCard(
                selectedTimbre = uiState.selectedTimbre,
                onTimbreClick = onTimbreClick
            )

            AmbientMixerCard(
                selectedAmbient = uiState.selectedAmbient,
                volume = uiState.ambientVolume,
                onAmbientClick = onAmbientClick,
                onVolumeChange = onAmbientVolumeChange
            )

            MantraStudioCard(
                selectedCategory = uiState.selectedMantraCategory,
                customMantras = uiState.customMantras,
                draftInput = uiState.customMantraInput,
                onCategoryClick = onMantraCategoryClick,
                onInputChange = onCustomMantraInputChange,
                onAddMantra = onAddCustomMantra,
                onRemoveMantra = onRemoveCustomMantra
            )
        }
    }
}

@Composable
private fun FeedbackBannerCard(
    message: String,
    onDismiss: () -> Unit
) {
    val colors = LocalAppColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.accentSoft,
        border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkPrimary,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onDismiss) {
                Text(text = "知道了")
            }
        }
    }
}

@Composable
private fun DailyFortuneCard(
    isFreeAvailable: Boolean,
    recentSlips: List<FortuneSlip>,
    onDrawFortune: () -> Unit,
    onInspectSlip: (FortuneSlip) -> Unit
) {
    val colors = LocalAppColors.current
    AppSectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "每日灵签 · 赛博问卜",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.inkPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isFreeAvailable) {
                        "今日首签免费，摇一摇查看今日宜忌与幸运色"
                    } else {
                        "今日已抽签，消耗 ${WoodenFishState.FORTUNE_DRAW_COST} 功德可再求一签"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSecondary
                )
            }
            Spacer(modifier = Modifier.size(10.dp))
            Button(onClick = onDrawFortune) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(text = if (isFreeAvailable) "求一签" else "${WoodenFishState.FORTUNE_DRAW_COST}功德抽")
            }
        }

        if (recentSlips.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                recentSlips.forEach { slip ->
                    Surface(
                        onClick = { onInspectSlip(slip) },
                        shape = RoundedCornerShape(10.dp),
                        color = colors.elevatedSurface
                    ) {
                        Text(
                            text = "${slip.grade.label.substringBefore(' ')} · ${slip.title.substringBefore(' ')}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.inkPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SkinsGalleryCard(
    selectedSkin: WoodenFishSkin,
    unlockedSkins: Set<WoodenFishSkin>,
    meritBalance: Int,
    onSkinClick: (WoodenFishSkin) -> Unit
) {
    val colors = LocalAppColors.current
    AppSectionCard {
        Text(
            text = "木鱼法器皮肤（6 款）",
            style = MaterialTheme.typography.titleMedium,
            color = colors.inkPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "积攒功德即可解锁，点击立即佩戴并试听推荐音色",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.inkSecondary
        )
        Spacer(modifier = Modifier.height(12.dp))

        WoodenFishSkin.entries.chunked(2).forEach { rowSkins ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowSkins.forEach { skin ->
                    SkinTileCard(
                        skin = skin,
                        isSelected = skin == selectedSkin,
                        isUnlocked = skin in unlockedSkins,
                        canAfford = meritBalance >= skin.unlockCost,
                        onClick = { onSkinClick(skin) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowSkins.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun SkinTileCard(
    skin: WoodenFishSkin,
    isSelected: Boolean,
    isUnlocked: Boolean,
    canAfford: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val borderColor = when {
        isSelected -> colors.accent
        isUnlocked -> colors.cardBorder
        canAfford -> colors.jadeAccent.copy(alpha = 0.6f)
        else -> colors.cardBorder
    }
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) colors.accentSoft else colors.elevatedSurface,
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            WoodenFishCanvasPreview(
                skin = skin,
                modifier = Modifier.size(72.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = skin.displayName,
                style = MaterialTheme.typography.titleMedium,
                color = colors.inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = skin.badge,
                style = MaterialTheme.typography.labelSmall,
                color = colors.inkMuted
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = if (isUnlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = when {
                        isSelected -> colors.accent
                        isUnlocked -> colors.jadeAccent
                        canAfford -> colors.goldGlow
                        else -> colors.inkMuted
                    },
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = when {
                        isSelected -> "使用中"
                        isUnlocked -> "点击佩戴"
                        else -> "${skin.unlockCost} 功德解锁"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = when {
                        isSelected -> colors.accent
                        isUnlocked -> colors.jadeAccent
                        canAfford -> colors.goldGlow
                        else -> colors.inkMuted
                    }
                )
            }
        }
    }
}

@Composable
private fun TimbreSelectorCard(
    selectedTimbre: SoundTimbre,
    onTimbreClick: (SoundTimbre) -> Unit
) {
    val colors = LocalAppColors.current
    AppSectionCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = null,
                tint = colors.accent
            )
            Text(
                text = "实时合成音色（点击试听）",
                style = MaterialTheme.typography.titleMedium,
                color = colors.inkPrimary
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        SoundTimbre.entries.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pair.forEach { timbre ->
                    val isSelected = timbre == selectedTimbre
                    Surface(
                        onClick = { onTimbreClick(timbre) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) colors.accentSoft else colors.elevatedSurface,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) colors.accent else colors.cardBorder
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = timbre.displayName,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isSelected) colors.accent else colors.inkPrimary
                            )
                            Text(
                                text = timbre.description,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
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
private fun AmbientMixerCard(
    selectedAmbient: AmbientSound,
    volume: Float,
    onAmbientClick: (AmbientSound) -> Unit,
    onVolumeChange: (Float) -> Unit
) {
    val colors = LocalAppColors.current
    AppSectionCard {
        Text(
            text = "禅修环境白噪音",
            style = MaterialTheme.typography.titleMedium,
            color = colors.inkPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AmbientSound.entries.forEach { sound ->
                FilterChip(
                    selected = sound == selectedAmbient,
                    onClick = { onAmbientClick(sound) },
                    label = { Text(text = sound.displayName) }
                )
            }
        }
        if (selectedAmbient != AmbientSound.NONE) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "环境音音量 ${(volume * 100).toInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = colors.inkSecondary
            )
            Slider(
                value = volume,
                onValueChange = onVolumeChange,
                valueRange = 0.05f..1f
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MantraStudioCard(
    selectedCategory: MantraCategory,
    customMantras: List<String>,
    draftInput: String,
    onCategoryClick: (MantraCategory) -> Unit,
    onInputChange: (String) -> Unit,
    onAddMantra: () -> Unit,
    onRemoveMantra: (String) -> Unit
) {
    val colors = LocalAppColors.current
    AppSectionCard {
        Text(
            text = "自定义飘字文案",
            style = MaterialTheme.typography.titleMedium,
            color = colors.inkPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MantraCategory.entries.forEach { category ->
                FilterChip(
                    selected = category == selectedCategory,
                    onClick = { onCategoryClick(category) },
                    label = { Text(text = category.displayName) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = draftInput,
                onValueChange = onInputChange,
                placeholder = { Text(text = "输入自定义飘字，如：发量 +") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onAddMantra) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "添加词条",
                    tint = colors.accent
                )
            }
        }

        if (customMantras.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                customMantras.forEach { phrase ->
                    InputChip(
                        selected = selectedCategory == MantraCategory.CUSTOM,
                        onClick = { onCategoryClick(MantraCategory.CUSTOM) },
                        label = { Text(text = phrase) },
                        trailingIcon = if (customMantras.size > 1) {
                            {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "删除",
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable { onRemoveMantra(phrase) }
                                )
                            }
                        } else {
                            null
                        }
                    )
                }
            }
        }
    }
}
