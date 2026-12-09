package com.mouzamappro.feature.tool.inheritance.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Accordion
import com.mouzamappro.core.designsystem.ui.AccordionItem
import com.mouzamappro.core.designsystem.ui.Card
import com.mouzamappro.core.designsystem.ui.CardContent
import com.mouzamappro.core.designsystem.ui.CardDescription
import com.mouzamappro.core.designsystem.ui.CardHeader
import com.mouzamappro.core.designsystem.ui.CardSize
import com.mouzamappro.core.designsystem.ui.CardTitle
import com.mouzamappro.core.designsystem.ui.Separator

private data class RulesGuideItem(
    val id: String,
    val titleBn: String,
    val introBn: String? = null,
    val bulletsBn: List<String>,
    val footerBn: String? = null,
)

/** Collapsible 3-section Bengali reference guide matching `InheritanceRulesGuide.tsx`. */
@Composable
internal fun InheritanceRulesGuideSection(
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    val items = remember {
        listOf(
            RulesGuideItem(
                id = "faraez-rules",
                titleBn = "১. ইসলামিক ফারায়েজ নীতি (কোরআনিক অংশ ও আসাবা)",
                introBn = "আসহাবুল ফুরুজ (কোরআনিক নির্ধারিত অংশীদার):",
                bulletsBn = listOf(
                    "স্ত্রী: সন্তান থাকলে ১/৮ অংশ (১২.৫%), সন্তান না থাকলে ১/৪ অংশ (২৫%)। একাধিক স্ত্রী থাকলে তারা এই অংশ সমান ভাগে বণ্টন করে নিবেন।",
                    "স্বামী: সন্তান থাকলে ১/৪ অংশ (২৫%), সন্তান না থাকলে ১/২ অংশ (৫০%)।",
                    "মাতা: সন্তান বা একাধিক ভাই-বোন থাকলে ১/৬ অংশ (১৬.৬৭%), অন্যথায় ১/৩ অংশ (৩৩.৩৩%)।",
                    "পিতা: পুত্র সন্তান থাকলে নির্ধারিত ১/৬ অংশ। শুধু কন্যা থাকলে ১/৬ + আসাবা হিসেবে বাকি অংশ।",
                    "কন্যা (পুত্র না থাকলে): ১ জন কন্যা হলে ১/২ অংশ (৫০%), একাধিক কন্যা হলে একত্রে ২/৩ অংশ (৬৬.৬৭%)।",
                ),
                footerBn = "আসাবা (অবশিষ্টভোগী): পুত্র সন্তান থাকলে পুত্র ও কন্যা ২:১ অনুপাতে সমুদয় অবশিষ্টাংশ প্রাপ্ত হন (পুত্রের অংশ কন্যার দ্বিগুণ)।\nআউল (Aul) ও রদ্দ (Radd): নির্ধারিত অংশের যোগফল ১০০% এর বেশি হলে আউল নীতিতে আনুপাতিক হারে কমানো হয়। নির্ধারিত অংশের পর জমি অবশিষ্ট থাকলে এবং কোনো আসাবা না থাকলে রদ্দ নীতিতে রক্তীয় অংশীদারদের মাঝে ফেরত দেওয়া হয়।",
            ),
            RulesGuideItem(
                id = "hindu-rules",
                titleBn = "২. হিন্দু উত্তরাধিকার আইন (দায়ভাগ মতবাদ ও ১৯৩৭ আইন - বাংলাদেশ)",
                introBn = "ভারতে ১৯৫৬ সালের আইন দ্বারা সমঅধিকার চালু হলেও বাংলাদেশে ব্রিটিশ আমলের দায়ভাগ আইন এবং হিন্দু উইমেন্স রাইটস টু প্রপার্টি অ্যাক্ট, ১৯৩৭ বলবৎ রয়েছে:",
                bulletsBn = listOf(
                    "বিধবা স্ত্রী (১৯৩৭ সালের ৩(১) ধারা): স্বামীর মৃত্যুর সময় পুত্র সন্তান থাকলে বিধবা স্ত্রী এক পুত্রের সমপরিমাণ হিস্যা জীবনস্বত্ব (Limited Estate) হিসেবে পান। একাধিক স্ত্রী থাকলে তারা একত্রে ১টি পুত্রের হিস্যা সমভাবে ভাগ করবেন।",
                    "পুত্র না থাকলে বিধবার একক হিস্যা: পুরুষ বংশধর (পুত্র, পৌত্র) না থাকলে বিধবা স্ত্রী সমগ্র সম্পত্তি জীবনস্বত্বাধিকারী হিসেবে প্রাপ্ত হন।",
                    "কন্যাদের অধিকার: পুত্র ও বিধবার অবর্তমানে কন্যারা অংশ পান। দায়ভাগে কুমারী (অবিবাহিতা) কন্যা অগ্রাধিকার পান। কুমারী না থাকলে পুত্রবতী বা সন্তানসম্ভবা বিবাহিতা কন্যা পান। বন্ধ্যা বা নিঃসন্তান বিধবা কন্যা দায়ভাগে উত্তরাধিকার পান না।",
                    "দৌহিত্র (মেয়ের পুত্রসন্তান): কন্যাদের অবর্তমানে দৌহিত্র পূর্ণ স্বত্বাধিকারী হিসেবে সমগ্র সম্পত্তি লাভ করেন।",
                    "পিতা, মাতা ও সহোদর ভাই: পূর্ববর্তী কেউ না থাকলে পিতা (পূর্ণ স্বত্ব), পিতার অবর্তমানে মাতা (জীবনস্বত্ব), এবং মাতার অবর্তমানে সহোদর ভাইয়েরা অংশ পান।",
                ),
            ),
            RulesGuideItem(
                id = "anna-rules",
                titleBn = "৩. ১৬ আনা খতিয়ান হিস্যা ও তিল পরিমাপ সারণি",
                introBn = "বাংলাদেশ ভূমি রেকর্ড ও খতিয়ানে (CS, SA, RS, BS) ব্যবহৃত প্রাচীন বঙ্গীয় হিস্যা পরিমাপ:",
                bulletsBn = listOf(
                    "১ আনা = ২০ গণ্ডা = ৪,৮০০ তিল",
                    "১ গণ্ডা = ৪ কড়া = ২৪০ তিল",
                    "১ কড়া = ৩ ক্রান্তি = ৬০ তিল",
                    "১ ক্রান্তি = ২০ তিল",
                ),
                footerBn = "মোট ১৬ আনা = ৭৬,৮০০ তিল (সম্পূর্ণ ১০০% জমি)",
            ),
        )
    }

    var expandedId by remember { mutableStateOf<String?>("faraez-rules") }

    Card(
        modifier = modifier.fillMaxWidth(),
        size = CardSize.Default,
    ) {
        CardHeader {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                    contentDescription = null,
                    tint = colors.plum,
                    modifier = Modifier.size(18.dp),
                )
                CardTitle(text = "উত্তরাধিকার আইন ও হিসাবের মূল নির্দেশিকা")
            }
            CardDescription(
                text = "বাংলাদেশে প্রচলিত মুসলিম শরিয়াহ আইন, হিন্দু দায়ভাগ আইন এবং খতিয়ান রেকর্ডের আইনি ভিত্তি",
            )
        }

        Separator()

        CardContent {
            Accordion {
                items.forEachIndexed { index, item ->
                    AccordionItem(
                        title = item.titleBn,
                        expanded = expandedId == item.id,
                        onToggle = {
                            expandedId = if (expandedId == item.id) null else item.id
                        },
                        showDivider = index < items.lastIndex,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs)) {
                            if (!item.introBn.isNullOrBlank()) {
                                Text(
                                    text = item.introBn,
                                    style = typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.foreground,
                                )
                            }
                            item.bulletsBn.forEach { bullet ->
                                Text(
                                    text = "• $bullet",
                                    style = typography.bodyMedium,
                                    color = colors.mutedForeground,
                                )
                            }
                            if (!item.footerBn.isNullOrBlank()) {
                                if (item.id == "anna-rules") {
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = MmpSpacing.xs),
                                        shape = MmpRadius.shapeSm,
                                        color = colors.muted.copy(alpha = 0.55f),
                                        border = BorderStroke(1.dp, colors.border),
                                    ) {
                                        Text(
                                            text = "• ${item.footerBn}",
                                            style = typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.foreground,
                                            modifier = Modifier.padding(MmpSpacing.sm),
                                        )
                                    }
                                } else {
                                    Text(
                                        text = item.footerBn,
                                        style = typography.bodyMedium,
                                        color = colors.mutedForeground,
                                        modifier = Modifier.padding(top = MmpSpacing.xs),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
