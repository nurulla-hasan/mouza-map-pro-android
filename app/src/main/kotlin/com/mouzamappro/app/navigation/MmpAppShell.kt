package com.mouzamappro.app.navigation

import android.content.Context
import android.content.Intent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.mouzamappro.app.MainEffect
import com.mouzamappro.app.MainUiState
import com.mouzamappro.app.version.AppUpdateState
import com.mouzamappro.core.designsystem.component.MmpBadge
import com.mouzamappro.core.designsystem.component.MmpBadgeVariant
import com.mouzamappro.core.designsystem.component.MmpButton
import com.mouzamappro.core.designsystem.component.MmpButtonVariant
import com.mouzamappro.core.designsystem.component.MmpCard
import com.mouzamappro.core.designsystem.component.MmpCardVariant
import com.mouzamappro.core.designsystem.component.MmpConfirmationDialog
import com.mouzamappro.core.designsystem.component.MmpDialog
import com.mouzamappro.core.designsystem.component.MmpEmptyState
import com.mouzamappro.core.designsystem.component.MmpOfflineBanner
import com.mouzamappro.core.designsystem.component.MmpScreenScaffold
import com.mouzamappro.core.designsystem.component.MmpSnackbarHost
import com.mouzamappro.core.designsystem.component.MmpSnackbarTone
import com.mouzamappro.core.designsystem.component.MmpTopBar
import com.mouzamappro.core.designsystem.component.showMmpSnackbar
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.theme.MmpThemeMode
import com.mouzamappro.feature.auth.presentation.ForgotPasswordScreen
import com.mouzamappro.feature.auth.presentation.LoginScreen
import com.mouzamappro.feature.auth.presentation.RegisterScreen
import com.mouzamappro.feature.auth.presentation.SafeLogoutDialog
import com.mouzamappro.feature.auth.presentation.VerifyOtpScreen
import com.mouzamappro.feature.subscription.presentation.PricingScreen
import com.mouzamappro.feature.subscription.presentation.ProGateDialog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/** Root Navigation 3 5-tab Bengali shell for Mouza Map Pro. */
@Composable
fun MmpAppShell(
    uiState: MainUiState,
    effects: Flow<MainEffect>,
    onThemeModeSelected: (MmpThemeMode) -> Unit,
    onDismissOptionalUpdate: () -> Unit,
    onTriggerSync: () -> Unit,
    onRefreshSubscription: () -> Unit,
    onLogoutClick: () -> Unit,
    onSyncAndLogout: () -> Unit,
    onForceLogout: () -> Unit,
    onDismissLogoutDialog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backStack = rememberNavBackStack(AppTabRoute.HomeTab)
    val currentRoute = backStack.lastOrNull()
    val isSubRoute = currentRoute.isSubRoute()
    val currentTab = MmpBottomTab.fromRoute(currentRoute)
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    var pendingLoginBanner by remember { mutableStateOf<String?>(null) }
    var proGateFeatureTitle by remember { mutableStateOf<String?>(null) }

    val selectTab: (MmpBottomTab) -> Unit = { tab ->
        if (currentRoute != tab.route) {
            while (backStack.size > 1) {
                backStack.removeAt(backStack.lastIndex)
            }
            if (tab.route != AppTabRoute.HomeTab) {
                backStack.add(tab.route)
            }
        }
    }

    val navigateToLogin: () -> Unit = {
        if (backStack.lastOrNull() != AuthRoute.Login) {
            backStack.add(AuthRoute.Login)
        }
    }

    val navigateToPricing: () -> Unit = {
        if (backStack.lastOrNull() != SubscriptionRoute.Pricing) {
            backStack.add(SubscriptionRoute.Pricing)
        }
    }

    val popAuthRoutes: () -> Unit = {
        while (backStack.size > 1 && backStack.lastOrNull().isAuthRoute()) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    val showNoAnnouncements: () -> Unit = {
        coroutineScope.launch {
            snackbarHostState.showMmpSnackbar(
                message = "কোনো নতুন ঘোষণা নেই",
                tone = MmpSnackbarTone.Default,
            )
        }
    }

    LaunchedEffect(effects) {
        effects.collect { effect ->
            when (effect) {
                is MainEffect.ShowSessionRevoked -> {
                    navigateToLogin()
                    snackbarHostState.showMmpSnackbar(
                        message = effect.messageBn,
                        tone = MmpSnackbarTone.Error,
                    )
                }

                is MainEffect.ShowSnackbar -> {
                    snackbarHostState.showMmpSnackbar(
                        message = effect.messageBn,
                        tone = if (effect.isError) MmpSnackbarTone.Error else MmpSnackbarTone.Success,
                    )
                }

                MainEffect.OpenLoginForGoogleCallback -> {
                    navigateToLogin()
                }
            }
        }
    }

    MmpScreenScaffold(
        modifier = modifier,
        applyBottomBarNavigationPadding = false,
        contentPadding = if (isSubRoute) {
            PaddingValues(0.dp)
        } else {
            PaddingValues(
                start = MmpSpacing.lg,
                top = MmpSpacing.xs,
                end = MmpSpacing.lg,
                bottom = 0.dp,
            )
        },
        contentWindowInsets = if (isSubRoute) WindowInsets(0, 0, 0, 0) else WindowInsets.safeDrawing,
        topBar = if (isSubRoute) {
            null
        } else {
            {
                if (currentTab == MmpBottomTab.Home) {
                    MmpTopBar(
                        title = "",
                        leadingContent = {
                            HomeTopBarGreeting(
                                userName = uiState.userName,
                                isPro = uiState.isPro,
                                onClick = { selectTab(MmpBottomTab.Profile) },
                            )
                        },
                        actions = {
                            TopBarProPillButton(
                                isPro = uiState.isPro,
                                onClick = navigateToPricing,
                            )
                            TopBarNotificationButton(
                                unreadCount = 0,
                                onClick = showNoAnnouncements,
                            )
                        },
                    )
                } else {
                    MmpTopBar(
                        title = "",
                        leadingContent = {
                            TabTopBarHeader(tab = currentTab)
                        },
                        actions = {
                            TopBarNotificationButton(
                                unreadCount = 0,
                                onClick = showNoAnnouncements,
                            )
                            TopBarAvatarButton(
                                userName = uiState.userName,
                                isPro = uiState.isPro,
                                onClick = { selectTab(MmpBottomTab.Profile) },
                            )
                        },
                    )
                }
            }
        },
        offlineBanner = if (isSubRoute) {
            null
        } else {
            {
                MmpOfflineBanner(
                    isOffline = !uiState.isOnline,
                    pendingSyncCount = uiState.pendingSyncCount,
                    actionText = if (uiState.isOnline && uiState.pendingSyncCount > 0) "সিঙ্ক" else null,
                    onActionClick = onTriggerSync,
                )
            }
        },
        snackbarHost = {
            MmpSnackbarHost(hostState = snackbarHostState)
        },
        bottomBar = if (isSubRoute) {
            null
        } else {
            {
                MmpBottomNavigationBar(
                    selectedTab = currentTab,
                    onTabSelected = selectTab,
                )
            }
        },
    ) {
        NavDisplay(
            backStack = backStack,
            onBack = {
                if (backStack.size > 1) {
                    backStack.removeAt(backStack.lastIndex)
                }
            },
            modifier = Modifier.fillMaxSize(),
            entryProvider = entryProvider {
                entry<AppTabRoute.HomeTab> {
                    HomeTabContent(
                        uiState = uiState,
                        onNavigateToTab = selectTab,
                        onOpenPricing = navigateToPricing,
                        onProToolBlocked = { toolTitle -> proGateFeatureTitle = toolTitle },
                        onRefreshSubscription = onRefreshSubscription,
                    )
                }
                entry<AppTabRoute.ToolsTab> {
                    TabPlaceholderContent(
                        title = "টুলস",
                        subtitle = "জমি পরিমাপ, সরজমিন মাপ, বণ্টক, ট্রেসার, প্যান্টাগ্রাফ ও অন্যান্য সার্ভে টুলস।",
                        icon = MmpIcons.Compass,
                        badgeText = "১১টি টুল",
                    )
                }
                entry<AppTabRoute.SurveyorsTab> {
                    TabPlaceholderContent(
                        title = "সার্ভেয়ার",
                        subtitle = "জেলা ও উপজেলা অনুযায়ী যাচাইকৃত সার্ভেয়ার ডিরেক্টরি।",
                        icon = MmpIcons.Users,
                        badgeText = "অফলাইন ক্যাশ",
                    )
                }
                entry<AppTabRoute.CalculationsTab> {
                    TabPlaceholderContent(
                        title = "হিসাব",
                        subtitle = "সংরক্ষিত জমির হিসাব, সিঙ্ক অবস্থা ও পিডিএফ রিপোর্ট।",
                        icon = MmpIcons.FileText,
                        badgeText = "সিঙ্ক রেডি",
                    )
                }
                entry<AppTabRoute.ProfileTab> {
                    ProfileTabContent(
                        uiState = uiState,
                        onThemeModeSelected = onThemeModeSelected,
                        onOpenLogin = navigateToLogin,
                        onOpenRegister = { backStack.add(AuthRoute.Register) },
                        onOpenPricing = navigateToPricing,
                        onRefreshSubscription = onRefreshSubscription,
                        onTriggerSync = onTriggerSync,
                        onLogoutClick = onLogoutClick,
                    )
                }
                entry<SubscriptionRoute.Pricing> {
                    PricingScreen(
                        onNavigateBack = {
                            if (backStack.size > 1) {
                                backStack.removeAt(backStack.lastIndex)
                            }
                        },
                        onRequireLogin = navigateToLogin,
                    )
                }
                entry<AuthRoute.Login> {
                    val banner = pendingLoginBanner
                    LaunchedEffect(banner) {
                        if (banner != null) {
                            pendingLoginBanner = null
                        }
                    }
                    LoginScreen(
                        initialBannerMessage = banner,
                        onNavigateBack = {
                            if (backStack.size > 1) {
                                backStack.removeAt(backStack.lastIndex)
                            }
                        },
                        onNavigateToRegister = { backStack.add(AuthRoute.Register) },
                        onNavigateToForgotPassword = { backStack.add(AuthRoute.ForgotPassword) },
                        onAuthenticated = popAuthRoutes,
                    )
                }
                entry<AuthRoute.Register> {
                    RegisterScreen(
                        onNavigateBack = {
                            if (backStack.size > 1) {
                                backStack.removeAt(backStack.lastIndex)
                            }
                        },
                        onNavigateToLogin = {
                            if (backStack.size > 1 && backStack.lastOrNull() == AuthRoute.Register) {
                                backStack.removeAt(backStack.lastIndex)
                            }
                            navigateToLogin()
                        },
                        onNavigateToVerifyOtp = { email ->
                            backStack.add(AuthRoute.VerifyOtp(email))
                        },
                        onAuthenticated = popAuthRoutes,
                    )
                }
                entry<AuthRoute.VerifyOtp> { route ->
                    VerifyOtpScreen(
                        email = route.email,
                        onNavigateBack = {
                            if (backStack.size > 1) {
                                backStack.removeAt(backStack.lastIndex)
                            }
                        },
                        onAuthenticated = popAuthRoutes,
                    )
                }
                entry<AuthRoute.ForgotPassword> {
                    ForgotPasswordScreen(
                        onNavigateBack = {
                            if (backStack.size > 1) {
                                backStack.removeAt(backStack.lastIndex)
                            }
                        },
                        onPasswordResetCompleted = { messageBn ->
                            pendingLoginBanner = messageBn
                            while (backStack.size > 1 && backStack.lastOrNull() != AuthRoute.Login) {
                                backStack.removeAt(backStack.lastIndex)
                            }
                            if (backStack.lastOrNull() != AuthRoute.Login) {
                                backStack.add(AuthRoute.Login)
                            }
                        },
                    )
                }
            },
        )
    }

    val logoutPendingCount = uiState.logoutPendingCount
    if (logoutPendingCount != null) {
        SafeLogoutDialog(
            pendingCount = logoutPendingCount,
            isLoading = uiState.isLoggingOut,
            onSyncAndLogout = onSyncAndLogout,
            onForceLogout = onForceLogout,
            onDismiss = onDismissLogoutDialog,
        )
    }

    AppUpdateDialogHost(
        updateState = uiState.updateState,
        onOpenDownloadUrl = { url -> openDownloadUrl(context, url) },
        onDismissOptional = onDismissOptionalUpdate,
    )

    val blockedToolTitle = proGateFeatureTitle
    if (blockedToolTitle != null) {
        ProGateDialog(
            proAccessState = uiState.proAccessState,
            isAuthenticated = uiState.isAuthenticated,
            isOnline = uiState.isOnline,
            featureTitle = blockedToolTitle,
            isRefreshing = uiState.isRefreshingSubscription,
            onDismiss = { proGateFeatureTitle = null },
            onNavigateToPricing = navigateToPricing,
            onNavigateToLogin = navigateToLogin,
            onRefreshAccess = onRefreshSubscription,
        )
    }
}

@Composable
private fun TabTopBarHeader(tab: MmpBottomTab) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val (accent, subtitle) = when (tab) {
        MmpBottomTab.Surveyors -> colors.plum to "সার্ভেয়ার ডিরেক্টরি"
        MmpBottomTab.Tools -> colors.primary to "১১টি সার্ভে ও ম্যাপ টুলস"
        MmpBottomTab.Calculations -> colors.blueprint to "সংরক্ষিত হিসাব ও সিঙ্ক"
        MmpBottomTab.Profile -> colors.clay to "অ্যাকাউন্ট ও সেটিংস"
        MmpBottomTab.Home -> colors.primary to "মৌজা ম্যাপ প্রো"
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(MmpRadius.shapeMd)
                .background(accent.copy(alpha = 0.12f))
                .border(1.dp, accent.copy(alpha = 0.25f), MmpRadius.shapeMd),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = tab.selectedIcon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp),
            )
        }
        Column(
            modifier = Modifier.widthIn(max = 200.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = tab.labelBn,
                style = typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.foreground,
                maxLines = 1,
            )
            Text(
                text = subtitle,
                style = typography.labelMedium,
                color = colors.mutedForeground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun HomeTopBarGreeting(
    userName: String?,
    isPro: Boolean,
    onClick: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val displayName = userName?.trim()?.takeIf { it.isNotEmpty() } ?: "মৌজা ম্যাপ প্রো"
    val initial = displayName.first().uppercase()
    val rainbowRing = Brush.sweepGradient(
        listOf(
            colors.primary,
            colors.blueprint,
            colors.plum,
            colors.clay,
            colors.gold,
            colors.primary,
        ),
    )

    Row(
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(end = MmpSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
    ) {
        if (isPro) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(rainbowRing)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(colors.card)
                    .padding(1.5.dp)
                    .clip(CircleShape)
                    .background(colors.accent),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = initial,
                    style = typography.titleLarge,
                    color = colors.accentForeground,
                    maxLines = 1,
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.accent)
                    .border(1.dp, colors.border, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = initial,
                    style = typography.titleLarge,
                    color = colors.accentForeground,
                    maxLines = 1,
                )
            }
        }

        Column(
            modifier = Modifier.widthIn(max = 190.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "আসসালামু আলাইকুম",
                style = typography.labelMedium,
                color = colors.mutedForeground,
                maxLines = 1,
            )
            Text(
                text = displayName,
                style = typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.foreground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TopBarProPillButton(
    isPro: Boolean,
    onClick: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val containerColor = if (isPro) colors.primary.copy(alpha = 0.14f) else colors.highlight
    val contentColor = if (isPro) colors.primary else colors.highlightForeground
    val borderColor = if (isPro) {
        colors.primary.copy(alpha = 0.30f)
    } else {
        colors.highlightForeground.copy(alpha = 0.16f)
    }

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
        ) {
            Icon(
                imageVector = MmpIcons.Crown,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = if (isPro) "PRO" else "প্রো",
                style = typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun TopBarNotificationButton(
    unreadCount: Int,
    onClick: () -> Unit,
) {
    val colors = MmpTheme.colors

    IconButton(
        onClick = onClick,
        modifier = Modifier.size(42.dp),
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(colors.muted),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = MmpIcons.Bell,
                contentDescription = "ঘোষণা ও বিজ্ঞপ্তি",
                tint = colors.foreground,
                modifier = Modifier.size(20.dp),
            )
            if (unreadCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(MmpSpacing.sm)
                        .clip(CircleShape)
                        .background(colors.clay),
                )
            }
        }
    }
}

@Composable
private fun TopBarAvatarButton(
    userName: String?,
    isPro: Boolean,
    onClick: () -> Unit,
) {
    val colors = MmpTheme.colors
    val initial = userName?.trim()?.firstOrNull()?.uppercase() ?: "ম"
    val rainbowRing = Brush.sweepGradient(
        listOf(
            colors.primary,
            colors.blueprint,
            colors.plum,
            colors.clay,
            colors.gold,
            colors.primary,
        ),
    )

    IconButton(
        onClick = onClick,
        modifier = Modifier.size(48.dp),
    ) {
        if (isPro) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(rainbowRing)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(colors.card)
                    .padding(1.5.dp)
                    .clip(CircleShape)
                    .background(colors.accent),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = initial,
                    style = MmpTheme.typography.titleLarge,
                    color = colors.accentForeground,
                    maxLines = 1,
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.accent)
                    .border(1.dp, colors.border, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = initial,
                    style = MmpTheme.typography.titleLarge,
                    color = colors.accentForeground,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun MmpBottomNavigationBar(
    selectedTab: MmpBottomTab,
    onTabSelected: (MmpBottomTab) -> Unit,
) {
    val colors = MmpTheme.colors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.card)
            .navigationBarsPadding(),
    ) {
        HorizontalDivider(thickness = 1.dp, color = colors.border)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            MmpBottomTab.entries.forEach { tab ->
                if (tab == MmpBottomTab.Tools) {
                    ToolsTabItem(
                        tab = tab,
                        isSelected = tab == selectedTab,
                        onClick = { onTabSelected(tab) },
                    )
                } else {
                    BottomTabItem(
                        tab = tab,
                        isSelected = tab == selectedTab,
                        onClick = { onTabSelected(tab) },
                    )
                }
            }
        }
    }
}

@Composable
private fun RowScope.BottomTabItem(
    tab: MmpBottomTab,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val iconColor by animateColorAsState(
        targetValue = if (isSelected) colors.primary else colors.mutedForeground,
        label = "bottomTabIconColor",
    )
    val labelColor by animateColorAsState(
        targetValue = if (isSelected) colors.primary else colors.foreground,
        label = "bottomTabLabelColor",
    )

    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxSize()
            .clickable(
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(vertical = MmpSpacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = if (isSelected) tab.selectedIcon else tab.icon,
            contentDescription = tab.labelBn,
            tint = iconColor,
            modifier = Modifier.size(21.dp),
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = tab.labelBn,
            style = typography.labelMedium,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun RowScope.ToolsTabItem(
    tab: MmpBottomTab,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val labelColor by animateColorAsState(
        targetValue = if (isSelected) colors.primary else colors.foreground,
        label = "toolsTabLabelColor",
    )

    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxSize()
            .clickable(
                role = Role.Tab,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-18).dp)
                .size(50.dp)
                .shadow(
                    elevation = 6.dp,
                    shape = CircleShape,
                    clip = false,
                    ambientColor = colors.primary,
                    spotColor = colors.primary,
                )
                .clip(CircleShape)
                .background(colors.card)
                .padding(3.dp)
                .clip(CircleShape)
                .background(colors.primary),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = MmpIcons.Ruler,
                contentDescription = tab.labelBn,
                tint = colors.primaryForeground,
                modifier = Modifier.size(22.dp),
            )
        }
        Text(
            text = tab.labelBn,
            style = typography.labelMedium,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = MmpSpacing.xs),
        )
    }
}

@Composable
private fun TabPlaceholderContent(
    title: String,
    subtitle: String,
    icon: ImageVector,
    badgeText: String,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.lg),
    ) {
        MmpCard(
            variant = MmpCardVariant.Outlined,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MmpTheme.typography.titleLarge,
                    color = MmpTheme.colors.cardForeground,
                )
                MmpBadge(
                    text = badgeText,
                    variant = MmpBadgeVariant.Free,
                )
            }
        }

        MmpEmptyState(
            title = title,
            subtitle = subtitle,
            icon = icon,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun AppUpdateDialogHost(
    updateState: AppUpdateState,
    onOpenDownloadUrl: (String) -> Unit,
    onDismissOptional: () -> Unit,
) {
    when (updateState) {
        AppUpdateState.None -> Unit
        is AppUpdateState.ForceUpdate -> {
            MmpDialog(
                onDismissRequest = {},
                title = "নতুন আপডেট আবশ্যক",
                subtitle = "সংস্করণ ${updateState.latestVersion}",
                showCloseButton = false,
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
                footer = {
                    MmpButton(
                        text = "আপডেট করুন",
                        variant = MmpButtonVariant.Primary,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onOpenDownloadUrl(updateState.downloadUrl) },
                    )
                },
            ) {
                Text(
                    text = updateState.releaseNotes?.takeIf { it.isNotBlank() }
                        ?: "অ্যাপটি ব্যবহার চালিয়ে যেতে সর্বশেষ সংস্করণে (${updateState.latestVersion}) আপডেট করুন।",
                    style = MmpTheme.typography.bodyLarge,
                    color = MmpTheme.colors.popoverForeground,
                )
            }
        }
        is AppUpdateState.OptionalUpdate -> {
            MmpConfirmationDialog(
                title = "নতুন আপডেট পাওয়া গেছে",
                message = updateState.releaseNotes?.takeIf { it.isNotBlank() }
                    ?: "নতুন সংস্করণ (${updateState.latestVersion}) পাওয়া গেছে। আপনি কি এখনই আপডেট করতে চান?",
                confirmText = "আপডেট করুন",
                dismissText = "পরে",
                icon = Icons.Outlined.SystemUpdate,
                onConfirm = {
                    onDismissOptional()
                    onOpenDownloadUrl(updateState.downloadUrl)
                },
                onDismiss = onDismissOptional,
            )
        }
    }
}

private fun openDownloadUrl(context: Context, rawUrl: String) {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty()) return
    val intent = Intent(Intent.ACTION_VIEW, trimmed.toUri()).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    }
}
