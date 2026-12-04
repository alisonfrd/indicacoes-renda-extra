package org.example.project.feature.referrals.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import kotlinx.datetime.LocalDate
import org.example.project.designsystem.ReferralsTheme
import org.example.project.feature.referrals.domain.Channel
import org.example.project.feature.referrals.domain.Money
import org.example.project.feature.referrals.domain.PaymentMethod
import org.example.project.feature.referrals.domain.Referral
import org.example.project.feature.referrals.domain.ReferralDayGroup
import org.example.project.feature.referrals.domain.ReferralFilter
import org.example.project.feature.referrals.domain.ReferralStatus
import org.example.project.feature.referrals.domain.ReferralSummary
import org.example.project.feature.referrals.presentation.ReferralsUiState
import kotlin.time.Instant

private val PreviewToday = LocalDate(2026, 3, 12)

private fun previewReferral(
    id: String,
    name: String,
    status: ReferralStatus,
    channel: Channel = Channel.REFERRAL_LINK,
    paymentMethod: PaymentMethod = PaymentMethod.BOLETO,
): Referral = Referral(
    id = id,
    name = name,
    product = "T3 Ton Max",
    channel = channel,
    paymentMethod = paymentMethod,
    amount = Money(31000),
    status = status,
    createdAt = Instant.parse("2026-03-12T14:42:10Z"),
)

private val PreviewContentState = ReferralsUiState.Content(
    filter = ReferralFilter(),
    summary = ReferralSummary(ReferralStatus.VALID, count = 4, total = Money(366000)),
    dayGroups = listOf(
        ReferralDayGroup(
            date = PreviewToday,
            referrals = listOf(
                previewReferral("1", "Gabrielle V", ReferralStatus.VALID, paymentMethod = PaymentMethod.BOLETO),
                previewReferral("2", "Joca C", ReferralStatus.PENDING, paymentMethod = PaymentMethod.CARD),
                previewReferral("3", "Uira S", ReferralStatus.IN_REVIEW, channel = Channel.READY_DELIVERY, paymentMethod = PaymentMethod.CARD),
            ),
        ),
    ),
    valuesHidden = false,
    canClearFilters = false,
    today = PreviewToday,
)

private val PreviewNoResultsState = PreviewContentState.copy(
    filter = ReferralFilter(status = ReferralStatus.INVALID),
    dayGroups = emptyList(),
    canClearFilters = true,
)

@Preview
@Composable
private fun ReferralsScreenLoadingPreview() {
    ReferralsTheme {
        ReferralsScreen(
            state = ReferralsUiState.Loading,
            onSelectPeriod = {},
            onSelectStatus = {},
            onClearFilters = {},
            onToggleValuesHidden = {},
            onRetry = {},
            onItemClick = {},
        )
    }
}

@Preview
@Composable
private fun ReferralsScreenErrorPreview() {
    ReferralsTheme {
        ReferralsScreen(
            state = ReferralsUiState.Error,
            onSelectPeriod = {},
            onSelectStatus = {},
            onClearFilters = {},
            onToggleValuesHidden = {},
            onRetry = {},
            onItemClick = {},
        )
    }
}

@Preview
@Composable
private fun ReferralsScreenEmptyPreview() {
    ReferralsTheme {
        ReferralsScreen(
            state = ReferralsUiState.Empty,
            onSelectPeriod = {},
            onSelectStatus = {},
            onClearFilters = {},
            onToggleValuesHidden = {},
            onRetry = {},
            onItemClick = {},
        )
    }
}

@Preview
@Composable
private fun ReferralsScreenContentPreview() {
    ReferralsTheme {
        ReferralsScreen(
            state = PreviewContentState,
            onSelectPeriod = {},
            onSelectStatus = {},
            onClearFilters = {},
            onToggleValuesHidden = {},
            onRetry = {},
            onItemClick = {},
        )
    }
}

@Preview
@Composable
private fun ReferralsScreenNoResultsPreview() {
    ReferralsTheme {
        ReferralsScreen(
            state = PreviewNoResultsState,
            onSelectPeriod = {},
            onSelectStatus = {},
            onClearFilters = {},
            onToggleValuesHidden = {},
            onRetry = {},
            onItemClick = {},
        )
    }
}
