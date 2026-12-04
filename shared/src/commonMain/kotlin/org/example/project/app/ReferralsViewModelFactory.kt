package org.example.project.app

import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.datetime.TimeZone
import org.example.project.feature.referrals.data.DelayedReferralRepository
import org.example.project.feature.referrals.data.createJsonReferralRepository
import org.example.project.feature.referrals.presentation.ReferralsViewModel
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds

private val BusinessTimeZone: TimeZone = TimeZone.of("America/Sao_Paulo")

/** Latência simulada; ver [DelayedReferralRepository]. Remover quando houver back-end. */
private val MockLatency = 600.milliseconds

val ReferralsViewModelFactory = viewModelFactory {
    initializer {
        ReferralsViewModel(
            repository = DelayedReferralRepository(createJsonReferralRepository(), MockLatency),
            clock = Clock.System,
            zone = BusinessTimeZone,
        )
    }
}
