package com.mouzamappro.core.designsystem.common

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.theme.MmpThemeMode
import com.mouzamappro.core.designsystem.ui.Avatar
import com.mouzamappro.core.designsystem.ui.AvatarFallback
import com.mouzamappro.core.designsystem.ui.AvatarSize
import com.mouzamappro.core.designsystem.ui.Badge
import com.mouzamappro.core.designsystem.ui.BadgeVariant
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Card
import com.mouzamappro.core.designsystem.ui.CardContent
import com.mouzamappro.core.designsystem.ui.CardVariant
import com.mouzamappro.core.designsystem.ui.Skeleton
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DesignSystemShowcaseContent() {
    var search by remember { mutableStateOf("") }
    var numeric by remember { mutableDoubleStateOf(125.75) }
    var password by remember { mutableStateOf("secret123") }
    var otp by remember { mutableStateOf("4829") }
    var filter by remember { mutableStateOf<String?>(null) }
    var multiSelected by remember { mutableStateOf(listOf("survey", "mouza")) }
    var selectedDate by remember { mutableStateOf<LocalDate?>(LocalDate.of(2026, 12, 8)) }
    var rating by remember { mutableIntStateOf(4) }

    ScreenScaffold(
        scrollable = true,
        topBar = {
            TopBar(
                title = "মৌজা ম্যাপ প্রো",
                subtitle = "ডিজাইন সিস্টেম v2 প্রিভিউ",
                onNavigateBack = {},
            )
        },
        offlineBanner = {
            OfflineBanner(
                isOffline = true,
                remainingLeaseText = "মেয়াদ বাকি ৫ দিন",
                pendingSyncCount = 3,
            )
        },
    ) {
        PageWrapper(padding = PagePadding.Compact) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Logo(size = LogoSize.Large, showTagline = true)
                Avatar(size = AvatarSize.Lg, isPro = true) {
                    AvatarFallback(initials = "MMP")
                }
            }

            ThemeToggle(
                selectedMode = MmpThemeMode.System,
                onModeSelected = {},
            )

            SectionHeading(
                eyebrow = "কম্পোনেন্ট ক্যাটালগ",
                badge = "Design v2",
                title = "ব্যাজ ও বাটন ভ্যারিয়েন্ট",
                description = "সকল বাটন ৪৮ডিপি ন্যূনতম টাচ টার্গেট মেনে চলে",
                leadingIcon = Icons.Outlined.Calculate,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                Badge(text = "PRO", variant = BadgeVariant.Pro)
                Badge(text = "ফ্রি", variant = BadgeVariant.Free)
                Badge(text = "সেরা অফার", variant = BadgeVariant.BestOffer)
                Badge(text = "অপেক্ষমাণ", variant = BadgeVariant.Pending)
                Badge(text = "সতর্কতা", variant = BadgeVariant.Warning)
                Badge(text = "খসড়া", variant = BadgeVariant.Ghost)
                Badge(text = "বাতিল", variant = BadgeVariant.Destructive)
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                Button(text = "সাইন ইন করুন", onClick = {})
                Button(text = "সেকেন্ডারি", variant = ButtonVariant.Secondary, onClick = {})
                Button(text = "আউটলাইন", variant = ButtonVariant.Outline, onClick = {})
                Button(
                    text = "প্রিন্ট শিট",
                    variant = ButtonVariant.Blueprint,
                    leadingIcon = Icons.Outlined.Print,
                    onClick = {},
                )
                Button(text = "সেরা অফার", variant = ButtonVariant.Clay, onClick = {})
                Button(text = "মুছে ফেলুন", variant = ButtonVariant.Destructive, onClick = {})
                Button(text = "লোড হচ্ছে", loading = true, onClick = {})
            }

            Card(variant = CardVariant.Default, modifier = Modifier.fillMaxWidth()) {
                CardContent {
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
                        RelativeTime(
                            isoTimestamp = "2026-12-07T08:05:00Z",
                            nowEpochMillis = 1_796_631_000_000L,
                        )
                    }
                    StarRating(
                        rating = rating.toFloat(),
                        onRate = { rating = it },
                        showNumericValue = true,
                    )
                }
            }

            SearchInput(
                value = search,
                onValueChange = { search = it },
            )

            FilterSelect(
                options = listOf(
                    FilterOption(value = "dhaka", label = "ঢাকা"),
                    FilterOption(value = "chattogram", label = "চট্টগ্রাম"),
                ),
                selectedValue = filter,
                onValueChange = { filter = it },
                placeholder = "সকল বিভাগ",
            )

            FormInput(
                value = numeric,
                onValueChange = { numeric = it },
                label = "জমির পরিমাণ",
                suffix = "শতক",
            )

            FormInput(
                value = password,
                onValueChange = { password = it },
                label = "পাসওয়ার্ড",
                type = FormTextType.Password,
            )

            FormInput(
                options = listOf(
                    MultiSelectOption(value = "survey", label = "জরিপ"),
                    MultiSelectOption(value = "mouza", label = "মৌজা ম্যাপ"),
                    MultiSelectOption(value = "partition", label = "বণ্টননামা"),
                ),
                selected = multiSelected,
                onSelectionChange = { multiSelected = it },
                label = "সার্ভিস সমূহ",
            )

            FormInput(
                selectedDate = selectedDate,
                onDateSelected = { selectedDate = it },
                label = "পরিমাপের তারিখ",
            )

            OtpInput(
                value = otp,
                onValueChange = { otp = it },
                label = "৬ সংখ্যার ওটিপি কোড",
            )

            FaqAccordion(
                title = "সাধারণ জিজ্ঞাসা",
                bg = SectionBg.Muted,
                faqs = listOf(
                    FaqItem(
                        question = "অফলাইনে প্রো টুল কীভাবে কাজ করে?",
                        answer = "স্বাক্ষরিত অফলাইন প্রো লিজ সক্রিয় থাকলে ইন্টারনেট ছাড়াই সকল টুল ব্যবহার করা যায়।",
                    ),
                ),
            )

            ProGate(
                hasProAccess = false,
                onUpgradeClick = {},
                leaseStatusText = "লিজের মেয়াদ শেষ",
            )

            Skeleton(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            )

            EmptyState(
                title = "কোনো হিসাব সংরক্ষিত নেই",
                description = "নতুন জমির পরিমাপ শুরু করতে নিচের বাটনে ট্যাপ করুন।",
                icon = Icons.Outlined.Map,
                actionText = "নতুন পরিমাপ",
                onActionClick = {},
            )
        }
    }
}

@Composable
private fun ToolScaffoldPreviewContent() {
    ToolScaffold(
        canvas = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MmpTheme.colors.muted),
                contentAlignment = Alignment.Center,
            ) {
                BrandLoader()
            }
        },
        topBar = {
            TopBar(
                title = "ভূমি পরিমাপ স্টুডিও",
                subtitle = "স্কেল ১৬ ইঞ্চি = ১ মাইল",
                variant = TopBarVariant.Floating,
                applySystemBarInsets = false,
                onNavigateBack = {},
            )
        },
        resultsPill = {
            ResultsPill(
                label = "ক্ষেত্রফল",
                valueText = "১২.৪৫ শতক",
                secondaryText = "৫৪২৩.২ বর্গফুট",
            )
        },
        floatingDock = {
            FloatingDock {
                Button(
                    icon = Icons.Outlined.Add,
                    contentDescription = "বিন্দু যোগ করুন",
                    variant = ButtonVariant.Default,
                    onClick = {},
                )
                Button(
                    icon = Icons.Outlined.Straighten,
                    contentDescription = "দূরত্ব মাপুন",
                    variant = ButtonVariant.Ghost,
                    onClick = {},
                )
                Button(
                    icon = Icons.Outlined.Print,
                    contentDescription = "প্রিন্ট প্রিভিউ",
                    variant = ButtonVariant.Ghost,
                    onClick = {},
                )
            }
        },
    )
}

@Preview(name = "Design System Showcase - Light", showBackground = true, heightDp = 2000)
@Composable
private fun DesignSystemShowcaseLightPreview() {
    MmpTheme(darkTheme = false) {
        DesignSystemShowcaseContent()
    }
}

@Preview(name = "Design System Showcase - Dark", showBackground = true, heightDp = 2000)
@Composable
private fun DesignSystemShowcaseDarkPreview() {
    MmpTheme(darkTheme = true) {
        DesignSystemShowcaseContent()
    }
}

@Preview(name = "Tool Scaffold v2 - Light", showBackground = true)
@Composable
private fun ToolScaffoldLightPreview() {
    MmpTheme(darkTheme = false) {
        ToolScaffoldPreviewContent()
    }
}

@Preview(name = "Tool Scaffold v2 - Dark", showBackground = true)
@Composable
private fun ToolScaffoldDarkPreview() {
    MmpTheme(darkTheme = true) {
        ToolScaffoldPreviewContent()
    }
}
