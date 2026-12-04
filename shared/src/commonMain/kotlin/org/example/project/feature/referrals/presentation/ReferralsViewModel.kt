package org.example.project.feature.referrals.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.example.project.feature.referrals.domain.PeriodFilter
import org.example.project.feature.referrals.domain.Referral
import org.example.project.feature.referrals.domain.ReferralFilter
import org.example.project.feature.referrals.domain.ReferralRepository
import org.example.project.feature.referrals.domain.ReferralStatus
import org.example.project.feature.referrals.domain.filterReferrals
import org.example.project.feature.referrals.domain.groupByLocalDay
import org.example.project.feature.referrals.domain.summarizeReferrals
import kotlin.time.Clock

private sealed interface LoadResult {
    data object Loading : LoadResult
    data object Error : LoadResult
    data class Loaded(val referrals: List<Referral>) : LoadResult
}

class ReferralsViewModel(
    private val repository: ReferralRepository,
    private val clock: Clock,
    val zone: TimeZone,
) : ViewModel() {

    private val loadResult = MutableStateFlow<LoadResult>(LoadResult.Loading)
    private val filter = MutableStateFlow(ReferralFilter())
    private val valuesHiddenFlow = MutableStateFlow(false)
    private val refreshing = MutableStateFlow(false)

    val uiState: StateFlow<ReferralsUiState> = combine(
        loadResult,
        filter,
        valuesHiddenFlow,
        refreshing,
    ) { result, currentFilter, hidden, isRefreshing ->
        toUiState(result, currentFilter, hidden, isRefreshing)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, ReferralsUiState.Loading)

    val valuesHidden: StateFlow<Boolean> = valuesHiddenFlow

    init {
        load()
    }

    fun retry() {
        load()
    }

    /**
     * Recarrega mantendo o que já está na tela: diferente de [retry], não volta para
     * [ReferralsUiState.Loading], e uma falha preserva o conteúdo atual em vez de trocar tudo
     * pela tela de erro.
     */
    fun refresh() {
        if (refreshing.value) return
        refreshing.value = true
        viewModelScope.launch {
            try {
                loadResult.value = LoadResult.Loaded(repository.getReferrals())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (loadResult.value !is LoadResult.Loaded) {
                    loadResult.value = LoadResult.Error
                }
            } finally {
                refreshing.value = false
            }
        }
    }

    fun selectPeriod(period: PeriodFilter) {
        filter.update { it.copy(period = period) }
    }

    fun selectStatus(status: ReferralStatus?) {
        filter.update { it.copy(status = status) }
    }

    fun clearFilters() {
        filter.value = ReferralFilter()
    }

    fun toggleValuesHidden() {
        valuesHiddenFlow.update { !it }
    }

    fun referral(id: String): Referral? =
        (loadResult.value as? LoadResult.Loaded)?.referrals?.firstOrNull { it.id == id }

    fun localDateTimeOf(referral: Referral) = referral.createdAt.toLocalDateTime(zone)

    private fun load() {
        loadResult.value = LoadResult.Loading
        viewModelScope.launch {
            loadResult.value = try {
                LoadResult.Loaded(repository.getReferrals())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                LoadResult.Error
            }
        }
    }

    private fun toUiState(
        result: LoadResult,
        currentFilter: ReferralFilter,
        hidden: Boolean,
        isRefreshing: Boolean,
    ): ReferralsUiState = when (result) {
        is LoadResult.Loading -> ReferralsUiState.Loading
        is LoadResult.Error -> ReferralsUiState.Error
        is LoadResult.Loaded -> {
            if (result.referrals.isEmpty()) {
                ReferralsUiState.Empty
            } else {
                contentFor(result.referrals, currentFilter, hidden, isRefreshing)
            }
        }
    }

    private fun contentFor(
        referrals: List<Referral>,
        currentFilter: ReferralFilter,
        hidden: Boolean,
        isRefreshing: Boolean,
    ): ReferralsUiState.Content {
        val now = clock.now()
        val items = filterReferrals(referrals, currentFilter, now, zone)
        // O filtro padrão ("Todo o período" + "Todos") não descarta nada, então aqui — onde já se
        // sabe que a fonte tem itens — limpar os filtros sempre volta a mostrar alguma coisa.
        // Não é preciso checar se o resultado do padrão seria vazio.
        val canClearFilters = items.isEmpty() && currentFilter != ReferralFilter()

        return ReferralsUiState.Content(
            filter = currentFilter,
            summary = summarizeReferrals(items, currentFilter.status),
            dayGroups = groupByLocalDay(items, zone),
            valuesHidden = hidden,
            canClearFilters = canClearFilters,
            today = now.toLocalDateTime(zone).date,
            isRefreshing = isRefreshing,
        )
    }
}
