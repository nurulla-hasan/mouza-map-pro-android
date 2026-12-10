package com.mouzamappro.app.navigation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.mouzamappro.app.MainEffect
import com.mouzamappro.app.MainUiState
import com.mouzamappro.core.designsystem.common.BengaliNumberFormatter
import com.mouzamappro.core.designsystem.common.Logo
import com.mouzamappro.core.designsystem.common.LogoSize
import com.mouzamappro.core.designsystem.common.LogoVariant
import com.mouzamappro.core.designsystem.common.OfflineBanner
import com.mouzamappro.core.designsystem.common.ScreenScaffold
import com.mouzamappro.core.designsystem.common.TopBar
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.theme.MmpThemeMode
import com.mouzamappro.core.designsystem.ui.AppSnackbarHost
import com.mouzamappro.core.designsystem.ui.SnackbarTone
import com.mouzamappro.core.designsystem.ui.showAppSnackbar
import com.mouzamappro.feature.auth.presentation.ForgotPasswordScreen
import com.mouzamappro.feature.auth.presentation.LoginScreen
import com.mouzamappro.feature.auth.presentation.RegisterScreen
import com.mouzamappro.feature.auth.presentation.SafeLogoutDialog
import com.mouzamappro.feature.auth.presentation.VerifyOtpScreen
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
import com.mouzamappro.feature.tool.bontok.presentation.BontokScreen
import com.mouzamappro.feature.tool.inheritance.presentation.InheritanceCalculatorScreen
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
        if (backStack.lastOrNull() != tab.route) {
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

    val latestUiState by rememberUpdatedState(uiState)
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
        if (!latestUiState.isAuthenticated) {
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
        if (!latestUiState.isAuthenticated) {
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

    val navigateToInheritanceCalculator: () -> Unit = {
        if (backStack.lastOrNull() != ToolRoute.InheritanceCalculator) {
            backStack.add(ToolRoute.InheritanceCalculator)
        }
    }

    val navigateToBontokSheet: () -> Unit = {
        if (backStack.lastOrNull() != ToolRoute.BontokSheet) {
            backStack.add(ToolRoute.BontokSheet)
        }
    }

    val showErrorSnackbar: (String) -> Unit = { messageBn ->
        coroutineScope.launch {
            snackbarHostState.showAppSnackbar(
                message = messageBn,
                tone = SnackbarTone.Error,
            )
        }
    }

    val launchDialer: (String) -> Unit = { phone ->
        openDialer(context, phone) {
            showErrorSnackbar("ফোন কল অ্যাপ খোলা যায়নি")
        }
    }

    val launchWhatsApp: (String) -> Unit = { url ->
        openExternalUrl(context, url) {
            showErrorSnackbar("হোয়াটসঅ্যাপ খোলা যায়নি")
        }
    }

    val launchHttpUrl: (String, String) -> Unit = { url, errorMessage ->
        openExternalHttpUrl(context, url) {
            showErrorSnackbar(errorMessage)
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

    val navDisplayContent = remember(backStack) {
        movableContentOf { currentUiState: MainUiState, currentIsSurveyorRole: Boolean ->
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
                            uiState = currentUiState,
                            homeState = homeState,
                            onNavigateToTab = selectTab,
                            onOpenUnitConverter = navigateToUnitConverter,
                            onOpenBontokSheet = navigateToBontokSheet,
                            onRequireLogin = navigateToLogin,
                            onOpenPricing = navigateToPricing,
                            onProToolBlocked = { toolTitle -> proGateFeatureTitle = toolTitle },
                            onRefreshSubscription = onRefreshSubscription,
                            onSurveyorClick = navigateToSurveyorDetail,
                            onRefreshHome = {
                                homeViewModel.refresh()
                                onRefreshBroadcasts()
                                if (currentUiState.isAuthenticated) {
                                    onRefreshProfileSilently()
                                }
                            },
                            onBroadcastBannerClick = { announcement ->
                                requestNotificationPermissionIfNeeded()
                                onMarkBroadcastSeen(announcement.id)
                                val safeUrl = announcement.actionUrl.toSafeBroadcastUrlOrNull()
                                if (safeUrl != null) {
                                    launchHttpUrl(safeUrl, "লিংক খোলা যায়নি")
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
                            isPro = currentUiState.isPro,
                            onOpenUnitConverter = navigateToUnitConverter,
                            onOpenInheritanceCalculator = navigateToInheritanceCalculator,
                            onOpenBontokSheet = navigateToBontokSheet,
                            onOpenAllMouzaMaps = {
                                launchHttpUrl(
                                    "https://drive.google.com/drive/folders/1r0ryb1SyCeYV-41CM1WweokGDKT5t9RB",
                                    "মৌজা ম্যাপ লিংক খোলা যায়নি",
                                )
                            },
                            onProToolBlocked = { toolTitle -> proGateFeatureTitle = toolTitle },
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
                    entry<ToolRoute.InheritanceCalculator> {
                        InheritanceCalculatorScreen(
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
                    entry<ToolRoute.BontokSheet> {
                        BontokScreen(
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
                            isOnline = currentUiState.isOnline,
                            isSurveyor = currentUiState.isAuthenticated && currentIsSurveyorRole,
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
                            isAuthenticated = currentUiState.isAuthenticated,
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
                        if (!currentUiState.isAuthenticated) {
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
                        if (!currentUiState.isAuthenticated) {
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
                            isAuthenticated = currentUiState.isAuthenticated,
                            currentUserId = currentUiState.userId,
                            isPro = currentUiState.isPro,
                            isOnline = currentUiState.isOnline,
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
                            uiState = currentUiState,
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
    }

    if (isSubRoute) {
        Box(modifier = modifier.fillMaxSize()) {
            navDisplayContent(uiState, isSurveyorRole)
            AppSnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .imePadding(),
            )
        }
    } else {
        ScreenScaffold(
            modifier = modifier,
            applyBottomBarNavigationPadding = false,
            contentPadding = PaddingValues(0.dp),
            topBar = {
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
            },
            offlineBanner = if (uiState.isOnline && uiState.pendingSyncCount == 0) {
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
            bottomBar = {
                MmpBottomNavigationBar(
                    selectedTab = currentTab,
                    onTabSelected = selectTab,
                )
            },
        ) {
            navDisplayContent(uiState, isSurveyorRole)
        }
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
        onOpenDownloadUrl = { url ->
            openDownloadUrl(context, url) {
                showErrorSnackbar("আপডেট লিংক খোলা যায়নি")
            }
        },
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
                        launchHttpUrl(effect.url, "লিংক খোলা যায়নি")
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
            .defaultMinSize(minHeight = 48.dp)
            .clip(MmpRadius.shapeMd)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(end = MmpSpacing.xs, top = MmpSpacing.xs, bottom = MmpSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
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
            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            shape = MmpRadius.shapeMd,
            color = colors.card,
            contentColor = colors.foreground,
            border = BorderStroke(1.dp, colors.border),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = MmpSpacing.sm, vertical = MmpSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Login,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "লগইন",
                    style = typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.foreground,
                    maxLines = 1,
                )
            }
        }
    } else {
        Box(
            modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onProfileClick),
            contentAlignment = Alignment.Center,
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
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(MmpRadius.shapeMd)
            .clickable(
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier.size(40.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(MmpRadius.shapeMd)
                    .background(colors.muted.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = MmpIcons.Bell,
                    contentDescription = "ঘোষণা ও বিজ্ঞপ্তি",
                    tint = colors.mutedForeground,
                    modifier = Modifier.size(18.dp),
                )
            }
            if (unreadCount > 0) {
                val badgeCountBn = BengaliNumberFormatter.toBengaliDigits(
                    unreadCount.coerceAtMost(99).toString(),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp)
                        .clip(CircleShape)
                        .background(colors.destructive)
                        .padding(horizontal = MmpSpacing.xs),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = badgeCountBn,
                        style = typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.destructiveForeground,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
