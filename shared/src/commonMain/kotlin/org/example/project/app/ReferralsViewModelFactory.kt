package org.example.project.app

import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.datetime.TimeZone
import org.example.project.feature.referrals.data.createJsonReferralRepository
import org.example.project.feature.referrals.presentation.ReferralsViewModel
import kotlin.time.Clock

private val BusinessTimeZone: TimeZone = TimeZone.of("America/Sao_Paulo")

val ReferralsViewModelFactory = viewModelFactory {
    initializer {
        ReferralsViewModel(
            repository = createJsonReferralRepository(),
            clock = Clock.System,
            zone = BusinessTimeZone,
        )
    }
}
