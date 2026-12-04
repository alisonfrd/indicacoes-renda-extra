package org.example.project.feature.referrals.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.example.project.feature.referrals.presentation.ReferralsViewModel

@Composable
fun ReferralDetailRoute(
    id: String,
    viewModel: ReferralsViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val valuesHidden by viewModel.valuesHidden.collectAsStateWithLifecycle()
    val referral = remember(id) { viewModel.referral(id) }
    val createdAtLocal = remember(referral) { referral?.let { viewModel.localDateTimeOf(it) } }

    ReferralDetailScreen(
        referral = referral,
        createdAtLocal = createdAtLocal,
        valuesHidden = valuesHidden,
        onToggleValuesHidden = viewModel::toggleValuesHidden,
        onBackClick = onBackClick,
        modifier = modifier,
    )
}
