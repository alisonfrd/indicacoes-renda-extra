package org.example.project.feature.referrals.domain

data class ReferralFilter(
    val period: PeriodFilter = PeriodFilter.CURRENT_MONTH,
    val status: ReferralStatus? = null,
)
