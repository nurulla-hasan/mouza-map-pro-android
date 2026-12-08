package com.mouzamappro.core.designsystem.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme

@Composable
fun InputOtp(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    length: Int = 6,
    enabled: Boolean = true,
    isError: Boolean = false,
    onComplete: ((String) -> Unit)? = null,
) {
    val normalized = normalizeOtpDigits(value).take(length)
    val c = MmpTheme.colors

    BasicTextField(
        value = normalized,
        onValueChange = { raw ->
            val next = normalizeOtpDigits(raw).take(length)
            if (next != normalized) {
                onValueChange(next)
                if (next.length == length) {
                    onComplete?.invoke(next)
                }
            }
        },
        enabled = enabled,
        singleLine = true,
        cursorBrush = SolidColor(c.primary),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.NumberPassword,
            imeAction = ImeAction.Done,
        ),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .semantics { contentDescription = "ওটিপি কোড ইনপুট" },
        decorationBox = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(length) { index ->
                    val char = normalized.getOrNull(index)
                    val isFocusedSlot = index == normalized.length.coerceAtMost(length - 1) && enabled
                    val borderColor = when {
                        isError -> c.destructive
                        isFocusedSlot -> c.ring
                        char != null -> c.primary.copy(alpha = 0.60f)
                        else -> c.input
                    }
                    val borderWidth = if (isFocusedSlot || isError) 1.5.dp else 1.dp
                    val bgColor = when {
                        !enabled -> c.muted.copy(alpha = 0.50f)
                        c.isDark -> c.input.copy(alpha = 0.30f)
                        else -> c.card
                    }

                    Box(
                        modifier = Modifier
                            .width(44.dp)
                            .height(50.dp)
                            .clip(MmpRadius.shapeMd)
                            .background(bgColor)
                            .border(borderWidth, borderColor, MmpRadius.shapeMd),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (char != null) {
                            Text(
                                text = char.toString(),
                                style = MmpTheme.typography.monoValue,
                                color = c.foreground,
                            )
                        } else if (isFocusedSlot) {
                            Box(
                                modifier = Modifier
                                    .width(1.5.dp)
                                    .height(18.dp)
                                    .background(c.primary),
                            )
                        }
                    }
                }
            }
        },
    )
}

private fun normalizeOtpDigits(input: String): String {
    val sb = StringBuilder(input.length)
    for (ch in input) {
        when (ch) {
            in '0'..'9' -> sb.append(ch)
            in '০'..'৯' -> sb.append(('0'.code + (ch.code - '০'.code)).toChar())
        }
    }
    return sb.toString()
}
