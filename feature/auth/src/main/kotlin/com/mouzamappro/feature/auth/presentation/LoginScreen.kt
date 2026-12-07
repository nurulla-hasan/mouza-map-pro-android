package com.mouzamappro.feature.auth.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mouzamappro.core.designsystem.component.MmpBadge
import com.mouzamappro.core.designsystem.component.MmpBadgeVariant
import com.mouzamappro.core.designsystem.component.MmpButton
import com.mouzamappro.core.designsystem.component.MmpButtonSize
import com.mouzamappro.core.designsystem.component.MmpButtonVariant
import com.mouzamappro.core.designsystem.component.MmpCard
import com.mouzamappro.core.designsystem.component.MmpCardVariant
import com.mouzamappro.core.designsystem.component.MmpLogo
import com.mouzamappro.core.designsystem.component.MmpLogoSize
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
fun LoginScreen(
    onNavigateBack: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    onAuthenticated: () -> Unit,
    modifier: Modifier = Modifier,
    initialBannerMessage: String? = null,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(initialBannerMessage) {
        if (!initialBannerMessage.isNullOrBlank()) {
            snackbarHostState.showMmpSnackbar(
                message = initialBannerMessage,
                tone = MmpSnackbarTone.Success,
            )
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is LoginEffect.LaunchGoogleAuth -> {
                    val launched = GoogleAuthTabLauncher.launch(context, effect.url)
                    if (!launched) {
                        viewModel.onAction(LoginAction.GoogleLaunchFailed)
                    }
                }

                is LoginEffect.NavigateAuthenticated -> onAuthenticated()
                is LoginEffect.ShowMessage -> {
                    snackbarHostState.showMmpSnackbar(
                        message = effect.messageBn,
                        tone = if (effect.isError) MmpSnackbarTone.Error else MmpSnackbarTone.Success,
                    )
                }
            }
        }
    }

    LoginContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onAction = viewModel::onAction,
        onNavigateBack = onNavigateBack,
        onNavigateToRegister = onNavigateToRegister,
        onNavigateToForgotPassword = onNavigateToForgotPassword,
        modifier = modifier,
    )
}

@Composable
internal fun LoginContent(
    uiState: LoginUiState,
    snackbarHostState: SnackbarHostState,
    onAction: (LoginAction) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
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
                title = "সাইন ইন",
                onNavigateBack = onNavigateBack,
            )
        },
        snackbarHost = {
            MmpSnackbarHost(hostState = snackbarHostState)
        },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MmpLogo(size = MmpLogoSize.Medium)
                MmpBadge(
                    text = "ক্লাউড সিঙ্ক",
                    variant = MmpBadgeVariant.Free,
                )
            }
            Text(
                text = "অ্যাকাউন্টে সাইন ইন করুন",
                style = typography.headlineMedium,
                color = colors.foreground,
            )
            Text(
                text = "আপনার সংরক্ষিত হিসাব, সার্ভে ডাটা ও PRO সুবিধা সিঙ্ক করুন।",
                style = typography.bodyMedium,
                color = colors.mutedForeground,
            )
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

                MmpTextField(
                    value = uiState.email,
                    onValueChange = { onAction(LoginAction.EmailChanged(it)) },
                    label = "ইমেইল",
                    placeholder = "example@mail.com",
                    errorText = uiState.emailError,
                    enabled = !uiState.isBusy,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Email,
                            contentDescription = null,
                            modifier = Modifier.size(MmpSpacing.lg),
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                )

                MmpPasswordField(
                    value = uiState.password,
                    onValueChange = { onAction(LoginAction.PasswordChanged(it)) },
                    label = "পাসওয়ার্ড",
                    placeholder = "আপনার পাসওয়ার্ড লিখুন",
                    errorText = uiState.passwordError,
                    enabled = !uiState.isBusy,
                    imeAction = ImeAction.Done,
                    onKeyboardAction = { onAction(LoginAction.Submit) },
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    MmpButton(
                        text = "পাসওয়ার্ড ভুলে গেছেন?",
                        variant = MmpButtonVariant.Ghost,
                        enabled = !uiState.isBusy,
                        onClick = onNavigateToForgotPassword,
                    )
                }

                MmpButton(
                    text = "সাইন ইন করুন",
                    loadingText = "সাইন ইন হচ্ছে...",
                    variant = MmpButtonVariant.Primary,
                    size = MmpButtonSize.Large,
                    isLoading = uiState.isSubmitting,
                    enabled = !uiState.isBusy,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onAction(LoginAction.Submit) },
                )

                AuthDividerWithLabel(label = "অথবা")

                MmpButton(
                    text = "Google দিয়ে চালিয়ে যান",
                    loadingText = "গুগলে সংযুক্ত হচ্ছে...",
                    variant = MmpButtonVariant.Outline,
                    size = MmpButtonSize.Large,
                    leadingIcon = Icons.Outlined.AccountCircle,
                    isLoading = uiState.isGoogleLoading,
                    enabled = !uiState.isBusy,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onAction(LoginAction.StartGoogleLogin) },
                )
            }
        }

        MmpCard(
            variant = MmpCardVariant.Muted,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "মৌজা ম্যাপ প্রো-তে নতুন?",
                    style = typography.bodyMedium,
                    color = colors.mutedForeground,
                )
                MmpButton(
                    text = "নতুন অ্যাকাউন্ট তৈরি করুন",
                    variant = MmpButtonVariant.Secondary,
                    size = MmpButtonSize.Default,
                    enabled = !uiState.isBusy,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onNavigateToRegister,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginScreenPreview() {
    MmpTheme {
        LoginContent(
            uiState = LoginUiState(email = "surveyor@mouza.bd"),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {},
            onNavigateBack = {},
            onNavigateToRegister = {},
            onNavigateToForgotPassword = {},
        )
    }
}
