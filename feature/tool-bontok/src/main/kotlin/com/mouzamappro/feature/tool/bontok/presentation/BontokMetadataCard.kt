package com.mouzamappro.feature.tool.bontok.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Card
import com.mouzamappro.core.designsystem.ui.CardContent
import com.mouzamappro.core.designsystem.ui.CardSize
import com.mouzamappro.core.designsystem.ui.Field
import com.mouzamappro.core.designsystem.ui.FieldLabel
import com.mouzamappro.core.designsystem.ui.Input
import com.mouzamappro.core.designsystem.ui.InputSize
import com.mouzamappro.core.designsystem.ui.Separator
import com.mouzamappro.feature.tool.bontok.engine.BontokAreaCalculator
import com.mouzamappro.feature.tool.bontok.engine.BontokMetadata

/** Collapsible Mouza & Surveyor metadata card + compact 3-column live KPI strip. */
@Composable
internal fun MetadataCollapsibleCard(
    metadata: BontokMetadata,
    expanded: Boolean,
    onToggle: () -> Unit,
    onChange: (BontokMetadata) -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val summaryText = buildMetadataSummary(metadata)

    Card(
        modifier = Modifier.fillMaxWidth(),
        size = CardSize.Default,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MmpRadius.shapeSm)
                .clickable(role = Role.Button, onClick = onToggle)
                .padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = MmpSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "মৌজা ও জরিপের তথ্য",
                    style = typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.foreground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!expanded) {
                    Text(
                        text = summaryText,
                        style = typography.bodyMedium,
                        color = colors.mutedForeground,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Icon(
                imageVector = if (expanded) Icons.Outlined.KeyboardArrowUp else Icons.Outlined.KeyboardArrowDown,
                contentDescription = if (expanded) "সংকুচিত করুন" else "বিস্তারিত দেখুন",
                tint = colors.mutedForeground,
                modifier = Modifier.size(20.dp),
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = MmpSpacing.xs),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                Separator()
                CardContent {
                    MetadataFieldsContent(
                        metadata = metadata,
                        onChange = onChange,
                    )
                }
            }
        }
    }
}

/** Shared editable form grid for Mouza, owner, date, title, and surveyor fields. */
@Composable
internal fun MetadataFieldsContent(
    metadata: BontokMetadata,
    onChange: (BontokMetadata) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
    ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                    ) {
                        MetaField(
                            label = "মৌজা",
                            value = metadata.mouza,
                            placeholder = "দাড়াইল",
                            onValueChange = { onChange(metadata.copy(mouza = it)) },
                            modifier = Modifier.weight(1.3f),
                        )
                        MetaField(
                            label = "জে.এল নং",
                            value = metadata.jlNo,
                            placeholder = "১৭৪",
                            onValueChange = { onChange(metadata.copy(jlNo = it)) },
                            modifier = Modifier.weight(0.9f),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                    ) {
                        MetaField(
                            label = "থানা / উপজেলা",
                            value = metadata.thana,
                            placeholder = "সদর",
                            onValueChange = { onChange(metadata.copy(thana = it)) },
                            modifier = Modifier.weight(1f),
                        )
                        MetaField(
                            label = "জেলা",
                            value = metadata.district,
                            placeholder = "দিনাজপুর",
                            onValueChange = { onChange(metadata.copy(district = it)) },
                            modifier = Modifier.weight(1f),
                        )
                    }

                    MetaField(
                        label = "মালিক / শরিকের নাম",
                        value = metadata.ownerName,
                        placeholder = "জামান",
                        onValueChange = { onChange(metadata.copy(ownerName = it)) },
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                    ) {
                        MetaField(
                            label = "তফসিল",
                            value = metadata.tofshil,
                            placeholder = "ক",
                            onValueChange = { onChange(metadata.copy(tofshil = it)) },
                            modifier = Modifier.weight(0.9f),
                        )
                        MetaField(
                            label = "তারিখ",
                            value = metadata.surveyDate,
                            placeholder = "১৩ অক্টোবর ২০২৬",
                            onValueChange = { onChange(metadata.copy(surveyDate = it)) },
                            modifier = Modifier.weight(1.3f),
                        )
                    }

                    MetaField(
                        label = "শিটের শিরোনাম",
                        value = metadata.title,
                        placeholder = "জমি বণ্টক ও খতিয়ান-দাগ বিবরণী (চিঠা)",
                        onValueChange = { onChange(metadata.copy(title = it)) },
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                    ) {
                        MetaField(
                            label = "সার্ভেয়ার / আমিন",
                            value = metadata.surveyorName,
                            placeholder = "সার্ভেয়ারের নাম",
                            onValueChange = { onChange(metadata.copy(surveyorName = it)) },
                            modifier = Modifier.weight(1.1f),
                        )
                        MetaField(
                            label = "মোবাইল",
                            value = metadata.surveyorPhone,
                            placeholder = "০১৭...",
                            onValueChange = { onChange(metadata.copy(surveyorPhone = it)) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
}

@Composable
private fun MetaField(
    label: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Field(modifier = modifier) {
        FieldLabel(text = label)
        Input(
            value = value,
            onValueChange = onValueChange,
            placeholder = placeholder,
            size = InputSize.Sm,
        )
    }
}

@Composable
internal fun BontokKpiStrip(
    rowCount: Int,
    totalAreaLabel: String,
    totalShareLabel: String,
) {
    val colors = MmpTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
    ) {
        KpiTile(
            label = "সারি / দাগ",
            value = "${BontokAreaCalculator.formatBengaliDigits(rowCount)}টি",
            accent = colors.blueprint,
            modifier = Modifier.weight(0.8f),
        )
        KpiTile(
            label = "মোট জমি",
            value = totalAreaLabel,
            accent = colors.primary,
            modifier = Modifier.weight(1.1f),
        )
        KpiTile(
            label = "অংশ",
            value = totalShareLabel,
            accent = colors.clay,
            modifier = Modifier.weight(1.1f),
        )
    }
}

@Composable
private fun KpiTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    Surface(
        modifier = modifier,
        shape = MmpRadius.shapeMd,
        color = accent.copy(alpha = if (colors.isDark) 0.10f else 0.06f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = MmpSpacing.sm, vertical = MmpSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = typography.labelMedium,
                color = colors.mutedForeground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun buildMetadataSummary(meta: BontokMetadata): String {
    val parts = buildList {
        if (meta.mouza.isNotBlank()) add("মৌজা: ${meta.mouza.trim()}")
        if (meta.ownerName.isNotBlank()) add("মালিক: ${meta.ownerName.trim()}")
        if (meta.jlNo.isNotBlank()) add("জে.এল: ${meta.jlNo.trim()}")
    }
    return if (parts.isEmpty()) {
        "মৌজা, খতিয়ান ও মালিকের তথ্য যোগ করুন"
    } else {
        parts.joinToString(" · ")
    }
}
