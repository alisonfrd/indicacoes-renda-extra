package org.example.project.feature.referrals.domain

import kotlinx.datetime.LocalDate

data class ReferralDayGroup(
    val date: LocalDate,
    val referrals: List<Referral>,
)
