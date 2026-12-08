package com.mouzamappro.feature.tool.unitconverter.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Accordion
import com.mouzamappro.core.designsystem.ui.AccordionItem
import com.mouzamappro.core.designsystem.ui.Card
import com.mouzamappro.core.designsystem.ui.CardSize

private data class CheatsheetSectionItem(
    val id: String,
    val titleBn: String,
    val bulletsBn: List<String>,
)

@Composable
internal fun UnitCheatsheetSection(
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    val items = remember {
        listOf(
            CheatsheetSectionItem(
                id = "standard",
                titleBn = "জাতীয় প্রমিত ক্ষেত্রফল",
                bulletsBn = listOf(
                    "১ শতক (Decimal) = ৪৩৫.৬ বর্গফুট = ১০০ অজুতাংশ",
                    "১ কাঠা = ৭২০ বর্গফুট = ১৬ ছটাক = ১.৬৫২৮ শতক",
                    "১ বিঘা (প্রমিত) = ২০ কাঠা = ১৪,৪০০ বর্গফুট = ৩৩.০৬ শতক",
                    "১ একর = ১০০ শতক = ৩ বিঘা ৮ ছটাক = ৪৩,৫৬০ বর্গফুট",
                    "১ হেক্টর = ২.৪৭১ একর = ২৪৭.১ শতক",
                ),
            ),
            CheatsheetSectionItem(
                id = "chain",
                titleBn = "আমিন ও গুন্টার চেইন সূত্র",
                bulletsBn = listOf(
                    "১ শিকল (Gunter Chain) = ৬৬ ফুট = ১০০ লিংক (কড়ি) = ৪৪ হাত",
                    "১ লিংক (কড়ি) = ৭.৯২ ইঞ্চি = ০.৬৬ ফুট",
                    "১,০০০ বর্গ লিংক = ১ শতক (৪৩৫.৬ বর্গফুট)",
                    "১ বর্গ চেইন = ১০ শতক; ১০ বর্গ চেইন = ১ একর",
                    "১ হাত = ১৮ ইঞ্চি = ১.৫ ফুট; ১ রশি = ২ শিকল = ১৩২ ফুট",
                ),
            ),
            CheatsheetSectionItem(
                id = "regional",
                titleBn = "আঞ্চলিক কানি, কেদার ও পাখী",
                bulletsBn = listOf(
                    "১ প্রমিত কানি (চট্টগ্রাম/নোয়াখালী) = ২০ গণ্ডা = ৪০ শতক",
                    "১ কেদার (সিলেট) = ৩৩ শতক (১ কানি = ১২ কেদার)",
                    "১ পাখী (ময়মনসিংহ/টাঙ্গাইল) = ৩০ শতক (কাঁচা বিঘা)",
                    "১ গণ্ডা (জমি) = ২ শতক = ৮৭১.২ বর্গফুট",
                ),
            ),
            CheatsheetSectionItem(
                id = "khatian",
                titleBn = "খতিয়ানের হিস্যা স্কেল (১৬ আনা)",
                bulletsBn = listOf(
                    "১৬ আনা = ১ পূর্ণ অংশ (১০০%) = ৭৬,৮০০ তিল",
                    "১ আনা = ২০ গণ্ডা = ৪,৮০০ তিল (৬.২৫%)",
                    "১ গণ্ডা = ৪ কড়া = ২৪০ তিল",
                    "১ কড়া = ৩ ক্রান্তি = ৬০ তিল",
                    "১ ক্রান্তি = ২০ তিল",
                ),
            ),
        )
    }

    var expandedId by remember { mutableStateOf<String?>("standard") }

    Card(
        modifier = modifier.fillMaxWidth(),
        size = CardSize.Default,
    ) {
        Text(
            text = "জরুরি পরিমাপ সূত্রাবলী",
            style = typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.foreground,
        )

        Accordion {
            items.forEachIndexed { index, section ->
                AccordionItem(
                    title = section.titleBn,
                    expanded = expandedId == section.id,
                    onToggle = {
                        expandedId = if (expandedId == section.id) null else section.id
                    },
                    showDivider = index < items.lastIndex,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs)) {
                        section.bulletsBn.forEach { bullet ->
                            Text(
                                text = "• $bullet",
                                style = typography.bodyMedium,
                                color = colors.mutedForeground,
                            )
                        }
                    }
                }
            }
        }
    }
}
