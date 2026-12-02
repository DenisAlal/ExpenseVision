package com.denalal.expensevision.navigation

sealed class Route(val route: String) {
    data object Home : Route("home")
    data object Settings : Route("settings")
    data object Scan : Route("scan")
}