package org.example.project.feature.referrals.domain

data class ReferralSummary(
    val status: ReferralStatus,
    val count: Int,
    val total: Money,
)
