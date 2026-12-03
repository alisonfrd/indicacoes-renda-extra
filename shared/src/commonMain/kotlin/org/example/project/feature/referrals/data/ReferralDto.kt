package org.example.project.feature.referrals.data

import kotlinx.serialization.Serializable

@Serializable
internal data class ReferralDto(
    val id: String,
    val name: String,
    val product: String,
    val channel: String,
    val paymentMethod: String,
    val amount: Double,
    val status: String,
    val createdAt: String,
)
