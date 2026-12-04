package org.example.project.feature.referrals.domain

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

fun filterReferrals(
    referrals: List<Referral>,
    filter: ReferralFilter,
    now: Instant,
    zone: TimeZone,
): List<Referral> {
    val range = periodRange(now, zone, filter.period)
    return referrals
        .filter { range == null || it.localDate(zone) in range }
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

private fun periodRange(now: Instant, zone: TimeZone, period: PeriodFilter): ClosedRange<LocalDate>? {
    val currentYearMonth = now.yearMonth(zone)
    return when (period) {
        is PeriodFilter.All -> null
        is PeriodFilter.CurrentMonth -> monthRange(currentYearMonth)
        is PeriodFilter.PreviousMonth -> {
            val (year, month) = currentYearMonth
            monthRange(if (month == 1) (year - 1) to 12 else year to (month - 1))
        }
        is PeriodFilter.Custom -> period.start..period.end
    }
}

private fun monthRange(yearMonth: Pair<Int, Int>): ClosedRange<LocalDate> {
    val (year, month) = yearMonth
    val start = LocalDate(year, month, 1)
    val end = if (month == 12) LocalDate(year + 1, 1, 1) else LocalDate(year, month + 1, 1)
    return start..end.minus(DatePeriod(days = 1))
}

private fun Instant.yearMonth(zone: TimeZone): Pair<Int, Int> {
    val date = localDate(zone)
    return date.year to date.month.number
}

private fun Instant.localDate(zone: TimeZone): LocalDate = toLocalDateTime(zone).date

private fun Referral.localDate(zone: TimeZone): LocalDate = createdAt.localDate(zone)
