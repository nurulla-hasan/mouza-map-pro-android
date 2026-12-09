package com.mouzamappro.feature.tool.inheritance.presentation

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mouzamappro.core.designsystem.common.BengaliNumericInput
import com.mouzamappro.core.designsystem.common.PagePadding
import com.mouzamappro.core.designsystem.common.PageWrapper
import com.mouzamappro.core.designsystem.common.ScreenScaffold
import com.mouzamappro.core.designsystem.common.TopBar
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Card
import com.mouzamappro.core.designsystem.ui.CardContent
import com.mouzamappro.core.designsystem.ui.CardDescription
import com.mouzamappro.core.designsystem.ui.CardHeader
import com.mouzamappro.core.designsystem.ui.CardSize
import com.mouzamappro.core.designsystem.ui.CardTitle
import com.mouzamappro.core.designsystem.ui.Field
import com.mouzamappro.core.designsystem.ui.FieldLabel
import com.mouzamappro.core.designsystem.ui.InputSize
import com.mouzamappro.core.designsystem.ui.Select
import com.mouzamappro.core.designsystem.ui.SelectOption
import com.mouzamappro.core.designsystem.ui.Separator
import com.mouzamappro.feature.tool.inheritance.engine.InheritanceConstants
import com.mouzamappro.feature.tool.inheritance.engine.InheritanceMode

private fun InheritanceMode.icon(): ImageVector = when (this) {
    InheritanceMode.FARAEZ -> MmpIcons.Scale
    InheritanceMode.HINDU -> Icons.Outlined.AccountBalance
    InheritanceMode.ANNA -> MmpIcons.FileText
    InheritanceMode.CUSTOM -> MmpIcons.Users
}

/**
 * Full-screen offline Bengali Inheritance & Land Distribution Calculator supporting
 * Islamic Faraez, Hindu Dayabhaga + 1937 Act, 16-Anna Khatian shares, and Custom ratios.
 */
@Composable
fun InheritanceCalculatorScreen(
    onNavigateBack: () -> Unit,
    onShowSnackbar: (messageBn: String, isError: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: InheritanceViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    val unitOptions = remember {
        InheritanceConstants.INHERITANCE_LAND_UNIT_LIST.map { unitDef ->
            SelectOption(
                value = unitDef.key,
                label = unitDef.labelBn,
            )
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is InheritanceEffect.CopyToClipboard -> {
                    clipboardManager.setText(AnnotatedString(effect.text))
                    onShowSnackbar(effect.snackbarMessageBn, false)
                }

                is InheritanceEffect.ShareText -> {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, effect.text)
                    }
                    val chooser = Intent.createChooser(shareIntent, effect.chooserTitleBn)
                    try {
                        context.startActivity(chooser)
                    } catch (_: ActivityNotFoundException) {
                        onShowSnackbar("শেয়ার অ্যাপ খোলা যায়নি", true)
                    } catch (_: SecurityException) {
                        onShowSnackbar("শেয়ার অ্যাপ খোলা যায়নি", true)
                    }
                }
            }
        }
    }

    ScreenScaffold(
        modifier = modifier,
        contentPadding = PaddingValues(0.dp),
        topBar = {
            TopBar(
                title = "উত্তরাধিকার ও বণ্টন",
                onNavigateBack = onNavigateBack,
                actions = {
                    Button(
                        text = "রিসেট",
                        onClick = viewModel::onResetCurrentMode,
                        variant = ButtonVariant.Ghost,
                        size = ButtonSize.Default,
                        leadingIcon = MmpIcons.RotateCcw,
                    )
                },
            )
        },
    ) {
        PageWrapper(
            modifier = Modifier.fillMaxSize(),
            padding = PagePadding.Compact,
            scrollable = true,
            sectionSpacing = MmpSpacing.md,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                InheritanceMode.entries.forEach { mode ->
                    CompactModePill(
                        label = mode.labelBn,
                        selected = uiState.mode == mode,
                        accentColor = modeAccentColor(mode),
                        leadingIcon = mode.icon(),
                        onClick = { viewModel.onModeSelected(mode) },
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                size = CardSize.Default,
            ) {
                CardHeader {
                    CardTitle(text = "বণ্টনযোগ্য মোট জমির পরিমাণ ও একক")
                    CardDescription(text = "যে জমিটি ওয়ারিশ বা অংশীদারদের মাঝে বণ্টন করতে চান তার পরিমাণ লিখুন")
                }

                Separator()

                CardContent {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                    ) {
                        Field(modifier = Modifier.weight(1f)) {
                            FieldLabel(text = "মোট জমি")
                            BengaliNumericInput(
                                value = uiState.totalLand,
                                onValueChange = viewModel::onTotalLandChange,
                                min = 0.0,
                                size = InputSize.Default,
                                placeholder = "৩৩",
                                imeAction = ImeAction.Done,
                            )
                        }

                        Field(modifier = Modifier.weight(1.25f)) {
                            FieldLabel(text = "পরিমাপের একক")
                            Select(
                                options = unitOptions,
                                selected = uiState.unit,
                                onSelect = viewModel::onUnitChange,
                                sheetTitle = "পরিমাপের একক নির্বাচন করুন",
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs)) {
                        Text(
                            text = "দ্রুত নির্বাচন:",
                            style = typography.labelMedium,
                            color = colors.mutedForeground,
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                        ) {
                            InheritanceConstants.QUICK_LAND_PRESETS.forEach { preset ->
                                val isSelected = uiState.totalLand == preset.value && uiState.unit == preset.unit
                                CompactPresetChip(
                                    label = preset.labelBn,
                                    selected = isSelected,
                                    accentColor = modeAccentColor(uiState.mode),
                                    onClick = { viewModel.onSelectQuickPreset(preset) },
                                )
                            }
                        }
                    }
                }
            }

            when (uiState.mode) {
                InheritanceMode.FARAEZ -> InheritanceFaraezSection(
                    input = uiState.faraezInput,
                    onGenderChange = viewModel::onFaraezGenderChange,
                    onWivesCountChange = viewModel::onFaraezWivesCountChange,
                    onHusbandChange = viewModel::onFaraezHusbandChange,
                    onFatherChange = viewModel::onFaraezFatherChange,
                    onMotherChange = viewModel::onFaraezMotherChange,
                    onSonsCountChange = viewModel::onFaraezSonsCountChange,
                    onDaughtersCountChange = viewModel::onFaraezDaughtersCountChange,
                    onBrothersCountChange = viewModel::onFaraezBrothersCountChange,
                    onSistersCountChange = viewModel::onFaraezSistersCountChange,
                )

                InheritanceMode.HINDU -> InheritanceHinduSection(
                    input = uiState.hinduInput,
                    onWidowsCountChange = viewModel::onHinduWidowsCountChange,
                    onSonsCountChange = viewModel::onHinduSonsCountChange,
                    onPredeceasedSonsCountChange = viewModel::onHinduPredeceasedSonsCountChange,
                    onUnmarriedDaughtersCountChange = viewModel::onHinduUnmarriedDaughtersCountChange,
                    onMarriedDaughtersWithSonCountChange = viewModel::onHinduMarriedDaughtersWithSonCountChange,
                    onDaughterSonsCountChange = viewModel::onHinduDaughterSonsCountChange,
                    onFatherChange = viewModel::onHinduFatherChange,
                    onMotherChange = viewModel::onHinduMotherChange,
                    onFullBrothersCountChange = viewModel::onHinduFullBrothersCountChange,
                )

                InheritanceMode.ANNA -> InheritanceAnnaSection(
                    input = uiState.annaInput,
                    totalTil = uiState.annaTotalTil,
                    onAddPartner = viewModel::onAddAnnaPartner,
                    onRemovePartner = viewModel::onRemoveAnnaPartner,
                    onPartnerNameChange = viewModel::onAnnaPartnerNameChange,
                    onPartnerPartChange = viewModel::onAnnaPartnerPartChange,
                    onSetEqualPreset = viewModel::onSetAnnaEqualPreset,
                )

                InheritanceMode.CUSTOM -> InheritanceCustomSection(
                    input = uiState.customInput,
                    onAddPartner = viewModel::onAddCustomPartner,
                    onRemovePartner = viewModel::onRemoveCustomPartner,
                    onPartnerNameChange = viewModel::onCustomPartnerNameChange,
                    onPartnerRatioChange = viewModel::onCustomPartnerRatioChange,
                    onSetEqualPreset = viewModel::onSetCustomEqualPreset,
                )
            }

            InheritanceResultsSection(
                summary = uiState.summary,
                onCopyReport = viewModel::onCopyReport,
                onShareReport = viewModel::onShareReport,
            )

            InheritanceRulesGuideSection()
        }
    }
}
