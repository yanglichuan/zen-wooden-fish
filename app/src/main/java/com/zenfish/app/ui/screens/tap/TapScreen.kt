package com.zenfish.app.ui.screens.tap

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zenfish.app.domain.model.AmbientSound
import com.zenfish.app.domain.model.MantraCategory
import com.zenfish.app.domain.model.TapMode
import com.zenfish.app.ui.components.FloatingMeritOverlay
import com.zenfish.app.ui.components.WoodenFishStageCanvas
import com.zenfish.app.ui.theme.LocalAppColors
import kotlin.math.PI
import kotlin.math.cos

private val QUICK_BPM_OPTIONS = listOf(60, 120, 240, 480)
private val QUICK_GOAL_OPTIONS = listOf(27, 54, 108, 360)

/**
 * Main interactive Wooden Fish sanctuary stage screen.
 */
@Composable
fun TapScreen(
    viewModel: TapViewModel,
    onNavigateToWorkshop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var activeSheet by remember { mutableStateOf<QuickSheetType?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.pauseAutoTapIfRunning()
        }
    }

    TapSanctuaryScaffold(
        uiState = uiState,
        onTapStage = { offset -> viewModel.onTap(offset.x, offset.y) },
        onSelectTapMode = viewModel::onSelectTapMode,
        onToggleAutoTap = viewModel::onToggleAutoTap,
        onSelectAutoBpm = viewModel::onSelectAutoTapBpm,
        onSelectGoalTarget = viewModel::onSelectGoalTarget,
        onToggleSound = viewModel::onToggleSound,
        onBreathProgressChanged = viewModel::onBreathProgressChanged,
        onOpenAmbientSheet = { activeSheet = QuickSheetType.AMBIENT },
        onOpenMantraSheet = { activeSheet = QuickSheetType.MANTRA },
        onNavigateToWorkshop = onNavigateToWorkshop,
        onDismissBanner = viewModel::onDismissBanner,
        modifier = modifier
    )

    when (activeSheet) {
        QuickSheetType.AMBIENT -> AmbientPickerSheet(
            selected = uiState.selectedAmbient,
            onSelect = {
                viewModel.onSelectAmbient(it)
                activeSheet = null
            },
            onDismiss = { activeSheet = null }
        )
        QuickSheetType.MANTRA -> MantraPickerSheet(
            selected = uiState.selectedMantraCategory,
            onSelect = {
                viewModel.onSelectMantraCategory(it)
                activeSheet = null
            },
            onDismiss = { activeSheet = null }
        )
        null -> Unit
    }
}

private enum class QuickSheetType {
    AMBIENT,
    MANTRA
}

@Composable
private fun TapSanctuaryScaffold(
    uiState: TapUiState,
    onTapStage: (androidx.compose.ui.geometry.Offset) -> Unit,
    onSelectTapMode: (TapMode) -> Unit,
    onToggleAutoTap: () -> Unit,
    onSelectAutoBpm: (Int) -> Unit,
    onSelectGoalTarget: (Int) -> Unit,
    onToggleSound: () -> Unit,
    onBreathProgressChanged: (Float) -> Unit,
    onOpenAmbientSheet: () -> Unit,
    onOpenMantraSheet: () -> Unit,
    onNavigateToWorkshop: () -> Unit,
    onDismissBanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val squashAnim = remember { Animatable(0f) }
    val malletAnim = remember { Animatable(0f) }
    var frameClockMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(uiState.strikeSequence) {
        if (uiState.strikeSequence > 0L) {
            malletAnim.snapTo(1f)
            squashAnim.snapTo(1f)
            malletAnim.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 170, easing = FastOutSlowInEasing)
            )
        }
    }

    LaunchedEffect(uiState.strikeSequence) {
        if (uiState.strikeSequence > 0L) {
            squashAnim.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
            )
        }
    }

    val hasActiveVisualEffects = uiState.ripples.isNotEmpty() ||
        uiState.sparks.isNotEmpty() ||
        uiState.floatingPopups.isNotEmpty()

    LaunchedEffect(hasActiveVisualEffects) {
        while (hasActiveVisualEffects) {
            withFrameMillis {
                frameClockMillis = System.currentTimeMillis()
            }
        }
        frameClockMillis = System.currentTimeMillis()
    }

    val infiniteTransition = rememberInfiniteTransition(label = "sanctuary_ambient")
    val auraRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aura_rotation"
    )
    val breathPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4_800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "breath_cycle"
    )
    val breathProgress = (0.5f - 0.5f * cos(2.0 * PI * breathPhase)).toFloat()

    LaunchedEffect(breathProgress, uiState.tapMode) {
        if (uiState.tapMode == TapMode.BREATH_RHYTHM) {
            onBreathProgressChanged(breathProgress)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TopMeritHeader(
            uiState = uiState,
            onToggleSound = onToggleSound,
            onOpenAmbientSheet = onOpenAmbientSheet
        )

        Spacer(modifier = Modifier.height(10.dp))

        ModeSelectorStrip(
            selectedMode = uiState.tapMode,
            onSelectMode = onSelectTapMode
        )

        Spacer(modifier = Modifier.height(8.dp))

        ContextualModeBar(
            uiState = uiState,
            onToggleAutoTap = onToggleAutoTap,
            onSelectAutoBpm = onSelectAutoBpm,
            onSelectGoalTarget = onSelectGoalTarget
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            WoodenFishStageCanvas(
                skin = uiState.selectedSkin,
                tapMode = uiState.tapMode,
                squashProgress = squashAnim.value,
                malletStrikeProgress = malletAnim.value,
                auraPhaseDegrees = auraRotation,
                breathCycleProgress = breathProgress,
                feverIntensity = uiState.feverIntensity,
                isGoldenBlessingActive = uiState.isGoldenBlessingActive,
                goalProgress = uiState.goalProgress,
                goalTarget = uiState.goalTarget,
                ripples = uiState.ripples,
                sparks = uiState.sparks,
                frameClockMillis = frameClockMillis,
                isReducedMotion = uiState.isReducedMotion,
                onStrike = onTapStage,
                modifier = Modifier.fillMaxSize()
            )

            FloatingMeritOverlay(
                popups = uiState.floatingPopups,
                frameClockMillis = frameClockMillis,
                isReducedMotion = uiState.isReducedMotion
            )

            this@Column.AnimatedVisibility(
                visible = uiState.celebrationBanner != null,
                enter = fadeIn() + slideInVertically { -it / 2 },
                exit = fadeOut() + slideOutVertically { -it / 2 },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 6.dp)
            ) {
                uiState.celebrationBanner?.let { bannerText ->
                    Surface(
                        onClick = onDismissBanner,
                        shape = RoundedCornerShape(999.dp),
                        color = colors.goldGlow,
                        contentColor = colors.canvasBackground
                    ) {
                        Text(
                            text = bannerText,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        BottomQuickStageBar(
            uiState = uiState,
            onOpenMantraSheet = onOpenMantraSheet,
            onNavigateToWorkshop = onNavigateToWorkshop
        )
    }
}

@Composable
private fun TopMeritHeader(
    uiState: TapUiState,
    onToggleSound: () -> Unit,
    onOpenAmbientSheet: () -> Unit
) {
    val colors = LocalAppColors.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.dp, colors.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "今日功德 ${uiState.todayMerit}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.accent
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = colors.accentSoft
                    ) {
                        Text(
                            text = "Lv.${uiState.rank.level} ${uiState.rank.title}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "累计 ${uiState.totalMerit} · 可用余额 ${uiState.meritBalance} · 今日 ${uiState.todayTapCount} 叩",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onOpenAmbientSheet) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = "选择环境音",
                        tint = if (uiState.selectedAmbient == AmbientSound.NONE) {
                            colors.inkMuted
                        } else {
                            colors.jadeAccent
                        }
                    )
                }
                IconButton(onClick = onToggleSound) {
                    Icon(
                        imageVector = if (uiState.isSoundEnabled) {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        },
                        contentDescription = if (uiState.isSoundEnabled) "静音" else "开启声音",
                        tint = if (uiState.isSoundEnabled) colors.accent else colors.inkMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeSelectorStrip(
    selectedMode: TapMode,
    onSelectMode: (TapMode) -> Unit
) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        TapMode.entries.forEach { mode ->
            val isSelected = mode == selectedMode
            Surface(
                onClick = { onSelectMode(mode) },
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) colors.accentSoft else colors.cardSurface,
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) colors.accent else colors.cardBorder
                ),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mode.displayName,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (isSelected) colors.accent else colors.inkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ContextualModeBar(
    uiState: TapUiState,
    onToggleAutoTap: () -> Unit,
    onSelectAutoBpm: (Int) -> Unit,
    onSelectGoalTarget: (Int) -> Unit
) {
    val colors = LocalAppColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.elevatedSurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        when (uiState.tapMode) {
            TapMode.FREE -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = if (uiState.comboCount >= 10) colors.goldGlow else colors.inkMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (uiState.comboCount > 0) {
                                "连击 x${uiState.comboCount} · ${uiState.comboMultiplier} 倍功德"
                            } else {
                                "轻触木鱼蓄积连击，10/25/50 连击享倍率加成"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (uiState.comboCount >= 10) colors.accent else colors.inkSecondary
                        )
                    }
                    if (uiState.isGoldenBlessingActive) {
                        Text(
                            text = "金光双倍 ${uiState.goldenBlessingSecondsLeft}s",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.goldGlow
                        )
                    }
                }
            }
            TapMode.AUTO -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        onClick = onToggleAutoTap,
                        shape = RoundedCornerShape(10.dp),
                        color = if (uiState.isAutoTapping) colors.danger else colors.accent
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (uiState.isAutoTapping) {
                                    Icons.Rounded.Pause
                                } else {
                                    Icons.Rounded.PlayArrow
                                },
                                contentDescription = null,
                                tint = colors.canvasBackground,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (uiState.isAutoTapping) "暂停" else "开启",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.canvasBackground
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        QUICK_BPM_OPTIONS.forEach { bpm ->
                            val selected = uiState.autoTapBpm == bpm
                            Surface(
                                onClick = { onSelectAutoBpm(bpm) },
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) colors.accentSoft else colors.cardSurface,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (selected) colors.accent else colors.cardBorder
                                )
                            ) {
                                Text(
                                    text = "$bpm",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) colors.accent else colors.inkSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
            TapMode.GOAL_108 -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "当前念珠 ${uiState.goalProgress} / ${uiState.goalTarget}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.accent
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        QUICK_GOAL_OPTIONS.forEach { target ->
                            val selected = uiState.goalTarget == target
                            Surface(
                                onClick = { onSelectGoalTarget(target) },
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) colors.accentSoft else colors.cardSurface,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (selected) colors.accent else colors.cardBorder
                                )
                            ) {
                                Text(
                                    text = "$target",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) colors.accent else colors.inkSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
            TapMode.BREATH_RHYTHM -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SelfImprovement,
                        contentDescription = null,
                        tint = colors.jadeAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "外圈收放变成翡翠绿时顺势敲击，触发「心流 +3」共振",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.inkSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomQuickStageBar(
    uiState: TapUiState,
    onOpenMantraSheet: () -> Unit,
    onNavigateToWorkshop: () -> Unit
) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            onClick = onOpenMantraSheet,
            shape = RoundedCornerShape(14.dp),
            color = colors.cardSurface,
            border = BorderStroke(1.dp, colors.cardBorder),
            modifier = Modifier.weight(1f)
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Text(
                    text = "飘字文案",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkMuted
                )
                Text(
                    text = uiState.selectedMantraCategory.displayName,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.inkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Surface(
            onClick = onNavigateToWorkshop,
            shape = RoundedCornerShape(14.dp),
            color = colors.cardSurface,
            border = BorderStroke(1.dp, colors.cardBorder),
            modifier = Modifier.weight(1f)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "法器 & 音色",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkMuted
                    )
                    Text(
                        text = "${uiState.selectedSkin.displayName} · ${uiState.selectedTimbre.displayName}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AmbientPickerSheet(
    selected: AmbientSound,
    onSelect: (AmbientSound) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalAppColors.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.cardSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "助眠与禅修环境音",
                style = MaterialTheme.typography.titleLarge,
                color = colors.inkPrimary
            )
            AmbientSound.entries.forEach { sound ->
                val isSelected = sound == selected
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) colors.accentSoft else colors.elevatedSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(sound) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = sound.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.inkPrimary
                            )
                            Text(
                                text = sound.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.inkSecondary
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = colors.accent
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MantraPickerSheet(
    selected: MantraCategory,
    onSelect: (MantraCategory) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalAppColors.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.cardSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "选择飘字祝福词库",
                style = MaterialTheme.typography.titleLarge,
                color = colors.inkPrimary
            )
            MantraCategory.entries.forEach { category ->
                val isSelected = category == selected
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) colors.accentSoft else colors.elevatedSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(category) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = category.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.inkPrimary
                            )
                            val preview = if (category == MantraCategory.CUSTOM) {
                                "在「法器」页自定义专属词条"
                            } else {
                                category.phrases.joinToString(" · ")
                            }
                            Text(
                                text = preview,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.inkSecondary
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = colors.accent
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}
