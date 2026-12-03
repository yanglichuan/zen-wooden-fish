package com.zenfish.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zenfish.app.domain.model.DailyMeritPoint
import com.zenfish.app.ui.theme.LocalAppColors

/**
 * Custom Compose [Canvas] chart visualizing daily accumulated merit across recent days.
 */
@Composable
fun MeritHistoryChart(
    points: List<DailyMeritPoint>,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val maxMerit = (points.maxOfOrNull { it.merit } ?: 0).coerceAtLeast(10)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            points.forEachIndexed { index, point ->
                val isToday = index == points.lastIndex
                Text(
                    text = point.merit.toString(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (isToday) colors.accent else colors.inkSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(128.dp)
        ) {
            if (points.isEmpty()) return@Canvas
            val slotWidth = size.width / points.size
            val barWidth = (slotWidth * 0.44f).coerceAtMost(36f)
            val usableHeight = size.height - 12f
            val linePoints = mutableListOf<Offset>()

            drawLine(
                color = colors.cardBorder,
                start = Offset(0f, size.height - 2f),
                end = Offset(size.width, size.height - 2f),
                strokeWidth = 2f
            )

            points.forEachIndexed { index, point ->
                val ratio = (point.merit.toFloat() / maxMerit.toFloat()).coerceIn(0f, 1f)
                val barHeight = (usableHeight * ratio).coerceAtLeast(if (point.merit > 0) 10f else 4f)
                val centerX = slotWidth * index + slotWidth / 2f
                val topY = size.height - 2f - barHeight
                val isToday = index == points.lastIndex

                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = if (isToday) {
                            listOf(colors.goldGlow, colors.accent)
                        } else {
                            listOf(colors.jadeAccent.copy(alpha = 0.85f), colors.jadeAccent.copy(alpha = 0.35f))
                        }
                    ),
                    topLeft = Offset(centerX - barWidth / 2f, topY),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                )
                linePoints.add(Offset(centerX, topY))
            }

            if (linePoints.size >= 2) {
                val path = Path().apply {
                    moveTo(linePoints.first().x, linePoints.first().y)
                    for (idx in 1 until linePoints.size) {
                        lineTo(linePoints[idx].x, linePoints[idx].y)
                    }
                }
                drawPath(
                    path = path,
                    color = colors.accent.copy(alpha = 0.45f),
                    style = Stroke(width = 3f, cap = StrokeCap.Round)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            points.forEachIndexed { index, point ->
                val isToday = index == points.lastIndex
                Text(
                    text = if (isToday) "今日" else point.shortLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isToday) colors.accent else colors.inkMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
