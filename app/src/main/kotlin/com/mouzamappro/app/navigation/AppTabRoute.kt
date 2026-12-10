package com.mouzamappro.app.navigation

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey
import com.mouzamappro.core.designsystem.icon.MmpIcons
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

/** Type-safe Navigation 3 keys for full-screen authentication routes. */
@Serializable
sealed interface AuthRoute : NavKey {

    @Serializable
    data object Login : AuthRoute

    @Serializable
    data object Register : AuthRoute

    @Serializable
    data class VerifyOtp(val email: String) : AuthRoute

    @Serializable
    data object ForgotPassword : AuthRoute
}

/** Type-safe Navigation 3 keys for subscription & Pro membership routes. */
@Serializable
sealed interface SubscriptionRoute : NavKey {

    @Serializable
    data object Pricing : SubscriptionRoute
}

/** Type-safe Navigation 3 keys for profile & account management routes. */
@Serializable
sealed interface ProfileRoute : NavKey {

    @Serializable
    data object EditProfile : ProfileRoute
}

/** Type-safe Navigation 3 keys for verified surveyor directory sub-routes. */
@Serializable
sealed interface SurveyorRoute : NavKey {

    @Serializable
    data class Detail(val slug: String) : SurveyorRoute

    @Serializable
    data object JoinAsSurveyor : SurveyorRoute

    @Serializable
    data object ManageProfile : SurveyorRoute
}

/** Type-safe Navigation 3 keys for dedicated survey & calculator tool screens. */
@Serializable
sealed interface ToolRoute : NavKey {

    @Serializable
    data object UnitConverter : ToolRoute

    @Serializable
    data object InheritanceCalculator : ToolRoute

    @Serializable
    data object BontokSheet : ToolRoute
}

fun NavKey?.isAuthRoute(): Boolean = this is AuthRoute

fun NavKey?.isSubscriptionRoute(): Boolean = this is SubscriptionRoute

fun NavKey?.isProfileRoute(): Boolean = this is ProfileRoute

fun NavKey?.isSurveyorRoute(): Boolean = this is SurveyorRoute

fun NavKey?.isToolRoute(): Boolean = this is ToolRoute

fun NavKey?.isSubRoute(): Boolean =
    isAuthRoute() || isSubscriptionRoute() || isProfileRoute() || isSurveyorRoute() || isToolRoute()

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
        icon = MmpIcons.Home,
        selectedIcon = MmpIcons.Home,
    ),
    Surveyors(
        route = AppTabRoute.SurveyorsTab,
        labelBn = "সার্ভেয়ার",
        icon = MmpIcons.MapPinned,
        selectedIcon = MmpIcons.MapPinned,
    ),
    Tools(
        route = AppTabRoute.ToolsTab,
        labelBn = "টুলস",
        icon = MmpIcons.Ruler,
        selectedIcon = MmpIcons.Ruler,
    ),
    Calculations(
        route = AppTabRoute.CalculationsTab,
        labelBn = "হিসাব",
        icon = MmpIcons.Layers,
        selectedIcon = MmpIcons.Layers,
    ),
    Profile(
        route = AppTabRoute.ProfileTab,
        labelBn = "প্রোফাইল",
        icon = MmpIcons.User,
        selectedIcon = MmpIcons.User,
    );

    companion object {
        fun fromRoute(route: NavKey?): MmpBottomTab =
            entries.firstOrNull { it.route == route } ?: Home
    }
}
