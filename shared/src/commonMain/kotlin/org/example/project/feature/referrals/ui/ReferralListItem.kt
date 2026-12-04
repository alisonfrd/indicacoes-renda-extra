package org.example.project.feature.referrals.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import indicacoes_kmp.shared.generated.resources.Res
import indicacoes_kmp.shared.generated.resources.hidden_value_announcement
import indicacoes_kmp.shared.generated.resources.hidden_value_mask
import indicacoes_kmp.shared.generated.resources.item_accessibility_label
import indicacoes_kmp.shared.generated.resources.item_subtitle_format
import org.example.project.designsystem.AppCard
import org.example.project.designsystem.Badge
import org.example.project.designsystem.ReferralsColors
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
    val hiddenValueAnnouncement = stringResource(Res.string.hidden_value_announcement)
    val amountText = if (valuesHidden) {
        stringResource(Res.string.hidden_value_mask)
    } else {
        moneyFormatter.format(referral.amount.cents)
    }
    val subtitle = stringResource(Res.string.item_subtitle_format, referral.product, referral.channel.label())
    val statusLabel = referral.status.label()
    val statusColors = referral.status.colors()
    val accessibleAmount = if (valuesHidden) hiddenValueAnnouncement else amountText
    val accessibilityLabel = stringResource(
        Res.string.item_accessibility_label,
        referral.name,
        subtitle,
        referral.paymentMethod.label(),
        accessibleAmount,
        statusLabel,
    )

    AppCard(
        modifier = modifier
            .heightIn(min = 48.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = accessibilityLabel
                role = Role.Button
            },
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
                contentDescription = null,
                tint = ReferralsColors.mutedIcon,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(Spacing.sm))
            Column(Modifier.weight(1f)) {
                Text(referral.name, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = referral.product,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = referral.channel.label(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(Spacing.sm))
            Column(horizontalAlignment = Alignment.End) {
                Text(amountText, style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(Spacing.xs))
                Badge(
                    text = statusLabel,
                    containerColor = statusColors.container,
                    contentColor = statusColors.content,
                )
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = ReferralsColors.mutedIcon,
            )
        }
    }
}
