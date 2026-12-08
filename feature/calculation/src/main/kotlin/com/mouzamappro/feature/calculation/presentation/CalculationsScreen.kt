package com.mouzamappro.feature.calculation.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mouzamappro.core.database.SyncStatus
import com.mouzamappro.core.designsystem.common.BengaliNumberFormatter
import com.mouzamappro.core.designsystem.common.ConfirmationModal
import com.mouzamappro.core.designsystem.common.EmptyState
import com.mouzamappro.core.designsystem.common.PagePadding
import com.mouzamappro.core.designsystem.common.PageWrapper
import com.mouzamappro.core.designsystem.common.SearchInput
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Badge
import com.mouzamappro.core.designsystem.ui.BadgeSize
import com.mouzamappro.core.designsystem.ui.BadgeVariant
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Card
import com.mouzamappro.core.designsystem.ui.CardVariant
import com.mouzamappro.core.designsystem.ui.Skeleton
import com.mouzamappro.feature.calculation.domain.CalculationGeometryHelper
import com.mouzamappro.feature.calculation.domain.CalculationRecord
import com.mouzamappro.feature.calculation.domain.CalculationScope
import com.mouzamappro.feature.calculation.domain.CalculationSortBy

/**
 * Offline-first Saved Calculations Workspace (`হিসাব` tab) featuring stats strip, `আমার হিসাব` /
 * `শেয়ার করা` scope tabs, Bengali search & `shapeSm` sort chips, multi-accent calculation cards,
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
    if (!isAuthenticated) {
        LaunchedEffect(false) {
            viewModel.onAuthStateChanged(false)
        }
        UnauthenticatedCalculationsPrompt(
            onRequireLogin = onRequireLogin,
            modifier = modifier,
        )
        return
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val shareUiState by shareViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(isAuthenticated) {
        viewModel.onAuthStateChanged(isAuthenticated)
        if (!isAuthenticated) {
            shareViewModel.dismiss()
        }
    }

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
            val accentPalette = listOf(
                colors.primary,
                colors.blueprint,
                colors.clay,
                colors.plum,
            )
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
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = "সংরক্ষিত হিসাব",
                                style = typography.titleMedium.copy(fontSize = 16.sp),
                                fontWeight = FontWeight.SemiBold,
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
                            CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                                Surface(
                                    onClick = viewModel::triggerManualSync,
                                    shape = MmpRadius.shapeSm,
                                    color = colors.primary.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.30f)),
                                    modifier = Modifier.defaultMinSize(minHeight = 30.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Sync,
                                            contentDescription = "সিঙ্ক করুন",
                                            tint = colors.primary,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = "সিঙ্ক (${BengaliNumberFormatter.formatInteger(uiState.pendingSyncCount)})",
                                            style = typography.labelMedium.copy(fontSize = 11.5.sp),
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.primary,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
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
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MmpRadius.shapeMd,
                            color = colors.destructive.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, colors.destructive.copy(alpha = 0.30f)),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = MmpSpacing.md, end = MmpSpacing.xs, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                            ) {
                                Icon(
                                    imageVector = MmpIcons.AlertCircle,
                                    contentDescription = null,
                                    tint = colors.destructive,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = errorMessage,
                                    style = typography.labelMedium,
                                    color = colors.foreground,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                TextButton(onClick = { viewModel.refresh(silent = false) }) {
                                    Text(
                                        text = "আবার চেষ্টা",
                                        style = typography.labelLarge,
                                        color = colors.primary,
                                    )
                                }
                            }
                        }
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
                            val accentColor = accentPalette[index % accentPalette.size]
                            CalculationCard(
                                calculation = calculation,
                                accentColor = accentColor,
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

@Composable
private fun UnauthenticatedCalculationsPrompt(
    onRequireLogin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    PageWrapper(
        modifier = modifier.fillMaxSize(),
        padding = PagePadding.Compact,
        scrollable = false,
    ) {
        Card(
            variant = CardVariant.Outlined,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MmpSpacing.md),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
            ) {
                Surface(
                    shape = MmpRadius.shapeLg,
                    color = colors.primary.copy(alpha = 0.12f),
                    modifier = Modifier.size(48.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = MmpIcons.FileText,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    Text(
                        text = "সংরক্ষিত হিসাব দেখতে লগইন করুন",
                        style = typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.foreground,
                    )
                    Text(
                        text = "আপনার পরিমাপকৃত দাগ, ক্লাউড সিঙ্ক ও শেয়ার করা হিসাব দেখতে সাইন ইন করুন।",
                        style = typography.bodyMedium,
                        color = colors.mutedForeground,
                    )
                }
                Button(
                    text = "লগইন করুন",
                    onClick = onRequireLogin,
                    variant = ButtonVariant.Default,
                    size = ButtonSize.Default,
                    leadingIcon = Icons.AutoMirrored.Outlined.Login,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InlineCalculationStatsRow(
    totalCalculations: Int,
    totalPlots: Int,
    lastActivityText: String,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val textStyle = typography.labelMedium.copy(fontSize = 11.5.sp)

    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        InlineStatMetaItem(
            icon = MmpIcons.FileText,
            text = "মোট ${BengaliNumberFormatter.formatInteger(totalCalculations)}টি",
            accentColor = colors.primary,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = "·",
            style = textStyle,
            color = colors.mutedForeground,
        )
        InlineStatMetaItem(
            icon = MmpIcons.MapPin,
            text = "দাগ ${BengaliNumberFormatter.formatInteger(totalPlots)}টি",
            accentColor = colors.blueprint,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = "·",
            style = textStyle,
            color = colors.mutedForeground,
        )
        InlineStatMetaItem(
            icon = Icons.Outlined.Schedule,
            text = lastActivityText,
            accentColor = colors.clay,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun InlineStatMetaItem(
    icon: ImageVector,
    text: String,
    accentColor: Color,
    fontWeight: FontWeight,
) {
    val typography = MmpTheme.typography

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(12.dp),
        )
        Text(
            text = text,
            style = typography.labelMedium.copy(fontSize = 11.5.sp),
            fontWeight = fontWeight,
            color = accentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun CalculationScopeToggle(
    selectedScope: CalculationScope,
    ownedCount: Int,
    sharedCount: Int,
    onScopeSelected: (CalculationScope) -> Unit,
) {
    val colors = MmpTheme.colors

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MmpRadius.shapeMd,
        color = colors.secondary,
        border = BorderStroke(1.dp, colors.border),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            ScopeSegmentButton(
                label = "আমার হিসাব (${BengaliNumberFormatter.formatInteger(ownedCount)})",
                selected = selectedScope == CalculationScope.OWNED,
                onClick = { onScopeSelected(CalculationScope.OWNED) },
                modifier = Modifier.weight(1f),
            )
            ScopeSegmentButton(
                label = "শেয়ার করা (${BengaliNumberFormatter.formatInteger(sharedCount)})",
                selected = selectedScope == CalculationScope.SHARED_WITH_ME,
                onClick = { onScopeSelected(CalculationScope.SHARED_WITH_ME) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ScopeSegmentButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        Surface(
            onClick = onClick,
            modifier = modifier.defaultMinSize(minHeight = 32.dp),
            shape = MmpRadius.shapeSm,
            color = if (selected) colors.card else Color.Transparent,
            border = if (selected) BorderStroke(1.dp, colors.border) else null,
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = typography.labelMedium.copy(fontSize = 12.sp),
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (selected) colors.foreground else colors.mutedForeground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun CompactSortTrigger(
    selectedSort: CalculationSortBy,
    onSortSelected: (CalculationSortBy) -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    var menuExpanded by remember { mutableStateOf(false) }
    val isNonDefault = selectedSort != CalculationSortBy.NEWEST

    Box {
        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
            Surface(
                onClick = { menuExpanded = true },
                shape = MmpRadius.shapeMd,
                color = if (isNonDefault) colors.primary.copy(alpha = 0.10f) else colors.card,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isNonDefault) colors.primary.copy(alpha = 0.45f) else colors.border,
                ),
                modifier = Modifier.height(40.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Sort,
                        contentDescription = "সাজানোর ধরন",
                        tint = if (isNonDefault) colors.primary else colors.mutedForeground,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = selectedSort.toCompactTriggerLabel(),
                        style = typography.labelMedium.copy(fontSize = 12.sp),
                        fontWeight = FontWeight.SemiBold,
                        color = if (isNonDefault) colors.primary else colors.foreground,
                        maxLines = 1,
                    )
                }
            }
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            containerColor = colors.popover,
        ) {
            CalculationSortBy.entries.forEach { sortBy ->
                val isSelected = sortBy == selectedSort
                DropdownMenuItem(
                    text = {
                        Text(
                            text = sortBy.toDropdownOptionLabel(),
                            style = typography.bodyMedium,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isSelected) colors.primary else colors.popoverForeground,
                        )
                    },
                    trailingIcon = if (isSelected) {
                        {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    } else {
                        null
                    },
                    onClick = {
                        menuExpanded = false
                        onSortSelected(sortBy)
                    },
                )
            }
        }
    }
}

private fun CalculationSortBy.toCompactTriggerLabel(): String = when (this) {
    CalculationSortBy.NEWEST -> "নতুন"
    CalculationSortBy.OLDEST -> "পুরনো"
    CalculationSortBy.NAME_ASC -> "A-Z"
    CalculationSortBy.NAME_DESC -> "Z-A"
}

private fun CalculationSortBy.toDropdownOptionLabel(): String = when (this) {
    CalculationSortBy.NEWEST -> "নতুন প্রথম"
    CalculationSortBy.OLDEST -> "পুরনো প্রথম"
    CalculationSortBy.NAME_ASC -> "নাম (A-Z)"
    CalculationSortBy.NAME_DESC -> "নাম (Z-A)"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CalculationCard(
    calculation: CalculationRecord,
    accentColor: Color,
    onOpenDetail: () -> Unit,
    onShare: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Surface(
        onClick = onOpenDetail,
        shape = MmpRadius.shapeLg,
        color = colors.card,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.24f)),
        shadowElevation = if (colors.isDark) 0.dp else 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Header: title + mapName + status & share badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = calculation.name,
                        style = typography.titleMedium.copy(fontSize = 14.sp),
                        fontWeight = FontWeight.SemiBold,
                        color = colors.cardForeground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!calculation.mapName.isNullOrBlank()) {
                        Text(
                            text = calculation.mapName,
                            style = typography.labelMedium.copy(fontSize = 11.5.sp),
                            color = colors.mutedForeground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (calculation.isShared) {
                        Text(
                            text = "শেয়ার করেছেন: ${calculation.sharedBy?.name ?: "অজানা"}",
                            style = typography.labelMedium.copy(fontSize = 11.sp),
                            color = colors.blueprint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (!calculation.isShared) {
                        val syncVariant = when (calculation.syncStatus) {
                            SyncStatus.SYNCED -> BadgeVariant.Success
                            SyncStatus.PENDING_CREATE,
                            SyncStatus.PENDING_UPDATE,
                            SyncStatus.PENDING_DELETE,
                            -> BadgeVariant.Pending

                            SyncStatus.FAILED_NEEDS_RECOVERY -> BadgeVariant.Destructive
                        }
                        Badge(
                            text = calculation.syncStatus.toBengaliLabel(),
                            variant = syncVariant,
                            size = BadgeSize.Sm,
                        )
                    }
                    if (calculation.shareCount > 0) {
                        Badge(
                            text = "${BengaliNumberFormatter.formatInteger(calculation.shareCount)} জন শেয়ার",
                            variant = BadgeVariant.Blueprint,
                            size = BadgeSize.Sm,
                        )
                    }
                }
            }

            // Compact metrics & scale badge row
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Surface(
                    shape = MmpRadius.shapeSm,
                    color = accentColor.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
                ) {
                    Text(
                        text = CalculationGeometryHelper.formatScaleLabel(
                            scaleType = calculation.scaleType,
                            scalePxPerUnit = calculation.scalePxPerUnit,
                        ),
                        style = typography.labelMedium.copy(fontSize = 10.5.sp),
                        color = accentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                }

                Surface(
                    shape = MmpRadius.shapeSm,
                    color = colors.secondary,
                    border = BorderStroke(1.dp, colors.border),
                ) {
                    Text(
                        text = "${BengaliNumberFormatter.formatInteger(calculation.plots.size)}টি দাগ",
                        style = typography.labelMedium.copy(fontSize = 10.5.sp),
                        color = colors.secondaryForeground,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                }

                Surface(
                    shape = MmpRadius.shapeSm,
                    color = colors.secondary,
                    border = BorderStroke(1.dp, colors.border),
                ) {
                    Text(
                        text = "${formatAreaBn(calculation.totalShotok)} শতক · ${formatAreaBn(calculation.totalKatha)} কাঠা",
                        style = typography.monoSmall.copy(fontSize = 10.5.sp),
                        fontWeight = FontWeight.SemiBold,
                        color = colors.foreground,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                }
            }

            HorizontalDivider(color = colors.border.copy(alpha = 0.65f))

            // Footer: updated date + quick action pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = formatTimestampBn(calculation.updatedAt),
                    style = typography.labelMedium.copy(fontSize = 11.sp),
                    color = colors.mutedForeground,
                    maxLines = 1,
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CardQuickActionChip(
                        label = "বিস্তারিত",
                        icon = Icons.Outlined.Visibility,
                        tint = accentColor,
                        onClick = onOpenDetail,
                    )
                    if (!calculation.isShared && calculation.serverId != null) {
                        CardQuickIconButton(
                            icon = Icons.Outlined.Share,
                            contentDescription = "শেয়ার",
                            tint = colors.blueprint,
                            onClick = onShare,
                        )
                    }
                    if (!calculation.isShared) {
                        CardQuickIconButton(
                            icon = Icons.Outlined.Edit,
                            contentDescription = "সম্পাদনা",
                            tint = colors.primary,
                            onClick = onEdit,
                        )
                    }
                    CardQuickIconButton(
                        icon = Icons.Outlined.DeleteOutline,
                        contentDescription = if (calculation.isShared) "তালিকা থেকে সরান" else "মুছে ফেলুন",
                        tint = colors.destructive,
                        onClick = onDelete,
                    )
                }
            }
        }
    }
}

@Composable
private fun CardQuickActionChip(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        Surface(
            onClick = onClick,
            shape = MmpRadius.shapeSm,
            color = tint.copy(alpha = 0.10f),
            border = BorderStroke(1.dp, tint.copy(alpha = 0.25f)),
            modifier = Modifier.defaultMinSize(minHeight = 28.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(13.dp),
                )
                Text(
                    text = label,
                    style = typography.labelMedium.copy(fontSize = 11.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = colors.foreground,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun CardQuickIconButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit,
) {
    val colors = MmpTheme.colors

    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        Surface(
            onClick = onClick,
            shape = MmpRadius.shapeSm,
            color = colors.secondary.copy(alpha = 0.7f),
            border = BorderStroke(1.dp, colors.border),
            modifier = Modifier.size(28.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = tint,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

@Composable
private fun CalculationCardSkeleton() {
    val colors = MmpTheme.colors

    Surface(
        shape = MmpRadius.shapeLg,
        color = colors.card,
        border = BorderStroke(1.dp, colors.border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Skeleton(
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(16.dp),
            )
            Skeleton(
                modifier = Modifier
                    .fillMaxWidth(0.4f)
                    .height(12.dp),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Skeleton(
                    modifier = Modifier
                        .weight(1f)
                        .height(22.dp),
                    shape = MmpRadius.shapeSm,
                )
                Skeleton(
                    modifier = Modifier
                        .weight(1f)
                        .height(22.dp),
                    shape = MmpRadius.shapeSm,
                )
            }
        }
    }
}
