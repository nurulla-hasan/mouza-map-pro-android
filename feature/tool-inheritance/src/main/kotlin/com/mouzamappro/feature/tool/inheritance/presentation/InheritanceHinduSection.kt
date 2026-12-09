package com.mouzamappro.feature.tool.inheritance.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.BadgeVariant
import com.mouzamappro.core.designsystem.ui.Card
import com.mouzamappro.core.designsystem.ui.CardContent
import com.mouzamappro.core.designsystem.ui.CardDescription
import com.mouzamappro.core.designsystem.ui.CardHeader
import com.mouzamappro.core.designsystem.ui.CardSize
import com.mouzamappro.core.designsystem.ui.CardTitle
import com.mouzamappro.core.designsystem.ui.Separator
import com.mouzamappro.feature.tool.inheritance.engine.HinduInput

/** Input section for Hindu Dayabhaga & 1937 Act inheritance rules. */
@Composable
internal fun InheritanceHinduSection(
    input: HinduInput,
    onWidowsCountChange: (Int) -> Unit,
    onSonsCountChange: (Int) -> Unit,
    onPredeceasedSonsCountChange: (Int) -> Unit,
    onUnmarriedDaughtersCountChange: (Int) -> Unit,
    onMarriedDaughtersWithSonCountChange: (Int) -> Unit,
    onDaughterSonsCountChange: (Int) -> Unit,
    onFatherChange: (Boolean) -> Unit,
    onMotherChange: (Boolean) -> Unit,
    onFullBrothersCountChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val accentColor = colors.blueprint

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MmpRadius.shapeLg,
            color = accentColor.copy(alpha = 0.08f),
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.28f)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MmpSpacing.md),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "দায়ভাগ হিন্দু উত্তরাধিকার আইন ও ১৯৩৭ সালের আইন",
                        style = typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.foreground,
                    )
                }
                Text(
                    text = "বাংলাদেশে প্রচলিত দায়ভাগ মতবাদ এবং হিন্দু উইমেন্স রাইটস টু প্রপার্টি অ্যাক্ট, ১৯৩৭ অনুসারে পুরুষ মৃত ব্যক্তির ওয়ারিশ বণ্টন নির্ধারিত হয়।",
                    style = typography.bodyMedium,
                    color = colors.mutedForeground,
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            size = CardSize.Default,
        ) {
            CardHeader {
                CardTitle(text = "প্রথম সারির উত্তরাধিকারী (স্ত্রী ও পুত্র)")
                CardDescription(
                    text = "১৯৩৭ সালের আইন অনুযায়ী পুত্রদের সাথে বিধবা স্ত্রী একত্রে এক পুত্রের সমপরিমাণ হিস্যা (সীমিত স্বত্ব বা জীবনস্বত্ব) প্রাপ্ত হন।",
                )
            }
            Separator()
            CardContent {
                HeirCounterField(
                    label = "জীবিত বিধবা স্ত্রী সংখ্যা",
                    value = input.widowsCount,
                    onValueChange = onWidowsCountChange,
                    min = 0,
                    max = 4,
                    badgeText = "জীবনস্বত্ব",
                    badgeVariant = BadgeVariant.Blueprint,
                    accentColor = accentColor,
                )
                HeirCounterField(
                    label = "জীবিত পুত্র সংখ্যা",
                    value = input.sonsCount,
                    onValueChange = onSonsCountChange,
                    min = 0,
                    max = 20,
                    badgeText = "পূর্ণ স্বত্ব",
                    badgeVariant = BadgeVariant.Primary,
                    accentColor = accentColor,
                )
                HeirCounterField(
                    label = "মৃত পুত্রের পরিবার (শাখা)",
                    value = input.predeceasedSonsCount,
                    onValueChange = onPredeceasedSonsCountChange,
                    min = 0,
                    max = 10,
                    badgeText = "প্রতিনিধিত্ব নীতি",
                    badgeVariant = BadgeVariant.Outline,
                    accentColor = accentColor,
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            size = CardSize.Default,
        ) {
            CardHeader {
                CardTitle(text = "কন্যা ও দৌহিত্র (পুত্র ও স্ত্রী না থাকলে)")
                CardDescription(
                    text = "দায়ভাগ আইনে পুত্র ও বিধবার অবর্তমানে কুমারী কন্যা অগ্রাধিকার পান। কুমারী না থাকলে পুত্রবতী কন্যা পান।",
                )
            }
            Separator()
            CardContent {
                HeirCounterField(
                    label = "কুমারী বা অবিবাহিতা কন্যা",
                    value = input.unmarriedDaughtersCount,
                    onValueChange = onUnmarriedDaughtersCountChange,
                    min = 0,
                    max = 15,
                    badgeText = "১ম অগ্রাধিকার",
                    badgeVariant = BadgeVariant.Blueprint,
                    accentColor = accentColor,
                )
                HeirCounterField(
                    label = "পুত্রবতী বিবাহিতা কন্যা",
                    value = input.marriedDaughtersWithSonCount,
                    onValueChange = onMarriedDaughtersWithSonCountChange,
                    min = 0,
                    max = 15,
                    badgeText = "২য় অগ্রাধিকার",
                    badgeVariant = BadgeVariant.Secondary,
                    accentColor = accentColor,
                )
                HeirCounterField(
                    label = "দৌহিত্র (মেয়ের পুত্রসন্তান)",
                    value = input.daughterSonsCount,
                    onValueChange = onDaughterSonsCountChange,
                    min = 0,
                    max = 15,
                    badgeText = "পূর্ণ স্বত্বাধিকারী",
                    badgeVariant = BadgeVariant.Primary,
                    accentColor = accentColor,
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            size = CardSize.Default,
        ) {
            CardHeader {
                CardTitle(text = "পিতা ও মাতা (পূর্ববর্তী কোনো ওয়ারিশ না থাকলে)")
                CardDescription(
                    text = "পুত্র, বিধবা, কন্যা বা দৌহিত্র না থাকলে উত্তরাধিকার পিতার কাছে এবং পিতার অবর্তমানে মাতার কাছে বর্তায়।",
                )
            }
            Separator()
            CardContent {
                HeirBinaryChoiceField(
                    label = "পিতা জীবিত আছেন কি?",
                    value = input.father,
                    trueLabel = "হ্যাঁ, পিতা জীবিত",
                    falseLabel = "না (মৃত)",
                    onValueChange = onFatherChange,
                    accentColor = accentColor,
                )
                HeirBinaryChoiceField(
                    label = "মাতা জীবিত আছেন কি?",
                    value = input.mother,
                    trueLabel = "হ্যাঁ, মাতা জীবিত",
                    falseLabel = "না (মৃত)",
                    onValueChange = onMotherChange,
                    accentColor = accentColor,
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            size = CardSize.Default,
        ) {
            CardHeader {
                CardTitle(text = "সহোদর ভাই (পিতামাতার অবর্তমানে)")
                CardDescription(
                    text = "পূর্ববর্তী কোনো স্তর না থাকলে সহোদর ভাইয়েরা সমান অংশে সমগ্র সম্পত্তির পূর্ণ মালিকানা লাভ করেন।",
                )
            }
            Separator()
            CardContent {
                HeirCounterField(
                    label = "জীবিত সহোদর ভাই সংখ্যা",
                    value = input.fullBrothersCount,
                    onValueChange = onFullBrothersCountChange,
                    min = 0,
                    max = 20,
                    badgeText = "পূর্ণ স্বত্ব",
                    badgeVariant = BadgeVariant.Primary,
                    accentColor = accentColor,
                )
            }
        }
    }
}
