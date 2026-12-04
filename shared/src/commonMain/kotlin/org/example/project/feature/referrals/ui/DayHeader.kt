package org.example.project.feature.referrals.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import indicacoes_kmp.shared.generated.resources.Res
import indicacoes_kmp.shared.generated.resources.day_header_today
import kotlinx.datetime.LocalDate
import org.example.project.designsystem.Spacing
import org.jetbrains.compose.resources.stringResource

@Composable
fun DayHeader(date: LocalDate, today: LocalDate, modifier: Modifier = Modifier) {
    val dateFormatter = rememberDateFormatter()
    val formattedDate = dateFormatter.formatFullDate(date)
    val text = if (date == today) {
        stringResource(Res.string.day_header_today, formattedDate)
    } else {
        formattedDate
    }

    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        letterSpacing = 0.5.sp,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm),
    )
}
