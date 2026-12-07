package com.mouzamappro.app.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** Type-safe Navigation 3 keys for the 5 bottom-navigation tabs. */
@Serializable
sealed interface AppTabRoute : NavKey {

    @Serializable
    data object HomeTab : AppTabRoute

    @Serializable
    data object ToolsTab : AppTabRoute

    @Serializable
    data object SurveyorsTab : AppTabRoute

    @Serializable
    data object CalculationsTab : AppTabRoute

    @Serializable
    data object ProfileTab : AppTabRoute
}

/** Bottom navigation tab metadata in Bengali. */
enum class MmpBottomTab(
    val route: AppTabRoute,
    val labelBn: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
) {
    Home(
        route = AppTabRoute.HomeTab,
        labelBn = "হোম",
        icon = Icons.Outlined.Home,
        selectedIcon = Icons.Filled.Home,
    ),
    Tools(
        route = AppTabRoute.ToolsTab,
        labelBn = "টুলস",
        icon = Icons.Outlined.Calculate,
        selectedIcon = Icons.Filled.Calculate,
    ),
    Surveyors(
        route = AppTabRoute.SurveyorsTab,
        labelBn = "সার্ভেয়ার",
        icon = Icons.Outlined.People,
        selectedIcon = Icons.Filled.People,
    ),
    Calculations(
        route = AppTabRoute.CalculationsTab,
        labelBn = "হিসাব",
        icon = Icons.Outlined.ReceiptLong,
        selectedIcon = Icons.Filled.ReceiptLong,
    ),
    Profile(
        route = AppTabRoute.ProfileTab,
        labelBn = "প্রোফাইল",
        icon = Icons.Outlined.Person,
        selectedIcon = Icons.Filled.Person,
    );

    companion object {
        fun fromRoute(route: NavKey?): MmpBottomTab =
            entries.firstOrNull { it.route == route } ?: Home
    }
}
