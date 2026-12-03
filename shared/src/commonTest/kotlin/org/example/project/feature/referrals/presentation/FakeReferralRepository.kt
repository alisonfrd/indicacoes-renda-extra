package org.example.project.feature.referrals.presentation

import org.example.project.feature.referrals.domain.Referral
import org.example.project.feature.referrals.domain.ReferralRepository

class FakeReferralRepository(
    private val results: MutableList<suspend () -> List<Referral>>,
) : ReferralRepository {

    constructor(result: suspend () -> List<Referral>) : this(mutableListOf(result))

    var callCount: Int = 0
        private set

    override suspend fun getReferrals(): List<Referral> {
        callCount++
        val result = if (results.size > 1) results.removeAt(0) else results.first()
        return result()
    }
}
