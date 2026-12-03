package com.zenfish.app.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.zenfish.app.core.common.appViewModelFactory
import com.zenfish.app.core.di.AppContainer
import com.zenfish.app.ui.components.AppBottomBar
import com.zenfish.app.ui.screens.records.RecordsScreen
import com.zenfish.app.ui.screens.records.RecordsViewModel
import com.zenfish.app.ui.screens.settings.SettingsScreen
import com.zenfish.app.ui.screens.settings.SettingsViewModel
import com.zenfish.app.ui.screens.tap.TapScreen
import com.zenfish.app.ui.screens.tap.TapViewModel
import com.zenfish.app.ui.screens.workshop.WorkshopScreen
import com.zenfish.app.ui.screens.workshop.WorkshopViewModel
import com.zenfish.app.ui.theme.LocalAppColors

/**
 * Root navigation container wiring top-level bottom navigation tabs and screen destinations.
 */
@Composable
fun AppNavHost(
    appContainer: AppContainer,
    navController: NavHostController = rememberNavController()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isTopLevelRoute = TopLevelDestination.entries.any { destination ->
        destination.route.route == currentRoute
    }

    Scaffold(
        containerColor = LocalAppColors.current.canvasBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (isTopLevelRoute) {
                AppBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { destination ->
                        navigateToTopLevel(navController, destination.route.route)
                    }
                )
            }
        }
    ) { innerPadding ->
        AppNavGraph(
            appContainer = appContainer,
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
private fun AppNavGraph(
    appContainer: AppContainer,
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = AppRoute.Tap.route,
        enterTransition = { fadeIn(animationSpec = tween(160)) },
        exitTransition = { fadeOut(animationSpec = tween(160)) },
        modifier = modifier
    ) {
        composable(AppRoute.Tap.route) {
            val tapViewModel: TapViewModel = viewModel(
                factory = appViewModelFactory {
                    TapViewModel(
                        woodenFishRepository = appContainer.woodenFishRepository,
                        preferencesRepository = appContainer.preferencesRepository,
                        soundEngine = appContainer.soundEngine,
                        hapticEngine = appContainer.hapticEngine,
                        timeProvider = appContainer.timeProvider,
                        dispatchers = appContainer.dispatchers
                    )
                }
            )
            TapScreen(
                viewModel = tapViewModel,
                onNavigateToWorkshop = {
                    navigateToTopLevel(navController, AppRoute.Workshop.route)
                }
            )
        }

        composable(AppRoute.Workshop.route) {
            val workshopViewModel: WorkshopViewModel = viewModel(
                factory = appViewModelFactory {
                    WorkshopViewModel(
                        woodenFishRepository = appContainer.woodenFishRepository,
                        preferencesRepository = appContainer.preferencesRepository,
                        soundEngine = appContainer.soundEngine,
                        hapticEngine = appContainer.hapticEngine,
                        timeProvider = appContainer.timeProvider,
                        dispatchers = appContainer.dispatchers
                    )
                }
            )
            WorkshopScreen(viewModel = workshopViewModel)
        }

        composable(AppRoute.Records.route) {
            val recordsViewModel: RecordsViewModel = viewModel(
                factory = appViewModelFactory {
                    RecordsViewModel(
                        woodenFishRepository = appContainer.woodenFishRepository,
                        preferencesRepository = appContainer.preferencesRepository,
                        soundEngine = appContainer.soundEngine,
                        hapticEngine = appContainer.hapticEngine,
                        timeProvider = appContainer.timeProvider,
                        dispatchers = appContainer.dispatchers
                    )
                }
            )
            RecordsScreen(viewModel = recordsViewModel)
        }

        composable(AppRoute.Settings.route) {
            val settingsViewModel: SettingsViewModel = viewModel(
                factory = appViewModelFactory {
                    SettingsViewModel(
                        preferencesRepository = appContainer.preferencesRepository,
                        woodenFishRepository = appContainer.woodenFishRepository,
                        dispatchers = appContainer.dispatchers
                    )
                }
            )
            SettingsScreen(viewModel = settingsViewModel)
        }
    }
}

private fun navigateToTopLevel(
    navController: NavHostController,
    targetRoute: String
) {
    navController.navigate(targetRoute) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
