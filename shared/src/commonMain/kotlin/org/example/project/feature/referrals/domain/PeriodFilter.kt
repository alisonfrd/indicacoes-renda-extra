package org.example.project.feature.referrals.domain

import kotlinx.datetime.LocalDate

sealed interface PeriodFilter {
    data object CurrentMonth : PeriodFilter
    data object PreviousMonth : PeriodFilter
    data object All : PeriodFilter
    data class Custom(val start: LocalDate, val end: LocalDate) : PeriodFilter
}
