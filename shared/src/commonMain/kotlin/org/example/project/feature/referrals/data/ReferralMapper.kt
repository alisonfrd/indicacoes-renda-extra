package org.example.project.feature.referrals.data

import org.example.project.feature.referrals.domain.Channel
import org.example.project.feature.referrals.domain.Money
import org.example.project.feature.referrals.domain.PaymentMethod
import org.example.project.feature.referrals.domain.Referral
import org.example.project.feature.referrals.domain.ReferralStatus
import kotlin.math.roundToLong
import kotlin.time.Instant

internal fun ReferralDto.toDomain(): Referral = Referral(
    id = id,
    name = name,
    product = product,
    channel = Channel.entries.firstOrNull { it.name == channel } ?: Channel.UNKNOWN,
    paymentMethod = PaymentMethod.entries.firstOrNull { it.name == paymentMethod } ?: PaymentMethod.UNKNOWN,
    amount = Money((amount * 100).roundToLong()),
    status = ReferralStatus.entries.firstOrNull { it.name == status } ?: ReferralStatus.UNKNOWN,
    createdAt = Instant.parse(createdAt),
)
