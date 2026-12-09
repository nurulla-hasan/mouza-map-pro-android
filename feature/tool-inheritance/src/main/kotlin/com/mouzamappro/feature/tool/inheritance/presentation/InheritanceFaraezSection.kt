package com.mouzamappro.feature.tool.inheritance.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Card
import com.mouzamappro.core.designsystem.ui.CardContent
import com.mouzamappro.core.designsystem.ui.CardDescription
import com.mouzamappro.core.designsystem.ui.CardHeader
import com.mouzamappro.core.designsystem.ui.CardSize
import com.mouzamappro.core.designsystem.ui.CardTitle
import com.mouzamappro.core.designsystem.ui.Field
import com.mouzamappro.core.designsystem.ui.FieldLabel
import com.mouzamappro.core.designsystem.ui.Separator
import com.mouzamappro.feature.tool.inheritance.engine.DeceasedGender
import com.mouzamappro.feature.tool.inheritance.engine.FaraezInput

/** Input section for Islamic Faraez mode (deceased gender, spouse, parents, children, siblings). */
@Composable
internal fun InheritanceFaraezSection(
    input: FaraezInput,
    onGenderChange: (DeceasedGender) -> Unit,
    onWivesCountChange: (Int) -> Unit,
    onHusbandChange: (Boolean) -> Unit,
    onFatherChange: (Boolean) -> Unit,
    onMotherChange: (Boolean) -> Unit,
    onSonsCountChange: (Int) -> Unit,
    onDaughtersCountChange: (Int) -> Unit,
    onBrothersCountChange: (Int) -> Unit,
    onSistersCountChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accentColor = MmpTheme.colors.primary

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            size = CardSize.Default,
        ) {
            CardHeader {
                CardTitle(text = "মৃত ব্যক্তির তথ্য ও বৈবাহিক অবস্থা")
                CardDescription(text = "মৃত ব্যক্তির লিঙ্গ এবং জীবিত স্বামী বা স্ত্রীর তথ্য দিন")
            }
            Separator()
            CardContent {
                Field {
                    FieldLabel(text = "মৃত ব্যক্তির লিঙ্গ")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                    ) {
                        CompactChoicePill(
                            label = "পুরুষ (স্বামী)",
                            selected = input.deceasedGender == DeceasedGender.MALE,
                            accentColor = accentColor,
                            leadingIcon = MmpIcons.User,
                            onClick = { onGenderChange(DeceasedGender.MALE) },
                            modifier = Modifier.weight(1f),
                        )
                        CompactChoicePill(
                            label = "নারী (স্ত্রী)",
                            selected = input.deceasedGender == DeceasedGender.FEMALE,
                            accentColor = accentColor,
                            leadingIcon = MmpIcons.User,
                            onClick = { onGenderChange(DeceasedGender.FEMALE) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                if (input.deceasedGender == DeceasedGender.MALE) {
                    HeirCounterField(
                        label = "জীবিত স্ত্রী সংখ্যা (সর্বোচ্চ ৪ জন)",
                        value = input.wivesCount,
                        onValueChange = onWivesCountChange,
                        min = 0,
                        max = 4,
                        accentColor = accentColor,
                    )
                } else {
                    HeirBinaryChoiceField(
                        label = "জীবিত স্বামী আছেন কি?",
                        value = input.husband,
                        trueLabel = "হ্যাঁ, স্বামী জীবিত",
                        falseLabel = "না (মৃত)",
                        onValueChange = onHusbandChange,
                        accentColor = accentColor,
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            size = CardSize.Default,
        ) {
            CardHeader {
                CardTitle(text = "মৃত ব্যক্তির পিতা ও মাতা")
                CardDescription(text = "মৃত্যুকালে পিতা ও মাতা জীবিত ছিলেন কি না নির্বাচন করুন")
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
                CardTitle(text = "সন্তান ও বংশধর (পুত্র ও কন্যা)")
                CardDescription(text = "মৃত ব্যক্তির জীবিত পুত্র ও কন্যা সন্তানের সংখ্যা")
            }
            Separator()
            CardContent {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.md),
                ) {
                    HeirCounterField(
                        label = "জীবিত পুত্র সংখ্যা",
                        value = input.sonsCount,
                        onValueChange = onSonsCountChange,
                        min = 0,
                        max = 25,
                        accentColor = accentColor,
                        modifier = Modifier.weight(1f),
                    )
                    HeirCounterField(
                        label = "জীবিত কন্যা সংখ্যা",
                        value = input.daughtersCount,
                        onValueChange = onDaughtersCountChange,
                        min = 0,
                        max = 25,
                        accentColor = accentColor,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            size = CardSize.Default,
        ) {
            CardHeader {
                CardTitle(text = "ভাই ও বোন (আসাবা ওয়ারিশ)")
                CardDescription(text = "পুত্র বা পিতা না থাকলে ভাই ও বোনেরা অবশিষ্টভোগী হিসেবে অংশ পাবেন")
            }
            Separator()
            CardContent {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.md),
                ) {
                    HeirCounterField(
                        label = "জীবিত ভাই সংখ্যা",
                        value = input.brothersCount,
                        onValueChange = onBrothersCountChange,
                        min = 0,
                        max = 20,
                        accentColor = accentColor,
                        modifier = Modifier.weight(1f),
                    )
                    HeirCounterField(
                        label = "জীবিত বোন সংখ্যা",
                        value = input.sistersCount,
                        onValueChange = onSistersCountChange,
                        min = 0,
                        max = 20,
                        accentColor = accentColor,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
