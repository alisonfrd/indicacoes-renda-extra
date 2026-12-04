package org.example.project.feature.referrals.data

import kotlinx.coroutines.delay
import org.example.project.feature.referrals.domain.Referral
import org.example.project.feature.referrals.domain.ReferralRepository
import kotlin.time.Duration

/**
 * Atraso artificial antes de delegar a carga. Como a fonte é um JSON local, a leitura é
 * instantânea e os estados de carregando/atualizando passariam despercebidos. É um mock de
 * latência de rede: quando houver back-end, basta parar de envolver o repositório em `app/`.
 */
class DelayedReferralRepository(
    private val delegate: ReferralRepository,
    private val latency: Duration,
) : ReferralRepository {

    override suspend fun getReferrals(): List<Referral> {
        delay(latency)
        return delegate.getReferrals()
    }
}
