package com.mouzamappro.feature.auth.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.SnackbarHostState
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
import com.mouzamappro.core.designsystem.common.BengaliNumberFormatter
import com.mouzamappro.core.designsystem.common.FormInput
import com.mouzamappro.core.designsystem.common.OtpInput
import com.mouzamappro.core.designsystem.common.PasswordInput
import com.mouzamappro.core.designsystem.common.ScreenScaffold
import com.mouzamappro.core.designsystem.common.TopBar
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.AppSnackbarHost
import com.mouzamappro.core.designsystem.ui.BadgeVariant
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Card
import com.mouzamappro.core.designsystem.ui.CardVariant
import com.mouzamappro.core.designsystem.ui.Field
import com.mouzamappro.core.designsystem.ui.FieldContent
import com.mouzamappro.core.designsystem.ui.FieldDescription
import com.mouzamappro.core.designsystem.ui.FieldError
import com.mouzamappro.core.designsystem.ui.FieldLabel
import com.mouzamappro.core.designsystem.ui.SnackbarTone
import com.mouzamappro.core.designsystem.ui.showAppSnackbar

@Composable
fun ForgotPasswordScreen(
    onNavigateBack: () -> Unit,
    onPasswordResetCompleted: (messageBn: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ForgotPasswordViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    BackHandler(enabled = uiState.step != ForgotPasswordStep.RequestEmail) {
        viewModel.onAction(ForgotPasswordAction.StepBack)
    }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is ForgotPasswordEffect.PasswordResetCompleted -> {
                    onPasswordResetCompleted(effect.messageBn)
                }

                is ForgotPasswordEffect.ShowMessage -> {
                    snackbarHostState.showAppSnackbar(
                        message = effect.messageBn,
                        tone = if (effect.isError) SnackbarTone.Error else SnackbarTone.Success,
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

    val stepBadgeText = when (uiState.step) {
        ForgotPasswordStep.RequestEmail -> "ধাপ ১/৩"
        ForgotPasswordStep.VerifyOtp -> "ধাপ ২/৩"
        ForgotPasswordStep.ResetPassword -> "ধাপ ৩/৩"
    }
    val stepBadgeVariant = when (uiState.step) {
        ForgotPasswordStep.RequestEmail -> BadgeVariant.Free
        ForgotPasswordStep.VerifyOtp -> BadgeVariant.Pending
        ForgotPasswordStep.ResetPassword -> BadgeVariant.Pro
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

    ScreenScaffold(
        modifier = modifier,
        scrollable = true,
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.md, Alignment.CenterVertically),
        topBar = {
            TopBar(
                title = "",
                onNavigateBack = onTopBarBack,
                showBottomDivider = false,
            )
        },
        snackbarHost = {
            AppSnackbarHost(hostState = snackbarHostState)
        },
    ) {
        AuthHeader(
            icon = MmpIcons.KeyRound,
            accentColor = colors.clay,
            badgeText = stepBadgeText,
            badgeVariant = stepBadgeVariant,
            title = stepTitle,
            subtitle = stepSubtitle,
        )

        Card(
            variant = CardVariant.Outlined,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                AuthErrorBanner(message = uiState.generalError)

                when (uiState.step) {
                    ForgotPasswordStep.RequestEmail -> {
                        FormInput(
                            value = uiState.email,
                            onValueChange = { onAction(ForgotPasswordAction.EmailChanged(it)) },
                            label = "ইমেইল",
                            placeholder = "example@mail.com",
                            errorText = uiState.emailError,
                            enabled = !uiState.isSubmitting,
                            startIcon = MmpIcons.Mail,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Done,
                            ),
                        )

                        Button(
                            text = "রিসেট কোড পাঠান",
                            loadingText = "কোড পাঠানো হচ্ছে...",
                            variant = ButtonVariant.Default,
                            size = ButtonSize.Default,
                            loading = uiState.isSubmitting,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onAction(ForgotPasswordAction.SubmitEmail) },
                        )
                    }

                    ForgotPasswordStep.VerifyOtp -> {
                        OtpInput(
                            value = uiState.otp,
                            onValueChange = { onAction(ForgotPasswordAction.OtpChanged(it)) },
                            label = "রিসেট ওটিপি কোড",
                            errorText = uiState.otpError,
                            enabled = !uiState.isSubmitting && !uiState.isResending,
                            onComplete = { onAction(ForgotPasswordAction.VerifyOtp) },
                        )

                        Button(
                            text = "কোড যাচাই করুন",
                            loadingText = "যাচাই হচ্ছে...",
                            variant = ButtonVariant.Default,
                            size = ButtonSize.Default,
                            loading = uiState.isSubmitting,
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

                        Button(
                            text = resendLabel,
                            loadingText = "কোড পাঠানো হচ্ছে...",
                            variant = ButtonVariant.Outline,
                            size = ButtonSize.Default,
                            leadingIcon = MmpIcons.RotateCcw,
                            loading = uiState.isResending,
                            enabled = uiState.canResend,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onAction(ForgotPasswordAction.ResendOtp) },
                        )
                    }

                    ForgotPasswordStep.ResetPassword -> {
                        val newPasswordError = !uiState.passwordError.isNullOrBlank()
                        Field(isError = newPasswordError) {
                            FieldLabel(text = "নতুন পাসওয়ার্ড", enabled = !uiState.isSubmitting)
                            FieldContent {
                                PasswordInput(
                                    value = uiState.newPassword,
                                    onValueChange = { onAction(ForgotPasswordAction.NewPasswordChanged(it)) },
                                    placeholder = "কমপক্ষে ৮ অক্ষরের পাসওয়ার্ড",
                                    enabled = !uiState.isSubmitting,
                                    isError = newPasswordError,
                                    imeAction = ImeAction.Next,
                                )
                                FieldDescription(text = "কমপক্ষে ৮ অক্ষর ব্যবহার করুন")
                                FieldError(message = uiState.passwordError)
                            }
                        }

                        val confirmPasswordIsError = !uiState.confirmPasswordError.isNullOrBlank()
                        Field(isError = confirmPasswordIsError) {
                            FieldLabel(text = "পাসওয়ার্ড নিশ্চিত করুন", enabled = !uiState.isSubmitting)
                            FieldContent {
                                PasswordInput(
                                    value = uiState.confirmPassword,
                                    onValueChange = {
                                        onAction(ForgotPasswordAction.ConfirmPasswordChanged(it))
                                    },
                                    placeholder = "পাসওয়ার্ডটি পুনরায় লিখুন",
                                    enabled = !uiState.isSubmitting,
                                    isError = confirmPasswordIsError,
                                    imeAction = ImeAction.Done,
                                    onKeyboardAction = { onAction(ForgotPasswordAction.ResetPassword) },
                                )
                                FieldError(message = uiState.confirmPasswordError)
                            }
                        }

                        Button(
                            text = "পাসওয়ার্ড পরিবর্তন করুন",
                            loadingText = "পরিবর্তন হচ্ছে...",
                            variant = ButtonVariant.Default,
                            size = ButtonSize.Default,
                            loading = uiState.isSubmitting,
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
