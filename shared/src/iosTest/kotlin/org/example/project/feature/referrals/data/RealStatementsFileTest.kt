package org.example.project.feature.referrals.data

import indicacoes_kmp.shared.generated.resources.Res
import kotlinx.coroutines.test.runTest
import org.example.project.feature.referrals.domain.Money
import org.example.project.feature.referrals.domain.PeriodFilter
import org.example.project.feature.referrals.domain.ReferralFilter
import org.example.project.feature.referrals.domain.ReferralStatus
import org.example.project.feature.referrals.domain.ReferralSummary
import org.example.project.feature.referrals.domain.SAO_PAULO
import org.example.project.feature.referrals.domain.filterReferrals
import org.example.project.feature.referrals.domain.summarizeReferrals
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

private val REFERENCE_CLOCK = Instant.parse("2026-03-12T15:00:00Z")

private data class Expectation(
    val period: PeriodFilter,
    val totalItems: Int,
    val perStatus: Map<ReferralStatus, ReferralSummary>,
)

class RealStatementsFileTest {

    @Test
    fun `arquivo real carrega 40 registros e bate com a tabela de conferencia`() = runTest {
        val repository = JsonReferralRepository { Res.readBytes("files/statements.json").decodeToString() }
        val referrals = repository.getReferrals()

        assertEquals(40, referrals.size)

        val expectations = listOf(
            Expectation(
                period = PeriodFilter.CURRENT_MONTH,
                totalItems = 18,
                perStatus = mapOf(
                    ReferralStatus.VALID to ReferralSummary(ReferralStatus.VALID, 4, Money(366000)),
                    ReferralStatus.PENDING to ReferralSummary(ReferralStatus.PENDING, 4, Money(124000)),
                    ReferralStatus.IN_REVIEW to ReferralSummary(ReferralStatus.IN_REVIEW, 3, Money(93000)),
                    ReferralStatus.REVERSED to ReferralSummary(ReferralStatus.REVERSED, 4, Money(124000)),
                    ReferralStatus.INVALID to ReferralSummary(ReferralStatus.INVALID, 3, Money(93000)),
                ),
            ),
            Expectation(
                period = PeriodFilter.PREVIOUS_MONTH,
                totalItems = 22,
                perStatus = mapOf(
                    ReferralStatus.VALID to ReferralSummary(ReferralStatus.VALID, 11, Money(341000)),
                    ReferralStatus.PENDING to ReferralSummary(ReferralStatus.PENDING, 3, Money(93000)),
                    ReferralStatus.IN_REVIEW to ReferralSummary(ReferralStatus.IN_REVIEW, 3, Money(93000)),
                    ReferralStatus.REVERSED to ReferralSummary(ReferralStatus.REVERSED, 3, Money(146000)),
                    ReferralStatus.INVALID to ReferralSummary(ReferralStatus.INVALID, 2, Money(251000)),
                ),
            ),
            Expectation(
                period = PeriodFilter.ALL,
                totalItems = 40,
                perStatus = mapOf(
                    ReferralStatus.VALID to ReferralSummary(ReferralStatus.VALID, 15, Money(707000)),
                    ReferralStatus.PENDING to ReferralSummary(ReferralStatus.PENDING, 7, Money(217000)),
                    ReferralStatus.IN_REVIEW to ReferralSummary(ReferralStatus.IN_REVIEW, 6, Money(186000)),
                    ReferralStatus.REVERSED to ReferralSummary(ReferralStatus.REVERSED, 7, Money(270000)),
                    ReferralStatus.INVALID to ReferralSummary(ReferralStatus.INVALID, 5, Money(344000)),
                ),
            ),
        )

        for (expectation in expectations) {
            val periodItems = filterReferrals(
                referrals = referrals,
                filter = ReferralFilter(period = expectation.period, status = null),
                now = REFERENCE_CLOCK,
                zone = SAO_PAULO,
            )

            assertEquals(expectation.totalItems, periodItems.size, "itens de ${expectation.period}")

            for ((status, expectedSummary) in expectation.perStatus) {
                assertEquals(
                    expectedSummary,
                    summarizeReferrals(periodItems, status),
                    "resumo de $status em ${expectation.period}",
                )
            }
        }
    }
}
