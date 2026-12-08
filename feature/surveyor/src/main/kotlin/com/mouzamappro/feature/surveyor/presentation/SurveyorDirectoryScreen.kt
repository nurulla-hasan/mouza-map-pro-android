package com.mouzamappro.feature.surveyor.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Tune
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mouzamappro.core.designsystem.common.BengaliNumberFormatter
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
import com.mouzamappro.core.designsystem.ui.Skeleton
import com.mouzamappro.core.designsystem.ui.SkeletonCircle
import com.mouzamappro.feature.surveyor.domain.PublicSurveyor

/**
 * Verified Surveyor Directory (`সার্ভেয়ার` tab) with live Bengali search, district/service/rating
 * filters, offline Room cache indicator, and multi-accent surveyor cards.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurveyorDirectoryScreen(
    isOnline: Boolean,
    onSurveyorClick: (String) -> Unit,
    onCallSurveyor: (String) -> Unit,
    onWhatsAppSurveyor: (String) -> Unit,
    modifier: Modifier = Modifier,
    isSurveyor: Boolean = false,
    onJoinAsSurveyor: (() -> Unit)? = null,
    onManageSurveyorProfile: (() -> Unit)? = null,
    viewModel: SurveyorDirectoryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var isFilterSheetOpen by rememberSaveable { mutableStateOf(false) }

    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    PageWrapper(
        modifier = modifier.fillMaxSize(),
        padding = PagePadding.None,
        scrollable = false,
        sectionSpacing = 0.dp,
    ) {
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing && uiState.hasCompletedInitialLoad,
            onRefresh = viewModel::refresh,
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
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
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
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "ভেরিফাইড সার্ভেয়ার ডিরেক্টরি",
                                style = typography.titleMedium.copy(fontSize = 16.sp),
                                fontWeight = FontWeight.Bold,
                                color = colors.foreground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${BengaliNumberFormatter.formatInteger(uiState.surveyors.size)} জন ভেরিফাইড সার্ভেয়ার",
                                style = typography.labelMedium.copy(fontSize = 11.5.sp),
                                color = colors.mutedForeground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        if ((!isSurveyor && onJoinAsSurveyor != null) ||
                            (isSurveyor && onManageSurveyorProfile != null)
                        ) {
                            Surface(
                                onClick = {
                                    if (isSurveyor) {
                                        onManageSurveyorProfile?.invoke()
                                    } else {
                                        onJoinAsSurveyor?.invoke()
                                    }
                                },
                                shape = MmpRadius.shapeMd,
                                color = colors.card,
                                border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.35f)),
                                modifier = Modifier.defaultMinSize(minHeight = 36.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = MmpIcons.Briefcase,
                                        contentDescription = null,
                                        tint = colors.primary,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Text(
                                        text = if (isSurveyor) "আমার প্রোফাইল" else "যোগ দিন",
                                        style = typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.primary,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "search_filter") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                    ) {
                        SearchInput(
                            value = uiState.filter.searchTerm,
                            onValueChange = viewModel::onSearchChange,
                            placeholder = "নাম, জেলা বা এলাকা দিয়ে খুঁজুন...",
                            modifier = Modifier.weight(1f),
                        )

                        FilterTriggerButton(
                            activeCount = uiState.activeFilterCount,
                            onClick = { isFilterSheetOpen = true },
                        )
                    }
                }

                if (uiState.activeFilterCount > 0) {
                    item(key = "active_filters") {
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            uiState.filter.district?.takeIf { it.isNotBlank() }?.let { district ->
                                item(key = "active_district") {
                                    ActiveFilterChip(
                                        label = "জেলা: $district",
                                        containerColor = colors.blueprint.copy(alpha = 0.14f),
                                        contentColor = colors.blueprint,
                                        onClear = { viewModel.onDistrictSelected(null) },
                                    )
                                }
                            }

                            uiState.filter.service?.takeIf { it.isNotBlank() }?.let { service ->
                                item(key = "active_service") {
                                    ActiveFilterChip(
                                        label = "সেবা: $service",
                                        containerColor = colors.clay.copy(alpha = 0.14f),
                                        contentColor = colors.clay,
                                        onClear = { viewModel.onServiceSelected(null) },
                                    )
                                }
                            }

                            uiState.filter.minRating?.let { rating ->
                                item(key = "active_rating") {
                                    ActiveFilterChip(
                                        label = "রেটিং ${BengaliNumberFormatter.formatDecimal(rating, maxDecimals = 1)}+",
                                        containerColor = colors.highlight,
                                        contentColor = colors.highlightForeground,
                                        onClear = { viewModel.onMinRatingSelected(null) },
                                    )
                                }
                            }
                        }
                    }
                }

                if (!isOnline) {
                    item(key = "offline_banner") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MmpRadius.shapeMd,
                            color = colors.gold.copy(alpha = 0.20f),
                            contentColor = if (colors.isDark) colors.gold else colors.goldForeground,
                            border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.45f)),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = MmpSpacing.md, vertical = MmpSpacing.sm),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CloudOff,
                                    contentDescription = null,
                                    tint = if (colors.isDark) colors.gold else colors.goldForeground,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "অফলাইন ক্যাশ থেকে দেখানো হচ্ছে",
                                    style = typography.labelMedium,
                                    color = if (colors.isDark) colors.gold else colors.goldForeground,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }

                if (!errorMessage.isNullOrBlank() && isOnline) {
                    item(key = "error_banner") {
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
                                TextButton(onClick = viewModel::refresh) {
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
                    uiState.surveyors.isEmpty() && uiState.isRefreshing && !uiState.hasCompletedInitialLoad -> {
                        items(count = 3, key = { "skeleton_$it" }) {
                            SurveyorCardSkeleton()
                        }
                    }

                    uiState.surveyors.isEmpty() -> {
                        item(key = "empty_state") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = MmpSpacing.xl),
                                contentAlignment = Alignment.Center,
                            ) {
                                EmptyState(
                                    title = "কোনো সার্ভেয়ার পাওয়া যায়নি",
                                    description = if (uiState.hasActiveFilters) {
                                        "আপনার নির্বাচিত ফিল্টার অনুযায়ী কোনো সার্ভেয়ার খুঁজে পাওয়া যায়নি।"
                                    } else {
                                        "এই মুহূর্তে ডিরেক্টরি তথ্য পাওয়া যায়নি। ইন্টারনেট সংযোগ যাচাই করে আবার চেষ্টা করুন।"
                                    },
                                    icon = MmpIcons.Users,
                                    actionText = if (uiState.hasActiveFilters) "ফিল্টার মুছুন" else "আবার চেষ্টা করুন",
                                    onActionClick = {
                                        if (uiState.hasActiveFilters) {
                                            viewModel.clearFilters()
                                        } else {
                                            viewModel.refresh()
                                        }
                                    },
                                )
                            }
                        }
                    }

                    else -> {
                        itemsIndexed(
                            items = uiState.surveyors,
                            key = { _, surveyor -> surveyor.id },
                        ) { index, surveyor ->
                            val accentColor = accentPalette[index % accentPalette.size]
                            SurveyorCard(
                                surveyor = surveyor,
                                accentColor = accentColor,
                                onViewProfile = { onSurveyorClick(surveyor.slug) },
                                onCall = {
                                    normalizeDialPhone(surveyor.phone)?.let(onCallSurveyor)
                                },
                                onWhatsApp = {
                                    val waSource = surveyor.whatsappNumber?.takeIf { it.isNotBlank() }
                                        ?: surveyor.phone
                                    buildWhatsAppUrl(waSource)?.let(onWhatsAppSurveyor)
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    if (isFilterSheetOpen) {
        SurveyorFilterSheet(
            currentFilter = uiState.filter,
            districts = uiState.districts,
            services = uiState.services,
            onApply = viewModel::applyFilters,
            onClear = viewModel::clearFilters,
            onDismiss = { isFilterSheetOpen = false },
        )
    }
}

@Composable
private fun FilterTriggerButton(
    activeCount: Int,
    onClick: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val hasActive = activeCount > 0

    Surface(
        onClick = onClick,
        shape = MmpRadius.shapeMd,
        color = if (hasActive) colors.highlight else colors.card,
        contentColor = if (hasActive) colors.highlightForeground else colors.foreground,
        border = BorderStroke(
            width = 1.dp,
            color = if (hasActive) colors.highlightForeground.copy(alpha = 0.20f) else colors.border,
        ),
        modifier = Modifier.defaultMinSize(minWidth = 40.dp, minHeight = 40.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = MmpSpacing.md, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
        ) {
            Icon(
                imageVector = Icons.Outlined.Tune,
                contentDescription = "ফিল্টার",
                tint = if (hasActive) colors.highlightForeground else colors.foreground,
                modifier = Modifier.size(18.dp),
            )
            if (hasActive) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(colors.highlightForeground),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = BengaliNumberFormatter.formatInteger(activeCount),
                        style = typography.labelMedium,
                        color = colors.highlight,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveFilterChip(
    label: String,
    containerColor: Color,
    contentColor: Color,
    onClear: () -> Unit,
) {
    val typography = MmpTheme.typography

    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        Surface(
            onClick = onClear,
            shape = MmpRadius.shapeSm,
            color = containerColor,
            contentColor = contentColor,
            border = BorderStroke(1.dp, contentColor.copy(alpha = 0.25f)),
            modifier = Modifier.defaultMinSize(minHeight = 28.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                Text(
                    text = label,
                    style = typography.labelMedium.copy(fontSize = 11.5.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "ফিল্টার সরান",
                    tint = contentColor,
                    modifier = Modifier.size(13.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SurveyorCard(
    surveyor: PublicSurveyor,
    accentColor: Color,
    onViewProfile: () -> Unit,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val dialPhone = normalizeDialPhone(surveyor.phone)
    val whatsAppUrl = buildWhatsAppUrl(
        surveyor.whatsappNumber?.takeIf { it.isNotBlank() } ?: surveyor.phone,
    )
    val locationLabel = surveyor.primaryLocationLabel()
    val ratingAccent = if (colors.isDark) colors.gold else colors.goldForeground
    val summary = surveyor.headline.ifBlank { surveyor.bio.orEmpty() }
    val minPrice = surveyor.services
        .mapNotNull { it.startingPrice.takeIf { p -> p > 0.0 } }
        .minOrNull()

    Surface(
        onClick = onViewProfile,
        shape = MmpRadius.shapeLg,
        color = colors.card,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.22f)),
        shadowElevation = if (colors.isDark) 0.dp else 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Top Row: Avatar, Identity/Location, Rating/NEW
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
            ) {
                SurveyorAvatar(
                    name = surveyor.name,
                    imageUrl = surveyor.imageUrl,
                    isPro = surveyor.isSubscribed,
                    size = 48.dp,
                    accentColor = accentColor,
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                    ) {
                        Text(
                            text = surveyor.name,
                            style = typography.titleMedium.copy(fontSize = 14.sp),
                            fontWeight = FontWeight.Bold,
                            color = colors.cardForeground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (surveyor.isVerified) {
                            Icon(
                                imageVector = MmpIcons.BadgeCheck,
                                contentDescription = "যাচাইকৃত",
                                tint = colors.primary,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                        if (surveyor.isSubscribed) {
                            Badge(
                                text = "প্রো",
                                variant = BadgeVariant.Highlight,
                                size = BadgeSize.Sm,
                            )
                        }
                    }

                    if (summary.isNotBlank()) {
                        Text(
                            text = summary,
                            style = typography.bodyMedium.copy(fontSize = 11.5.sp),
                            color = colors.mutedForeground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    if (!locationLabel.isNullOrBlank() || surveyor.experienceYears > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (!locationLabel.isNullOrBlank()) {
                                Icon(
                                    imageVector = MmpIcons.MapPin,
                                    contentDescription = null,
                                    tint = colors.blueprint,
                                    modifier = Modifier.size(12.dp),
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = locationLabel,
                                    style = typography.labelMedium.copy(fontSize = 11.sp),
                                    color = colors.mutedForeground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                            }
                            if (!locationLabel.isNullOrBlank() && surveyor.experienceYears > 0) {
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            if (surveyor.experienceYears > 0) {
                                Icon(
                                    imageVector = MmpIcons.Briefcase,
                                    contentDescription = null,
                                    tint = colors.clay,
                                    modifier = Modifier.size(12.dp),
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = formatExperienceBn(surveyor.experienceYears),
                                    style = typography.labelMedium.copy(fontSize = 11.sp),
                                    color = colors.mutedForeground,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                if (surveyor.totalReviews > 0) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = MmpIcons.StarFilled,
                            contentDescription = null,
                            tint = ratingAccent,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = formatRatingBn(surveyor.rating),
                            style = typography.monoSmall.copy(fontSize = 12.sp),
                            fontWeight = FontWeight.Bold,
                            color = colors.cardForeground,
                            maxLines = 1,
                        )
                        Text(
                            text = "(${BengaliNumberFormatter.formatInteger(surveyor.totalReviews)})",
                            style = typography.labelMedium.copy(fontSize = 11.sp),
                            color = colors.mutedForeground,
                            maxLines = 1,
                        )
                    }
                } else {
                    Surface(
                        shape = MmpRadius.shapeSm,
                        color = colors.blueprint.copy(alpha = 0.14f),
                    ) {
                        Text(
                            text = "NEW",
                            style = typography.labelMedium.copy(fontSize = 10.sp),
                            fontWeight = FontWeight.Bold,
                            color = colors.blueprint,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }

            // Specialty Chips Row
            if (surveyor.services.isNotEmpty()) {
                val visibleServices = surveyor.services.take(3).map { it.serviceName }
                val remainingCount = surveyor.services.size - visibleServices.size
                val chipLabels = if (remainingCount > 0) {
                    visibleServices + "+${BengaliNumberFormatter.formatInteger(remainingCount)} আরও"
                } else {
                    visibleServices
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    chipLabels.forEachIndexed { chipIndex, chipLabel ->
                        val isPrimaryChip = chipIndex == 0
                        Surface(
                            shape = MmpRadius.shapeSm,
                            color = if (isPrimaryChip) accentColor.copy(alpha = 0.10f) else colors.secondary,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isPrimaryChip) accentColor.copy(alpha = 0.25f) else colors.border,
                            ),
                        ) {
                            Text(
                                text = chipLabel,
                                style = typography.labelMedium.copy(fontSize = 10.5.sp),
                                color = if (isPrimaryChip) accentColor else colors.secondaryForeground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = colors.border.copy(alpha = 0.65f))

            // Bottom Footer Row: Starting fee + Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    if (minPrice != null) {
                        Text(
                            text = "শুরু",
                            style = typography.labelMedium.copy(fontSize = 10.5.sp),
                            color = colors.mutedForeground,
                            maxLines = 1,
                        )
                        Text(
                            text = formatFeeBn(minPrice),
                            style = typography.monoValue.copy(fontSize = 14.sp),
                            fontWeight = FontWeight.Bold,
                            color = colors.cardForeground,
                            maxLines = 1,
                        )
                    } else {
                        Text(
                            text = "ফি আলোচনা সাপেক্ষে",
                            style = typography.labelMedium.copy(fontSize = 11.5.sp),
                            color = colors.mutedForeground,
                            maxLines = 1,
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (whatsAppUrl != null) {
                        Surface(
                            onClick = onWhatsApp,
                            shape = MmpRadius.shapeMd,
                            color = colors.card,
                            border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.35f)),
                            modifier = Modifier.defaultMinSize(minHeight = 36.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ChatBubbleOutline,
                                    contentDescription = null,
                                    tint = colors.primary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "WhatsApp",
                                    style = typography.labelMedium.copy(fontSize = 12.sp),
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.foreground,
                                    maxLines = 1,
                                )
                            }
                        }
                    } else if (dialPhone != null) {
                        Surface(
                            onClick = onCall,
                            shape = MmpRadius.shapeMd,
                            color = colors.card,
                            border = BorderStroke(1.dp, colors.blueprint.copy(alpha = 0.35f)),
                            modifier = Modifier.defaultMinSize(minHeight = 36.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Phone,
                                    contentDescription = null,
                                    tint = colors.blueprint,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "কল",
                                    style = typography.labelMedium.copy(fontSize = 12.sp),
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.foreground,
                                    maxLines = 1,
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = onViewProfile,
                        shape = MmpRadius.shapeMd,
                        color = colors.primary,
                        contentColor = colors.primaryForeground,
                        modifier = Modifier.defaultMinSize(minHeight = 36.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                contentDescription = null,
                                tint = colors.primaryForeground,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "বিস্তারিত",
                                style = typography.labelMedium.copy(fontSize = 12.sp),
                                fontWeight = FontWeight.Bold,
                                color = colors.primaryForeground,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SurveyorCardSkeleton() {
    val colors = MmpTheme.colors

    Surface(
        shape = MmpRadius.shapeLg,
        color = colors.card,
        border = BorderStroke(1.dp, colors.border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
            ) {
                SkeletonCircle(size = 48.dp)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Skeleton(
                        modifier = Modifier
                            .fillMaxWidth(0.62f)
                            .height(14.dp),
                    )
                    Skeleton(
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .height(11.dp),
                    )
                    Skeleton(
                        modifier = Modifier
                            .fillMaxWidth(0.48f)
                            .height(11.dp),
                    )
                }
                Skeleton(
                    modifier = Modifier
                        .width(42.dp)
                        .height(18.dp),
                    shape = MmpRadius.shapeSm,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Skeleton(
                    modifier = Modifier
                        .width(72.dp)
                        .height(22.dp),
                    shape = MmpRadius.shapeSm,
                )
                Skeleton(
                    modifier = Modifier
                        .width(84.dp)
                        .height(22.dp),
                    shape = MmpRadius.shapeSm,
                )
                Skeleton(
                    modifier = Modifier
                        .width(64.dp)
                        .height(22.dp),
                    shape = MmpRadius.shapeSm,
                )
            }

            HorizontalDivider(color = colors.border.copy(alpha = 0.65f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Skeleton(
                        modifier = Modifier
                            .width(28.dp)
                            .height(10.dp),
                    )
                    Skeleton(
                        modifier = Modifier
                            .width(64.dp)
                            .height(15.dp),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Skeleton(
                        modifier = Modifier
                            .width(88.dp)
                            .height(36.dp),
                        shape = MmpRadius.shapeMd,
                    )
                    Skeleton(
                        modifier = Modifier
                            .width(84.dp)
                            .height(36.dp),
                        shape = MmpRadius.shapeMd,
                    )
                }
            }
        }
    }
}
