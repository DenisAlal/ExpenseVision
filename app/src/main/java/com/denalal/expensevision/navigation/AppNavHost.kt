package com.denalal.expensevision.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.denalal.expensevision.feature.home.HomeScreen
import com.denalal.expensevision.feature.scan.ScanScreen
import com.denalal.expensevision.feature.settings.SettingsScreen
import com.denalal.expensevision.navigation.component.FloatingBottomBar

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showBar = currentRoute != Route.Scan.route

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            AnimatedVisibility(
                visible = showBar,
                enter = slideInVertically(
                    animationSpec = tween(150, easing = FastOutSlowInEasing),
                    initialOffsetY = { it },
                ) + fadeIn(tween(110)),
                exit = slideOutVertically(
                    animationSpec = tween(120, easing = FastOutLinearInEasing),
                    targetOffsetY = { it },
                ) + fadeOut(tween(80)),
            ) {
                FloatingBottomBar(
                    currentRoute = currentRoute,
                    onHome = { navController.navigateTopLevel(Route.Home) },
                    onSettings = { navController.navigateTopLevel(Route.Settings) },
                    onScan = { navController.navigate(Route.Scan.route) },
                )
            }
        },
    ) { inner ->
        val top = inner.calculateTopPadding()
        val bottom = inner.calculateBottomPadding()
        NavHost(
            navController = navController,
            startDestination = Route.Home.route,
            modifier = Modifier
                .fillMaxSize(),
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None },
        ) {
            composable(Route.Home.route) {
                HomeScreen(
                    topPadding = top,
                    bottomBarPadding = bottom,
                )
            }
            composable(Route.Settings.route) {
                SettingsScreen(Modifier.padding(inner))
            }
            composable(Route.Scan.route) {
                ScanScreen(onNavigateBack = { navController.popBackStack() })
            }
        }
    }
}

private fun NavHostController.navigateTopLevel(route: Route) {
    navigate(route.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}