package org.example.project.feature.referrals.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(stringResource(countLabel), style = MaterialTheme.typography.bodySmall)
                Text("${summary.count}", style = MaterialTheme.typography.headlineSmall)
            }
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
