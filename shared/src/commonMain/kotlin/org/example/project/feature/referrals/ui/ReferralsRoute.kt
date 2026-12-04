package org.example.project.feature.referrals.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.example.project.feature.referrals.presentation.ReferralsViewModel

@Composable
fun ReferralsRoute(
    viewModel: ReferralsViewModel,
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ReferralsScreen(
        state = uiState,
        onSelectPeriod = viewModel::selectPeriod,
        onSelectStatus = viewModel::selectStatus,
        onClearFilters = viewModel::clearFilters,
        onToggleValuesHidden = viewModel::toggleValuesHidden,
        onRetry = viewModel::retry,
        onBackClick = onBackClick,
        modifier = modifier,
    )
}
