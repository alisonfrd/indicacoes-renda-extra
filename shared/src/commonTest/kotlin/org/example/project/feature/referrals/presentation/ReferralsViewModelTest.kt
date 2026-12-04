package org.example.project.feature.referrals.presentation

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.example.project.feature.referrals.domain.PeriodFilter
import org.example.project.feature.referrals.domain.ReferralFilter
import org.example.project.feature.referrals.domain.ReferralStatus
import org.example.project.feature.referrals.domain.SAO_PAULO
import org.example.project.feature.referrals.domain.referral
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Instant

private val REFERENCE_CLOCK = FixedClock(Instant.parse("2026-03-12T15:00:00Z"))

@OptIn(ExperimentalCoroutinesApi::class)
class ReferralsViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(repository: FakeReferralRepository) =
        ReferralsViewModel(repository, REFERENCE_CLOCK, SAO_PAULO)

    @Test
    fun `loading_vira_content_quando_ha_indicacoes`() = runTest {
        val march = referral(id = "march", createdAt = "2026-03-10T12:00:00Z", status = ReferralStatus.VALID)
        val viewModel = viewModel(FakeReferralRepository { listOf(march) })

        assertEquals(ReferralsUiState.Loading, viewModel.uiState.value)

        dispatcher.scheduler.advanceUntilIdle()

        assertIs<ReferralsUiState.Content>(viewModel.uiState.value)
    }

    @Test
    fun `loading_vira_empty_quando_a_fonte_nao_tem_indicacoes`() = runTest {
        val viewModel = viewModel(FakeReferralRepository { emptyList() })

        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(ReferralsUiState.Empty, viewModel.uiState.value)
    }

    @Test
    fun `loading_vira_error_e_retry_leva_a_content`() = runTest {
        val march = referral(id = "march", createdAt = "2026-03-10T12:00:00Z", status = ReferralStatus.VALID)
        val repository = FakeReferralRepository(
            mutableListOf(
                { throw RuntimeException("falha de leitura") },
                { listOf(march) },
            ),
        )
        val viewModel = viewModel(repository)

        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(ReferralsUiState.Error, viewModel.uiState.value)

        viewModel.retry()
        dispatcher.scheduler.advanceUntilIdle()
        assertIs<ReferralsUiState.Content>(viewModel.uiState.value)
    }

    @Test
    fun `filtro_atualiza_lista_e_resumo_juntos`() = runTest {
        val validMarch = referral(id = "valid", createdAt = "2026-03-10T12:00:00Z", status = ReferralStatus.VALID, amountCents = 100)
        val pendingMarch = referral(id = "pending", createdAt = "2026-03-11T12:00:00Z", status = ReferralStatus.PENDING, amountCents = 200)
        val viewModel = viewModel(FakeReferralRepository { listOf(validMarch, pendingMarch) })
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.selectStatus(ReferralStatus.PENDING)
        dispatcher.scheduler.advanceUntilIdle()

        val content = assertIs<ReferralsUiState.Content>(viewModel.uiState.value)
        assertEquals(ReferralStatus.PENDING, content.filter.status)
        assertEquals(1, content.dayGroups.sumOf { it.referrals.size })
        assertEquals(ReferralStatus.PENDING, content.summary.status)
        assertEquals(1, content.summary.count)
    }

    @Test
    fun `sem_resultado_oferece_limpar_filtros_quando_o_padrao_tem_itens`() = runTest {
        val validMarch = referral(id = "valid", createdAt = "2026-03-10T12:00:00Z", status = ReferralStatus.VALID)
        val viewModel = viewModel(FakeReferralRepository { listOf(validMarch) })
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.selectStatus(ReferralStatus.INVALID)
        dispatcher.scheduler.advanceUntilIdle()

        val withoutResult = assertIs<ReferralsUiState.Content>(viewModel.uiState.value)
        assertTrue(withoutResult.dayGroups.isEmpty())
        assertTrue(withoutResult.canClearFilters)

        viewModel.clearFilters()
        dispatcher.scheduler.advanceUntilIdle()

        val cleared = assertIs<ReferralsUiState.Content>(viewModel.uiState.value)
        assertEquals(ReferralFilter(), cleared.filter)
        assertFalse(cleared.dayGroups.isEmpty())
    }

    @Test
    fun `nao_oferece_limpar_filtros_quando_o_padrao_tambem_fica_vazio`() = runTest {
        val january = referral(id = "january", createdAt = "2026-01-10T12:00:00Z", status = ReferralStatus.VALID)
        val viewModel = viewModel(FakeReferralRepository { listOf(january) })
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.selectPeriod(PeriodFilter.PreviousMonth)
        dispatcher.scheduler.advanceUntilIdle()

        val content = assertIs<ReferralsUiState.Content>(viewModel.uiState.value)
        assertTrue(content.dayGroups.isEmpty())
        assertFalse(content.canClearFilters)
    }

    @Test
    fun `ocultar_valores_sobrevive_a_troca_de_filtro`() = runTest {
        val validMarch = referral(id = "valid", createdAt = "2026-03-10T12:00:00Z", status = ReferralStatus.VALID)
        val pendingMarch = referral(id = "pending", createdAt = "2026-03-11T12:00:00Z", status = ReferralStatus.PENDING)
        val viewModel = viewModel(FakeReferralRepository { listOf(validMarch, pendingMarch) })
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.toggleValuesHidden()
        viewModel.selectStatus(ReferralStatus.PENDING)
        dispatcher.scheduler.advanceUntilIdle()

        val content = assertIs<ReferralsUiState.Content>(viewModel.uiState.value)
        assertTrue(content.valuesHidden)
    }

    @Test
    fun `filtrar_nao_chama_o_repositorio_de_novo`() = runTest {
        val validMarch = referral(id = "valid", createdAt = "2026-03-10T12:00:00Z", status = ReferralStatus.VALID)
        val repository = FakeReferralRepository { listOf(validMarch) }
        val viewModel = viewModel(repository)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(1, repository.callCount)

        viewModel.selectPeriod(PeriodFilter.All)
        viewModel.selectStatus(ReferralStatus.VALID)
        viewModel.clearFilters()
        viewModel.toggleValuesHidden()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(1, repository.callCount)
    }

    @Test
    fun `refresh_recarrega_e_sinaliza_enquanto_atualiza`() = runTest {
        val first = referral(id = "first", createdAt = "2026-03-10T12:00:00Z", status = ReferralStatus.VALID)
        val second = referral(id = "second", createdAt = "2026-03-11T12:00:00Z", status = ReferralStatus.VALID)
        val secondLoad = CompletableDeferred<Unit>()
        val repository = FakeReferralRepository(
            mutableListOf({ listOf(first) }, { secondLoad.await(); listOf(first, second) }),
        )
        val viewModel = viewModel(repository)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(1, contentOf(viewModel).dayGroups.sumOf { it.referrals.size })

        viewModel.refresh()
        dispatcher.scheduler.runCurrent()

        assertTrue(contentOf(viewModel).isRefreshing)

        secondLoad.complete(Unit)
        dispatcher.scheduler.advanceUntilIdle()

        val content = contentOf(viewModel)
        assertFalse(content.isRefreshing)
        assertEquals(2, repository.callCount)
        assertEquals(2, content.dayGroups.sumOf { it.referrals.size })
    }

    @Test
    fun `refresh_que_falha_mantem_o_conteudo_atual`() = runTest {
        val first = referral(id = "first", createdAt = "2026-03-10T12:00:00Z", status = ReferralStatus.VALID)
        val repository = FakeReferralRepository(
            mutableListOf({ listOf(first) }, { throw RuntimeException("falha de rede") }),
        )
        val viewModel = viewModel(repository)
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.refresh()
        dispatcher.scheduler.advanceUntilIdle()

        val content = contentOf(viewModel)
        assertFalse(content.isRefreshing)
        assertEquals(1, content.dayGroups.sumOf { it.referrals.size })
    }

    @Test
    fun `refresh_durante_refresh_nao_chama_o_repositorio_de_novo`() = runTest {
        val first = referral(id = "first", createdAt = "2026-03-10T12:00:00Z", status = ReferralStatus.VALID)
        val repository = FakeReferralRepository { listOf(first) }
        val viewModel = viewModel(repository)
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.refresh()
        viewModel.refresh()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(2, repository.callCount)
    }

    private fun contentOf(viewModel: ReferralsViewModel): ReferralsUiState.Content {
        val state = viewModel.uiState.value
        assertIs<ReferralsUiState.Content>(state)
        return state
    }
}

