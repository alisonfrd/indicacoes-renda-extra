package org.example.project.feature.referrals.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import indicacoes_kmp.shared.generated.resources.Res
import indicacoes_kmp.shared.generated.resources.hidden_value_mask
import org.example.project.designsystem.ReferralsColors
import org.example.project.designsystem.Spacing
import org.example.project.feature.referrals.domain.ReferralSummary
import org.jetbrains.compose.resources.stringResource

@Composable
fun SummaryCard(
    summary: ReferralSummary,
    valuesHidden: Boolean,
    modifier: Modifier = Modifier,
) {
    val moneyFormatter = rememberMoneyFormatter()
    val (countLabel, valueLabel) = summary.status.summaryLabels()
    val valueText = if (valuesHidden) {
        stringResource(Res.string.hidden_value_mask)
    } else {
        moneyFormatter.format(summary.total.cents)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = Spacing.xs),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(Spacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(stringResource(countLabel), style = MaterialTheme.typography.bodySmall)
                Text("${summary.count}", style = MaterialTheme.typography.headlineSmall)
            }
            VerticalDivider(modifier = Modifier.fillMaxHeight().width(1.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(stringResource(valueLabel), style = MaterialTheme.typography.bodySmall)
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.headlineSmall,
                    color = ReferralsColors.validContent,
                )
            }
        }
    }
}
