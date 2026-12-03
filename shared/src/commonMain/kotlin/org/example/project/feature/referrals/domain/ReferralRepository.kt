package org.example.project.feature.referrals.domain

interface ReferralRepository {
    suspend fun getReferrals(): List<Referral>
}
