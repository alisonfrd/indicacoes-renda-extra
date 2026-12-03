package org.example.project.feature.referrals.domain

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

private val REFERENCE_CLOCK = Instant.parse("2026-03-12T15:00:00Z")

class ReferralFilteringTest {

    @Test
    fun `periodo mes atual mantem so itens do mes civil de referencia`() {
        val march = referral(id = "march", createdAt = "2026-03-10T12:00:00Z")
        val february = referral(id = "february", createdAt = "2026-02-10T12:00:00Z")

        val result = filterReferrals(
            referrals = listOf(march, february),
            filter = ReferralFilter(period = PeriodFilter.CURRENT_MONTH, status = null),
            now = REFERENCE_CLOCK,
            zone = SAO_PAULO,
        )

        assertEquals(listOf(march), result)
    }

    @Test
    fun `periodo mes anterior mantem so itens do mes civil anterior`() {
        val march = referral(id = "march", createdAt = "2026-03-10T12:00:00Z")
        val february = referral(id = "february", createdAt = "2026-02-10T12:00:00Z")

        val result = filterReferrals(
            referrals = listOf(march, february),
            filter = ReferralFilter(period = PeriodFilter.PREVIOUS_MONTH, status = null),
            now = REFERENCE_CLOCK,
            zone = SAO_PAULO,
        )

        assertEquals(listOf(february), result)
    }

    @Test
    fun `periodo todo o periodo mantem todos os itens`() {
        val march = referral(id = "march", createdAt = "2026-03-10T12:00:00Z")
        val january = referral(id = "january", createdAt = "2026-01-10T12:00:00Z")

        val result = filterReferrals(
            referrals = listOf(march, january),
            filter = ReferralFilter(period = PeriodFilter.ALL, status = null),
            now = REFERENCE_CLOCK,
            zone = SAO_PAULO,
        )

        assertEquals(listOf(march, january), result)
    }

    @Test
    fun `virada de ano mes anterior de janeiro e dezembro do ano passado`() {
        val referenceInJanuary = Instant.parse("2026-01-15T12:00:00Z")
        val december = referral(id = "december", createdAt = "2025-12-20T12:00:00Z")
        val january = referral(id = "january", createdAt = "2026-01-05T12:00:00Z")

        val result = filterReferrals(
            referrals = listOf(december, january),
            filter = ReferralFilter(period = PeriodFilter.PREVIOUS_MONTH, status = null),
            now = referenceInJanuary,
            zone = SAO_PAULO,
        )

        assertEquals(listOf(december), result)
    }

    @Test
    fun `filtro de status mantem so o status selecionado`() {
        val valid = referral(id = "valid", createdAt = "2026-03-10T12:00:00Z", status = ReferralStatus.VALID)
        val pending = referral(id = "pending", createdAt = "2026-03-10T12:00:00Z", status = ReferralStatus.PENDING)

        val result = filterReferrals(
            referrals = listOf(valid, pending),
            filter = ReferralFilter(period = PeriodFilter.ALL, status = ReferralStatus.VALID),
            now = REFERENCE_CLOCK,
            zone = SAO_PAULO,
        )

        assertEquals(listOf(valid), result)
    }

    @Test
    fun `status nulo nao filtra por status`() {
        val valid = referral(id = "valid", createdAt = "2026-03-10T12:00:00Z", status = ReferralStatus.VALID)
        val pending = referral(id = "pending", createdAt = "2026-03-10T12:00:00Z", status = ReferralStatus.PENDING)

        val result = filterReferrals(
            referrals = listOf(valid, pending),
            filter = ReferralFilter(period = PeriodFilter.ALL, status = null),
            now = REFERENCE_CLOCK,
            zone = SAO_PAULO,
        )

        assertEquals(listOf(valid, pending), result)
    }

    @Test
    fun `filterReferrals com lista vazia retorna lista vazia`() {
        val result = filterReferrals(
            referrals = emptyList(),
            filter = ReferralFilter(),
            now = REFERENCE_CLOCK,
            zone = SAO_PAULO,
        )

        assertEquals(emptyList(), result)
    }

    @Test
    fun `fronteira ind_004 pertence ao dia 12 03 no fuso de sao paulo`() {
        val ind004 = referral(id = "ind_004", createdAt = "2026-03-12T03:20:05Z")

        val groups = groupByLocalDay(listOf(ind004), SAO_PAULO)

        assertEquals(LocalDate(2026, 3, 12), groups.single().date)
    }

    @Test
    fun `fronteira ind_005 pertence ao dia 11 03 no fuso de sao paulo`() {
        val ind005 = referral(id = "ind_005", createdAt = "2026-03-12T01:40:12Z")

        val groups = groupByLocalDay(listOf(ind005), SAO_PAULO)

        assertEquals(LocalDate(2026, 3, 11), groups.single().date)
    }

    @Test
    fun `fronteira ind_019 pertence ao dia 28 02 no fuso de sao paulo`() {
        val ind019 = referral(id = "ind_019", createdAt = "2026-03-01T01:30:17Z")

        val groups = groupByLocalDay(listOf(ind019), SAO_PAULO)

        assertEquals(LocalDate(2026, 2, 28), groups.single().date)
    }

    @Test
    fun `groupByLocalDay ordena dias do mais recente ao mais antigo e itens do dia idem`() {
        val oldDayEarly = referral(id = "old_early", createdAt = "2026-03-10T10:00:00Z")
        val oldDayLate = referral(id = "old_late", createdAt = "2026-03-10T20:00:00Z")
        val newDay = referral(id = "new", createdAt = "2026-03-11T08:00:00Z")

        val groups = groupByLocalDay(listOf(oldDayEarly, oldDayLate, newDay), SAO_PAULO)

        assertEquals(
            listOf(
                LocalDate(2026, 3, 11) to listOf(newDay),
                LocalDate(2026, 3, 10) to listOf(oldDayLate, oldDayEarly),
            ),
            groups.map { it.date to it.referrals },
        )
    }

    @Test
    fun `groupByLocalDay com lista vazia retorna lista vazia`() {
        assertEquals(emptyList(), groupByLocalDay(emptyList(), SAO_PAULO))
    }

    @Test
    fun `summarizeReferrals sem filtro soma somente VALID`() {
        val valid1 = referral(id = "v1", createdAt = "2026-03-10T12:00:00Z", status = ReferralStatus.VALID, amountCents = 100)
        val valid2 = referral(id = "v2", createdAt = "2026-03-10T12:00:00Z", status = ReferralStatus.VALID, amountCents = 200)
        val pending = referral(id = "p1", createdAt = "2026-03-10T12:00:00Z", status = ReferralStatus.PENDING, amountCents = 50)
        val unknown = referral(id = "u1", createdAt = "2026-03-10T12:00:00Z", status = ReferralStatus.UNKNOWN, amountCents = 9999)

        val summary = summarizeReferrals(listOf(valid1, valid2, pending, unknown), statusFilter = null)

        assertEquals(ReferralSummary(ReferralStatus.VALID, count = 2, total = Money(300)), summary)
    }

    @Test
    fun `summarizeReferrals com filtro soma so o status filtrado e ignora UNKNOWN`() {
        val pending = referral(id = "p1", createdAt = "2026-03-10T12:00:00Z", status = ReferralStatus.PENDING, amountCents = 50)
        val unknown = referral(id = "u1", createdAt = "2026-03-10T12:00:00Z", status = ReferralStatus.UNKNOWN, amountCents = 9999)

        val summary = summarizeReferrals(listOf(pending, unknown), statusFilter = ReferralStatus.PENDING)

        assertEquals(ReferralSummary(ReferralStatus.PENDING, count = 1, total = Money(50)), summary)
    }

    @Test
    fun `summarizeReferrals com lista vazia retorna contagem zero e total zero`() {
        val summary = summarizeReferrals(emptyList(), statusFilter = null)

        assertEquals(ReferralSummary(ReferralStatus.VALID, count = 0, total = Money.ZERO), summary)
    }
}
