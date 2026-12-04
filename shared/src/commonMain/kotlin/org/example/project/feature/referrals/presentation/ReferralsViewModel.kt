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

    val uiState: StateFlow<ReferralsUiState> = combine(
        loadResult,
        filter,
        valuesHiddenFlow,
    ) { result, currentFilter, hidden ->
        toUiState(result, currentFilter, hidden)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, ReferralsUiState.Loading)

    val valuesHidden: StateFlow<Boolean> = valuesHiddenFlow

    init {
        load()
    }

    fun retry() {
        load()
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
    ): ReferralsUiState = when (result) {
        is LoadResult.Loading -> ReferralsUiState.Loading
        is LoadResult.Error -> ReferralsUiState.Error
        is LoadResult.Loaded -> {
            if (result.referrals.isEmpty()) {
                ReferralsUiState.Empty
            } else {
                contentFor(result.referrals, currentFilter, hidden)
            }
        }
    }

    private fun contentFor(
        referrals: List<Referral>,
        currentFilter: ReferralFilter,
        hidden: Boolean,
    ): ReferralsUiState.Content {
        val now = clock.now()
        val items = filterReferrals(referrals, currentFilter, now, zone)
        val defaultFilter = ReferralFilter()
        val canClearFilters = items.isEmpty() &&
            currentFilter != defaultFilter &&
            filterReferrals(referrals, defaultFilter, now, zone).isNotEmpty()

        return ReferralsUiState.Content(
            filter = currentFilter,
            summary = summarizeReferrals(items, currentFilter.status),
            dayGroups = groupByLocalDay(items, zone),
            valuesHidden = hidden,
            canClearFilters = canClearFilters,
            today = now.toLocalDateTime(zone).date,
        )
    }
}
