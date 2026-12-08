package com.mouzamappro.core.designsystem.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mouzamappro.core.designsystem.ui.Field
import com.mouzamappro.core.designsystem.ui.FieldContent
import com.mouzamappro.core.designsystem.ui.FieldDescription
import com.mouzamappro.core.designsystem.ui.FieldError
import com.mouzamappro.core.designsystem.ui.FieldLabel
import com.mouzamappro.core.designsystem.ui.InputOtp

/**
 * Field-wrapped OTP input built on `ui.InputOtp` and `ui.Field`.
 */
@Composable
fun OtpInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    helperText: String? = null,
    errorText: String? = null,
    required: Boolean = false,
    length: Int = 6,
    enabled: Boolean = true,
    onComplete: ((String) -> Unit)? = null,
) {
    val isError = !errorText.isNullOrBlank()

    Field(
        modifier = modifier,
        isError = isError,
    ) {
        if (!label.isNullOrBlank()) {
            FieldLabel(
                text = label,
                required = required,
                enabled = enabled,
            )
        }
        FieldContent {
            InputOtp(
                value = value,
                onValueChange = onValueChange,
                length = length,
                enabled = enabled,
                isError = isError,
                onComplete = onComplete,
            )
            if (!helperText.isNullOrBlank()) {
                FieldDescription(text = helperText)
            }
            FieldError(message = errorText)
        }
    }
}
