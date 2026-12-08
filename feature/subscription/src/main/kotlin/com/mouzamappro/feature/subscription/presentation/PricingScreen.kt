package com.mouzamappro.feature.subscription.presentation

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mouzamappro.core.designsystem.common.EmptyState
import com.mouzamappro.core.designsystem.common.ScreenScaffold
import com.mouzamappro.core.designsystem.common.TopBar
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.AppSnackbarHost
import com.mouzamappro.core.designsystem.ui.Badge
import com.mouzamappro.core.designsystem.ui.BadgeSize
import com.mouzamappro.core.designsystem.ui.BadgeVariant
import com.mouzamappro.core.designsystem.ui.Card
import com.mouzamappro.core.designsystem.ui.CardVariant
import com.mouzamappro.core.designsystem.ui.Skeleton
import com.mouzamappro.core.designsystem.ui.SnackbarTone
import com.mouzamappro.core.designsystem.ui.showAppSnackbar
import com.mouzamappro.core.offline.ProAccessStatus
import com.mouzamappro.feature.subscription.domain.SubscriptionPlan

/**
 * Full Bengali Pricing, Active/Pending Status, Manual Checkout, and Free vs Pro comparison screen.
 */
@Composable
fun PricingScreen(
    onNavigateBack: () -> Unit,
    onRequireLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PricingViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is PricingEffect.ShowSnackbar -> {
                    snackbarHostState.showAppSnackbar(
                        message = effect.messageBn,
                        tone = if (effect.isError) SnackbarTone.Error else SnackbarTone.Success,
                    )
                }

                is PricingEffect.CopyToClipboard -> {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    clipboard?.setPrimaryClip(ClipData.newPlainText(effect.label, effect.text))
                }
            }
        }
    }

    ScreenScaffold(
        modifier = modifier,
        scrollable = true,
        contentPadding = PaddingValues(
            start = MmpSpacing.lg,
            top = MmpSpacing.md,
            end = MmpSpacing.lg,
            bottom = MmpSpacing.xl,
        ),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        topBar = {
            TopBar(
                title = "প্রো মেম্বারশিপ",
                onNavigateBack = onNavigateBack,
                showBottomDivider = false,
                actions = {
                    IconButton(
                        onClick = viewModel::onRefresh,
                        enabled = !uiState.isRefreshing,
                        modifier = Modifier.size(48.dp),
                    ) {
                        if (uiState.isRefreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = MmpTheme.colors.primary,
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "প্ল্যান রিফ্রেশ করুন",
                                tint = MmpTheme.colors.foreground,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                },
            )
        },
        snackbarHost = {
            AppSnackbarHost(hostState = snackbarHostState)
        },
    ) {
        PricingHeroHeader(isOnline = uiState.isOnline)

        val activeSub = uiState.activeSubscription
        if (activeSub != null || uiState.proAccessState.isPro) {
            ActiveSubscriptionBanner(
                activeSubscription = activeSub,
                endDateFallback = uiState.subscriptionEndDateFallback,
                uiState = uiState,
                onRefreshClick = viewModel::onRefresh,
            )
        }

        val pendingSub = uiState.pendingSubscription
        if (pendingSub != null) {
            PendingApprovalBanner(pendingSubscription = pendingSub)
        }

        if (uiState.isAuthenticated &&
            !uiState.proAccessState.isPro &&
            uiState.proAccessState.status !is ProAccessStatus.NoLease
        ) {
            OfflineLeaseStatusCard(
                proAccessState = uiState.proAccessState,
                isOnline = uiState.isOnline,
                onRefreshClick = viewModel::onRefresh,
                isRefreshing = uiState.isRefreshing,
            )
        }

        PlansSection(
            uiState = uiState,
            onRetry = viewModel::onRefresh,
            onSelectPlan = { plan ->
                if (!uiState.isAuthenticated) {
                    onRequireLogin()
                } else {
                    viewModel.onSelectPlan(plan)
                }
            },
        )

        FreeVsProComparisonCard(plans = uiState.plans)

        ManualPaymentPolicyCard()
    }

    val selectedPlan = uiState.selectedPlan
    if (selectedPlan != null) {
        ManualCheckoutSheet(
            plan = selectedPlan,
            uiState = uiState,
            onDismiss = viewModel::onDismissCheckoutSheet,
            onSelectMethod = viewModel::onSelectPaymentMethod,
            onCopyNumber = viewModel::onCopyMerchantNumber,
            onSenderPhoneChanged = viewModel::onSenderPhoneChanged,
            onTransactionIdChanged = viewModel::onTransactionIdChanged,
            onSubmit = viewModel::onSubmitManualCheckout,
        )
    }
}

@Composable
private fun PricingHeroHeader(isOnline: Boolean) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Card(
        variant = CardVariant.Accent,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Badge(
                    text = "প্রাইসিং ও প্রো প্ল্যান",
                    variant = BadgeVariant.Pro,
                    size = BadgeSize.Sm,
                    leadingIcon = MmpIcons.Crown,
                )
                if (!isOnline) {
                    Badge(
                        text = "অফলাইন ক্যাশ",
                        variant = BadgeVariant.Pending,
                        size = BadgeSize.Sm,
                        leadingIcon = Icons.Outlined.WifiOff,
                    )
                }
            }
            Text(
                text = "ডিজিটাল জরিপ ও মৌজা ম্যাপের পূর্ণাঙ্গ শক্তি",
                style = typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.accentForeground,
            )
            Text(
                text = "একবার সক্রিয় করলে অনলাইন ও ৭২ ঘণ্টা পর্যন্ত অফলাইন স্টুডিও অ্যাক্সেস এবং প্রিন্ট-রেডি পিডিএফ রিপোর্ট পান।",
                style = typography.bodyMedium,
                color = colors.accentForeground.copy(alpha = 0.86f),
            )
        }
    }
}

@Composable
private fun PlansSection(
    uiState: PricingUiState,
    onRetry: () -> Unit,
    onSelectPlan: (SubscriptionPlan) -> Unit,
) {
    val colors = MmpTheme.colors

    if (uiState.isLoadingPlans && uiState.plans.isEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm)) {
            repeat(2) {
                Skeleton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    shape = MmpRadius.shapeLg,
                )
            }
        }
        return
    }

    if (uiState.plans.isEmpty()) {
        Card(
            variant = CardVariant.Outlined,
            modifier = Modifier.fillMaxWidth(),
        ) {
            EmptyState(
                title = "কোনো সক্রিয় প্ল্যান পাওয়া যায়নি",
                description = uiState.plansError
                    ?: if (uiState.isOnline) {
                        "এই মুহূর্তে প্ল্যানের তালিকা লোড করা যায়নি। কিছুক্ষণ পর আবার চেষ্টা করুন।"
                    } else {
                        "আপনি অফলাইনে আছেন এবং পূর্বে সংরক্ষিত কোনো প্ল্যান পাওয়া যায়নি।"
                    },
                icon = MmpIcons.Crown,
                actionText = "পুনরায় চেষ্টা করুন",
                onActionClick = onRetry,
            )
        }
        return
    }

    val activeSub = uiState.activeSubscription
    val pendingSub = uiState.pendingSubscription
    val currentPlan = activeSub?.let { sub ->
        uiState.plans.firstOrNull { it.id == sub.planId } ?: sub.plan
    }
    val activeDays = currentPlan?.durationDays ?: 0

    Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm)) {
        uiState.plans.forEachIndexed { index, plan ->
            val thisDays = if (plan.durationDays <= 0) Int.MAX_VALUE else plan.durationDays
            val isActivePlan = activeSub?.planId == plan.id
            val isPendingPlan = pendingSub?.planId == plan.id
            val isDowngrade = activeSub != null &&
                !isActivePlan &&
                activeDays > 0 &&
                thisDays < activeDays
            val isUpgrade = activeSub != null && !isActivePlan && thisDays > activeDays
            val isPopular = plan.isPopular && !isActivePlan && !isDowngrade
            val tierStyle = resolveTierStyle(index = index, isActivePlan = isActivePlan, colors = colors)

            PlanTierCard(
                plan = plan,
                tierStyle = tierStyle,
                isActivePlan = isActivePlan,
                isPendingPlan = isPendingPlan,
                isDowngrade = isDowngrade,
                isUpgrade = isUpgrade,
                isPopular = isPopular,
                isAuthenticated = uiState.isAuthenticated,
                activeEndDate = if (isActivePlan) activeSub.endDate else null,
                onSelect = { onSelectPlan(plan) },
            )
        }
    }
}
