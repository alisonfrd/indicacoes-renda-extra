package org.example.project.feature.referrals.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import java.util.TimeZone as JavaTimeZone

private val REFERENCE_CLOCK = Instant.parse("2026-03-12T15:00:00Z")

class ReferralFilteringSystemTimeZoneTest {

    @Test
    fun `resultado nao muda quando o fuso padrao da JVM muda`() {
        val referrals = listOf(
            referral(id = "ind_004", createdAt = "2026-03-12T03:20:05Z"),
            referral(id = "ind_005", createdAt = "2026-03-12T01:40:12Z"),
        )
        val filter = ReferralFilter(period = PeriodFilter.CURRENT_MONTH, status = null)

        val originalDefault = JavaTimeZone.getDefault()
        try {
            JavaTimeZone.setDefault(JavaTimeZone.getTimeZone("America/Sao_Paulo"))
            val resultWithSaoPauloDefault = filterReferrals(referrals, filter, REFERENCE_CLOCK, SAO_PAULO)
            val groupsWithSaoPauloDefault = groupByLocalDay(referrals, SAO_PAULO)

            JavaTimeZone.setDefault(JavaTimeZone.getTimeZone("UTC"))
            val resultWithUtcDefault = filterReferrals(referrals, filter, REFERENCE_CLOCK, SAO_PAULO)
            val groupsWithUtcDefault = groupByLocalDay(referrals, SAO_PAULO)

            JavaTimeZone.setDefault(JavaTimeZone.getTimeZone("Asia/Tokyo"))
            val resultWithTokyoDefault = filterReferrals(referrals, filter, REFERENCE_CLOCK, SAO_PAULO)
            val groupsWithTokyoDefault = groupByLocalDay(referrals, SAO_PAULO)

            assertEquals(resultWithSaoPauloDefault, resultWithUtcDefault)
            assertEquals(resultWithSaoPauloDefault, resultWithTokyoDefault)
            assertEquals(groupsWithSaoPauloDefault, groupsWithUtcDefault)
            assertEquals(groupsWithSaoPauloDefault, groupsWithTokyoDefault)
        } finally {
            JavaTimeZone.setDefault(originalDefault)
        }
    }
}
