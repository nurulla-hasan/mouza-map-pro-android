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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mouzamappro.core.designsystem.component.BengaliNumberFormatter
import com.mouzamappro.core.designsystem.component.MmpBadge
import com.mouzamappro.core.designsystem.component.MmpBadgeVariant
import com.mouzamappro.core.designsystem.component.MmpButton
import com.mouzamappro.core.designsystem.component.MmpButtonVariant
import com.mouzamappro.core.designsystem.component.MmpCard
import com.mouzamappro.core.designsystem.component.MmpCardVariant
import com.mouzamappro.core.designsystem.component.MmpEmptyState
import com.mouzamappro.core.designsystem.component.MmpTextField
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.feature.surveyor.domain.PublicSurveyor
import com.mouzamappro.feature.surveyor.domain.SurveyorSortBy

/**
 * Verified Surveyor Directory (`সার্ভেয়ার` tab) with live Bengali search, district/service/rating
 * filters, offline Room cache indicator, and multi-accent surveyor cards.
 */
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

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
    ) {
        // Search bar + Filter & Refresh actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            MmpTextField(
                value = uiState.filter.searchTerm,
                onValueChange = viewModel::onSearchChange,
                placeholder = "নাম, জেলা বা সেবা দিয়ে খুঁজুন...",
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                },
                trailingIcon = if (uiState.filter.searchTerm.isNotBlank()) {
                    {
                        IconButton(
                            onClick = { viewModel.onSearchChange("") },
                            modifier = Modifier.size(36.dp),
                        ) {
                            Icon(
                                imageVector = MmpIcons.X,
                                contentDescription = "অনুসন্ধান মুছুন",
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                } else {
                    null
                },
                modifier = Modifier.weight(1f),
            )

            FilterTriggerButton(
                activeCount = uiState.activeFilterCount,
                onClick = { isFilterSheetOpen = true },
            )

            Surface(
                onClick = viewModel::refresh,
                enabled = !uiState.isRefreshing,
                shape = MmpRadius.shapeMd,
                color = colors.card,
                contentColor = colors.foreground,
                border = BorderStroke(1.dp, colors.border),
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (uiState.isRefreshing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = colors.primary,
                        )
                    } else {
                        Icon(
                            imageVector = MmpIcons.RotateCcw,
                            contentDescription = "রিফ্রেশ করুন",
                            tint = colors.foreground,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        // Quick sort chips & active filter chips
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val quickSorts = listOf(
                SurveyorSortBy.RATING_DESC,
                SurveyorSortBy.EXPERIENCE_DESC,
                SurveyorSortBy.NEWEST,
            )
            items(quickSorts, key = { it.name }) { sortBy ->
                val isSelected = uiState.filter.sortBy == sortBy
                Surface(
                    onClick = { viewModel.onSortSelected(sortBy) },
                    shape = MmpRadius.shapeFull,
                    color = if (isSelected) colors.primary else colors.card,
                    contentColor = if (isSelected) colors.primaryForeground else colors.foreground,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isSelected) colors.primary else colors.border,
                    ),
                    modifier = Modifier.defaultMinSize(minHeight = 34.dp),
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = MmpSpacing.md, vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = sortBy.toLabelBn(),
                            style = typography.labelLarge,
                            color = if (isSelected) colors.primaryForeground else colors.foreground,
                            maxLines = 1,
                        )
                    }
                }
            }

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

        // Offline cache status indicator
        if (!isOnline) {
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

        // Non-destructive refresh error banner (cached data remains visible below)
        val errorMessage = uiState.errorMessageBn
        if (!errorMessage.isNullOrBlank() && isOnline) {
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

        // Main directory list / loading / empty state
        when {
            uiState.surveyors.isEmpty() && uiState.isRefreshing && !uiState.hasCompletedInitialLoad -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                    ) {
                        CircularProgressIndicator(color = colors.primary)
                        Text(
                            text = "সার্ভেয়ার তালিকা লোড হচ্ছে...",
                            style = typography.bodyMedium,
                            color = colors.mutedForeground,
                        )
                    }
                }
            }

            uiState.surveyors.isEmpty() -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
                ) {
                    if ((isSurveyor && onManageSurveyorProfile != null) ||
                        (!isSurveyor && onJoinAsSurveyor != null)
                    ) {
                        DirectoryOnboardingCtaBanner(
                            isSurveyor = isSurveyor,
                            onJoinAsSurveyor = onJoinAsSurveyor,
                            onManageSurveyorProfile = onManageSurveyorProfile,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        MmpEmptyState(
                            title = "কোনো সার্ভেয়ার পাওয়া যায়নি",
                            subtitle = if (uiState.hasActiveFilters) {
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
                val accentPalette = listOf(
                    colors.primary,
                    colors.blueprint,
                    colors.clay,
                    colors.plum,
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
                    contentPadding = PaddingValues(bottom = MmpSpacing.xl),
                ) {
                    if ((isSurveyor && onManageSurveyorProfile != null) ||
                        (!isSurveyor && onJoinAsSurveyor != null)
                    ) {
                        item(key = "directory_onboarding_cta") {
                            DirectoryOnboardingCtaBanner(
                                isSurveyor = isSurveyor,
                                onJoinAsSurveyor = onJoinAsSurveyor,
                                onManageSurveyorProfile = onManageSurveyorProfile,
                            )
                        }
                    }
                    item(key = "directory_count_header") {
                        Text(
                            text = "মোট ${BengaliNumberFormatter.formatInteger(uiState.surveyors.size)} জন সার্ভেয়ার",
                            style = typography.labelMedium,
                            color = colors.mutedForeground,
                        )
                    }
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
        modifier = Modifier.defaultMinSize(minWidth = 44.dp, minHeight = 44.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = MmpSpacing.md, vertical = 10.dp),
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

    Surface(
        onClick = onClear,
        shape = MmpRadius.shapeFull,
        color = containerColor,
        contentColor = contentColor,
        border = BorderStroke(1.dp, contentColor.copy(alpha = 0.25f)),
        modifier = Modifier.defaultMinSize(minHeight = 34.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = MmpSpacing.sm, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
        ) {
            Text(
                text = label,
                style = typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = "ফিল্টার সরান",
                tint = contentColor,
                modifier = Modifier.size(14.dp),
            )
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

    MmpCard(
        variant = MmpCardVariant.Elevated,
        onClick = onViewProfile,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            // Header row: Avatar, Name, Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.md),
            ) {
                SurveyorAvatar(
                    name = surveyor.name,
                    imageUrl = surveyor.imageUrl,
                    isPro = surveyor.isSubscribed,
                    size = 52.dp,
                    accentColor = accentColor,
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                    ) {
                        Text(
                            text = surveyor.name,
                            style = typography.titleMedium,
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
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        if (surveyor.isSubscribed) {
                            Surface(
                                shape = MmpRadius.shapeFull,
                                color = colors.highlight,
                                contentColor = colors.highlightForeground,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Icon(
                                        imageVector = MmpIcons.Crown,
                                        contentDescription = null,
                                        tint = colors.highlightForeground,
                                        modifier = Modifier.size(11.dp),
                                    )
                                    Text(
                                        text = "PRO",
                                        style = typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.highlightForeground,
                                    )
                                }
                            }
                        }
                    }

                    if (surveyor.headline.isNotBlank()) {
                        Text(
                            text = surveyor.headline,
                            style = typography.bodyMedium,
                            color = colors.mutedForeground,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Meta stats row: Verified pill, District, Experience, Rating
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                if (surveyor.isVerified) {
                    MmpBadge(
                        text = "যাচাইকৃত",
                        variant = MmpBadgeVariant.Pro,
                        leadingIcon = MmpIcons.BadgeCheck,
                    )
                }

                if (!locationLabel.isNullOrBlank()) {
                    MetaPill(
                        text = locationLabel,
                        icon = MmpIcons.MapPin,
                        tint = colors.blueprint,
                    )
                }

                MetaPill(
                    text = formatExperienceBn(surveyor.experienceYears),
                    icon = MmpIcons.Briefcase,
                    tint = colors.clay,
                )

                MetaPill(
                    text = "${formatRatingBn(surveyor.rating)} (${BengaliNumberFormatter.formatInteger(surveyor.totalReviews)})",
                    icon = MmpIcons.StarFilled,
                    tint = ratingAccent,
                )
            }

            // Top service tags with starting fee
            if (surveyor.services.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    surveyor.services.take(3).forEach { item ->
                        Surface(
                            shape = MmpRadius.shapeSm,
                            color = colors.muted,
                            border = BorderStroke(1.dp, colors.border),
                        ) {
                            Text(
                                text = "${item.serviceName} • ${formatFeeBn(item.startingPrice)}",
                                style = typography.labelMedium,
                                color = colors.foreground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = MmpSpacing.sm, vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            HorizontalDivider(thickness = 1.dp, color = colors.border)

            // Quick action row: Call / WhatsApp / View Profile
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (dialPhone != null) {
                    Surface(
                        onClick = onCall,
                        shape = MmpRadius.shapeMd,
                        color = colors.highlight,
                        contentColor = colors.highlightForeground,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 40.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = MmpSpacing.sm, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Phone,
                                contentDescription = null,
                                tint = colors.highlightForeground,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.size(MmpSpacing.xs))
                            Text(
                                text = "কল করুন",
                                style = typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.highlightForeground,
                                maxLines = 1,
                            )
                        }
                    }
                }

                if (whatsAppUrl != null) {
                    MmpButton(
                        text = "হোয়াটসঅ্যাপ",
                        variant = MmpButtonVariant.Outline,
                        leadingIcon = Icons.Outlined.ChatBubbleOutline,
                        onClick = onWhatsApp,
                        modifier = Modifier.weight(1f),
                    )
                }

                MmpButton(
                    text = "প্রোফাইল",
                    variant = MmpButtonVariant.Primary,
                    trailingIcon = MmpIcons.ArrowUpRight,
                    onClick = onViewProfile,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun MetaPill(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Surface(
        shape = MmpRadius.shapeFull,
        color = tint.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.25f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = MmpSpacing.sm, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(12.dp),
            )
            Text(
                text = text,
                style = typography.labelMedium,
                color = colors.foreground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DirectoryOnboardingCtaBanner(
    isSurveyor: Boolean,
    onJoinAsSurveyor: (() -> Unit)?,
    onManageSurveyorProfile: (() -> Unit)?,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    if (isSurveyor && onManageSurveyorProfile != null) {
        MmpCard(
            variant = MmpCardVariant.Outlined,
            onClick = onManageSurveyorProfile,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    MmpBadge(
                        text = "সার্ভেয়ার প্রোফাইল",
                        variant = MmpBadgeVariant.Pro,
                        leadingIcon = MmpIcons.BadgeCheck,
                    )
                    Text(
                        text = "সার্ভেয়ার প্রোফাইল ম্যানেজ করুন",
                        style = typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.cardForeground,
                    )
                    Text(
                        text = "সেবার এলাকা, প্রারম্ভিক ফি এবং যাচাই অবস্থা দেখুন ও হালনাগাদ করুন।",
                        style = typography.bodyMedium,
                        color = colors.mutedForeground,
                    )
                }
                Icon(
                    imageVector = MmpIcons.ArrowUpRight,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    } else if (!isSurveyor && onJoinAsSurveyor != null) {
        MmpCard(
            variant = MmpCardVariant.Accent,
            onClick = onJoinAsSurveyor,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    Surface(
                        shape = MmpRadius.shapeFull,
                        color = colors.highlight,
                        contentColor = colors.highlightForeground,
                    ) {
                        Text(
                            text = "সার্ভেয়ারদের জন্য",
                            style = typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.highlightForeground,
                            modifier = Modifier.padding(horizontal = MmpSpacing.sm, vertical = 2.dp),
                        )
                    }
                    Text(
                        text = "আপনি কি একজন সার্ভেয়ার? ডিরেক্টরিতে যোগ দিন",
                        style = typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.accentForeground,
                    )
                    Text(
                        text = "যাচাইকৃত প্রোফাইল তৈরি করে সারা দেশের জমি মালিকদের সাথে যুক্ত হোন।",
                        style = typography.bodyMedium,
                        color = colors.accentForeground.copy(alpha = 0.85f),
                    )
                }
                Icon(
                    imageVector = MmpIcons.ArrowUpRight,
                    contentDescription = null,
                    tint = colors.accentForeground,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
