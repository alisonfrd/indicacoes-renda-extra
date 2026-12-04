package org.example.project.feature.referrals.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import indicacoes_kmp.shared.generated.resources.Res
import indicacoes_kmp.shared.generated.resources.action_open_detail
import indicacoes_kmp.shared.generated.resources.hidden_value_mask
import indicacoes_kmp.shared.generated.resources.item_subtitle_format
import org.example.project.designsystem.Badge
import org.example.project.designsystem.Spacing
import org.example.project.feature.referrals.domain.Referral
import org.jetbrains.compose.resources.stringResource

@Composable
fun ReferralListItem(
    referral: Referral,
    valuesHidden: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val moneyFormatter = rememberMoneyFormatter()
    val amountText = if (valuesHidden) {
        stringResource(Res.string.hidden_value_mask)
    } else {
        moneyFormatter.format(referral.amount.cents)
    }
    val statusColors = referral.status.colors()

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = referral.paymentMethod.icon(),
                contentDescription = referral.paymentMethod.label(),
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(Spacing.sm))
            Column(Modifier.weight(1f)) {
                Text(referral.name, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = stringResource(
                        Res.string.item_subtitle_format,
                        referral.product,
                        referral.channel.label(),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(Spacing.sm))
            Column(horizontalAlignment = Alignment.End) {
                Text(amountText, style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(Spacing.xs))
                Badge(
                    text = referral.status.label(),
                    containerColor = statusColors.container,
                    contentColor = statusColors.content,
                )
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = stringResource(Res.string.action_open_detail),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
