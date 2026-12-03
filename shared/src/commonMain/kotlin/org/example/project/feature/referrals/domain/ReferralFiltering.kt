package org.example.project.feature.referrals.domain

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

fun filterReferrals(
    referrals: List<Referral>,
    filter: ReferralFilter,
    now: Instant,
    zone: TimeZone,
): List<Referral> {
    val targetYearMonth = targetYearMonth(now, zone, filter.period)
    return referrals
        .filter { targetYearMonth == null || it.yearMonth(zone) == targetYearMonth }
        .filter { filter.status == null || it.status == filter.status }
}

fun groupByLocalDay(referrals: List<Referral>, zone: TimeZone): List<ReferralDayGroup> {
    return referrals
        .sortedByDescending { it.createdAt }
        .groupBy { it.localDate(zone) }
        .map { (date, items) -> ReferralDayGroup(date, items) }
}

fun summarizeReferrals(referrals: List<Referral>, statusFilter: ReferralStatus?): ReferralSummary {
    val targetStatus = statusFilter ?: ReferralStatus.VALID
    val matching = referrals.filter { it.status == targetStatus }
    return ReferralSummary(
        status = targetStatus,
        count = matching.size,
        total = matching.map { it.amount }.sum(),
    )
}

private fun targetYearMonth(now: Instant, zone: TimeZone, period: PeriodFilter): Pair<Int, Int>? {
    val currentYearMonth = now.yearMonth(zone)
    return when (period) {
        PeriodFilter.ALL -> null
        PeriodFilter.CURRENT_MONTH -> currentYearMonth
        PeriodFilter.PREVIOUS_MONTH -> {
            val (year, month) = currentYearMonth
            if (month == 1) (year - 1) to 12 else year to (month - 1)
        }
    }
}

private fun Instant.yearMonth(zone: TimeZone): Pair<Int, Int> {
    val date = localDate(zone)
    return date.year to date.month.number
}

private fun Instant.localDate(zone: TimeZone): LocalDate = toLocalDateTime(zone).date

private fun Referral.yearMonth(zone: TimeZone): Pair<Int, Int> = createdAt.yearMonth(zone)

private fun Referral.localDate(zone: TimeZone): LocalDate = createdAt.localDate(zone)
