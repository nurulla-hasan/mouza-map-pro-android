package com.mouzamappro.app.navigation

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.core.net.toUri
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.mouzamappro.app.BuildConfig
import com.mouzamappro.app.MainEffect
import com.mouzamappro.app.MainUiState
import com.mouzamappro.app.version.AppUpdateState
import com.mouzamappro.core.common.CoreCommonInfo
import com.mouzamappro.core.designsystem.component.MmpBadge
import com.mouzamappro.core.designsystem.component.MmpBadgeVariant
import com.mouzamappro.core.designsystem.component.MmpButton
import com.mouzamappro.core.designsystem.component.MmpButtonVariant
import com.mouzamappro.core.designsystem.component.MmpCard
import com.mouzamappro.core.designsystem.component.MmpCardVariant
import com.mouzamappro.core.designsystem.component.MmpConfirmationDialog
import com.mouzamappro.core.designsystem.component.MmpDialog
import com.mouzamappro.core.designsystem.component.MmpEmptyState
import com.mouzamappro.core.designsystem.component.MmpLogo
import com.mouzamappro.core.designsystem.component.MmpLogoSize
import com.mouzamappro.core.designsystem.component.MmpOfflineBanner
import com.mouzamappro.core.designsystem.component.MmpScreenScaffold
import com.mouzamappro.core.designsystem.component.MmpSnackbarHost
import com.mouzamappro.core.designsystem.component.MmpSnackbarTone
import com.mouzamappro.core.designsystem.component.MmpThemeToggle
import com.mouzamappro.core.designsystem.component.MmpTopBar
import com.mouzamappro.core.designsystem.component.showMmpSnackbar
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.theme.MmpThemeMode
import kotlinx.coroutines.flow.Flow

/** Root Navigation 3 5-tab Bengali shell for Mouza Map Pro. */
@Composable
fun MmpAppShell(
    uiState: MainUiState,
    effects: Flow<MainEffect>,
    onThemeModeSelected: (MmpThemeMode) -> Unit,
    onDismissOptionalUpdate: () -> Unit,
    onTriggerSync: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backStack = rememberNavBackStack(AppTabRoute.HomeTab)
    val currentRoute = backStack.lastOrNull()
    val currentTab = MmpBottomTab.fromRoute(currentRoute)
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(effects) {
        effects.collect { effect ->
            when (effect) {
                is MainEffect.ShowSessionRevoked -> {
                    snackbarHostState.showMmpSnackbar(
                        message = effect.messageBn,
                        tone = MmpSnackbarTone.Error,
                    )
                }
            }
        }
    }

    MmpScreenScaffold(
        modifier = modifier,
        topBar = {
            if (currentTab == MmpBottomTab.Home) {
                MmpTopBar(
                    title = "",
                    leadingContent = {
                        MmpLogo(size = MmpLogoSize.Small)
                    },
                    actions = {
                        MmpBadge(
                            text = "v${BuildConfig.VERSION_NAME}",
                            variant = MmpBadgeVariant.Pro,
                        )
                    },
                )
            } else {
                MmpTopBar(
                    title = currentTab.labelBn,
                    subtitle = CoreCommonInfo.APP_NAME_BN,
                    actions = {
                        MmpBadge(
                            text = "v${BuildConfig.VERSION_NAME}",
                            variant = MmpBadgeVariant.Pro,
                        )
                    },
                )
            }
        },
        offlineBanner = {
            MmpOfflineBanner(
                isOffline = !uiState.isOnline,
                pendingSyncCount = uiState.pendingSyncCount,
                actionText = if (uiState.isOnline && uiState.pendingSyncCount > 0) "সিঙ্ক" else null,
                onActionClick = onTriggerSync,
            )
        },
        snackbarHost = {
            MmpSnackbarHost(hostState = snackbarHostState)
        },
        bottomBar = {
            MmpBottomNavigationBar(
                selectedTab = currentTab,
                onTabSelected = { tab ->
                    if (currentRoute != tab.route) {
                        while (backStack.size > 1) {
                            backStack.removeAt(backStack.lastIndex)
                        }
                        if (tab.route != AppTabRoute.HomeTab) {
                            backStack.add(tab.route)
                        }
                    }
                },
            )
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
                    TabPlaceholderContent(
                        title = "হোম",
                        subtitle = "মৌজা ম্যাপ প্রো-তে স্বাগতম। দ্রুত সার্ভে টুলস ও সংরক্ষিত হিসাব এখানে পাওয়া যাবে।",
                        icon = Icons.Outlined.Home,
                        badgeText = "Wave 0 প্রস্তুত",
                    )
                }
                entry<AppTabRoute.ToolsTab> {
                    TabPlaceholderContent(
                        title = "টুলস",
                        subtitle = "জমি পরিমাপ, সরজমিন মাপ, বণ্টক, ট্রেসার, প্যান্টাগ্রাফ ও অন্যান্য সার্ভে টুলস।",
                        icon = Icons.Outlined.Calculate,
                        badgeText = "১১টি টুল",
                    )
                }
                entry<AppTabRoute.SurveyorsTab> {
                    TabPlaceholderContent(
                        title = "সার্ভেয়ার",
                        subtitle = "জেলা ও উপজেলা অনুযায়ী যাচাইকৃত সার্ভেয়ার ডিরেক্টরি।",
                        icon = Icons.Outlined.People,
                        badgeText = "অফলাইন ক্যাশ",
                    )
                }
                entry<AppTabRoute.CalculationsTab> {
                    TabPlaceholderContent(
                        title = "হিসাব",
                        subtitle = "সংরক্ষিত জমির হিসাব, সিঙ্ক অবস্থা ও পিডিএফ রিপোর্ট।",
                        icon = Icons.Outlined.ReceiptLong,
                        badgeText = "সিঙ্ক রেডি",
                    )
                }
                entry<AppTabRoute.ProfileTab> {
                    ProfileTabPlaceholder(
                        uiState = uiState,
                        onThemeModeSelected = onThemeModeSelected,
                    )
                }
            },
        )
    }

    AppUpdateDialogHost(
        updateState = uiState.updateState,
        onOpenDownloadUrl = { url -> openDownloadUrl(context, url) },
        onDismissOptional = onDismissOptionalUpdate,
    )
}

@Composable
private fun MmpBottomNavigationBar(
    selectedTab: MmpBottomTab,
    onTabSelected: (MmpBottomTab) -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(color = colors.border)
        NavigationBar(
            containerColor = colors.card,
            contentColor = colors.foreground,
            windowInsets = WindowInsets(0, 0, 0, 0),
        ) {
            MmpBottomTab.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                NavigationBarItem(
                    selected = isSelected,
                    onClick = { onTabSelected(tab) },
                    icon = {
                        Icon(
                            imageVector = if (isSelected) tab.selectedIcon else tab.icon,
                            contentDescription = tab.labelBn,
                        )
                    },
                    label = {
                        Text(
                            text = tab.labelBn,
                            style = typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = colors.primary,
                        selectedTextColor = colors.primary,
                        indicatorColor = colors.primary.copy(alpha = 0.12f),
                        unselectedIconColor = colors.mutedForeground,
                        unselectedTextColor = colors.mutedForeground,
                    ),
                )
            }
        }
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
private fun ProfileTabPlaceholder(
    uiState: MainUiState,
    onThemeModeSelected: (MmpThemeMode) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.lg),
    ) {
        MmpCard(
            variant = MmpCardVariant.Outlined,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.md)) {
                Text(
                    text = "থিম পছন্দ",
                    style = MmpTheme.typography.titleMedium,
                    color = MmpTheme.colors.cardForeground,
                )
                MmpThemeToggle(
                    selectedMode = uiState.themeMode,
                    onModeSelected = onThemeModeSelected,
                )
            }
        }

        MmpEmptyState(
            title = uiState.userName ?: "প্রোফাইল",
            subtitle = if (uiState.isAuthenticated) {
                "সক্রিয় সেশন সংযুক্ত রয়েছে।"
            } else {
                "পরবর্তী ধাপে লগইন ও সাবস্ক্রিপশন ব্যবস্থাপনা যুক্ত হবে।"
            },
            icon = Icons.Outlined.Person,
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
