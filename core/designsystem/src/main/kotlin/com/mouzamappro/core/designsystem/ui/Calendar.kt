package com.mouzamappro.core.designsystem.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

private val BengaliMonths = listOf(
    "জানুয়ারি",
    "ফেব্রুয়ারি",
    "মার্চ",
    "এপ্রিল",
    "মে",
    "জুন",
    "জুলাই",
    "আগস্ট",
    "সেপ্টেম্বর",
    "অক্টোবর",
    "নভেম্বর",
    "ডিসেম্বর",
)

private val BengaliWeekdaysShort = listOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি")

@Composable
fun Calendar(
    selectedDate: LocalDate?,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    initialMonth: YearMonth = selectedDate?.let { YearMonth.from(it) } ?: YearMonth.now(),
    minDate: LocalDate? = null,
    maxDate: LocalDate? = null,
) {
    var displayedMonth by remember(initialMonth) { mutableStateOf(initialMonth) }
    var showMonthYearPicker by remember { mutableStateOf(false) }
    val today = remember { LocalDate.now() }
    val c = MmpTheme.colors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MmpRadius.shapeLg)
            .background(c.card)
            .border(1.dp, c.border, MmpRadius.shapeLg)
            .padding(MmpSpacing.md),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
    ) {
        // Header: Previous / Month-Year toggle / Next
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = "আগের মাস",
                onClick = { displayedMonth = displayedMonth.minusMonths(1) },
                variant = ButtonVariant.Ghost,
                size = ButtonSize.Icon,
            )

            Row(
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(MmpRadius.shapeMd)
                    .clickable { showMonthYearPicker = !showMonthYearPicker }
                    .padding(horizontal = MmpSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                Text(
                    text = "${BengaliMonths[displayedMonth.monthValue - 1]} ${toBengaliDigits(displayedMonth.year.toString())}",
                    style = MmpTheme.typography.titleMedium,
                    color = c.foreground,
                )
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "মাস ও বছর পরিবর্তন",
                    tint = c.mutedForeground,
                )
            }

            Button(
                icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "পরের মাস",
                onClick = { displayedMonth = displayedMonth.plusMonths(1) },
                variant = ButtonVariant.Ghost,
                size = ButtonSize.Icon,
            )
        }

        // Collapsible month & year quick selector
        AnimatedVisibility(visible = showMonthYearPicker) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MmpRadius.shapeMd)
                    .background(c.muted.copy(alpha = 0.50f))
                    .padding(MmpSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(
                        icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "আগের বছর",
                        onClick = { displayedMonth = displayedMonth.minusYears(1) },
                        variant = ButtonVariant.Ghost,
                        size = ButtonSize.IconSm,
                    )
                    Text(
                        text = toBengaliDigits(displayedMonth.year.toString()),
                        style = MmpTheme.typography.titleMedium,
                        color = c.foreground,
                    )
                    Button(
                        icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "পরের বছর",
                        onClick = { displayedMonth = displayedMonth.plusYears(1) },
                        variant = ButtonVariant.Ghost,
                        size = ButtonSize.IconSm,
                    )
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 160.dp),
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    items((1..12).toList()) { monthIndex ->
                        val isCurrentMonth = monthIndex == displayedMonth.monthValue
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(MmpRadius.shapeSm)
                                .background(if (isCurrentMonth) c.primary else Color.Transparent)
                                .clickable {
                                    displayedMonth = displayedMonth.withMonth(monthIndex)
                                    showMonthYearPicker = false
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = BengaliMonths[monthIndex - 1],
                                style = MmpTheme.typography.labelMedium,
                                color = if (isCurrentMonth) c.primaryForeground else c.foreground,
                            )
                        }
                    }
                }
            }
        }

        // Weekday header row (Sunday -> Saturday)
        Row(modifier = Modifier.fillMaxWidth()) {
            BengaliWeekdaysShort.forEach { dayName ->
                Text(
                    text = dayName,
                    style = MmpTheme.typography.labelMedium,
                    color = c.mutedForeground,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Month day cells
        val cells = remember(displayedMonth) { buildCalendarCells(displayedMonth) }
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
        ) {
            cells.chunked(7).forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    week.forEach { date ->
                        if (date == null) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp),
                            )
                        } else {
                            val isSelected = date == selectedDate
                            val isToday = date == today
                            val isEnabled = (minDate == null || !date.isBefore(minDate)) &&
                                (maxDate == null || !date.isAfter(maxDate))

                            val bgColor = when {
                                isSelected -> c.primary
                                isToday -> c.muted
                                else -> Color.Transparent
                            }
                            val fgColor = when {
                                !isEnabled -> c.mutedForeground.copy(alpha = 0.40f)
                                isSelected -> c.primaryForeground
                                else -> c.foreground
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(MmpRadius.shapeSm)
                                    .background(bgColor)
                                    .clickable(enabled = isEnabled) { onDateSelected(date) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = toBengaliDigits(date.dayOfMonth.toString()),
                                    style = MmpTheme.typography.bodyMedium,
                                    color = fgColor,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun buildCalendarCells(month: YearMonth): List<LocalDate?> {
    val firstDay = month.atDay(1)
    // Sunday = 0, Monday = 1, ..., Saturday = 6
    val leadingBlanks = when (firstDay.dayOfWeek) {
        DayOfWeek.SUNDAY -> 0
        DayOfWeek.MONDAY -> 1
        DayOfWeek.TUESDAY -> 2
        DayOfWeek.WEDNESDAY -> 3
        DayOfWeek.THURSDAY -> 4
        DayOfWeek.FRIDAY -> 5
        DayOfWeek.SATURDAY -> 6
    }
    val totalDays = month.lengthOfMonth()
    val result = ArrayList<LocalDate?>(leadingBlanks + totalDays + 7)
    repeat(leadingBlanks) { result.add(null) }
    for (day in 1..totalDays) {
        result.add(month.atDay(day))
    }
    while (result.size % 7 != 0) {
        result.add(null)
    }
    return result
}

private fun toBengaliDigits(input: String): String {
    val bengali = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    val sb = StringBuilder(input.length)
    for (ch in input) {
        if (ch in '0'..'9') {
            sb.append(bengali[ch - '0'])
        } else {
            sb.append(ch)
        }
    }
    return sb.toString()
}
