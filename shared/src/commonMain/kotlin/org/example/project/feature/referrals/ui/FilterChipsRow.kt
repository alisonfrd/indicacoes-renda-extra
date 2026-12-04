package org.example.project.feature.referrals.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import indicacoes_kmp.shared.generated.resources.Res
import indicacoes_kmp.shared.generated.resources.action_clear_filters
import indicacoes_kmp.shared.generated.resources.action_hide_values
import indicacoes_kmp.shared.generated.resources.action_show_values
import indicacoes_kmp.shared.generated.resources.status_chip_placeholder
import org.example.project.designsystem.FilterControlHeight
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
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasActiveFilters = filter != ReferralFilter()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.md),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedFilterChip(
            label = filter.period.label(),
            color = ReferralsColors.periodActive,
            containerColor = ReferralsColors.validContainer,
            onClick = onPeriodClick,
            modifier = Modifier.weight(1.4f),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.CalendarMonth,
                    contentDescription = null,
                    tint = ReferralsColors.periodActive,
                    modifier = Modifier.size(Spacing.md),
                )
            },
        )
        OutlinedFilterChip(
            label = filter.status?.label() ?: stringResource(Res.string.status_chip_placeholder),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            borderColor = Color.Transparent,
            onClick = onStatusClick,
            modifier = Modifier.weight(1f),
        )
        FilterIconButton(
            icon = Icons.Filled.FilterAlt,
            contentDescription = stringResource(Res.string.action_clear_filters),
            onClick = onClearFilters,
            enabled = hasActiveFilters,
        )
        FilterIconButton(
            icon = if (valuesHidden) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
            contentDescription = stringResource(
                if (valuesHidden) Res.string.action_show_values else Res.string.action_hide_values,
            ),
            onClick = onToggleValuesHidden,
        )
    }
}

@Composable
private fun FilterIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(FilterControlHeight),
        shape = RoundedCornerShape(Spacing.sm),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) {
                LocalContentColor.current
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
            },
            modifier = Modifier.padding(Spacing.sm),
        )
    }
}
