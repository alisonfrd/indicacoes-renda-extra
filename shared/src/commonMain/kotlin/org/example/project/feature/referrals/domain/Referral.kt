package org.example.project.feature.referrals.domain

import kotlin.time.Instant

data class Referral(
    val id: String,
    val name: String,
    val product: String,
    val channel: Channel,
    val paymentMethod: PaymentMethod,
    val amount: Money,
    val status: ReferralStatus,
    val createdAt: Instant,
)
