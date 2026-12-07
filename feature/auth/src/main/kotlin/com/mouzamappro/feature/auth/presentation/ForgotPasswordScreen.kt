package com.mouzamappro.feature.auth.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.LockReset
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mouzamappro.core.designsystem.component.BengaliNumberFormatter
import com.mouzamappro.core.designsystem.component.MmpBadge
import com.mouzamappro.core.designsystem.component.MmpBadgeVariant
import com.mouzamappro.core.designsystem.component.MmpButton
import com.mouzamappro.core.designsystem.component.MmpButtonSize
import com.mouzamappro.core.designsystem.component.MmpButtonVariant
import com.mouzamappro.core.designsystem.component.MmpCard
import com.mouzamappro.core.designsystem.component.MmpCardVariant
import com.mouzamappro.core.designsystem.component.MmpOtpInput
import com.mouzamappro.core.designsystem.component.MmpPasswordField
import com.mouzamappro.core.designsystem.component.MmpScreenScaffold
import com.mouzamappro.core.designsystem.component.MmpSnackbarHost
import com.mouzamappro.core.designsystem.component.MmpSnackbarTone
import com.mouzamappro.core.designsystem.component.MmpTextField
import com.mouzamappro.core.designsystem.component.MmpTopBar
import com.mouzamappro.core.designsystem.component.showMmpSnackbar
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme

@Composable
fun ForgotPasswordScreen(
    onNavigateBack: () -> Unit,
    onPasswordResetCompleted: (messageBn: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ForgotPasswordViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is ForgotPasswordEffect.PasswordResetCompleted -> {
                    onPasswordResetCompleted(effect.messageBn)
                }

                is ForgotPasswordEffect.ShowMessage -> {
                    snackbarHostState.showMmpSnackbar(
                        message = effect.messageBn,
                        tone = if (effect.isError) MmpSnackbarTone.Error else MmpSnackbarTone.Success,
                    )
                }
            }
        }
    }

    ForgotPasswordContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onAction = viewModel::onAction,
        onTopBarBack = {
            if (uiState.step == ForgotPasswordStep.RequestEmail) {
                onNavigateBack()
            } else {
                viewModel.onAction(ForgotPasswordAction.StepBack)
            }
        },
        modifier = modifier,
    )
}

@Composable
internal fun ForgotPasswordContent(
    uiState: ForgotPasswordUiState,
    snackbarHostState: SnackbarHostState,
    onAction: (ForgotPasswordAction) -> Unit,
    onTopBarBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    val stepBadgeText = when (uiState.step) {
        ForgotPasswordStep.RequestEmail -> "ধাপ ১/৩"
        ForgotPasswordStep.VerifyOtp -> "ধাপ ২/৩"
        ForgotPasswordStep.ResetPassword -> "ধাপ ৩/৩"
    }
    val stepBadgeVariant = when (uiState.step) {
        ForgotPasswordStep.RequestEmail -> MmpBadgeVariant.Free
        ForgotPasswordStep.VerifyOtp -> MmpBadgeVariant.Pending
        ForgotPasswordStep.ResetPassword -> MmpBadgeVariant.Pro
    }
    val stepTitle = when (uiState.step) {
        ForgotPasswordStep.RequestEmail -> "পাসওয়ার্ড পুনরুদ্ধার"
        ForgotPasswordStep.VerifyOtp -> "রিসেট কোড যাচাই করুন"
        ForgotPasswordStep.ResetPassword -> "নতুন পাসওয়ার্ড সেট করুন"
    }
    val stepSubtitle = when (uiState.step) {
        ForgotPasswordStep.RequestEmail ->
            "আপনার নিবন্ধিত ইমেইল লিখুন। আমরা ৬ সংখ্যার একটি রিসেট কোড পাঠাব।"
        ForgotPasswordStep.VerifyOtp ->
            "${uiState.email} ঠিকানায় পাঠানো ৬ সংখ্যার রিসেট কোড লিখুন।"
        ForgotPasswordStep.ResetPassword ->
            "আপনার অ্যাকাউন্টের জন্য কমপক্ষে ৮ অক্ষরের নতুন পাসওয়ার্ড দিন।"
    }

    MmpScreenScaffold(
        modifier = modifier,
        scrollable = true,
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
        topBar = {
            MmpTopBar(
                title = "পাসওয়ার্ড রিসেট",
                onNavigateBack = onTopBarBack,
            )
        },
        snackbarHost = {
            MmpSnackbarHost(hostState = snackbarHostState)
        },
    ) {
        MmpCard(
            variant = MmpCardVariant.Accent,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MmpBadge(
                        text = stepBadgeText,
                        variant = stepBadgeVariant,
                        leadingIcon = Icons.Outlined.LockReset,
                    )
                }
                Text(
                    text = stepTitle,
                    style = typography.titleLarge,
                    color = colors.accentForeground,
                )
                Text(
                    text = stepSubtitle,
                    style = typography.bodyMedium,
                    color = colors.accentForeground.copy(alpha = 0.85f),
                )
            }
        }

        MmpCard(
            variant = MmpCardVariant.Outlined,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
            ) {
                AuthErrorBanner(message = uiState.generalError)

                when (uiState.step) {
                    ForgotPasswordStep.RequestEmail -> {
                        MmpTextField(
                            value = uiState.email,
                            onValueChange = { onAction(ForgotPasswordAction.EmailChanged(it)) },
                            label = "ইমেইল",
                            placeholder = "example@mail.com",
                            errorText = uiState.emailError,
                            enabled = !uiState.isSubmitting,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Email,
                                    contentDescription = null,
                                    modifier = Modifier.size(MmpSpacing.lg),
                                )
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Done,
                            ),
                            onKeyboardAction = { onAction(ForgotPasswordAction.SubmitEmail) },
                        )

                        MmpButton(
                            text = "রিসেট কোড পাঠান",
                            loadingText = "কোড পাঠানো হচ্ছে...",
                            variant = MmpButtonVariant.Primary,
                            size = MmpButtonSize.Large,
                            isLoading = uiState.isSubmitting,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onAction(ForgotPasswordAction.SubmitEmail) },
                        )
                    }

                    ForgotPasswordStep.VerifyOtp -> {
                        MmpOtpInput(
                            otp = uiState.otp,
                            onOtpChange = { onAction(ForgotPasswordAction.OtpChanged(it)) },
                            label = "রিসেট ওটিপি কোড",
                            errorText = uiState.otpError,
                            enabled = !uiState.isSubmitting && !uiState.isResending,
                            onOtpComplete = { onAction(ForgotPasswordAction.VerifyOtp) },
                        )

                        MmpButton(
                            text = "কোড যাচাই করুন",
                            loadingText = "যাচাই হচ্ছে...",
                            variant = MmpButtonVariant.Primary,
                            size = MmpButtonSize.Large,
                            isLoading = uiState.isSubmitting,
                            enabled = !uiState.isSubmitting && !uiState.isResending,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onAction(ForgotPasswordAction.VerifyOtp) },
                        )

                        val resendLabel = if (uiState.resendCooldownSeconds > 0) {
                            val remainingBn =
                                BengaliNumberFormatter.formatInteger(uiState.resendCooldownSeconds)
                            "পুনরায় কোড পাঠান ($remainingBn সেকেন্ড)"
                        } else {
                            "পুনরায় কোড পাঠান"
                        }

                        MmpButton(
                            text = resendLabel,
                            loadingText = "কোড পাঠানো হচ্ছে...",
                            variant = MmpButtonVariant.Outline,
                            size = MmpButtonSize.Default,
                            leadingIcon = Icons.Outlined.Refresh,
                            isLoading = uiState.isResending,
                            enabled = uiState.canResend,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onAction(ForgotPasswordAction.ResendOtp) },
                        )
                    }

                    ForgotPasswordStep.ResetPassword -> {
                        MmpPasswordField(
                            value = uiState.newPassword,
                            onValueChange = { onAction(ForgotPasswordAction.NewPasswordChanged(it)) },
                            label = "নতুন পাসওয়ার্ড",
                            placeholder = "কমপক্ষে ৮ অক্ষরের পাসওয়ার্ড",
                            helperText = "কমপক্ষে ৮ অক্ষর ব্যবহার করুন",
                            errorText = uiState.passwordError,
                            enabled = !uiState.isSubmitting,
                            imeAction = ImeAction.Next,
                        )

                        MmpPasswordField(
                            value = uiState.confirmPassword,
                            onValueChange = {
                                onAction(ForgotPasswordAction.ConfirmPasswordChanged(it))
                            },
                            label = "পাসওয়ার্ড নিশ্চিত করুন",
                            placeholder = "পাসওয়ার্ডটি পুনরায় লিখুন",
                            errorText = uiState.confirmPasswordError,
                            enabled = !uiState.isSubmitting,
                            imeAction = ImeAction.Done,
                            onKeyboardAction = { onAction(ForgotPasswordAction.ResetPassword) },
                        )

                        MmpButton(
                            text = "পাসওয়ার্ড পরিবর্তন করুন",
                            loadingText = "পরিবর্তন হচ্ছে...",
                            variant = MmpButtonVariant.Primary,
                            size = MmpButtonSize.Large,
                            isLoading = uiState.isSubmitting,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onAction(ForgotPasswordAction.ResetPassword) },
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ForgotPasswordScreenPreview() {
    MmpTheme {
        ForgotPasswordContent(
            uiState = ForgotPasswordUiState(step = ForgotPasswordStep.RequestEmail),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {},
            onTopBarBack = {},
        )
    }
}
