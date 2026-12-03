package com.zenfish.app.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.zenfish.app.ui.theme.LocalAppColors
import kotlin.math.roundToInt

/**
 * Transient floating merit phrase rendered above the wooden fish.
 */
data class FloatingPopupItem(
    val id: Long,
    val text: String,
    val createdAtMillis: Long,
    val horizontalBiasDp: Int,
    val isCrit: Boolean
)

/**
 * Renders smoothly rising, fading merit text popups synchronized with [frameClockMillis].
 */
@Composable
fun FloatingMeritOverlay(
    popups: List<FloatingPopupItem>,
    frameClockMillis: Long,
    isReducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val lifetimeMs = if (isReducedMotion) 450f else 980f

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        popups.forEach { popup ->
            val elapsed = (frameClockMillis - popup.createdAtMillis).coerceAtLeast(0L)
            val progress = (elapsed / lifetimeMs).coerceIn(0f, 1f)
            if (progress < 1f) {
                val riseDistancePx = if (isReducedMotion) -30f else -240f * progress
                val alpha = (1f - progress * progress).coerceIn(0f, 1f)
                val scale = if (popup.isCrit) {
                    1.15f + 0.18f * (1f - progress)
                } else {
                    1.0f + 0.08f * (1f - progress)
                }
                val textColor: Color = if (popup.isCrit) colors.goldGlow else colors.inkPrimary

                Text(
                    text = popup.text,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = if (popup.isCrit) FontWeight.ExtraBold else FontWeight.SemiBold
                    ),
                    color = textColor,
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = popup.horizontalBiasDp.dp.roundToPx(),
                                y = riseDistancePx.roundToInt() - 48.dp.roundToPx()
                            )
                        }
                        .scale(scale)
                        .alpha(alpha)
                )
            }
        }
    }
}
