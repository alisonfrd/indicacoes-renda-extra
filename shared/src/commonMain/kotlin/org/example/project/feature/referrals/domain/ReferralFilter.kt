package org.example.project.feature.referrals.domain

data class ReferralFilter(
    val period: PeriodFilter = PeriodFilter.All,
    val status: ReferralStatus? = null,
)
