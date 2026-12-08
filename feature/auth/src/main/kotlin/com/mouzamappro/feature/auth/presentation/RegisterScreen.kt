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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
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
import com.mouzamappro.core.designsystem.ui.FieldDescription
import com.mouzamappro.core.designsystem.ui.FieldError
import com.mouzamappro.core.designsystem.ui.FieldLabel
import com.mouzamappro.core.designsystem.ui.SnackbarTone
import com.mouzamappro.core.designsystem.ui.showAppSnackbar

@Composable
fun RegisterScreen(
    onNavigateBack: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToVerifyOtp: (email: String) -> Unit,
    onAuthenticated: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    GoogleAuthResumeEffect(
        isGoogleLoading = uiState.isGoogleLoading,
        onResumedWithoutCallback = { viewModel.onAction(RegisterAction.GoogleAuthResumed) },
    )

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is RegisterEffect.LaunchGoogleAuth -> {
                    val launched = GoogleAuthTabLauncher.launch(context, effect.url)
                    if (!launched) {
                        viewModel.onAction(RegisterAction.GoogleLaunchFailed)
                    }
                }

                is RegisterEffect.NavigateAuthenticated -> onAuthenticated()
                is RegisterEffect.NavigateToVerifyOtp -> onNavigateToVerifyOtp(effect.email)
                is RegisterEffect.ShowMessage -> {
                    snackbarHostState.showAppSnackbar(
                        message = effect.messageBn,
                        tone = if (effect.isError) SnackbarTone.Error else SnackbarTone.Success,
                    )
                }
            }
        }
    }

    RegisterContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onAction = viewModel::onAction,
        onNavigateBack = onNavigateBack,
        onNavigateToLogin = onNavigateToLogin,
        modifier = modifier,
    )
}

@Composable
internal fun RegisterContent(
    uiState: RegisterUiState,
    snackbarHostState: SnackbarHostState,
    onAction: (RegisterAction) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToLogin: () -> Unit,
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
            title = "নতুন অ্যাকাউন্ট তৈরি করুন",
            subtitle = "ইমেইল যাচাইয়ের মাধ্যমে নিরাপদ অ্যাকাউন্ট খুলুন।",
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
                    value = uiState.name,
                    onValueChange = { onAction(RegisterAction.NameChanged(it)) },
                    label = "পূর্ণ নাম",
                    placeholder = "আপনার নাম লিখুন",
                    description = "কমপক্ষে ২ অক্ষর",
                    errorText = uiState.nameError,
                    enabled = !uiState.isBusy,
                    startIcon = MmpIcons.User,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next,
                    ),
                )

                FormInput(
                    value = uiState.email,
                    onValueChange = { onAction(RegisterAction.EmailChanged(it)) },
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
                            onValueChange = { onAction(RegisterAction.PasswordChanged(it)) },
                            placeholder = "কমপক্ষে ৮ অক্ষরের পাসওয়ার্ড",
                            enabled = !uiState.isBusy,
                            isError = passwordIsError,
                            imeAction = ImeAction.Done,
                            onKeyboardAction = { onAction(RegisterAction.Submit) },
                        )
                        FieldDescription(text = "কমপক্ষে ৮ অক্ষর ব্যবহার করুন")
                        FieldError(message = uiState.passwordError)
                    }
                }

                Button(
                    text = "নিবন্ধন করুন",
                    loadingText = "অ্যাকাউন্ট তৈরি হচ্ছে...",
                    variant = ButtonVariant.Default,
                    size = ButtonSize.Default,
                    loading = uiState.isSubmitting,
                    enabled = !uiState.isBusy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = MmpSpacing.xs),
                    onClick = { onAction(RegisterAction.Submit) },
                )

                AuthDividerWithLabel(
                    label = "অথবা",
                    modifier = Modifier.padding(vertical = MmpSpacing.xs),
                )

                GoogleContinueButton(
                    isLoading = uiState.isGoogleLoading,
                    enabled = !uiState.isBusy,
                    onClick = { onAction(RegisterAction.StartGoogleLogin) },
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
                text = "ইতিমধ্যে অ্যাকাউন্ট আছে? ",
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
                        onClick = onNavigateToLogin,
                    )
                    .padding(horizontal = MmpSpacing.xs, vertical = MmpSpacing.xs),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "সাইন ইন করুন",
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
private fun RegisterScreenPreview() {
    MmpTheme {
        RegisterContent(
            uiState = RegisterUiState(),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {},
            onNavigateBack = {},
            onNavigateToLogin = {},
        )
    }
}
