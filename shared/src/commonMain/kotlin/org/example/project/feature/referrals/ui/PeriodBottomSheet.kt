package org.example.project.feature.referrals.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import indicacoes_kmp.shared.generated.resources.Res
import indicacoes_kmp.shared.generated.resources.action_cancel
import indicacoes_kmp.shared.generated.resources.action_confirm
import indicacoes_kmp.shared.generated.resources.bottom_sheet_period_title
import indicacoes_kmp.shared.generated.resources.period_custom
import indicacoes_kmp.shared.generated.resources.period_custom_dialog_title
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.example.project.designsystem.Spacing
import org.example.project.feature.referrals.domain.PeriodFilter
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Instant

private val FixedPeriods = listOf(
    PeriodFilter.CurrentMonth,
    PeriodFilter.PreviousMonth,
    PeriodFilter.All,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeriodBottomSheet(
    selected: PeriodFilter,
    onSelect: (PeriodFilter) -> Unit,
    onDismiss: () -> Unit,
) {
    var showCustomRangePicker by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Text(
            text = stringResource(Res.string.bottom_sheet_period_title),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(Spacing.md),
        )
        FixedPeriods.forEach { period ->
            ListItem(
                headlineContent = { Text(period.label()) },
                trailingContent = {
                    if (period == selected) {
                        Icon(Icons.Filled.Check, contentDescription = null)
                    }
                },
                modifier = Modifier.clickable {
                    onSelect(period)
                    onDismiss()
                },
            )
        }
        ListItem(
            headlineContent = { Text(stringResource(Res.string.period_custom)) },
            trailingContent = {
                if (selected is PeriodFilter.Custom) {
                    Icon(Icons.Filled.Check, contentDescription = null)
                }
            },
            modifier = Modifier.clickable { showCustomRangePicker = true },
        )
    }

    if (showCustomRangePicker) {
        CustomRangePickerDialog(
            onConfirm = { period ->
                onSelect(period)
                showCustomRangePicker = false
                onDismiss()
            },
            onDismiss = { showCustomRangePicker = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomRangePickerDialog(
    onConfirm: (PeriodFilter.Custom) -> Unit,
    onDismiss: () -> Unit,
) {
    val state = rememberDateRangePickerState()

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val startMillis = state.selectedStartDateMillis
                    val endMillis = state.selectedEndDateMillis
                    if (startMillis != null && endMillis != null) {
                        onConfirm(
                            PeriodFilter.Custom(
                                start = startMillis.toLocalDate(),
                                end = endMillis.toLocalDate(),
                            ),
                        )
                    }
                },
                enabled = state.selectedStartDateMillis != null && state.selectedEndDateMillis != null,
            ) {
                Text(stringResource(Res.string.action_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.action_cancel))
            }
        },
    ) {
        DateRangePicker(
            state = state,
            title = {
                Text(
                    text = stringResource(Res.string.period_custom_dialog_title),
                    modifier = Modifier.padding(start = Spacing.lg, end = Spacing.sm, top = Spacing.md),
                )
            },
            showModeToggle = false,
            modifier = Modifier
                .fillMaxWidth()
                .height(500.dp),
        )
    }
}

private fun Long.toLocalDate() = Instant.fromEpochMilliseconds(this).toLocalDateTime(TimeZone.UTC).date
