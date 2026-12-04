package org.example.project.feature.referrals.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import indicacoes_kmp.shared.generated.resources.Res
import indicacoes_kmp.shared.generated.resources.action_filter
import indicacoes_kmp.shared.generated.resources.action_hide_values
import indicacoes_kmp.shared.generated.resources.action_show_values
import indicacoes_kmp.shared.generated.resources.status_chip_placeholder
import org.example.project.designsystem.OutlinedFilterChip
import org.example.project.designsystem.ReferralsColors
import org.example.project.designsystem.Spacing
import org.example.project.feature.referrals.domain.ReferralFilter
import org.jetbrains.compose.resources.stringResource

@Composable
fun FilterChipsRow(
    filter: ReferralFilter,
    onPeriodClick: () -> Unit,
    onStatusClick: () -> Unit,
    valuesHidden: Boolean,
    onToggleValuesHidden: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.padding(horizontal = Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedFilterChip(
            label = filter.period.label(),
            color = ReferralsColors.periodActive,
            onClick = onPeriodClick,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.CalendarMonth,
                    contentDescription = null,
                    tint = ReferralsColors.periodActive,
                    modifier = Modifier.size(Spacing.md),
                )
            },
        )
        Spacer(Modifier.width(Spacing.sm))
        OutlinedFilterChip(
            label = filter.status?.label() ?: stringResource(Res.string.status_chip_placeholder),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            onClick = onStatusClick,
        )
        Spacer(Modifier.weight(1f))
        IconButton(onClick = {}) {
            Icon(Icons.Filled.FilterList, contentDescription = stringResource(Res.string.action_filter))
        }
        IconButton(onClick = onToggleValuesHidden) {
            Icon(
                imageVector = if (valuesHidden) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                contentDescription = stringResource(
                    if (valuesHidden) Res.string.action_show_values else Res.string.action_hide_values,
                ),
            )
        }
    }
}
