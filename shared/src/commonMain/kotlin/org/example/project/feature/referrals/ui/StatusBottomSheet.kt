package org.example.project.feature.referrals.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import indicacoes_kmp.shared.generated.resources.Res
import indicacoes_kmp.shared.generated.resources.bottom_sheet_status_title
import indicacoes_kmp.shared.generated.resources.status_all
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
        SelectableStatuses.forEach { status ->
            val label = status?.label() ?: stringResource(Res.string.status_all)
            ListItem(
                headlineContent = { Text(label) },
                trailingContent = {
                    if (status == selected) {
                        Icon(Icons.Filled.Check, contentDescription = null)
                    }
                },
                modifier = Modifier.clickable {
                    onSelect(status)
                    onDismiss()
                },
            )
        }
    }
}
