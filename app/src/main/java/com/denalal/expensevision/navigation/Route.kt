package com.denalal.expensevision.navigation

sealed class Route(val route: String) {
    data object Home : Route("home")
    data object Settings : Route("settings")
    data object Scan : Route("scan")
    data object Analytics : Route("analytics")
    data object Details : Route("details/{receiptId}") {
        fun create(receiptId: Long): String = "details/$receiptId"
    }
}