package com.mouzamappro.feature.calculation.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mouzamappro.core.designsystem.common.ConfirmationModal
import com.mouzamappro.core.designsystem.common.EmptyState
import com.mouzamappro.core.designsystem.common.PagePadding
import com.mouzamappro.core.designsystem.common.PageWrapper
import com.mouzamappro.core.designsystem.common.SearchInput
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.feature.calculation.domain.CalculationRecord
import com.mouzamappro.feature.calculation.domain.CalculationScope

/**
 * Offline-first Saved Calculations Workspace (`হিসাব` tab) featuring stats strip, `আমার হিসাব` /
 * `শেয়ার করা` scope tabs, Bengali search & sort controls, calculation cards,
 * detail blueprint sheet, PRO-gated metadata editor, and delete/revoke confirmation modal.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculationsScreen(
    isAuthenticated: Boolean,
    currentUserId: String?,
    isPro: Boolean,
    isOnline: Boolean,
    onRequireLogin: () -> Unit,
    onRequirePro: (featureTitle: String) -> Unit,
    onOpenInMap: (CalculationRecord) -> Unit,
    onCreateNakshaSheet: (CalculationRecord) -> Unit,
    onStartNewMeasurement: () -> Unit,
    onShowSnackbar: (messageBn: String, isError: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onOpenShareSheet: ((CalculationRecord) -> Unit)? = null,
    viewModel: CalculationsViewModel = hiltViewModel(),
    shareViewModel: ShareCalculationViewModel = hiltViewModel(),
) {
    LaunchedEffect(isAuthenticated) {
        viewModel.onAuthStateChanged(isAuthenticated)
        if (!isAuthenticated) {
            shareViewModel.dismiss()
        }
    }

    if (!isAuthenticated) {
        UnauthenticatedCalculationsPrompt(
            onRequireLogin = onRequireLogin,
            modifier = modifier,
        )
        return
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val shareUiState by shareViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is CalculationsEffect.ShowSnackbar -> {
                    onShowSnackbar(effect.messageBn, effect.isError)
                }

                is CalculationsEffect.RequirePro -> {
                    onRequirePro(effect.featureTitle)
                }

                is CalculationsEffect.OpenShareSheet -> {
                    viewModel.dismissDetail()
                    shareViewModel.openForCalculation(effect.calculation)
                    onOpenShareSheet?.invoke(effect.calculation)
                }
            }
        }
    }

    LaunchedEffect(shareViewModel) {
        shareViewModel.effects.collect { effect ->
            when (effect) {
                is ShareCalculationEffect.ShowSnackbar -> {
                    onShowSnackbar(effect.messageBn, effect.isError)
                }

                is ShareCalculationEffect.ShareCountChanged -> {
                    viewModel.refresh(silent = true)
                }
            }
        }
    }

    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val displayed = uiState.displayedCalculations

    PageWrapper(
        modifier = modifier.fillMaxSize(),
        padding = PagePadding.None,
        scrollable = false,
        sectionSpacing = 0.dp,
    ) {
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing && uiState.hasCompletedInitialLoad,
            onRefresh = { viewModel.refresh(silent = false) },
            modifier = Modifier.fillMaxSize(),
        ) {
            val errorMessage = uiState.errorMessageBn

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                contentPadding = PaddingValues(top = MmpSpacing.md, bottom = MmpSpacing.xl),
            ) {
                item(key = "header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                        ) {
                            Text(
                                text = "সংরক্ষিত হিসাব",
                                style = typography.titleLarge,
                                color = colors.foreground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            InlineCalculationStatsRow(
                                totalCalculations = uiState.totalCalculationsCount,
                                totalPlots = uiState.totalPlotsCount,
                                lastActivityText = formatIsoTimestampBn(uiState.stats?.lastActivityAt),
                            )
                        }

                        if (uiState.pendingSyncCount > 0) {
                            CalculationSyncButton(
                                pendingSyncCount = uiState.pendingSyncCount,
                                onClick = viewModel::triggerManualSync,
                            )
                        }
                    }
                }

                item(key = "scope") {
                    CalculationScopeToggle(
                        selectedScope = uiState.scope,
                        ownedCount = uiState.ownedCalculations.size,
                        sharedCount = uiState.sharedCalculations.size,
                        onScopeSelected = viewModel::onScopeSelected,
                    )
                }

                item(key = "search_and_sort") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SearchInput(
                            value = uiState.filter.searchTerm,
                            onValueChange = viewModel::onSearchChange,
                            placeholder = "নাম বা ম্যাপ ফাইল দিয়ে খুঁজুন...",
                            modifier = Modifier.weight(1f),
                        )
                        CompactSortTrigger(
                            selectedSort = uiState.filter.sortBy,
                            onSortSelected = viewModel::onSortBySelected,
                        )
                    }
                }

                if (!errorMessage.isNullOrBlank() && isOnline) {
                    item(key = "error") {
                        CalculationsErrorBanner(
                            errorMessage = errorMessage,
                            onRetry = { viewModel.refresh(silent = false) },
                        )
                    }
                }

                when {
                    displayed.isEmpty() && uiState.isRefreshing && !uiState.hasCompletedInitialLoad -> {
                        items(count = 3, key = { "skeleton_$it" }) {
                            CalculationCardSkeleton()
                        }
                    }

                    displayed.isEmpty() -> {
                        item(key = "empty") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = MmpSpacing.xl),
                                contentAlignment = Alignment.Center,
                            ) {
                                val isSharedScope = uiState.scope == CalculationScope.SHARED_WITH_ME
                                val hasFilters = uiState.hasActiveFilters
                                EmptyState(
                                    title = when {
                                        hasFilters -> "কোনো হিসাব খুঁজে পাওয়া যায়নি"
                                        isSharedScope -> "কোনো শেয়ার করা হিসাব নেই"
                                        else -> "এখনো কোনো হিসাব সংরক্ষিত নেই"
                                    },
                                    description = when {
                                        hasFilters -> "আপনার অনুসন্ধান বা সাজানোর ধরন পরিবর্তন করে আবার চেষ্টা করুন।"
                                        isSharedScope -> "অন্য কোনো ব্যবহারকারী আপনার সাথে হিসাব শেয়ার করলে এখানে দেখা যাবে।"
                                        else -> "জমি পরিমাপ করে হিসাব সংরক্ষণ করলে অফলাইনে ও ক্লাউডে নিরাপদে জমা থাকবে।"
                                    },
                                    icon = MmpIcons.FileText,
                                    actionText = when {
                                        hasFilters -> "ফিল্টার মুছুন"
                                        isSharedScope -> "রিফ্রেশ করুন"
                                        else -> "নতুন পরিমাপ শুরু করুন"
                                    },
                                    onActionClick = {
                                        when {
                                            hasFilters -> viewModel.resetFilters()
                                            isSharedScope -> viewModel.refresh(silent = false)
                                            else -> onStartNewMeasurement()
                                        }
                                    },
                                )
                            }
                        }
                    }

                    else -> {
                        itemsIndexed(
                            items = displayed,
                            key = { _, item -> "${item.isShared}_${item.localId}" },
                        ) { index, calculation ->
                            CalculationCard(
                                calculation = calculation,
                                accentIndex = index,
                                onOpenDetail = { viewModel.openDetail(calculation) },
                                onShare = { viewModel.openShare(calculation) },
                                onEdit = { viewModel.openEdit(calculation, isPro) },
                                onDelete = { viewModel.requestDelete(calculation) },
                            )
                        }
                    }
                }
            }
        }
    }

    uiState.detailCalculation?.let { detail ->
        CalculationDetailSheet(
            calculation = detail,
            isLoadingDetail = uiState.isLoadingDetail,
            onDismiss = viewModel::dismissDetail,
            onOpenInMap = onOpenInMap,
            onCreateNakshaSheet = onCreateNakshaSheet,
            onShare = viewModel::openShare,
        )
    }

    uiState.editState?.let { editState ->
        CalculationEditSheet(
            state = editState,
            onNameChange = viewModel::onEditNameChange,
            onMapNameChange = viewModel::onEditMapNameChange,
            onSubmit = { viewModel.submitEdit(isPro) },
            onDismiss = viewModel::dismissEdit,
        )
    }

    uiState.pendingDeleteCalculation?.let { target ->
        val isShared = target.isShared
        ConfirmationModal(
            open = true,
            onDismissRequest = viewModel::dismissDelete,
            onConfirm = { viewModel.confirmDelete(currentUserId) },
            title = if (isShared) "শেয়ার তালিকা থেকে সরান" else "হিসাব মুছে ফেলুন",
            description = if (isShared) {
                "\"${target.name}\" হিসাবটি আপনার শেয়ার করা তালিকা থেকে সরানো হবে।"
            } else {
                "\"${target.name}\" হিসাবটি স্থায়ীভাবে মুছে ফেলা হবে। এই কাজটি পূর্বাবস্থায় ফেরানো যাবে না।"
            },
            confirmText = if (isShared) "তালিকা থেকে সরান" else "মুছে ফেলুন",
            loadingText = "মুছে ফেলা হচ্ছে...",
            cancelText = "বাতিল",
            destructive = true,
            isLoading = uiState.isDeleting,
        )
    }

    if (shareUiState.calculation != null) {
        ShareCalculationSheet(
            state = shareUiState,
            onSearchQueryChange = shareViewModel::onSearchQueryChange,
            onShareWithUser = shareViewModel::shareWith,
            onRevokeShare = shareViewModel::revokeShare,
            onRetryLoadShares = shareViewModel::retryLoadShares,
            onDismiss = shareViewModel::dismiss,
        )
    }
}
