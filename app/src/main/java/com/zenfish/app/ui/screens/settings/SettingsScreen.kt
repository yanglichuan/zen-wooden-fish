package com.zenfish.app.ui.screens.settings

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zenfish.app.BuildConfig
import com.zenfish.app.domain.model.AppPreferences
import com.zenfish.app.domain.model.HapticStrength
import com.zenfish.app.domain.model.ThemeMode
import com.zenfish.app.ui.components.AppSectionCard
import com.zenfish.app.ui.theme.LocalAppColors
import kotlin.math.roundToInt

/**
 * Entry composable for ZenFish customization and preference settings.
 */
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SettingsScaffold(
        uiState = uiState,
        onThemeModeSelected = viewModel::onThemeModeSelected,
        onSoundToggled = viewModel::onSoundToggled,
        onAmbientVolumeChanged = viewModel::onAmbientVolumeChanged,
        onHapticsToggled = viewModel::onHapticsToggled,
        onHapticStrengthSelected = viewModel::onHapticStrengthSelected,
        onAutoTapBpmChanged = viewModel::onAutoTapBpmChanged,
        onFloatingTextToggled = viewModel::onFloatingTextToggled,
        onCritToggled = viewModel::onCritToggled,
        onReducedMotionToggled = viewModel::onReducedMotionToggled,
        onRequestReset = viewModel::onRequestResetProgress,
        onDismissBanner = viewModel::onDismissError,
        modifier = modifier
    )

    if (uiState.isResetConfirmVisible) {
        ResetConfirmationDialog(
            onConfirm = viewModel::onConfirmResetProgress,
            onDismiss = viewModel::onDismissResetDialog
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsScaffold(
    uiState: SettingsUiState,
    onThemeModeSelected: (ThemeMode) -> Unit,
    onSoundToggled: (Boolean) -> Unit,
    onAmbientVolumeChanged: (Float) -> Unit,
    onHapticsToggled: (Boolean) -> Unit,
    onHapticStrengthSelected: (HapticStrength) -> Unit,
    onAutoTapBpmChanged: (Int) -> Unit,
    onFloatingTextToggled: (Boolean) -> Unit,
    onCritToggled: (Boolean) -> Unit,
    onReducedMotionToggled: (Boolean) -> Unit,
    onRequestReset: () -> Unit,
    onDismissBanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.canvasBackground,
        topBar = {
            TopAppBar(
                title = { Text(text = "禅堂设置") },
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
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val bannerText = uiState.errorMessage ?: uiState.statusMessage
            if (bannerText != null) {
                MessageBannerCard(
                    message = bannerText,
                    isError = uiState.errorMessage != null,
                    onDismiss = onDismissBanner
                )
            }

            ThemeSelectionCard(
                selectedMode = uiState.themeMode,
                onThemeModeSelected = onThemeModeSelected
            )

            AudioHapticsCard(
                uiState = uiState,
                onSoundToggled = onSoundToggled,
                onAmbientVolumeChanged = onAmbientVolumeChanged,
                onHapticsToggled = onHapticsToggled,
                onHapticStrengthSelected = onHapticStrengthSelected
            )

            StageBehaviorCard(
                uiState = uiState,
                onAutoTapBpmChanged = onAutoTapBpmChanged,
                onFloatingTextToggled = onFloatingTextToggled,
                onCritToggled = onCritToggled,
                onReducedMotionToggled = onReducedMotionToggled
            )

            ResetProgressCard(onRequestReset = onRequestReset)
            AboutCard()
        }
    }
}

@Composable
private fun MessageBannerCard(
    message: String,
    isError: Boolean,
    onDismiss: () -> Unit
) {
    val colors = LocalAppColors.current
    AppSectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isError) colors.danger else colors.accent,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onDismiss) {
                Text(text = "关闭")
            }
        }
    }
}

@Composable
private fun ThemeSelectionCard(
    selectedMode: ThemeMode,
    onThemeModeSelected: (ThemeMode) -> Unit
) {
    val colors = LocalAppColors.current
    AppSectionCard {
        Text(
            text = "外观意境",
            style = MaterialTheme.typography.titleMedium,
            color = colors.inkPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        ThemeMode.entries.forEach { mode ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onThemeModeSelected(mode) }
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = mode == selectedMode,
                    onClick = { onThemeModeSelected(mode) }
                )
                Text(
                    text = resolveThemeLabel(mode),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.inkPrimary
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AudioHapticsCard(
    uiState: SettingsUiState,
    onSoundToggled: (Boolean) -> Unit,
    onAmbientVolumeChanged: (Float) -> Unit,
    onHapticsToggled: (Boolean) -> Unit,
    onHapticStrengthSelected: (HapticStrength) -> Unit
) {
    val colors = LocalAppColors.current
    AppSectionCard {
        Text(
            text = "声效与触感",
            style = MaterialTheme.typography.titleMedium,
            color = colors.inkPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))

        ToggleSettingRow(
            title = "木鱼合成音效",
            subtitle = "实时合成敲击清音与颂钵余韵",
            checked = uiState.isSoundEnabled,
            onCheckedChange = onSoundToggled
        )

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "环境音默认音量 ${(uiState.ambientVolume * 100).toInt()}%",
            style = MaterialTheme.typography.labelMedium,
            color = colors.inkSecondary
        )
        Slider(
            value = uiState.ambientVolume,
            onValueChange = onAmbientVolumeChanged,
            valueRange = 0.05f..1f
        )

        ToggleSettingRow(
            title = "敲击触感反馈",
            subtitle = "每次叩敲提供物理震动回弹",
            checked = uiState.isHapticsEnabled,
            onCheckedChange = onHapticsToggled
        )

        if (uiState.isHapticsEnabled) {
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HapticStrength.entries.forEach { strength ->
                    FilterChip(
                        selected = strength == uiState.hapticStrength,
                        onClick = { onHapticStrengthSelected(strength) },
                        label = { Text(text = strength.displayName) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StageBehaviorCard(
    uiState: SettingsUiState,
    onAutoTapBpmChanged: (Int) -> Unit,
    onFloatingTextToggled: (Boolean) -> Unit,
    onCritToggled: (Boolean) -> Unit,
    onReducedMotionToggled: (Boolean) -> Unit
) {
    val colors = LocalAppColors.current
    AppSectionCard {
        Text(
            text = "交互与视觉特效",
            style = MaterialTheme.typography.titleMedium,
            color = colors.inkPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "自动挂机默认速度：${uiState.autoTapBpm} BPM",
            style = MaterialTheme.typography.labelMedium,
            color = colors.inkSecondary
        )
        Slider(
            value = uiState.autoTapBpm.toFloat(),
            onValueChange = { onAutoTapBpmChanged(it.roundToInt()) },
            valueRange = AppPreferences.MIN_AUTO_TAP_BPM.toFloat()..AppPreferences.MAX_AUTO_TAP_BPM.toFloat()
        )

        ToggleSettingRow(
            title = "飘字祝福特效",
            subtitle = "敲击时显示上升功德与自定义文案",
            checked = uiState.isFloatingTextEnabled,
            onCheckedChange = onFloatingTextToggled
        )
        Spacer(modifier = Modifier.height(6.dp))
        ToggleSettingRow(
            title = "暴击与金光奇遇",
            subtitle = "概率触发功德暴击与 6 秒双倍金光",
            checked = uiState.isCritEnabled,
            onCheckedChange = onCritToggled
        )
        Spacer(modifier = Modifier.height(6.dp))
        ToggleSettingRow(
            title = "减弱动画",
            subtitle = "简化震波扩散与光环旋转，更加舒缓",
            checked = uiState.isReducedMotion,
            onCheckedChange = onReducedMotionToggled
        )
    }
}

@Composable
private fun ToggleSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.inkPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSecondary
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ResetProgressCard(onRequestReset: () -> Unit) {
    val colors = LocalAppColors.current
    AppSectionCard {
        Text(
            text = "数据管理",
            style = MaterialTheme.typography.titleMedium,
            color = colors.inkPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "清空累计功德、皮肤解锁、每日灵签与祈愿记录",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.inkSecondary
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
            onClick = onRequestReset,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "重置所有修行数据", color = colors.danger)
        }
    }
}

@Composable
private fun ResetConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "确认重置修行数据？") },
        text = { Text(text = "该操作会清空累计功德、已解锁皮肤、成就勋章及祈愿记录，且无法撤销。") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = "确认重置", color = LocalAppColors.current.danger)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "取消")
            }
        }
    )
}

@Composable
private fun AboutCard() {
    val colors = LocalAppColors.current
    AppSectionCard {
        Text(
            text = "关于万象木鱼 · ZenFish",
            style = MaterialTheme.typography.titleMedium,
            color = colors.inkPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "版本 ${BuildConfig.VERSION_NAME} · 零外链纯合成音频与 Compose Canvas 手绘禅意法器",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.inkSecondary
        )
    }
}

private fun resolveThemeLabel(mode: ThemeMode): String = when (mode) {
    ThemeMode.SYSTEM -> "跟随系统"
    ThemeMode.LIGHT -> "浅色 · 宣纸素雅"
    ThemeMode.DARK -> "深色 · 暗夜禅堂"
}
