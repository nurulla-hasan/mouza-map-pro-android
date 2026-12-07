package com.mouzamappro.feature.auth.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.mouzamappro.core.designsystem.component.MmpScreenScaffold
import com.mouzamappro.core.designsystem.component.MmpSnackbarHost
import com.mouzamappro.core.designsystem.component.MmpSnackbarTone
import com.mouzamappro.core.designsystem.component.MmpTopBar
import com.mouzamappro.core.designsystem.component.showMmpSnackbar
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme

@Composable
fun VerifyOtpScreen(
    email: String,
    onNavigateBack: () -> Unit,
    onAuthenticated: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: VerifyOtpViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(email) {
        viewModel.onAction(VerifyOtpAction.Initialize(email))
    }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is VerifyOtpEffect.NavigateAuthenticated -> onAuthenticated()
                is VerifyOtpEffect.ShowMessage -> {
                    snackbarHostState.showMmpSnackbar(
                        message = effect.messageBn,
                        tone = if (effect.isError) MmpSnackbarTone.Error else MmpSnackbarTone.Success,
                    )
                }
            }
        }
    }

    VerifyOtpContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onAction = viewModel::onAction,
        onNavigateBack = onNavigateBack,
        modifier = modifier,
    )
}

@Composable
internal fun VerifyOtpContent(
    uiState: VerifyOtpUiState,
    snackbarHostState: SnackbarHostState,
    onAction: (VerifyOtpAction) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    MmpScreenScaffold(
        modifier = modifier,
        scrollable = true,
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
        topBar = {
            MmpTopBar(
                title = "ইমেইল যাচাইকরণ",
                onNavigateBack = onNavigateBack,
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
                        text = "৬ সংখ্যার ওটিপি",
                        variant = MmpBadgeVariant.Pending,
                        leadingIcon = Icons.Outlined.MarkEmailRead,
                    )
                }
                Text(
                    text = "ইমেইল নিশ্চিত করুন",
                    style = typography.titleLarge,
                    color = colors.accentForeground,
                )
                Text(
                    text = "${uiState.email} ঠিকানায় পাঠানো ৬ সংখ্যার কোডটি নিচে লিখুন।",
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

                MmpOtpInput(
                    otp = uiState.otp,
                    onOtpChange = { onAction(VerifyOtpAction.OtpChanged(it)) },
                    label = "যাচাইকরণ কোড",
                    errorText = uiState.otpError,
                    enabled = !uiState.isVerifying && !uiState.isResending,
                    onOtpComplete = { onAction(VerifyOtpAction.Submit) },
                )

                MmpButton(
                    text = "যাচাই করুন",
                    loadingText = "যাচাই হচ্ছে...",
                    variant = MmpButtonVariant.Primary,
                    size = MmpButtonSize.Large,
                    isLoading = uiState.isVerifying,
                    enabled = !uiState.isVerifying && !uiState.isResending,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onAction(VerifyOtpAction.Submit) },
                )

                val resendLabel = if (uiState.resendCooldownSeconds > 0) {
                    val remainingBn = BengaliNumberFormatter.formatInteger(uiState.resendCooldownSeconds)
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
                    onClick = { onAction(VerifyOtpAction.ResendOtp) },
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun VerifyOtpScreenPreview() {
    MmpTheme {
        VerifyOtpContent(
            uiState = VerifyOtpUiState(
                email = "surveyor@mouza.bd",
                otp = "1234",
                resendCooldownSeconds = 42,
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {},
            onNavigateBack = {},
        )
    }
}
