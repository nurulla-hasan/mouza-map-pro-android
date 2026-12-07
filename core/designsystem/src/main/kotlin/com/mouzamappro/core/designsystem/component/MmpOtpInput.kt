package com.mouzamappro.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme

/**
 * 6-digit OTP box row using state-based `BasicTextField` with paste support, auto-advance,
 * and seamless Bengali (`০-৯`) and ASCII (`0-9`) digit normalization.
 */
@Composable
fun MmpOtpInput(
    otp: String,
    onOtpChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    otpLength: Int = 6,
    label: String? = null,
    errorText: String? = null,
    displayBengaliDigits: Boolean = false,
    enabled: Boolean = true,
    onOtpComplete: ((String) -> Unit)? = null,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val isError = !errorText.isNullOrBlank()
    var isFocused by remember { mutableStateOf(false) }

    val sanitizedOtp = remember(otp, otpLength) {
        extractAsciiDigits(otp, otpLength)
    }

    val textFieldState = rememberTextFieldState(initialText = sanitizedOtp)
    val latestOnOtpChange by rememberUpdatedState(onOtpChange)
    val latestOnOtpComplete by rememberUpdatedState(onOtpComplete)
    val latestSanitizedOtp by rememberUpdatedState(sanitizedOtp)

    LaunchedEffect(sanitizedOtp) {
        if (textFieldState.text.toString() != sanitizedOtp) {
            textFieldState.setTextAndPlaceCursorAtEnd(sanitizedOtp)
        }
    }

    LaunchedEffect(textFieldState, otpLength) {
        snapshotFlow { textFieldState.text.toString() }.collect { current ->
            if (current != latestSanitizedOtp) {
                latestOnOtpChange(current)
                if (current.length == otpLength) {
                    latestOnOtpComplete?.invoke(current)
                }
            }
        }
    }

    val otpInputTransformation = remember(otpLength) {
        InputTransformation {
            val current = asCharSequence().toString()
            val cleaned = extractAsciiDigits(current, otpLength)
            if (cleaned != current) {
                replace(0, length, cleaned)
            }
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
    ) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = typography.labelLarge,
                color = if (isError) colors.destructive else colors.foreground,
            )
        }

        BasicTextField(
            state = textFieldState,
            enabled = enabled,
            lineLimits = TextFieldLineLimits.SingleLine,
            inputTransformation = otpInputTransformation,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.NumberPassword,
                imeAction = ImeAction.Done,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { isFocused = it.isFocused }
                .semantics { contentDescription = label ?: "ওটিপি কোড ইনপুট" },
            decorator = {
                val activeText = textFieldState.text.toString()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                ) {
                    for (index in 0 until otpLength) {
                        val rawChar = activeText.getOrNull(index)
                        val displayChar = rawChar?.let { ch ->
                            if (displayBengaliDigits) {
                                BengaliNumberFormatter.toBengaliDigits(ch.toString())
                            } else {
                                ch.toString()
                            }
                        } ?: ""

                        val isActiveCell = isFocused && (
                            index == activeText.length ||
                                (activeText.length == otpLength && index == otpLength - 1)
                            )

                        val borderColor = when {
                            isError -> colors.destructive
                            isActiveCell -> colors.ring
                            rawChar != null -> colors.primary.copy(alpha = 0.55f)
                            else -> colors.input
                        }
                        val borderWidth = if (isActiveCell || isError) 2.dp else 1.dp
                        val cellBg = if (enabled) colors.card else colors.muted

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp)
                                .clip(MmpRadius.shapeMd)
                                .background(cellBg)
                                .border(borderWidth, borderColor, MmpRadius.shapeMd),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = displayChar,
                                style = typography.monoValue,
                                color = colors.foreground,
                            )
                        }
                    }
                }
            },
        )

        if (isError) {
            Text(
                text = errorText.orEmpty(),
                style = typography.bodyMedium,
                color = colors.destructive,
            )
        }
    }
}

private fun extractAsciiDigits(raw: String, maxLen: Int): String {
    val ascii = BengaliNumberFormatter.bengaliToAsciiDigits(raw)
    val sb = StringBuilder(maxLen)
    for (ch in ascii) {
        if (ch in '0'..'9') {
            sb.append(ch)
            if (sb.length == maxLen) break
        }
    }
    return sb.toString()
}
