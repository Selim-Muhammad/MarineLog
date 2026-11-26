package com.selim.marinelog.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.selim.marinelog.ui.navigation.MarineLogNavHost
import com.selim.marinelog.ui.navigation.TopLevelDestination
import com.selim.marinelog.ui.navigation.navigateToTopLevel
import kotlinx.coroutines.launch

@Composable
fun MarineLogApp() {
    val navController = rememberNavController()

    val backStackEntry by
    navController.currentBackStackEntryAsState()

    val currentDestination = backStackEntry?.destination

    val showBottomBar = TopLevelDestination.entries.any {
        currentDestination.isOn(it)
    }

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    val scope = rememberCoroutineScope()

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = if (showBottomBar) {
                    Modifier
                } else {
                    Modifier.navigationBarsPadding()
                },
            )
        },
        bottomBar = {
            if (showBottomBar) {
                MarineLogBottomBar(
                    currentDestination = currentDestination,
                    onNavigate = {
                        navController.navigateToTopLevel(it)
                    },
                )
            }
        },
    ) { innerPadding ->
        MarineLogNavHost(
            navController = navController,
            onShowMessage = { message ->
                scope.launch {
                    snackbarHostState.showSnackbar(message)
                }
            },
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
        )
    }
}

@Composable
private fun MarineLogBottomBar(
    currentDestination: NavDestination?,
    onNavigate: (TopLevelDestination) -> Unit,
) {
    NavigationBar {
        TopLevelDestination.entries.forEach { destination ->
            NavigationBarItem(
                selected = currentDestination.isOn(destination),
                onClick = {
                    onNavigate(destination)
                },
                icon = {
                    Icon(
                        painterResource(destination.iconRes),
                        contentDescription = null
                    )
                },
                label = {
                    Text(
                        stringResource(destination.labelRes)
                    )
                },
            )
        }
    }
}

private fun NavDestination?.isOn(
    destination: TopLevelDestination
): Boolean =
    this?.hierarchy?.any {
        it.hasRoute(destination.route::class)
    } == true