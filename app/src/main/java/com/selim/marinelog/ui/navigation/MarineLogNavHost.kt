package com.selim.marinelog.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.selim.marinelog.ui.dashboard.DashboardScreen
import com.selim.marinelog.ui.journal.JournalScreen
import com.selim.marinelog.ui.settings.SettingsScreen
import com.selim.marinelog.ui.sighting.AddEditSightingScreen
import com.selim.marinelog.ui.species.SpeciesDetailScreen
import com.selim.marinelog.ui.species.SpeciesExplorerScreen

@Composable
fun MarineLogNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = DashboardRoute,
        modifier = modifier,
    ) {
        composable<DashboardRoute> {
            DashboardScreen(
                onAddSighting = {
                    navController.navigate(
                        AddEditSightingRoute()
                    )
                },
            )
        }

        composable<JournalRoute> {
            JournalScreen(
                onAddSighting = {
                    navController.navigate(
                        AddEditSightingRoute()
                    )
                },
                onEditSighting = { id ->
                    navController.navigate(
                        AddEditSightingRoute(sightingId = id)
                    )
                },
            )
        }

        composable<AddEditSightingRoute> { entry ->
            val route = entry.toRoute<AddEditSightingRoute>()

            AddEditSightingScreen(
                sightingId = route.sightingId,
                prefilledSpeciesName = route.speciesName,
                onClose = {
                    navController.popBackStackIfResumed(entry)
                },
            )
        }

        composable<ExplorerRoute> {
            SpeciesExplorerScreen(
                onOpenSpecies = { aphiaId ->
                    navController.navigate(
                        SpeciesDetailRoute(aphiaId)
                    )
                },
            )
        }

        composable<SpeciesDetailRoute> { entry ->
            val route = entry.toRoute<SpeciesDetailRoute>()

            SpeciesDetailScreen(
                aphiaId = route.aphiaId,
                onBack = {
                    navController.popBackStackIfResumed(entry)
                },
                onLogSighting = { name ->
                    navController.navigate(
                        AddEditSightingRoute(speciesName = name)
                    )
                },
            )
        }

        composable<SettingsRoute> {
            SettingsScreen()
        }
    }
}

fun NavHostController.navigateToTopLevel(
    destination: TopLevelDestination
) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }

        launchSingleTop = true
        restoreState = true
    }
}

private fun NavHostController.popBackStackIfResumed(
    entry: NavBackStackEntry
) {
    if (entry.lifecycle.currentState == Lifecycle.State.RESUMED) {
        popBackStack()
    }
}