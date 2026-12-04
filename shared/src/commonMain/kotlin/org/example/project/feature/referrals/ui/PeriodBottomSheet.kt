package org.example.project.feature.referrals.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DateRangePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.layout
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
import kotlin.math.roundToInt
import kotlin.time.Instant

private val FixedPeriods = listOf(
    PeriodFilter.All,
    PeriodFilter.CurrentMonth,
    PeriodFilter.PreviousMonth,
)

/**
 * [DateRangePicker] hard-codes an internal minimum width of 360dp, which on many common Android
 * screens (e.g. 360dp-wide devices) equals the full screen width, leaving no room for outer
 * padding. Scaling the whole picker down and reflowing it to its scaled footprint carves out a
 * visible margin against the dialog's edges without fighting that minimum.
 */
private const val CalendarScale = 0.92f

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
        Column(
            modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            FixedPeriods.forEach { period ->
                FilterOptionRow(
                    icon = Icons.Filled.CalendarMonth,
                    label = period.label(),
                    selected = period == selected,
                    onClick = {
                        onSelect(period)
                        onDismiss()
                    },
                )
            }
            FilterOptionRow(
                icon = Icons.Filled.EditCalendar,
                label = stringResource(Res.string.period_custom),
                selected = selected is PeriodFilter.Custom,
                onClick = { showCustomRangePicker = true },
            )
        }
        Spacer(Modifier.height(Spacing.sm))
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
            headline = {
                CompositionLocalProvider(LocalTextStyle provides MaterialTheme.typography.titleMedium) {
                    DateRangePickerDefaults.DateRangePickerHeadline(
                        selectedStartDateMillis = state.selectedStartDateMillis,
                        selectedEndDateMillis = state.selectedEndDateMillis,
                        displayMode = state.displayMode,
                        dateFormatter = remember { DatePickerDefaults.dateFormatter() },
                        modifier = Modifier.padding(start = Spacing.lg, end = Spacing.sm, bottom = Spacing.sm),
                    )
                }
            },
            showModeToggle = false,
            modifier = Modifier
                .scaledToFit(CalendarScale)
                .fillMaxWidth()
                .height(500.dp),
        )
    }
}

/**
 * Measures the content at its natural size, then reports a footprint scaled down by [scale] and
 * draws the content shrunk to fit it, so siblings/parents see the smaller size instead of leaving
 * dead space around a visually-scaled child.
 */
private fun Modifier.scaledToFit(scale: Float): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val scaledWidth = (placeable.width * scale).roundToInt()
    val scaledHeight = (placeable.height * scale).roundToInt()
    layout(scaledWidth, scaledHeight) {
        placeable.placeWithLayer(0, 0) {
            scaleX = scale
            scaleY = scale
            transformOrigin = TransformOrigin(0f, 0f)
        }
    }
}

private fun Long.toLocalDate() = Instant.fromEpochMilliseconds(this).toLocalDateTime(TimeZone.UTC).date
