package org.example.project.feature.referrals.domain

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

private val REFERENCE_CLOCK = Instant.parse("2026-03-12T15:00:00Z")

class ReferralFilteringTest {

    @Test
    fun `periodo_mes_atual_mantem_so_itens_do_mes_civil_de_referencia`() {
        val march = referral(id = "march", createdAt = "2026-03-10T12:00:00Z")
        val february = referral(id = "february", createdAt = "2026-02-10T12:00:00Z")

        val result = filterReferrals(
            referrals = listOf(march, february),
            filter = ReferralFilter(period = PeriodFilter.CurrentMonth, status = null),
            now = REFERENCE_CLOCK,
            zone = SAO_PAULO,
        )

        assertEquals(listOf(march), result)
    }

    @Test
    fun `periodo_mes_anterior_mantem_so_itens_do_mes_civil_anterior`() {
        val march = referral(id = "march", createdAt = "2026-03-10T12:00:00Z")
        val february = referral(id = "february", createdAt = "2026-02-10T12:00:00Z")

        val result = filterReferrals(
            referrals = listOf(march, february),
            filter = ReferralFilter(period = PeriodFilter.PreviousMonth, status = null),
            now = REFERENCE_CLOCK,
            zone = SAO_PAULO,
        )

        assertEquals(listOf(february), result)
    }

    @Test
    fun `periodo_todo_o_periodo_mantem_todos_os_itens`() {
        val march = referral(id = "march", createdAt = "2026-03-10T12:00:00Z")
        val january = referral(id = "january", createdAt = "2026-01-10T12:00:00Z")

        val result = filterReferrals(
            referrals = listOf(march, january),
            filter = ReferralFilter(period = PeriodFilter.All, status = null),
            now = REFERENCE_CLOCK,
            zone = SAO_PAULO,
        )

        assertEquals(listOf(march, january), result)
    }

    @Test
    fun `virada_de_ano_mes_anterior_de_janeiro_e_dezembro_do_ano_passado`() {
        val referenceInJanuary = Instant.parse("2026-01-15T12:00:00Z")
        val december = referral(id = "december", createdAt = "2025-12-20T12:00:00Z")
        val january = referral(id = "january", createdAt = "2026-01-05T12:00:00Z")

        val result = filterReferrals(
            referrals = listOf(december, january),
            filter = ReferralFilter(period = PeriodFilter.PreviousMonth, status = null),
            now = referenceInJanuary,
            zone = SAO_PAULO,
        )

        assertEquals(listOf(december), result)
    }

    @Test
    fun `periodo_personalizado_mantem_so_itens_dentro_do_intervalo_inclusivo`() {
        val beforeRange = referral(id = "before", createdAt = "2026-03-04T12:00:00Z")
        val rangeStart = referral(id = "start", createdAt = "2026-03-05T12:00:00Z")
        val rangeEnd = referral(id = "end", createdAt = "2026-03-10T12:00:00Z")
        val afterRange = referral(id = "after", createdAt = "2026-03-11T12:00:00Z")

        val result = filterReferrals(
            referrals = listOf(beforeRange, rangeStart, rangeEnd, afterRange),
            filter = ReferralFilter(
                period = PeriodFilter.Custom(start = LocalDate(2026, 3, 5), end = LocalDate(2026, 3, 10)),
                status = null,
            ),
            now = REFERENCE_CLOCK,
            zone = SAO_PAULO,
        )

        assertEquals(listOf(rangeStart, rangeEnd), result)
    }

    @Test
    fun `filtro_de_status_mantem_so_o_status_selecionado`() {
        val valid = referral(id = "valid", createdAt = "2026-03-10T12:00:00Z", status = ReferralStatus.VALID)
        val pending = referral(id = "pending", createdAt = "2026-03-10T12:00:00Z", status = ReferralStatus.PENDING)

        val result = filterReferrals(
            referrals = listOf(valid, pending),
            filter = ReferralFilter(period = PeriodFilter.All, status = ReferralStatus.VALID),
            now = REFERENCE_CLOCK,
            zone = SAO_PAULO,
        )

        assertEquals(listOf(valid), result)
    }

    @Test
    fun `status_nulo_nao_filtra_por_status`() {
        val valid = referral(id = "valid", createdAt = "2026-03-10T12:00:00Z", status = ReferralStatus.VALID)
        val pending = referral(id = "pending", createdAt = "2026-03-10T12:00:00Z", status = ReferralStatus.PENDING)

        val result = filterReferrals(
            referrals = listOf(valid, pending),
            filter = ReferralFilter(period = PeriodFilter.All, status = null),
            now = REFERENCE_CLOCK,
            zone = SAO_PAULO,
        )

        assertEquals(listOf(valid, pending), result)
    }

    @Test
    fun `filterReferrals_com_lista_vazia_retorna_lista_vazia`() {
        val result = filterReferrals(
            referrals = emptyList(),
            filter = ReferralFilter(),
            now = REFERENCE_CLOCK,
            zone = SAO_PAULO,
        )

        assertEquals(emptyList(), result)
    }

    @Test
    fun `fronteira_ind_004_pertence_ao_dia_12_03_no_fuso_de_sao_paulo`() {
        val ind004 = referral(id = "ind_004", createdAt = "2026-03-12T03:20:05Z")

        val groups = groupByLocalDay(listOf(ind004), SAO_PAULO)

        assertEquals(LocalDate(2026, 3, 12), groups.single().date)
    }

    @Test
    fun `fronteira_ind_005_pertence_ao_dia_11_03_no_fuso_de_sao_paulo`() {
        val ind005 = referral(id = "ind_005", createdAt = "2026-03-12T01:40:12Z")

        val groups = groupByLocalDay(listOf(ind005), SAO_PAULO)

        assertEquals(LocalDate(2026, 3, 11), groups.single().date)
    }

    @Test
    fun `fronteira_ind_019_pertence_ao_dia_28_02_no_fuso_de_sao_paulo`() {
        val ind019 = referral(id = "ind_019", createdAt = "2026-03-01T01:30:17Z")

        val groups = groupByLocalDay(listOf(ind019), SAO_PAULO)

        assertEquals(LocalDate(2026, 2, 28), groups.single().date)
    }

    @Test
    fun `groupByLocalDay_ordena_dias_do_mais_recente_ao_mais_antigo_e_itens_do_dia_idem`() {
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
    fun `groupByLocalDay_com_lista_vazia_retorna_lista_vazia`() {
        assertEquals(emptyList(), groupByLocalDay(emptyList(), SAO_PAULO))
    }

    @Test
    fun `summarizeReferrals_sem_filtro_soma_somente_VALID`() {
        val valid1 = referral(id = "v1", createdAt = "2026-03-10T12:00:00Z", status = ReferralStatus.VALID, amountCents = 100)
        val valid2 = referral(id = "v2", createdAt = "2026-03-10T12:00:00Z", status = ReferralStatus.VALID, amountCents = 200)
        val pending = referral(id = "p1", createdAt = "2026-03-10T12:00:00Z", status = ReferralStatus.PENDING, amountCents = 50)
        val unknown = referral(id = "u1", createdAt = "2026-03-10T12:00:00Z", status = ReferralStatus.UNKNOWN, amountCents = 9999)

        val summary = summarizeReferrals(listOf(valid1, valid2, pending, unknown), statusFilter = null)

        assertEquals(ReferralSummary(ReferralStatus.VALID, count = 2, total = Money(300)), summary)
    }

    @Test
    fun `summarizeReferrals_com_filtro_soma_so_o_status_filtrado_e_ignora_UNKNOWN`() {
        val pending = referral(id = "p1", createdAt = "2026-03-10T12:00:00Z", status = ReferralStatus.PENDING, amountCents = 50)
        val unknown = referral(id = "u1", createdAt = "2026-03-10T12:00:00Z", status = ReferralStatus.UNKNOWN, amountCents = 9999)

        val summary = summarizeReferrals(listOf(pending, unknown), statusFilter = ReferralStatus.PENDING)

        assertEquals(ReferralSummary(ReferralStatus.PENDING, count = 1, total = Money(50)), summary)
    }

    @Test
    fun `summarizeReferrals_com_lista_vazia_retorna_contagem_zero_e_total_zero`() {
        val summary = summarizeReferrals(emptyList(), statusFilter = null)

        assertEquals(ReferralSummary(ReferralStatus.VALID, count = 0, total = Money.ZERO), summary)
    }
}
