package org.example.project.feature.referrals.domain

data class ReferralFilter(
    val period: PeriodFilter = PeriodFilter.CurrentMonth,
    val status: ReferralStatus? = null,
)
