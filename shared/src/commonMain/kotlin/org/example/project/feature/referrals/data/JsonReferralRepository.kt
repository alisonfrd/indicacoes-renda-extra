package org.example.project.feature.referrals.data

import kotlinx.coroutines.CancellationException
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.example.project.feature.referrals.domain.Referral
import org.example.project.feature.referrals.domain.ReferralLoadException
import org.example.project.feature.referrals.domain.ReferralRepository

class JsonReferralRepository(
    private val readJson: suspend () -> String,
) : ReferralRepository {

    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun getReferrals(): List<Referral> {
        try {
            val dtos = json.decodeFromString<List<ReferralDto>>(readJson())
            return dtos.map { it.toDomain() }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw ReferralLoadException("Falha ao carregar indicações", e)
        }
    }
}
