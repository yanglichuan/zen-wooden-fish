package com.zenfish.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.zenfish.app.domain.model.FortuneGrade
import com.zenfish.app.domain.model.FortuneSlip
import com.zenfish.app.ui.theme.LocalAppColors

/**
 * Rich modal displaying a newly drawn or historical [FortuneSlip].
 */
@Composable
fun FortuneSlipDialog(
    slip: FortuneSlip,
    onDismiss: () -> Unit
) {
    val colors = LocalAppColors.current
    val badgeColor = when (slip.grade) {
        FortuneGrade.SUPREME -> colors.goldGlow
        FortuneGrade.HIGH -> colors.accent
        FortuneGrade.MEDIUM -> colors.jadeAccent
        FortuneGrade.PEACE -> colors.inkSecondary
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colors.cardSurface,
            border = BorderStroke(1.5.dp, badgeColor.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = badgeColor.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = slip.grade.label,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = slip.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.inkPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.elevatedSurface
                ) {
                    Text(
                        text = slip.poem,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.inkPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FortuneMetaChip(
                        label = "幸运色",
                        value = slip.luckyColor,
                        modifier = Modifier.weight(1f)
                    )
                    FortuneMetaChip(
                        label = "吉利方位",
                        value = slip.luckyDirection,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = colors.cardBorder)
                Spacer(modifier = Modifier.height(12.dp))

                FortuneAdviceRow(label = "宜", value = slip.goodFor, accentColor = colors.success)
                Spacer(modifier = Modifier.height(6.dp))
                FortuneAdviceRow(label = "忌", value = slip.avoidFor, accentColor = colors.danger)

                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "收下祝福")
                }
            }
        }
    }
}

@Composable
private fun FortuneMetaChip(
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
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.inkMuted
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = colors.inkPrimary
            )
        }
    }
}

@Composable
private fun FortuneAdviceRow(
    label: String,
    value: String,
    accentColor: androidx.compose.ui.graphics.Color
) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = accentColor.copy(alpha = 0.16f)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = accentColor,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.inkSecondary,
            modifier = Modifier.weight(1f)
        )
    }
}
