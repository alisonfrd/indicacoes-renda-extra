package org.example.project.feature.referrals.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import indicacoes_kmp.shared.generated.resources.Res
import indicacoes_kmp.shared.generated.resources.bottom_sheet_status_title
import indicacoes_kmp.shared.generated.resources.status_all
import org.example.project.designsystem.ReferralsColors
import org.example.project.designsystem.Spacing
import org.example.project.feature.referrals.domain.ReferralStatus
import org.jetbrains.compose.resources.stringResource

private val SelectableStatuses = listOf(
    null,
    ReferralStatus.VALID,
    ReferralStatus.PENDING,
    ReferralStatus.IN_REVIEW,
    ReferralStatus.REVERSED,
    ReferralStatus.INVALID,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatusBottomSheet(
    selected: ReferralStatus?,
    onSelect: (ReferralStatus?) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Text(
            text = stringResource(Res.string.bottom_sheet_status_title),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(Spacing.md),
        )
        Column(
            modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            SelectableStatuses.forEach { status ->
                val statusColors = status?.colors()
                FilterOptionRow(
                    icon = status?.icon() ?: Icons.AutoMirrored.Filled.List,
                    label = status?.label() ?: stringResource(Res.string.status_all),
                    selected = status == selected,
                    accentContent = statusColors?.content ?: ReferralsColors.periodActive,
                    accentContainer = statusColors?.container ?: ReferralsColors.validContainer,
                    onClick = {
                        onSelect(status)
                        onDismiss()
                    },
                )
            }
        }
        Spacer(Modifier.height(Spacing.sm))
    }
}
