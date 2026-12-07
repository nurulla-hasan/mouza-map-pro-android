package com.mouzamappro.feature.auth.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Person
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
import androidx.compose.ui.text.input.KeyboardCapitalization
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
fun RegisterScreen(
    onNavigateBack: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToVerifyOtp: (email: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is RegisterEffect.NavigateToVerifyOtp -> onNavigateToVerifyOtp(effect.email)
                is RegisterEffect.ShowMessage -> {
                    snackbarHostState.showMmpSnackbar(
                        message = effect.messageBn,
                        tone = if (effect.isError) MmpSnackbarTone.Error else MmpSnackbarTone.Success,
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

    MmpScreenScaffold(
        modifier = modifier,
        scrollable = true,
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
        topBar = {
            MmpTopBar(
                title = "নতুন অ্যাকাউন্ট",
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
                MmpLogo(size = MmpLogoSize.Small)
                MmpBadge(
                    text = "ফ্রি নিবন্ধন",
                    variant = MmpBadgeVariant.Free,
                )
            }
            Text(
                text = "নতুন অ্যাকাউন্ট তৈরি করুন",
                style = typography.headlineMedium,
                color = colors.foreground,
            )
            Text(
                text = "ইমেইল যাচাইয়ের মাধ্যমে নিরাপদ অ্যাকাউন্ট খুলুন।",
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
                    value = uiState.name,
                    onValueChange = { onAction(RegisterAction.NameChanged(it)) },
                    label = "পূর্ণ নাম",
                    placeholder = "আপনার নাম লিখুন",
                    helperText = "কমপক্ষে ২ অক্ষর",
                    errorText = uiState.nameError,
                    enabled = !uiState.isSubmitting,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = null,
                            modifier = Modifier.size(MmpSpacing.lg),
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next,
                    ),
                )

                MmpTextField(
                    value = uiState.email,
                    onValueChange = { onAction(RegisterAction.EmailChanged(it)) },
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
                        imeAction = ImeAction.Next,
                    ),
                )

                MmpPasswordField(
                    value = uiState.password,
                    onValueChange = { onAction(RegisterAction.PasswordChanged(it)) },
                    label = "পাসওয়ার্ড",
                    placeholder = "কমপক্ষে ৮ অক্ষরের পাসওয়ার্ড",
                    helperText = "নিরাপত্তার জন্য কমপক্ষে ৮ অক্ষর ব্যবহার করুন",
                    errorText = uiState.passwordError,
                    enabled = !uiState.isSubmitting,
                    imeAction = ImeAction.Done,
                    onKeyboardAction = { onAction(RegisterAction.Submit) },
                )

                MmpButton(
                    text = "নিবন্ধন করুন",
                    loadingText = "অ্যাকাউন্ট তৈরি হচ্ছে...",
                    variant = MmpButtonVariant.Primary,
                    size = MmpButtonSize.Large,
                    isLoading = uiState.isSubmitting,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onAction(RegisterAction.Submit) },
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "ইতিমধ্যে অ্যাকাউন্ট আছে?",
                style = typography.bodyMedium,
                color = colors.mutedForeground,
            )
            MmpButton(
                text = "সাইন ইন করুন",
                variant = MmpButtonVariant.Ghost,
                enabled = !uiState.isSubmitting,
                onClick = onNavigateToLogin,
            )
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
