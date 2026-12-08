package com.mouzamappro.feature.auth.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mouzamappro.core.designsystem.common.FormInput
import com.mouzamappro.core.designsystem.common.PasswordInput
import com.mouzamappro.core.designsystem.common.ScreenScaffold
import com.mouzamappro.core.designsystem.common.TopBar
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.AppSnackbarHost
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Card
import com.mouzamappro.core.designsystem.ui.CardVariant
import com.mouzamappro.core.designsystem.ui.Field
import com.mouzamappro.core.designsystem.ui.FieldContent
import com.mouzamappro.core.designsystem.ui.FieldError
import com.mouzamappro.core.designsystem.ui.FieldLabel
import com.mouzamappro.core.designsystem.ui.SnackbarTone
import com.mouzamappro.core.designsystem.ui.showAppSnackbar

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
    var latchedBannerMessage by remember { mutableStateOf<String?>(null) }

    GoogleAuthResumeEffect(
        isGoogleLoading = uiState.isGoogleLoading,
        onResumedWithoutCallback = { viewModel.onAction(LoginAction.GoogleAuthResumed) },
    )

    LaunchedEffect(initialBannerMessage) {
        if (!initialBannerMessage.isNullOrBlank()) {
            latchedBannerMessage = initialBannerMessage
        }
    }

    LaunchedEffect(latchedBannerMessage) {
        val message = latchedBannerMessage ?: return@LaunchedEffect
        snackbarHostState.showAppSnackbar(
            message = message,
            tone = SnackbarTone.Success,
        )
        latchedBannerMessage = null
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
                    snackbarHostState.showAppSnackbar(
                        message = effect.messageBn,
                        tone = if (effect.isError) SnackbarTone.Error else SnackbarTone.Success,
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

    ScreenScaffold(
        modifier = modifier,
        scrollable = true,
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.md, Alignment.CenterVertically),
        topBar = {
            TopBar(
                title = "",
                onNavigateBack = onNavigateBack,
                showBottomDivider = false,
            )
        },
        snackbarHost = {
            AppSnackbarHost(hostState = snackbarHostState)
        },
    ) {
        AuthHeader(
            showLogo = true,
            title = "অ্যাকাউন্টে সাইন ইন করুন",
            subtitle = "আপনার সংরক্ষিত হিসাব ও PRO সুবিধা সিঙ্ক করুন।",
            centered = true,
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

                FormInput(
                    value = uiState.email,
                    onValueChange = { onAction(LoginAction.EmailChanged(it)) },
                    label = "ইমেইল",
                    placeholder = "example@mail.com",
                    errorText = uiState.emailError,
                    enabled = !uiState.isBusy,
                    startIcon = MmpIcons.Mail,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                )

                val passwordIsError = !uiState.passwordError.isNullOrBlank()
                Field(isError = passwordIsError) {
                    FieldLabel(text = "পাসওয়ার্ড", enabled = !uiState.isBusy)
                    FieldContent {
                        PasswordInput(
                            value = uiState.password,
                            onValueChange = { onAction(LoginAction.PasswordChanged(it)) },
                            placeholder = "আপনার পাসওয়ার্ড লিখুন",
                            enabled = !uiState.isBusy,
                            isError = passwordIsError,
                            imeAction = ImeAction.Done,
                            onKeyboardAction = { onAction(LoginAction.Submit) },
                        )
                        FieldError(message = uiState.passwordError)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(MmpRadius.shapeSm)
                            .clickable(
                                enabled = !uiState.isBusy,
                                role = Role.Button,
                                onClick = onNavigateToForgotPassword,
                            )
                            .padding(horizontal = MmpSpacing.xs, vertical = MmpSpacing.xs),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "পাসওয়ার্ড ভুলে গেছেন?",
                            style = typography.labelMedium,
                            fontWeight = FontWeight.Medium,
                            color = colors.primary,
                        )
                    }
                }

                Button(
                    text = "সাইন ইন করুন",
                    loadingText = "সাইন ইন হচ্ছে...",
                    variant = ButtonVariant.Default,
                    size = ButtonSize.Default,
                    loading = uiState.isSubmitting,
                    enabled = !uiState.isBusy,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onAction(LoginAction.Submit) },
                )

                AuthDividerWithLabel(
                    label = "অথবা",
                    modifier = Modifier.padding(vertical = MmpSpacing.xs),
                )

                GoogleContinueButton(
                    isLoading = uiState.isGoogleLoading,
                    enabled = !uiState.isBusy,
                    onClick = { onAction(LoginAction.StartGoogleLogin) },
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = MmpSpacing.xs),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "মৌজা ম্যাপ প্রো-তে নতুন? ",
                style = typography.bodyMedium,
                color = colors.mutedForeground,
            )
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(MmpRadius.shapeSm)
                    .clickable(
                        enabled = !uiState.isBusy,
                        role = Role.Button,
                        onClick = onNavigateToRegister,
                    )
                    .padding(horizontal = MmpSpacing.xs, vertical = MmpSpacing.xs),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "নতুন অ্যাকাউন্ট তৈরি করুন",
                    style = typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.primary,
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
