package com.mouzamappro.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.theme.MmpThemeMode

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MmpPrimitivesShowcaseContent() {
    MmpScreenScaffold(
        scrollable = true,
        topBar = {
            MmpTopBar(
                title = "মৌজা ম্যাপ প্রো",
                subtitle = "ডিজাইন সিস্টেম প্রিভিউ",
                onNavigateBack = {},
            )
        },
        offlineBanner = {
            MmpOfflineBanner(
                isOffline = true,
                remainingLeaseText = "মেয়াদ বাকি ৫ দিন",
                pendingSyncCount = 3,
            )
        },
    ) {
        MmpLogo(size = MmpLogoSize.Large, showTagline = true)

        MmpThemeToggle(
            selectedMode = MmpThemeMode.System,
            onModeSelected = {},
        )

        MmpSectionHeading(
            title = "ব্যাজ ও বাটন ভ্যারিয়েন্ট",
            subtitle = "সকল বাটন ৪৮ডিপি ন্যূনতম টাচ টার্গেট মেনে চলে",
            leadingIcon = Icons.Outlined.Calculate,
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            MmpBadge(text = "PRO", variant = MmpBadgeVariant.Pro)
            MmpBadge(text = "ফ্রি", variant = MmpBadgeVariant.Free)
            MmpBadge(text = "সেরা অফার", variant = MmpBadgeVariant.BestOffer)
            MmpBadge(text = "অপেক্ষমাণ", variant = MmpBadgeVariant.Pending)
            MmpBadge(text = "খসড়া", variant = MmpBadgeVariant.Neutral)
            MmpBadge(text = "বাতিল", variant = MmpBadgeVariant.Destructive)
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            MmpButton(text = "সাইন ইন করুন", onClick = {})
            MmpButton(text = "সেকেন্ডারি", variant = MmpButtonVariant.Secondary, onClick = {})
            MmpButton(text = "আউটলাইন", variant = MmpButtonVariant.Outline, onClick = {})
            MmpButton(
                text = "প্রিন্ট শিট",
                variant = MmpButtonVariant.Blueprint,
                leadingIcon = Icons.Outlined.Print,
                onClick = {},
            )
            MmpButton(text = "সেরা অফার", variant = MmpButtonVariant.Clay, onClick = {})
            MmpButton(text = "মুছে ফেলুন", variant = MmpButtonVariant.Destructive, onClick = {})
            MmpButton(text = "লোড হচ্ছে", isLoading = true, onClick = {})
        }

        MmpCard(variant = MmpCardVariant.Elevated, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "প্লট নং ১২৪ • শতক পরিমাপ",
                    style = MmpTheme.typography.titleMedium,
                    color = MmpTheme.colors.cardForeground,
                )
                MmpRelativeTime(
                    isoTimestamp = "2026-12-07T08:05:00Z",
                    nowEpochMillis = 1_796_631_000_000L,
                )
            }
            MmpStarRating(rating = 4.5f, showNumericValue = true)
        }

        MmpSearchField(query = "", onQueryChange = {})

        MmpBengaliNumericField(
            value = "125.75",
            onValueChange = {},
            label = "জমির পরিমাণ",
            unitLabel = "শতক",
        )

        MmpPasswordField(
            value = "secret123",
            onValueChange = {},
        )

        MmpOtpInput(
            otp = "4829",
            onOtpChange = {},
            label = "৬ সংখ্যার ওটিপি কোড",
            displayBengaliDigits = true,
        )

        MmpAccordion(
            title = "অফলাইনে প্রো টুল কীভাবে কাজ করে?",
            initiallyExpanded = true,
        ) {
            Text(
                text = "স্বাক্ষরিত অফলাইন প্রো লিজ সক্রিয় থাকলে ইন্টারনেট ছাড়াই সকল টুল ব্যবহার করা যায়।",
                style = MmpTheme.typography.bodyMedium,
                color = MmpTheme.colors.mutedForeground,
            )
        }

        MmpProGate(
            hasProAccess = false,
            onUpgradeClick = {},
            leaseStatusText = "লিজের মেয়াদ শেষ",
        )

        MmpSkeleton(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
        )

        MmpEmptyState(
            title = "কোনো হিসাব সংরক্ষিত নেই",
            subtitle = "নতুন জমির পরিমাপ শুরু করতে নিচের বাটনে ট্যাপ করুন।",
            icon = Icons.Outlined.Map,
            actionText = "নতুন পরিমাপ",
            onActionClick = {},
        )
    }
}

@Composable
private fun MmpToolScaffoldPreviewContent() {
    MmpToolScaffold(
        canvas = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MmpTheme.colors.muted),
                contentAlignment = Alignment.Center,
            ) {
                MmpBrandLoader()
            }
        },
        topBar = {
            MmpTopBar(
                title = "ভূমি পরিমাপ স্টুডিও",
                subtitle = "স্কেল ১৬ ইঞ্চি = ১ মাইল",
                variant = MmpTopBarVariant.Floating,
                applySystemBarInsets = false,
                onNavigateBack = {},
            )
        },
        resultsPill = {
            MmpResultsPill(
                label = "ক্ষেত্রফল",
                valueText = "১২.৪৫ শতক",
                secondaryText = "৫৪২৩.২ বর্গফুট",
            )
        },
        floatingDock = {
            MmpFloatingDock {
                MmpButton(
                    icon = Icons.Outlined.Add,
                    contentDescription = "বিন্দু যোগ করুন",
                    variant = MmpButtonVariant.Primary,
                    onClick = {},
                )
                MmpButton(
                    icon = Icons.Outlined.Straighten,
                    contentDescription = "দূরত্ব মাপুন",
                    variant = MmpButtonVariant.Ghost,
                    onClick = {},
                )
                MmpButton(
                    icon = Icons.Outlined.Print,
                    contentDescription = "প্রিন্ট প্রিভিউ",
                    variant = MmpButtonVariant.Ghost,
                    onClick = {},
                )
            }
        },
    )
}

@Preview(name = "Primitives Showcase - Light", showBackground = true, heightDp = 1600)
@Composable
private fun MmpPrimitivesShowcaseLightPreview() {
    MmpTheme(darkTheme = false) {
        MmpPrimitivesShowcaseContent()
    }
}

@Preview(name = "Primitives Showcase - Dark", showBackground = true, heightDp = 1600)
@Composable
private fun MmpPrimitivesShowcaseDarkPreview() {
    MmpTheme(darkTheme = true) {
        MmpPrimitivesShowcaseContent()
    }
}

@Preview(name = "Tool Scaffold - Light", showBackground = true)
@Composable
private fun MmpToolScaffoldLightPreview() {
    MmpTheme(darkTheme = false) {
        MmpToolScaffoldPreviewContent()
    }
}

@Preview(name = "Tool Scaffold - Dark", showBackground = true)
@Composable
private fun MmpToolScaffoldDarkPreview() {
    MmpTheme(darkTheme = true) {
        MmpToolScaffoldPreviewContent()
    }
}
