package org.example.project.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import org.example.project.feature.referrals.presentation.ReferralsViewModel
import org.example.project.feature.referrals.ui.ReferralDetailRoute
import org.example.project.feature.referrals.ui.ReferralsRoute

@Composable
fun ReferralsNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = ReferralsDestination.List,
        modifier = modifier,
    ) {
        composable<ReferralsDestination.List> {
            val viewModel: ReferralsViewModel = viewModel(factory = ReferralsViewModelFactory)
            ReferralsRoute(
                viewModel = viewModel,
                onItemClick = { id -> navController.navigate(ReferralsDestination.Detail(id)) },
            )
        }
        composable<ReferralsDestination.Detail> { backStackEntry ->
            val route: ReferralsDestination.Detail = backStackEntry.toRoute()
            val listEntry = remember(backStackEntry) {
                navController.getBackStackEntry<ReferralsDestination.List>()
            }
            val viewModel: ReferralsViewModel = viewModel(
                viewModelStoreOwner = listEntry,
                factory = ReferralsViewModelFactory,
            )
            ReferralDetailRoute(
                id = route.id,
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() },
            )
        }
    }
}
