package com.zenfish.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Sealed navigation destinations registered in [AppNavHost].
 */
sealed class AppRoute(val route: String) {
    data object Tap : AppRoute("tap")
    data object Workshop : AppRoute("workshop")
    data object Records : AppRoute("records")
    data object Settings : AppRoute("settings")
}

/**
 * Top-level tabs shown in the bottom navigation bar.
 */
enum class TopLevelDestination(
    val route: AppRoute,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    TAP(
        route = AppRoute.Tap,
        label = "叩敲",
        selectedIcon = Icons.Rounded.Spa,
        unselectedIcon = Icons.Outlined.Spa
    ),
    WORKSHOP(
        route = AppRoute.Workshop,
        label = "法器",
        selectedIcon = Icons.Rounded.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome
    ),
    RECORDS(
        route = AppRoute.Records,
        label = "功德",
        selectedIcon = Icons.Rounded.Analytics,
        unselectedIcon = Icons.Outlined.Analytics
    ),
    SETTINGS(
        route = AppRoute.Settings,
        label = "设置",
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )
}
