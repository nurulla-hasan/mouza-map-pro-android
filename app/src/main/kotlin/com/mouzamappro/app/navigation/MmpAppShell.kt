package com.mouzamappro.app.navigation

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.outlined.Login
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.mouzamappro.app.MainEffect
import com.mouzamappro.app.MainUiState
import com.mouzamappro.app.version.AppUpdateState
import com.mouzamappro.core.designsystem.common.ConfirmationModal
import com.mouzamappro.core.designsystem.common.EmptyState
import com.mouzamappro.core.designsystem.common.Logo
import com.mouzamappro.core.designsystem.common.LogoSize
import com.mouzamappro.core.designsystem.common.LogoVariant
import com.mouzamappro.core.designsystem.common.Modal
import com.mouzamappro.core.designsystem.common.OfflineBanner
import com.mouzamappro.core.designsystem.common.PagePadding
import com.mouzamappro.core.designsystem.common.PageWrapper
import com.mouzamappro.core.designsystem.common.ScreenScaffold
import com.mouzamappro.core.designsystem.common.TopBar
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.theme.MmpThemeMode
import com.mouzamappro.core.designsystem.ui.AppSnackbarHost
import com.mouzamappro.core.designsystem.ui.Badge
import com.mouzamappro.core.designsystem.ui.BadgeVariant
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Card
import com.mouzamappro.core.designsystem.ui.CardVariant
import com.mouzamappro.core.designsystem.ui.SnackbarTone
import com.mouzamappro.core.designsystem.ui.showAppSnackbar
import com.mouzamappro.feature.auth.presentation.ForgotPasswordScreen
import com.mouzamappro.feature.auth.presentation.LoginScreen
import com.mouzamappro.feature.auth.presentation.RegisterScreen
import com.mouzamappro.feature.auth.presentation.SafeLogoutDialog
import com.mouzamappro.feature.auth.presentation.VerifyOtpScreen
import com.mouzamappro.feature.broadcast.domain.BroadcastAnnouncement
import com.mouzamappro.feature.broadcast.presentation.BroadcastEffect
import com.mouzamappro.feature.broadcast.presentation.BroadcastInboxSheet
import com.mouzamappro.feature.broadcast.presentation.BroadcastViewModel
import com.mouzamappro.feature.broadcast.presentation.toSafeBroadcastUrlOrNull
import com.mouzamappro.feature.calculation.presentation.CalculationsScreen
import com.mouzamappro.feature.profile.presentation.ChangePasswordSheet
import com.mouzamappro.feature.profile.presentation.ProfileAvatar
import com.mouzamappro.feature.profile.presentation.ProfileEditScreen
import com.mouzamappro.feature.profile.presentation.ProfileEffect
import com.mouzamappro.feature.profile.presentation.ProfileViewModel
import com.mouzamappro.feature.subscription.presentation.PricingScreen
import com.mouzamappro.feature.subscription.presentation.ProGateDialog
import com.mouzamappro.feature.surveyor.presentation.JoinAsSurveyorScreen
import com.mouzamappro.feature.surveyor.presentation.ManageSurveyorProfileScreen
import com.mouzamappro.feature.surveyor.presentation.SurveyorDetailScreen
import com.mouzamappro.feature.surveyor.presentation.SurveyorDirectoryScreen
import com.mouzamappro.feature.tool.unitconverter.presentation.UnitConverterScreen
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
    onRefreshProfileSilently: () -> Unit = {},
    onLogoutClick: () -> Unit,
    onSyncAndLogout: () -> Unit,
    onForceLogout: () -> Unit,
    onDismissLogoutDialog: () -> Unit,
    onMarkBroadcastSeen: (String) -> Unit = {},
    onDismissBroadcast: (String) -> Unit = {},
    onRefreshBroadcasts: () -> Unit = {},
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
    var isBroadcastInboxOpen by rememberSaveable { mutableStateOf(false) }
    var hasRequestedNotificationPermission by rememberSaveable { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { _ ->
        // Permission denial never blocks in-app broadcast inbox or banner UX.
    }

    val requestNotificationPermissionIfNeeded: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasRequestedNotificationPermission) {
            val isGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            hasRequestedNotificationPermission = true
            if (!isGranted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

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

    val navigateToEditProfile: () -> Unit = {
        if (backStack.lastOrNull() != ProfileRoute.EditProfile) {
            backStack.add(ProfileRoute.EditProfile)
        }
    }

    val isSurveyorRole = (uiState.userProfile?.role?.takeIf { it.isNotBlank() } ?: uiState.userRole)
        ?.trim()
        ?.uppercase() == "SURVEYOR"

    val navigateToSurveyorDetail: (String) -> Unit = { slug ->
        val target = SurveyorRoute.Detail(slug)
        if (backStack.lastOrNull() != target) {
            backStack.add(target)
        }
    }

    val navigateToJoinAsSurveyor: () -> Unit = {
        if (!uiState.isAuthenticated) {
            coroutineScope.launch {
                snackbarHostState.showAppSnackbar(
                    message = "সার্ভেয়ার হিসেবে আবেদন করতে অনুগ্রহ করে সাইন ইন করুন",
                    tone = SnackbarTone.Warning,
                )
            }
            navigateToLogin()
        } else if (backStack.lastOrNull() != SurveyorRoute.JoinAsSurveyor) {
            backStack.add(SurveyorRoute.JoinAsSurveyor)
        }
    }

    val navigateToManageSurveyorProfile: () -> Unit = {
        if (!uiState.isAuthenticated) {
            coroutineScope.launch {
                snackbarHostState.showAppSnackbar(
                    message = "সার্ভেয়ার প্রোফাইল ম্যানেজ করতে অনুগ্রহ করে সাইন ইন করুন",
                    tone = SnackbarTone.Warning,
                )
            }
            navigateToLogin()
        } else if (backStack.lastOrNull() != SurveyorRoute.ManageProfile) {
            backStack.add(SurveyorRoute.ManageProfile)
        }
    }

    val navigateToUnitConverter: () -> Unit = {
        if (backStack.lastOrNull() != ToolRoute.UnitConverter) {
            backStack.add(ToolRoute.UnitConverter)
        }
    }

    val launchDialer: (String) -> Unit = { phone ->
        openDialer(context, phone) {
            coroutineScope.launch {
                snackbarHostState.showAppSnackbar(
                    message = "ফোন কল অ্যাপ খোলা যায়নি",
                    tone = SnackbarTone.Error,
                )
            }
        }
    }

    val launchWhatsApp: (String) -> Unit = { url ->
        openExternalUrl(context, url) {
            coroutineScope.launch {
                snackbarHostState.showAppSnackbar(
                    message = "হোয়াটসঅ্যাপ খোলা যায়নি",
                    tone = SnackbarTone.Error,
                )
            }
        }
    }

    val popAuthRoutes: () -> Unit = {
        while (backStack.size > 1 && backStack.lastOrNull().isAuthRoute()) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    val openBroadcastInbox: () -> Unit = {
        requestNotificationPermissionIfNeeded()
        isBroadcastInboxOpen = true
        onRefreshBroadcasts()
    }

    LaunchedEffect(effects) {
        effects.collect { effect ->
            when (effect) {
                is MainEffect.ShowSessionRevoked -> {
                    navigateToLogin()
                    snackbarHostState.showAppSnackbar(
                        message = effect.messageBn,
                        tone = SnackbarTone.Error,
                    )
                }

                is MainEffect.ShowSnackbar -> {
                    snackbarHostState.showAppSnackbar(
                        message = effect.messageBn,
                        tone = if (effect.isError) SnackbarTone.Error else SnackbarTone.Success,
                    )
                }

                MainEffect.OpenLoginForGoogleCallback -> {
                    navigateToLogin()
                }
            }
        }
    }

    ScreenScaffold(
        modifier = modifier,
        applyBottomBarNavigationPadding = false,
        contentPadding = PaddingValues(0.dp),
        contentWindowInsets = if (isSubRoute) WindowInsets(0, 0, 0, 0) else WindowInsets.safeDrawing,
        topBar = if (isSubRoute) {
            null
        } else {
            {
                val colors = MmpTheme.colors
                TopBar(
                    title = "",
                    containerColor = colors.card,
                    shadowElevation = if (colors.isDark) 0.dp else 4.dp,
                    showBottomDivider = false,
                    leadingContent = {
                        ShellTopBarBrand(
                            currentTab = currentTab,
                            onClick = { selectTab(MmpBottomTab.Home) },
                        )
                    },
                    actions = {
                        TopBarNotificationButton(
                            unreadCount = uiState.unreadBroadcastCount,
                            onClick = openBroadcastInbox,
                        )
                        TopBarAccountAction(
                            isAuthenticated = uiState.isAuthenticated,
                            userName = uiState.userProfile?.name?.takeIf { it.isNotBlank() } ?: uiState.userName,
                            imageUrl = uiState.userProfile?.imageUrl,
                            isPro = uiState.isPro,
                            onLoginClick = navigateToLogin,
                            onProfileClick = { selectTab(MmpBottomTab.Profile) },
                        )
                    },
                )
            }
        },
        offlineBanner = if (isSubRoute || (uiState.isOnline && uiState.pendingSyncCount == 0)) {
            null
        } else {
            {
                OfflineBanner(
                    isOffline = !uiState.isOnline,
                    pendingSyncCount = uiState.pendingSyncCount,
                    actionText = if (uiState.isOnline && uiState.pendingSyncCount > 0) "সিঙ্ক" else null,
                    onActionClick = onTriggerSync,
                )
            }
        },
        snackbarHost = {
            AppSnackbarHost(hostState = snackbarHostState)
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
                    val homeViewModel: HomeViewModel = hiltViewModel()
                    val homeState by homeViewModel.uiState.collectAsStateWithLifecycle()

                    HomeTabContent(
                        uiState = uiState,
                        homeState = homeState,
                        onNavigateToTab = selectTab,
                        onOpenUnitConverter = navigateToUnitConverter,
                        onRequireLogin = navigateToLogin,
                        onOpenPricing = navigateToPricing,
                        onProToolBlocked = { toolTitle -> proGateFeatureTitle = toolTitle },
                        onRefreshSubscription = onRefreshSubscription,
                        onSurveyorClick = navigateToSurveyorDetail,
                        onRefreshHome = {
                            homeViewModel.refresh()
                            onRefreshBroadcasts()
                            if (uiState.isAuthenticated) {
                                onRefreshProfileSilently()
                            }
                        },
                        onBroadcastBannerClick = { announcement ->
                            requestNotificationPermissionIfNeeded()
                            onMarkBroadcastSeen(announcement.id)
                            val safeUrl = announcement.actionUrl.toSafeBroadcastUrlOrNull()
                            if (safeUrl != null) {
                                openExternalHttpUrl(context, safeUrl)
                            } else {
                                openBroadcastInbox()
                            }
                        },
                        onDismissBroadcastBanner = { announcement ->
                            onDismissBroadcast(announcement.id)
                        },
                    )
                }
                entry<AppTabRoute.ToolsTab> {
                    ToolsTabContent(
                        isPro = uiState.isPro,
                        onOpenUnitConverter = navigateToUnitConverter,
                        onOpenAllMouzaMaps = {
                            openExternalHttpUrl(
                                context,
                                "https://drive.google.com/drive/folders/1r0ryb1SyCeYV-41CM1WweokGDKT5t9RB",
                            )
                        },
                        onComingSoonClick = { toolTitle ->
                            coroutineScope.launch {
                                snackbarHostState.showAppSnackbar(
                                    message = "$toolTitle — শীঘ্রই আসছে",
                                    tone = SnackbarTone.Success,
                                )
                            }
                        },
                    )
                }
                entry<ToolRoute.UnitConverter> {
                    UnitConverterScreen(
                        onNavigateBack = {
                            if (backStack.size > 1) {
                                backStack.removeAt(backStack.lastIndex)
                            }
                        },
                        onShowSnackbar = { messageBn, isError ->
                            coroutineScope.launch {
                                snackbarHostState.showAppSnackbar(
                                    message = messageBn,
                                    tone = if (isError) SnackbarTone.Error else SnackbarTone.Success,
                                )
                            }
                        },
                    )
                }
                entry<AppTabRoute.SurveyorsTab> {
                    SurveyorDirectoryScreen(
                        isOnline = uiState.isOnline,
                        isSurveyor = uiState.isAuthenticated && isSurveyorRole,
                        onSurveyorClick = navigateToSurveyorDetail,
                        onCallSurveyor = launchDialer,
                        onWhatsAppSurveyor = launchWhatsApp,
                        onJoinAsSurveyor = navigateToJoinAsSurveyor,
                        onManageSurveyorProfile = navigateToManageSurveyorProfile,
                    )
                }
                entry<SurveyorRoute.Detail> { route ->
                    SurveyorDetailScreen(
                        slug = route.slug,
                        isAuthenticated = uiState.isAuthenticated,
                        onNavigateBack = {
                            if (backStack.size > 1) {
                                backStack.removeAt(backStack.lastIndex)
                            }
                        },
                        onRequireLogin = navigateToLogin,
                        onCallSurveyor = launchDialer,
                        onWhatsAppSurveyor = launchWhatsApp,
                    )
                }
                entry<SurveyorRoute.JoinAsSurveyor> {
                    val popBack = {
                        if (backStack.size > 1) {
                            backStack.removeAt(backStack.lastIndex)
                        }
                    }
                    if (!uiState.isAuthenticated) {
                        SurveyorAuthRequiredGuardScreen(
                            title = "সার্ভেয়ার হিসেবে যোগ দিন",
                            subtitle = "সার্ভেয়ার আবেদন জমা দেওয়ার জন্য অনুগ্রহ করে আপনার অ্যাকাউন্টে সাইন ইন করুন।",
                            onNavigateBack = popBack,
                            onRequireLogin = navigateToLogin,
                        )
                    } else {
                        JoinAsSurveyorScreen(
                            onNavigateBack = popBack,
                            onApplicationSubmitted = onRefreshProfileSilently,
                        )
                    }
                }
                entry<SurveyorRoute.ManageProfile> {
                    val popBack = {
                        if (backStack.size > 1) {
                            backStack.removeAt(backStack.lastIndex)
                        }
                    }
                    if (!uiState.isAuthenticated) {
                        SurveyorAuthRequiredGuardScreen(
                            title = "সার্ভেয়ার প্রোফাইল ম্যানেজ",
                            subtitle = "সার্ভেয়ার প্রোফাইল দেখার ও সম্পাদনার জন্য অনুগ্রহ করে সাইন ইন করুন।",
                            onNavigateBack = popBack,
                            onRequireLogin = navigateToLogin,
                        )
                    } else {
                        ManageSurveyorProfileScreen(
                            onNavigateBack = popBack,
                            onViewPublicProfile = navigateToSurveyorDetail,
                            onProfileUpdated = onRefreshProfileSilently,
                        )
                    }
                }
                entry<AppTabRoute.CalculationsTab> {
                    CalculationsScreen(
                        isAuthenticated = uiState.isAuthenticated,
                        currentUserId = uiState.userId,
                        isPro = uiState.isPro,
                        isOnline = uiState.isOnline,
                        onRequireLogin = navigateToLogin,
                        onRequirePro = { featureTitle -> proGateFeatureTitle = featureTitle },
                        onOpenInMap = {
                            coroutineScope.launch {
                                snackbarHostState.showAppSnackbar(
                                    message = "শীঘ্রই আসছে — Wave 2/3 টুল শীঘ্রই যুক্ত হবে",
                                    tone = SnackbarTone.Success,
                                )
                            }
                        },
                        onCreateNakshaSheet = {
                            coroutineScope.launch {
                                snackbarHostState.showAppSnackbar(
                                    message = "শীঘ্রই আসছে — Wave 2/3 টুল শীঘ্রই যুক্ত হবে",
                                    tone = SnackbarTone.Success,
                                )
                            }
                        },
                        onStartNewMeasurement = { selectTab(MmpBottomTab.Tools) },
                        onShowSnackbar = { messageBn, isError ->
                            coroutineScope.launch {
                                snackbarHostState.showAppSnackbar(
                                    message = messageBn,
                                    tone = if (isError) SnackbarTone.Error else SnackbarTone.Success,
                                )
                            }
                        },
                    )
                }
                entry<AppTabRoute.ProfileTab> {
                    val profileViewModel: ProfileViewModel = hiltViewModel()
                    val profileUiState by profileViewModel.uiState.collectAsStateWithLifecycle()

                    LaunchedEffect(profileViewModel) {
                        profileViewModel.effects.collect { effect ->
                            when (effect) {
                                is ProfileEffect.ShowSnackbar -> {
                                    snackbarHostState.showAppSnackbar(
                                        message = effect.messageBn,
                                        tone = if (effect.isError) {
                                            SnackbarTone.Error
                                        } else {
                                            SnackbarTone.Success
                                        },
                                    )
                                }

                                ProfileEffect.ProfileSaved -> Unit
                            }
                        }
                    }

                    ProfileTabContent(
                        uiState = uiState,
                        onThemeModeSelected = onThemeModeSelected,
                        onOpenLogin = navigateToLogin,
                        onOpenRegister = { backStack.add(AuthRoute.Register) },
                        onOpenPricing = navigateToPricing,
                        onOpenEditProfile = navigateToEditProfile,
                        onOpenChangePassword = profileViewModel::openChangePasswordSheet,
                        onJoinAsSurveyor = navigateToJoinAsSurveyor,
                        onManageSurveyorProfile = navigateToManageSurveyorProfile,
                        onRefreshSubscription = onRefreshSubscription,
                        onRefreshProfile = onRefreshProfileSilently,
                        onTriggerSync = onTriggerSync,
                        onLogoutClick = onLogoutClick,
                    )

                    if (profileUiState.isChangePasswordSheetOpen) {
                        ChangePasswordSheet(
                            oldPassword = profileUiState.oldPassword,
                            newPassword = profileUiState.newPassword,
                            confirmPassword = profileUiState.confirmPassword,
                            fieldErrors = profileUiState.passwordFieldErrors,
                            bannerError = profileUiState.passwordBannerError,
                            isLoading = profileUiState.isChangingPassword,
                            onOldPasswordChanged = profileViewModel::onOldPasswordChanged,
                            onNewPasswordChanged = profileViewModel::onNewPasswordChanged,
                            onConfirmPasswordChanged = profileViewModel::onConfirmPasswordChanged,
                            onSubmit = profileViewModel::submitChangePassword,
                            onDismiss = profileViewModel::dismissChangePasswordSheet,
                        )
                    }
                }
                entry<ProfileRoute.EditProfile> {
                    ProfileEditScreen(
                        onNavigateBack = {
                            if (backStack.size > 1) {
                                backStack.removeAt(backStack.lastIndex)
                            }
                        },
                        onShowSnackbar = { messageBn, isError ->
                            coroutineScope.launch {
                                snackbarHostState.showAppSnackbar(
                                    message = messageBn,
                                    tone = if (isError) {
                                        SnackbarTone.Error
                                    } else {
                                        SnackbarTone.Success
                                    },
                                )
                            }
                        },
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

    if (isBroadcastInboxOpen) {
        val broadcastViewModel: BroadcastViewModel = hiltViewModel()
        val broadcastUiState by broadcastViewModel.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(broadcastViewModel) {
            broadcastViewModel.effects.collect { effect ->
                when (effect) {
                    is BroadcastEffect.ShowSnackbar -> {
                        snackbarHostState.showAppSnackbar(
                            message = effect.messageBn,
                            tone = if (effect.isError) SnackbarTone.Error else SnackbarTone.Success,
                        )
                    }

                    is BroadcastEffect.OpenExternalUrl -> {
                        openExternalHttpUrl(context, effect.url)
                    }
                }
            }
        }

        BroadcastInboxSheet(
            uiState = broadcastUiState,
            onDismiss = { isBroadcastInboxOpen = false },
            onRefresh = broadcastViewModel::refresh,
            onMarkSeen = broadcastViewModel::markSeen,
            onMarkAllSeen = broadcastViewModel::markAllSeen,
            onDismissBroadcast = broadcastViewModel::dismiss,
            onOpenActionUrl = broadcastViewModel::openActionUrl,
        )
    }
}

@Composable
private fun ShellTopBarBrand(
    currentTab: MmpBottomTab,
    onClick: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val isHome = currentTab == MmpBottomTab.Home

    Row(
        modifier = Modifier
            .clip(MmpRadius.shapeMd)
            .clickable(onClick = onClick)
            .padding(end = MmpSpacing.xs, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Logo(
            variant = LogoVariant.Compact,
            size = LogoSize.Medium,
        )

        Column(
            modifier = Modifier.widthIn(max = 200.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
        ) {
            Text(
                text = if (isHome) "মৌজা ম্যাপ প্রো" else currentTab.labelBn,
                style = typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.foreground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "ডিজিটাল ল্যান্ড প্ল্যাটফর্ম",
                style = typography.labelMedium,
                color = colors.mutedForeground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TopBarAccountAction(
    isAuthenticated: Boolean,
    userName: String?,
    imageUrl: String?,
    isPro: Boolean,
    onLoginClick: () -> Unit,
    onProfileClick: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    if (!isAuthenticated) {
        Surface(
            onClick = onLoginClick,
            shape = MmpRadius.shapeMd,
            color = colors.card,
            contentColor = colors.foreground,
            border = BorderStroke(1.dp, colors.border),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Login,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "লগইন",
                    style = typography.labelLarge.copy(fontSize = 12.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = colors.foreground,
                    maxLines = 1,
                )
            }
        }
    } else {
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .clickable(onClick = onProfileClick),
        ) {
            ProfileAvatar(
                name = userName?.trim()?.takeIf { it.isNotEmpty() },
                imageUrl = imageUrl,
                isPro = isPro,
                size = 40.dp,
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
    val typography = MmpTheme.typography

    Box(
        modifier = Modifier.size(36.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(MmpRadius.shapeMd)
                .background(colors.muted.copy(alpha = 0.7f))
                .clickable(
                    role = Role.Button,
                    onClick = onClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = MmpIcons.Bell,
                contentDescription = "ঘোষণা ও বিজ্ঞপ্তি",
                tint = colors.mutedForeground,
                modifier = Modifier.size(17.dp),
            )
        }
        if (unreadCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 1.dp, y = (-1).dp)
                    .size(15.dp)
                    .clip(CircleShape)
                    .background(colors.destructive),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = unreadCount.coerceAtMost(99).toString(),
                    style = typography.labelMedium.copy(fontSize = 9.sp),
                    fontWeight = FontWeight.Bold,
                    color = colors.primaryForeground,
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
                .height(58.dp),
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
        targetValue = if (isSelected) colors.primary else colors.mutedForeground,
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
            style = typography.labelMedium.copy(fontSize = 11.sp),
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
        targetValue = if (isSelected) colors.primary else colors.mutedForeground,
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
                .offset(y = (-16).dp)
                .size(52.dp)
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
                modifier = Modifier.size(23.dp),
            )
        }
        Text(
            text = tab.labelBn,
            style = typography.labelMedium.copy(fontSize = 11.sp),
            fontWeight = FontWeight.SemiBold,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 5.dp),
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
    PageWrapper(
        modifier = Modifier.fillMaxSize(),
        padding = PagePadding.Compact,
        scrollable = true,
    ) {
        Card(
            variant = CardVariant.Outlined,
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
                Badge(
                    text = badgeText,
                    variant = BadgeVariant.Free,
                )
            }
        }

        EmptyState(
            title = title,
            description = subtitle,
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
            Modal(
                open = true,
                onDismissRequest = {},
                title = "নতুন আপডেট আবশ্যক",
                description = "সংস্করণ ${updateState.latestVersion}",
                showCloseButton = false,
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
                footer = {
                    Button(
                        text = "আপডেট করুন",
                        variant = ButtonVariant.Default,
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
            ConfirmationModal(
                open = true,
                onDismissRequest = onDismissOptional,
                onConfirm = {
                    onDismissOptional()
                    onOpenDownloadUrl(updateState.downloadUrl)
                },
                title = "নতুন আপডেট পাওয়া গেছে",
                description = updateState.releaseNotes?.takeIf { it.isNotBlank() }
                    ?: "নতুন সংস্করণ (${updateState.latestVersion}) পাওয়া গেছে। আপনি কি এখনই আপডেট করতে চান?",
                confirmText = "আপডেট করুন",
                cancelText = "পরে",
                media = {
                    Icon(
                        imageVector = Icons.Outlined.SystemUpdate,
                        contentDescription = null,
                        tint = MmpTheme.colors.primary,
                        modifier = Modifier.size(22.dp),
                    )
                },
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

private fun openExternalHttpUrl(context: Context, rawUrl: String) {
    val safeUrl = rawUrl.toSafeBroadcastUrlOrNull() ?: return
    val intent = Intent(Intent.ACTION_VIEW, safeUrl.toUri()).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching {
        context.startActivity(intent)
    }
}

private fun openDialer(
    context: Context,
    phone: String,
    onError: () -> Unit,
) {
    val trimmed = phone.trim()
    if (trimmed.isEmpty()) {
        onError()
        return
    }
    val intent = Intent(Intent.ACTION_DIAL, "tel:$trimmed".toUri()).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        onError()
    } catch (_: SecurityException) {
        onError()
    }
}

private fun openExternalUrl(
    context: Context,
    rawUrl: String,
    onError: () -> Unit,
) {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty()) {
        onError()
        return
    }
    val intent = Intent(Intent.ACTION_VIEW, trimmed.toUri()).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        onError()
    } catch (_: SecurityException) {
        onError()
    }
}

@Composable
private fun SurveyorAuthRequiredGuardScreen(
    title: String,
    subtitle: String,
    onNavigateBack: () -> Unit,
    onRequireLogin: () -> Unit,
) {
    ScreenScaffold(
        topBar = {
            TopBar(
                title = title,
                showBottomDivider = false,
                onNavigateBack = onNavigateBack,
            )
        },
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            EmptyState(
                title = "সাইন ইন প্রয়োজন",
                description = subtitle,
                icon = MmpIcons.User,
                actionText = "সাইন ইন করুন",
                onActionClick = onRequireLogin,
            )
        }
    }
}
