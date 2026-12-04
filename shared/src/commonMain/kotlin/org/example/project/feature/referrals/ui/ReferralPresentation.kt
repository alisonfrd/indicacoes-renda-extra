package org.example.project.feature.referrals.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import indicacoes_kmp.shared.generated.resources.Res
import indicacoes_kmp.shared.generated.resources.channel_ready_delivery
import indicacoes_kmp.shared.generated.resources.channel_referral_link
import indicacoes_kmp.shared.generated.resources.channel_ton_in_hand
import indicacoes_kmp.shared.generated.resources.channel_unknown
import indicacoes_kmp.shared.generated.resources.payment_method_boleto
import indicacoes_kmp.shared.generated.resources.payment_method_card
import indicacoes_kmp.shared.generated.resources.payment_method_unknown
import indicacoes_kmp.shared.generated.resources.period_all
import indicacoes_kmp.shared.generated.resources.period_current_month
import indicacoes_kmp.shared.generated.resources.period_custom_range_format
import indicacoes_kmp.shared.generated.resources.period_previous_month
import indicacoes_kmp.shared.generated.resources.status_in_review
import indicacoes_kmp.shared.generated.resources.status_invalid
import indicacoes_kmp.shared.generated.resources.status_pending
import indicacoes_kmp.shared.generated.resources.status_phrase_in_review
import indicacoes_kmp.shared.generated.resources.status_phrase_invalid
import indicacoes_kmp.shared.generated.resources.status_phrase_pending
import indicacoes_kmp.shared.generated.resources.status_phrase_reversed
import indicacoes_kmp.shared.generated.resources.status_phrase_unknown
import indicacoes_kmp.shared.generated.resources.status_phrase_valid
import indicacoes_kmp.shared.generated.resources.status_reversed
import indicacoes_kmp.shared.generated.resources.status_unknown
import indicacoes_kmp.shared.generated.resources.status_valid
import indicacoes_kmp.shared.generated.resources.summary_label_in_review_count
import indicacoes_kmp.shared.generated.resources.summary_label_in_review_value
import indicacoes_kmp.shared.generated.resources.summary_label_invalid_count
import indicacoes_kmp.shared.generated.resources.summary_label_invalid_value
import indicacoes_kmp.shared.generated.resources.summary_label_pending_count
import indicacoes_kmp.shared.generated.resources.summary_label_pending_value
import indicacoes_kmp.shared.generated.resources.summary_label_reversed_count
import indicacoes_kmp.shared.generated.resources.summary_label_reversed_value
import indicacoes_kmp.shared.generated.resources.summary_label_valid_count
import indicacoes_kmp.shared.generated.resources.summary_label_valid_value
import org.example.project.designsystem.ReferralsColors
import org.example.project.feature.referrals.domain.Channel
import org.example.project.feature.referrals.domain.PaymentMethod
import org.example.project.feature.referrals.domain.PeriodFilter
import org.example.project.feature.referrals.domain.ReferralStatus
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

data class StatusColors(val container: Color, val content: Color)

@Composable
fun ReferralStatus.label(): String = when (this) {
    ReferralStatus.VALID -> stringResource(Res.string.status_valid)
    ReferralStatus.PENDING -> stringResource(Res.string.status_pending)
    ReferralStatus.IN_REVIEW -> stringResource(Res.string.status_in_review)
    ReferralStatus.REVERSED -> stringResource(Res.string.status_reversed)
    ReferralStatus.INVALID -> stringResource(Res.string.status_invalid)
    ReferralStatus.UNKNOWN -> stringResource(Res.string.status_unknown)
}

fun ReferralStatus.icon(): ImageVector = when (this) {
    ReferralStatus.VALID -> Icons.Filled.CheckCircle
    ReferralStatus.PENDING -> Icons.Filled.Schedule
    ReferralStatus.IN_REVIEW -> Icons.Filled.Search
    ReferralStatus.REVERSED -> Icons.AutoMirrored.Filled.Undo
    ReferralStatus.INVALID -> Icons.Filled.Cancel
    ReferralStatus.UNKNOWN -> Icons.AutoMirrored.Filled.HelpOutline
}

fun ReferralStatus.colors(): StatusColors = when (this) {
    ReferralStatus.VALID -> StatusColors(ReferralsColors.validContainer, ReferralsColors.validContent)
    ReferralStatus.PENDING -> StatusColors(ReferralsColors.pendingContainer, ReferralsColors.pendingContent)
    ReferralStatus.IN_REVIEW -> StatusColors(ReferralsColors.inReviewContainer, ReferralsColors.inReviewContent)
    ReferralStatus.REVERSED, ReferralStatus.INVALID ->
        StatusColors(ReferralsColors.negativeContainer, ReferralsColors.negativeContent)
    ReferralStatus.UNKNOWN -> StatusColors(ReferralsColors.pendingContainer, ReferralsColors.pendingContent)
}

@Composable
fun Channel.label(): String = when (this) {
    Channel.REFERRAL_LINK -> stringResource(Res.string.channel_referral_link)
    Channel.READY_DELIVERY -> stringResource(Res.string.channel_ready_delivery)
    Channel.TON_IN_HAND -> stringResource(Res.string.channel_ton_in_hand)
    Channel.UNKNOWN -> stringResource(Res.string.channel_unknown)
}

@Composable
fun PaymentMethod.label(): String = when (this) {
    PaymentMethod.BOLETO -> stringResource(Res.string.payment_method_boleto)
    PaymentMethod.CARD -> stringResource(Res.string.payment_method_card)
    PaymentMethod.UNKNOWN -> stringResource(Res.string.payment_method_unknown)
}

fun PaymentMethod.icon(): ImageVector = when (this) {
    PaymentMethod.BOLETO -> Icons.Filled.Receipt
    PaymentMethod.CARD -> Icons.Filled.CreditCard
    PaymentMethod.UNKNOWN -> Icons.AutoMirrored.Filled.HelpOutline
}

@Composable
fun PeriodFilter.label(): String = when (this) {
    is PeriodFilter.CurrentMonth -> stringResource(Res.string.period_current_month)
    is PeriodFilter.PreviousMonth -> stringResource(Res.string.period_previous_month)
    is PeriodFilter.All -> stringResource(Res.string.period_all)
    is PeriodFilter.Custom -> stringResource(
        Res.string.period_custom_range_format,
        formatShortDate(start),
        formatShortDate(end),
    )
}

private fun formatShortDate(date: LocalDate): String =
    "${date.day.toString().padStart(2, '0')}/${date.month.number.toString().padStart(2, '0')}"

@Composable
fun ReferralStatus.phrase(): String = when (this) {
    ReferralStatus.VALID -> stringResource(Res.string.status_phrase_valid)
    ReferralStatus.PENDING -> stringResource(Res.string.status_phrase_pending)
    ReferralStatus.IN_REVIEW -> stringResource(Res.string.status_phrase_in_review)
    ReferralStatus.REVERSED -> stringResource(Res.string.status_phrase_reversed)
    ReferralStatus.INVALID -> stringResource(Res.string.status_phrase_invalid)
    ReferralStatus.UNKNOWN -> stringResource(Res.string.status_phrase_unknown)
}

fun ReferralStatus.summaryLabels(): Pair<StringResource, StringResource> = when (this) {
    ReferralStatus.PENDING -> Res.string.summary_label_pending_count to Res.string.summary_label_pending_value
    ReferralStatus.IN_REVIEW -> Res.string.summary_label_in_review_count to Res.string.summary_label_in_review_value
    ReferralStatus.REVERSED -> Res.string.summary_label_reversed_count to Res.string.summary_label_reversed_value
    ReferralStatus.INVALID -> Res.string.summary_label_invalid_count to Res.string.summary_label_invalid_value
    ReferralStatus.VALID, ReferralStatus.UNKNOWN ->
        Res.string.summary_label_valid_count to Res.string.summary_label_valid_value
}
