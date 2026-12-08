package com.mouzamappro.feature.calculation.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.mouzamappro.core.designsystem.common.BengaliNumberFormatter
import com.mouzamappro.core.designsystem.common.RelativeTimeFormatter
import com.mouzamappro.core.designsystem.common.SearchInput
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Avatar
import com.mouzamappro.core.designsystem.ui.AvatarFallback
import com.mouzamappro.core.designsystem.ui.AvatarSize
import com.mouzamappro.core.designsystem.ui.Badge
import com.mouzamappro.core.designsystem.ui.BadgeSize
import com.mouzamappro.core.designsystem.ui.BadgeVariant
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Field
import com.mouzamappro.core.designsystem.ui.FieldContent
import com.mouzamappro.core.designsystem.ui.FieldError
import com.mouzamappro.core.designsystem.ui.FieldLabel
import com.mouzamappro.core.designsystem.ui.Sheet
import com.mouzamappro.core.designsystem.ui.Skeleton
import com.mouzamappro.core.designsystem.ui.SkeletonCircle
import com.mouzamappro.feature.calculation.domain.CalculationShare
import com.mouzamappro.feature.calculation.domain.ShareUser

private val HairlineBorderWidth = 1.dp
private val CandidateListMaxHeight = 216.dp
private val ActiveShareListMaxHeight = 224.dp
private val SkeletonActionWidth = 72.dp

/**
 * IME-safe Design System v2 bottom sheet for direct read-only (`VIEW`) calculation sharing:
 * locked map-file warning, debounced recipient lookup, candidate sharing, and active share revocation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareCalculationSheet(
    state: ShareCalculationUiState,
    onSearchQueryChange: (String) -> Unit,
    onShareWithUser: (ShareUser) -> Unit,
    onRevokeShare: (CalculationShare) -> Unit,
    onRetryLoadShares: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val calculation = state.calculation ?: return
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val lockedMapLabel = calculation.mapName?.takeIf { it.isNotBlank() } ?: "নির্ধারিত নয়"
    val warningMapLabel = calculation.mapName?.takeIf { it.isNotBlank() } ?: "একই নামের ম্যাপ"

    Sheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        title = "হিসাব শেয়ার করুন",
        description = "অন্য ব্যবহারকারীর সাথে শুধু দেখার অনুমতিতে শেয়ার করুন",
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MmpRadius.shapeMd,
            color = colors.secondary.copy(alpha = 0.60f),
            border = BorderStroke(HairlineBorderWidth, colors.border),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MmpSpacing.md),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = calculation.name,
                        style = typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.foreground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Badge(
                        text = "শুধু দেখার জন্য",
                        variant = BadgeVariant.Blueprint,
                        size = BadgeSize.Sm,
                        leadingIcon = Icons.Outlined.Share,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = colors.clay,
                        modifier = Modifier.size(MmpSpacing.lg),
                    )
                    Text(
                        text = buildAnnotatedString {
                            append("লক করা ম্যাপ: ")
                            withStyle(
                                SpanStyle(
                                    color = colors.foreground,
                                    fontWeight = FontWeight.Medium,
                                ),
                            ) {
                                append(lockedMapLabel)
                            }
                        },
                        style = typography.labelMedium,
                        color = colors.mutedForeground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        if (!state.isOnline) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MmpRadius.shapeMd,
                color = colors.destructive.copy(alpha = 0.10f),
                border = BorderStroke(HairlineBorderWidth, colors.destructive.copy(alpha = 0.30f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(MmpSpacing.md),
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = MmpIcons.AlertCircle,
                        contentDescription = null,
                        tint = colors.destructive,
                        modifier = Modifier.size(MmpSpacing.lg),
                    )
                    Text(
                        text = ShareCalculationViewModel.OFFLINE_NOTICE_BN,
                        style = typography.labelMedium,
                        color = colors.destructive,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MmpRadius.shapeMd,
            color = colors.clay.copy(alpha = 0.08f),
            border = BorderStroke(HairlineBorderWidth, colors.clay.copy(alpha = 0.30f)),
        ) {
            Text(
                text = buildAnnotatedString {
                    append("গুরুত্বপূর্ণ: আপনি যাঁকে শেয়ার করবেন, প্রজেক্টটি খুলতে হলে তাঁর ডিভাইস থেকে ঠিক ")
                    withStyle(
                        SpanStyle(
                            color = colors.foreground,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    ) {
                        append(warningMapLabel)
                    }
                    append(" ফাইলটি আপলোড করতে হবে।")
                },
                style = typography.bodyMedium,
                color = colors.clay,
                modifier = Modifier.padding(MmpSpacing.md),
            )
        }

        val searchError = state.searchErrorBn
        Field(isError = !searchError.isNullOrBlank()) {
            FieldLabel(
                text = "রিসিভার খুঁজুন (নাম, ইমেইল বা ফোন নম্বর)",
                enabled = state.isOnline,
            )
            FieldContent {
                SearchInput(
                    value = state.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = "নাম, ইমেইল বা ফোন নম্বর লিখে খুঁজুন...",
                    debounceMs = 0L,
                    enabled = state.isOnline,
                    modifier = Modifier.fillMaxWidth(),
                )

                if (state.showShortQueryHint && state.isOnline) {
                    Text(
                        text = "খুঁজতে অন্তত ২টি অক্ষর লিখুন...",
                        style = typography.labelMedium,
                        color = colors.mutedForeground,
                    )
                }

                FieldError(message = searchError)
            }
        }

        if (state.isOnline && state.isSearchActive && searchError.isNullOrBlank()) {
            when {
                state.isSearching && state.candidates.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                    ) {
                        repeat(2) { ShareRowSkeleton() }
                    }
                }

                state.candidates.isEmpty() -> {
                    DashedEmptyNotice(
                        text = "\"${state.debouncedQuery}\" এর সাথে কোনো ইউজার মেলেনি।",
                    )
                }

                else -> {
                    val sharedIds = state.sharedRecipientIds
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = CandidateListMaxHeight)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                    ) {
                        state.candidates.forEach { user ->
                            val alreadyShared = user.id in sharedIds
                            ShareCandidateRow(
                                user = user,
                                alreadyShared = alreadyShared,
                                isSharing = state.sharingUserId == user.id,
                                actionsEnabled = state.isOnline && state.sharingUserId == null,
                                onShareClick = { onShareWithUser(user) },
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = colors.border)

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Group,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(MmpSpacing.lg),
                )
                Text(
                    text = "যাদের সাথে শেয়ার করা আছে",
                    style = typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.foreground,
                    modifier = Modifier.weight(1f),
                )
                if (state.shares.isNotEmpty()) {
                    Badge(
                        text = "${BengaliNumberFormatter.formatInteger(state.shares.size)} জন",
                        variant = BadgeVariant.Secondary,
                        size = BadgeSize.Sm,
                    )
                }
            }

            when {
                state.isLoadingShares -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                    ) {
                        repeat(2) { ShareRowSkeleton() }
                    }
                }

                !state.sharesErrorBn.isNullOrBlank() -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MmpRadius.shapeMd,
                        color = colors.destructive.copy(alpha = 0.08f),
                        border = BorderStroke(HairlineBorderWidth, colors.destructive.copy(alpha = 0.28f)),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = MmpSpacing.md,
                                    end = MmpSpacing.xs,
                                    top = MmpSpacing.xs,
                                    bottom = MmpSpacing.xs,
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                        ) {
                            Text(
                                text = state.sharesErrorBn,
                                style = typography.labelMedium,
                                color = colors.destructive,
                                modifier = Modifier.weight(1f),
                            )
                            Button(
                                text = "আবার চেষ্টা",
                                onClick = onRetryLoadShares,
                                variant = ButtonVariant.Link,
                                size = ButtonSize.Default,
                                enabled = state.isOnline,
                            )
                        }
                    }
                }

                state.shares.isEmpty() -> {
                    DashedEmptyNotice(
                        text = if (state.isOnline) {
                            "এখনও কারও সাথে শেয়ার করা হয়নি।"
                        } else {
                            "অনলাইন হলে শেয়ার তালিকা দেখা যাবে।"
                        },
                    )
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = ActiveShareListMaxHeight)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                    ) {
                        state.shares.forEach { share ->
                            ActiveShareRow(
                                share = share,
                                isRevoking = state.revokingRecipientId == share.recipient.id,
                                actionsEnabled = state.isOnline && state.revokingRecipientId == null,
                                onRevokeClick = { onRevokeShare(share) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShareCandidateRow(
    user: ShareUser,
    alreadyShared: Boolean,
    isSharing: Boolean,
    actionsEnabled: Boolean,
    onShareClick: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MmpRadius.shapeMd,
        color = colors.card,
        border = BorderStroke(HairlineBorderWidth, colors.border),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MmpSpacing.md, vertical = MmpSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ShareUserAvatar(
                name = user.name,
                imageUrl = user.imageUrl,
                size = AvatarSize.Default,
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                Text(
                    text = user.name,
                    style = typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.foreground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = user.email,
                    style = typography.labelMedium,
                    color = colors.mutedForeground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (alreadyShared) {
                Badge(
                    text = "শেয়ার করা আছে",
                    variant = BadgeVariant.Primary,
                    size = BadgeSize.Sm,
                    leadingIcon = Icons.Rounded.Check,
                )
            } else {
                Button(
                    text = "শেয়ার করুন",
                    loadingText = "শেয়ার হচ্ছে...",
                    onClick = onShareClick,
                    variant = ButtonVariant.Highlight,
                    size = ButtonSize.Default,
                    leadingIcon = Icons.Outlined.PersonAdd,
                    loading = isSharing,
                    enabled = actionsEnabled,
                )
            }
        }
    }
}

@Composable
private fun ActiveShareRow(
    share: CalculationShare,
    isRevoking: Boolean,
    actionsEnabled: Boolean,
    onRevokeClick: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val relativeTime = remember(share.createdAt) {
        RelativeTimeFormatter.formatIso(share.createdAt)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MmpRadius.shapeMd,
        color = colors.card,
        border = BorderStroke(HairlineBorderWidth, colors.border),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MmpSpacing.md, vertical = MmpSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ShareUserAvatar(
                name = share.recipient.name,
                imageUrl = share.recipient.imageUrl,
                size = AvatarSize.Sm,
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                Text(
                    text = share.recipient.name,
                    style = typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.foreground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${share.recipient.email} · $relativeTime",
                    style = typography.labelMedium,
                    color = colors.mutedForeground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Button(
                text = "বাতিল",
                loadingText = "বাতিল হচ্ছে...",
                onClick = onRevokeClick,
                variant = ButtonVariant.Destructive,
                size = ButtonSize.Default,
                leadingIcon = Icons.Outlined.DeleteOutline,
                loading = isRevoking,
                enabled = actionsEnabled,
            )
        }
    }
}

@Composable
private fun ShareUserAvatar(
    name: String,
    imageUrl: String?,
    size: AvatarSize,
) {
    val context = LocalContext.current
    val trimmedUrl = imageUrl?.trim()?.takeIf { it.isNotEmpty() }
    var loadFailed by remember(trimmedUrl) { mutableStateOf(false) }
    val initials = remember(name) { extractInitials(name) }

    Avatar(size = size) {
        AvatarFallback(initials = initials)
        if (trimmedUrl != null && !loadFailed) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(trimmedUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                onError = { loadFailed = true },
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape),
            )
        }
    }
}

@Composable
private fun ShareRowSkeleton() {
    val colors = MmpTheme.colors

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MmpRadius.shapeMd,
        color = colors.card,
        border = BorderStroke(HairlineBorderWidth, colors.border),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MmpSpacing.md, vertical = MmpSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SkeletonCircle(size = AvatarSize.Default.dp)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                Skeleton(
                    modifier = Modifier
                        .fillMaxWidth(0.55f)
                        .height(MmpSpacing.md),
                )
                Skeleton(
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(MmpSpacing.sm),
                )
            }
            Skeleton(
                modifier = Modifier
                    .size(width = SkeletonActionWidth, height = MmpSpacing.xl),
                shape = MmpRadius.shapeSm,
            )
        }
    }
}

@Composable
private fun DashedEmptyNotice(text: String) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MmpRadius.shapeMd,
        color = colors.secondary.copy(alpha = 0.45f),
        border = BorderStroke(HairlineBorderWidth, colors.border),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MmpSpacing.md, vertical = MmpSpacing.md),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = typography.labelMedium,
                color = colors.mutedForeground,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private fun extractInitials(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    return when {
        parts.isEmpty() -> "U"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "${parts[0].first()}${parts[1].first()}".uppercase()
    }
}
