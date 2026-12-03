package org.example.project.feature.referrals.domain

import kotlin.time.Instant

val SAO_PAULO: kotlinx.datetime.TimeZone = kotlinx.datetime.TimeZone.of("America/Sao_Paulo")

fun referral(
    id: String = "ind_test",
    createdAt: String,
    status: ReferralStatus = ReferralStatus.VALID,
    amountCents: Long = 31000,
    channel: Channel = Channel.REFERRAL_LINK,
    paymentMethod: PaymentMethod = PaymentMethod.BOLETO,
): Referral = Referral(
    id = id,
    name = "Fulano",
    product = "T3 Ton Max",
    channel = channel,
    paymentMethod = paymentMethod,
    amount = Money(amountCents),
    status = status,
    createdAt = Instant.parse(createdAt),
)
