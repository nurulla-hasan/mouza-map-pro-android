package com.mouzamappro.app.navigation

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.mouzamappro.app.BuildConfig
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
import com.mouzamappro.core.designsystem.component.MmpLogo
import com.mouzamappro.core.designsystem.component.MmpLogoSize
import com.mouzamappro.core.designsystem.component.MmpOfflineBanner
import com.mouzamappro.core.designsystem.component.MmpScreenScaffold
import com.mouzamappro.core.designsystem.component.MmpSnackbarHost
import com.mouzamappro.core.designsystem.component.MmpSnackbarTone
import com.mouzamappro.core.designsystem.component.MmpThemeToggle
import com.mouzamappro.core.designsystem.component.MmpTopBar
import com.mouzamappro.core.designsystem.component.showMmpSnackbar
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.theme.MmpThemeMode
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
    modifier: Modifier = Modifier,
) {
    val backStack = rememberNavBackStack(AppTabRoute.HomeTab)
    val currentRoute = backStack.lastOrNull()
    val currentTab = MmpBottomTab.fromRoute(currentRoute)
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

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
        applyBottomBarNavigationPadding = false,
        topBar = {
            if (currentTab == MmpBottomTab.Home) {
                MmpTopBar(
                    title = "",
                    leadingContent = {
                        MmpLogo(size = MmpLogoSize.Small)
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
            } else {
                MmpTopBar(
                    title = currentTab.labelBn,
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
                onTabSelected = selectTab,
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
                    HomeTabContent(
                        uiState = uiState,
                        onNavigateToTab = selectTab,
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
private fun TopBarNotificationButton(
    unreadCount: Int,
    onClick: () -> Unit,
) {
    val colors = MmpTheme.colors

    IconButton(
        onClick = onClick,
        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
    ) {
        Box {
            Icon(
                imageVector = MmpIcons.Bell,
                contentDescription = "ঘোষণা ও বিজ্ঞপ্তি",
                tint = colors.foreground,
                modifier = Modifier.size(22.dp),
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
        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
    ) {
        if (isPro) {
            Box(
                modifier = Modifier
                    .size(38.dp)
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
                    style = MmpTheme.typography.titleMedium,
                    color = colors.accentForeground,
                    maxLines = 1,
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(colors.accent)
                    .border(1.dp, colors.border, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = initial,
                    style = MmpTheme.typography.titleMedium,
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
    val typography = MmpTheme.typography

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.card),
    ) {
        HorizontalDivider(color = colors.border)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = MmpSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MmpBottomTab.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                if (tab == MmpBottomTab.Tools) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(60.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = Role.Tab,
                                onClick = { onTabSelected(tab) },
                            ),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .offset(y = (-18).dp)
                                .size(50.dp)
                                .shadow(
                                    elevation = MmpSpacing.xs,
                                    shape = MmpRadius.shapeLg,
                                    clip = false,
                                )
                                .background(colors.background, MmpRadius.shapeLg)
                                .padding(3.dp)
                                .clip(MmpRadius.shapeMd)
                                .background(
                                    Brush.linearGradient(listOf(colors.primary, colors.ring)),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (isSelected) tab.selectedIcon else tab.icon,
                                contentDescription = tab.labelBn,
                                tint = colors.primaryForeground,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Text(
                            text = tab.labelBn,
                            style = typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) colors.primary else colors.foreground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(bottom = MmpSpacing.xs),
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 60.dp)
                            .clip(MmpRadius.shapeMd)
                            .clickable(
                                role = Role.Tab,
                                onClick = { onTabSelected(tab) },
                            )
                            .padding(bottom = MmpSpacing.xs),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Top,
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(bottom = 5.dp)
                                .width(20.dp)
                                .height(3.dp)
                                .clip(MmpRadius.shapeFull)
                                .background(
                                    if (isSelected) colors.primary else colors.card,
                                ),
                        )
                        Icon(
                            imageVector = if (isSelected) tab.selectedIcon else tab.icon,
                            contentDescription = tab.labelBn,
                            tint = if (isSelected) colors.primary else colors.mutedForeground,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = tab.labelBn,
                            style = typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (isSelected) colors.primary else colors.mutedForeground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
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
                    text = "অ্যাপ সংস্করণ",
                    style = MmpTheme.typography.titleMedium,
                    color = MmpTheme.colors.cardForeground,
                )
                MmpBadge(
                    text = "সংস্করণ ${BuildConfig.VERSION_NAME}",
                    variant = MmpBadgeVariant.Neutral,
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
            icon = MmpIcons.User,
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
