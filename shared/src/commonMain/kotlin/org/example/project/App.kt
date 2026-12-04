package org.example.project

import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import org.example.project.app.ReferralsViewModelFactory
import org.example.project.designsystem.ReferralsTheme
import org.example.project.feature.referrals.presentation.ReferralsViewModel
import org.example.project.feature.referrals.ui.ReferralsRoute

@Composable
fun App() {
    ReferralsTheme {
        val viewModel: ReferralsViewModel = viewModel(factory = ReferralsViewModelFactory)
        ReferralsRoute(
            viewModel = viewModel,
            modifier = Modifier.safeContentPadding(),
        )
    }
}
