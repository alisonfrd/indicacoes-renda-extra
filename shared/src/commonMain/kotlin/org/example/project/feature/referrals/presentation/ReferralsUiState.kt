package org.example.project.feature.referrals.presentation

import kotlinx.datetime.LocalDate
import org.example.project.feature.referrals.domain.ReferralDayGroup
import org.example.project.feature.referrals.domain.ReferralFilter
import org.example.project.feature.referrals.domain.ReferralSummary

sealed interface ReferralsUiState {

    data object Loading : ReferralsUiState

    data object Error : ReferralsUiState

    data object Empty : ReferralsUiState

    data class Content(
        val filter: ReferralFilter,
        val summary: ReferralSummary,
        val dayGroups: List<ReferralDayGroup>,
        val valuesHidden: Boolean,
        val canClearFilters: Boolean,
        val today: LocalDate,
        val isRefreshing: Boolean = false,
    ) : ReferralsUiState
}
