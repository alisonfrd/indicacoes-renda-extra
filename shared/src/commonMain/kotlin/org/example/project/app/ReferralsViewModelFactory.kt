package org.example.project.app

import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.datetime.TimeZone
import org.example.project.feature.referrals.data.createJsonReferralRepository
import org.example.project.feature.referrals.presentation.ReferralsViewModel
import kotlin.time.Clock
import kotlin.time.Instant

/**
 * Relógio fixo do app de demonstração: os dados de exemplo são de fevereiro/março de 2026
 * (regra 2 do 00-product.md). Um app real injetaria Clock.System aqui.
 */
private val DemoClock: Clock = object : Clock {
    override fun now(): Instant = Instant.parse("2026-03-12T15:00:00Z")
}

private val BusinessTimeZone: TimeZone = TimeZone.of("America/Sao_Paulo")

val ReferralsViewModelFactory = viewModelFactory {
    initializer {
        ReferralsViewModel(
            repository = createJsonReferralRepository(),
            clock = DemoClock,
            zone = BusinessTimeZone,
        )
    }
}
