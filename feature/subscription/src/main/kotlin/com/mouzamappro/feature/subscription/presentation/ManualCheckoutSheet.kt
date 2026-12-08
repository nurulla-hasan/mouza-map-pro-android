package com.mouzamappro.feature.subscription.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.common.BengaliNumberFormatter
import com.mouzamappro.core.designsystem.common.FormInput
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Badge
import com.mouzamappro.core.designsystem.ui.BadgeVariant
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Sheet
import com.mouzamappro.core.designsystem.ui.SheetFooter
import com.mouzamappro.feature.subscription.domain.PaymentMethod
import com.mouzamappro.feature.subscription.domain.SubscriptionPlan

/**
 * Keyboard-safe manual bKash/Nagad/Rocket checkout bottom sheet built on [Sheet].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualCheckoutSheet(
    plan: SubscriptionPlan,
    uiState: PricingUiState,
    onDismiss: () -> Unit,
    onSelectMethod: (PaymentMethod) -> Unit,
    onCopyNumber: () -> Unit,
    onSenderPhoneChanged: (String) -> Unit,
    onTransactionIdChanged: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val priceBn = BengaliNumberFormatter.formatInteger(plan.priceBdt)

    val availableMethods = buildList {
        add(PaymentMethod.BKASH to "বিকাশ")
        add(PaymentMethod.NAGAD to "নগদ")
        if (uiState.paymentNumbers.rocketNumber.isNotBlank()) {
            add(PaymentMethod.ROCKET to "রকেট")
        }
    }

    val isSubmittingState by rememberUpdatedState(uiState.isSubmitting)
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { !isSubmittingState },
    )

    Sheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        title = "ম্যানুয়াল পেমেন্ট চেকআউট",
        description = "বিকাশ, নগদ বা রকেটের মাধ্যমে পেমেন্ট করে প্রো অ্যাক্সেস চালু করুন।",
    ) {
        // Selected Plan Summary
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MmpRadius.shapeLg,
            color = colors.primary.copy(alpha = 0.08f),
            border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.28f)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MmpSpacing.md),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = MmpSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                    ) {
                        Text(
                            text = plan.name,
                            style = typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.foreground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Badge(
                            text = formatDurationChipBn(plan.durationDays),
                            variant = BadgeVariant.Pro,
                        )
                    }
                    Text(
                        text = "অ্যাডমিন যাচাইয়ের পর স্বয়ংক্রিয়ভাবে প্রো সক্রিয় হবে",
                        style = typography.labelMedium,
                        color = colors.mutedForeground,
                    )
                }

                Text(
                    text = "৳$priceBn",
                    style = typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.primary,
                )
            }
        }

        // 1. Method Selector
        Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs)) {
            Text(
                text = "১. পেমেন্ট মাধ্যম নির্বাচন করুন",
                style = typography.labelLarge,
                color = colors.popoverForeground,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                availableMethods.forEach { (method, labelBn) ->
                    val isSelected = uiState.selectedMethod == method
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(MmpRadius.shapeMd)
                            .clickable(enabled = !uiState.isSubmitting) {
                                onSelectMethod(method)
                            },
                        shape = MmpRadius.shapeMd,
                        color = if (isSelected) colors.primary.copy(alpha = 0.12f) else colors.card,
                        contentColor = if (isSelected) colors.primary else colors.mutedForeground,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) colors.primary else colors.border,
                        ),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = MmpSpacing.sm, vertical = MmpSpacing.sm),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = labelBn,
                                style = typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) colors.primary else colors.foreground,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // 2. Merchant Number & Copy Pill + Instructions
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MmpRadius.shapeLg,
            color = colors.muted,
            border = BorderStroke(1.dp, colors.border),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MmpSpacing.md),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhoneAndroid,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "${formatPaymentMethodBn(uiState.selectedMethod)} সেন্ড মানি নম্বর",
                            style = typography.labelLarge,
                            color = colors.foreground,
                        )
                    }

                    Surface(
                        onClick = onCopyNumber,
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                        shape = MmpRadius.shapeFull,
                        color = colors.card,
                        contentColor = colors.primary,
                        border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.35f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = MmpSpacing.md, vertical = MmpSpacing.xs),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = "কপি",
                                style = typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.primary,
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MmpRadius.shapeMd)
                        .background(colors.background)
                        .padding(horizontal = MmpSpacing.md, vertical = MmpSpacing.sm),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = uiState.targetMerchantNumber(),
                        style = typography.monoValue,
                        color = colors.foreground,
                        textAlign = TextAlign.Center,
                    )
                }

                Text(
                    text = "উপরের নম্বরে মোট ৳$priceBn সেন্ড মানি করে নিচের তথ্য পূরণ করুন। ${uiState.paymentNumbers.instructions}",
                    style = typography.bodyMedium,
                    color = colors.mutedForeground,
                )
            }
        }

        // 3. Sender Phone
        FormInput(
            value = uiState.senderPhone,
            onValueChange = onSenderPhoneChanged,
            label = "২. আপনার সেন্ডার নম্বর *",
            placeholder = "যেমন: 017XXXXXXXX",
            errorText = uiState.senderPhoneError,
            enabled = !uiState.isSubmitting,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Next,
            ),
        )

        // 4. Transaction ID
        FormInput(
            value = uiState.transactionId,
            onValueChange = onTransactionIdChanged,
            label = "৩. ট্রানজ্যাকশন আইডি (TrxID) *",
            placeholder = "যেমন: BL92XK8291",
            errorText = uiState.transactionIdError,
            enabled = !uiState.isSubmitting,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                imeAction = ImeAction.Done,
            ),
        )

        val submitError = uiState.submitError
        if (!submitError.isNullOrBlank()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MmpRadius.shapeMd,
                color = colors.destructive.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, colors.destructive.copy(alpha = 0.35f)),
            ) {
                Text(
                    text = submitError,
                    style = typography.bodyMedium,
                    color = colors.destructive,
                    modifier = Modifier.padding(MmpSpacing.md),
                )
            }
        }

        SheetFooter {
            Button(
                text = "পেমেন্ট যাচাইয়ের জন্য জমা দিন",
                loadingText = "জমা হচ্ছে...",
                variant = ButtonVariant.Default,
                size = ButtonSize.Xl,
                leadingIcon = Icons.AutoMirrored.Outlined.ReceiptLong,
                loading = uiState.isSubmitting,
                modifier = Modifier.fillMaxWidth(),
                onClick = onSubmit,
            )
        }
    }
}
