package com.mouzamappro.feature.auth.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mouzamappro.core.designsystem.component.MmpBadgeVariant
import com.mouzamappro.core.designsystem.component.MmpButton
import com.mouzamappro.core.designsystem.component.MmpButtonSize
import com.mouzamappro.core.designsystem.component.MmpButtonVariant
import com.mouzamappro.core.designsystem.component.MmpCard
import com.mouzamappro.core.designsystem.component.MmpCardVariant
import com.mouzamappro.core.designsystem.component.MmpPasswordField
import com.mouzamappro.core.designsystem.component.MmpScreenScaffold
import com.mouzamappro.core.designsystem.component.MmpSnackbarHost
import com.mouzamappro.core.designsystem.component.MmpSnackbarTone
import com.mouzamappro.core.designsystem.component.MmpTextField
import com.mouzamappro.core.designsystem.component.MmpTopBar
import com.mouzamappro.core.designsystem.component.showMmpSnackbar
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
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
                title = "",
                onNavigateBack = onNavigateBack,
                showBottomDivider = false,
            )
        },
        snackbarHost = {
            MmpSnackbarHost(hostState = snackbarHostState)
        },
    ) {
        AuthHeader(
            showLogo = true,
            badgeText = "ক্লাউড সিঙ্ক",
            badgeVariant = MmpBadgeVariant.Free,
            title = "অ্যাকাউন্টে সাইন ইন করুন",
            subtitle = "আপনার সংরক্ষিত হিসাব ও PRO সুবিধা সিঙ্ক করুন।",
        )

        MmpCard(
            variant = MmpCardVariant.Outlined,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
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
                            imageVector = MmpIcons.Mail,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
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
                    Text(
                        text = "পাসওয়ার্ড ভুলে গেছেন?",
                        style = typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = colors.primary,
                        modifier = Modifier
                            .clip(MmpRadius.shapeSm)
                            .clickable(
                                enabled = !uiState.isBusy,
                                role = Role.Button,
                                onClick = onNavigateToForgotPassword,
                            )
                            .padding(horizontal = MmpSpacing.xs, vertical = 4.dp),
                    )
                }

                MmpButton(
                    text = "সাইন ইন করুন",
                    loadingText = "সাইন ইন হচ্ছে...",
                    variant = MmpButtonVariant.Primary,
                    size = MmpButtonSize.Default,
                    isLoading = uiState.isSubmitting,
                    enabled = !uiState.isBusy,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onAction(LoginAction.Submit) },
                )

                AuthDividerWithLabel(
                    label = "অথবা",
                    modifier = Modifier.padding(vertical = 2.dp),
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
            Text(
                text = "নতুন অ্যাকাউন্ট তৈরি করুন",
                style = typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.primary,
                modifier = Modifier
                    .clip(MmpRadius.shapeSm)
                    .clickable(
                        enabled = !uiState.isBusy,
                        role = Role.Button,
                        onClick = onNavigateToRegister,
                    )
                    .padding(horizontal = MmpSpacing.xs, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun GoogleContinueButton(
    isLoading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Surface(
        onClick = onClick,
        enabled = enabled && !isLoading,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 42.dp),
        shape = MmpRadius.shapeMd,
        color = colors.background,
        contentColor = colors.foreground,
        border = BorderStroke(1.dp, colors.border),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MmpSpacing.lg, vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = colors.primary,
                    strokeWidth = 2.dp,
                )
            } else {
                Icon(
                    imageVector = MmpIcons.GoogleG,
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(modifier = Modifier.width(MmpSpacing.sm))
            Text(
                text = if (isLoading) "গুগলে সংযুক্ত হচ্ছে..." else "Google দিয়ে চালিয়ে যান",
                style = typography.labelLarge,
                color = colors.foreground,
            )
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
