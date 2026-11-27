package com.selim.marinelog.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.selim.marinelog.ui.dashboard.DashboardScreen
import com.selim.marinelog.ui.journal.JournalScreen
import com.selim.marinelog.ui.settings.SettingsScreen
import com.selim.marinelog.ui.sighting.AddEditSightingScreen
import com.selim.marinelog.ui.species.SpeciesDetailScreen
import com.selim.marinelog.ui.species.SpeciesExplorerScreen

@Composable
fun MarineLogNavHost(
    navController: NavHostController,
    onShowMessage: (String) -> Unit,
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
                onOpenSighting = { id ->
                    navController.navigate(
                        AddEditSightingRoute(sightingId = id)
                    )
                },
                onSeeAllSightings = {
                    navController.navigateToTopLevel(
                        TopLevelDestination.JOURNAL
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
            AddEditSightingScreen(
                onClose = {
                    navController.popBackStackIfResumed(entry)
                },
                onSaved = { message ->
                    if (
                        navController.currentBackStackEntry == entry &&
                        navController.popBackStack()
                    ) {
                        onShowMessage(message)
                    }
                },
                onNotFound = { message ->
                    if (
                        navController.currentBackStackEntry == entry &&
                        navController.popBackStack()
                    ) {
                        onShowMessage(message)
                    }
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
            SpeciesDetailScreen(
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
): Boolean {
    if (entry.lifecycle.currentState != Lifecycle.State.RESUMED) {
        return false
    }

    return popBackStack()
}