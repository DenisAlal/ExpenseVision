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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.denalal.expensevision.R
import com.denalal.expensevision.feature.analytics.AnalyticsScreen
import com.denalal.expensevision.feature.details.ReceiptDetailsScreen
import com.denalal.expensevision.feature.home.HomeScreen
import com.denalal.expensevision.feature.scan.ScanScreen
import com.denalal.expensevision.feature.settings.SettingsScreen
import com.denalal.expensevision.navigation.component.FloatingBottomBar
import kotlinx.coroutines.launch

@Composable
fun AppNavHost(
    openScan: Boolean,
    onScanConsumed: () -> Unit,
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showBar = currentRoute != Route.Scan.route &&
            currentRoute != Route.Analytics.route &&
            currentRoute != Route.Details.route
    val scope = rememberCoroutineScope()
    val snackBarHostState = remember { SnackbarHostState() }
    val savedMessage = stringResource(R.string.scan_saved)

    LaunchedEffect(openScan) {
        if (openScan) {
            navController.navigate(Route.Scan.route)
            onScanConsumed()
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackBarHostState,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            ) { data ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 8.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            modifier = Modifier.weight(1f),
                            text = data.visuals.message,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        },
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
            modifier = Modifier.fillMaxSize(),
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None },
        ) {
            composable(Route.Home.route) {
                HomeScreen(
                    topPadding = top,
                    bottomBarPadding = bottom,
                    onAnalyticsClick = {
                        navController.navigate(Route.Analytics.route)
                    },
                    onReceiptClick = { receiptId ->
                        navController.navigate(Route.Details.create(receiptId))
                    },
                )
            }
            composable(Route.Settings.route) {
                SettingsScreen(Modifier.padding(inner))
            }
            composable(Route.Analytics.route) {
                AnalyticsScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onReceiptClick = { receiptId ->
                        navController.navigate(Route.Details.create(receiptId))
                    },
                    topPadding = top,
                    bottomBarPadding = bottom,
                )
            }
            composable(
                route = Route.Details.route,
                arguments = listOf(
                    navArgument("receiptId") { type = NavType.LongType },
                ),
            ) {
                ReceiptDetailsScreen(
                    onNavigateBack = { navController.popBackStack() },
                    topPadding = top,
                    bottomBarPadding = bottom,
                )
            }
            composable(Route.Scan.route) {
                ScanScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onSaved = {
                        navController.popBackStack(
                            route = Route.Home.route,
                            inclusive = false,
                        )
                        scope.launch {
                            snackBarHostState.showSnackbar(
                                savedMessage,
                            )
                        }
                    },
                )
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