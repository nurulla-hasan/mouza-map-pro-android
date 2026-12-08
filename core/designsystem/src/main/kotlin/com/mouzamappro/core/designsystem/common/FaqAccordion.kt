package com.mouzamappro.core.designsystem.common

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Accordion
import com.mouzamappro.core.designsystem.ui.AccordionItem
import com.mouzamappro.core.designsystem.ui.Card
import com.mouzamappro.core.designsystem.ui.CardContent

@Immutable
data class FaqItem(
    val question: String,
    val answer: String,
)

/**
 * FAQ accordion section built with [SectionWrapper], [SectionHeading], `ui.Card`, and `ui.Accordion`,
 * matching `new/web/src/components/common/faq-accordion.tsx`.
 */
@Composable
fun FaqAccordion(
    faqs: List<FaqItem>,
    title: String,
    modifier: Modifier = Modifier,
    badge: String? = "জিজ্ঞাসা",
    description: String? = null,
    bg: SectionBg = SectionBg.None,
    padding: SectionPadding = SectionPadding.Md,
    initiallyExpandedIndex: Int? = null,
) {
    var expandedIndex by rememberSaveable { mutableStateOf(initiallyExpandedIndex) }

    SectionWrapper(
        modifier = modifier,
        bg = bg,
        padding = padding,
    ) {
        SectionHeading(
            title = title,
            badge = badge,
            description = description,
            alignment = HeadingAlignment.Center,
        )

        Card {
            CardContent {
                Accordion {
                    faqs.forEachIndexed { index, item ->
                        AccordionItem(
                            title = item.question,
                            expanded = expandedIndex == index,
                            onToggle = {
                                expandedIndex = if (expandedIndex == index) null else index
                            },
                            showDivider = index < faqs.lastIndex,
                        ) {
                            Text(
                                text = item.answer,
                                style = MmpTheme.typography.bodyMedium,
                                color = MmpTheme.colors.mutedForeground,
                            )
                        }
                    }
                }
            }
        }
    }
}
