package com.mouzamappro.feature.tool.unitconverter.presentation

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mouzamappro.core.designsystem.common.TopBar
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.feature.tool.unitconverter.engine.ConverterMode

private fun ConverterMode.shortPillLabelBn(): String = when (this) {
    ConverterMode.ALL_IN_ONE -> "এক নজরে"
    ConverterMode.PAIR -> "ডুয়াল রূপান্তর"
    ConverterMode.KHATIAN -> "খতিয়ান হিস্যা"
    ConverterMode.SURVEYOR -> "সার্ভেয়ার চেইন"
}

/**
 * Full-screen Bengali Unit Converter tool featuring All-in-One, Pair, Khatian Share,
 * Surveyor Chain, and Cheatsheet reference sections.
 */
@Composable
fun UnitConverterScreen(
    onNavigateBack: () -> Unit,
    onShowSnackbar: (messageBn: String, isError: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: UnitConverterViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = MmpTheme.colors
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is UnitConverterEffect.CopyToClipboard -> {
                    clipboardManager.setText(AnnotatedString(effect.text))
                    onShowSnackbar(effect.snackbarMessageBn, false)
                }

                is UnitConverterEffect.ShareText -> {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, effect.text)
                    }
                    val chooser = Intent.createChooser(shareIntent, effect.chooserTitleBn)
                    runCatching {
                        context.startActivity(chooser)
                    }.onFailure {
                        onShowSnackbar("শেয়ার অ্যাপ খোলা যায়নি", true)
                    }
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        TopBar(
            title = "একক রূপান্তর",
            onNavigateBack = onNavigateBack,
            actions = {
                Button(
                    text = "রিসেট",
                    onClick = viewModel::onResetCurrentMode,
                    variant = ButtonVariant.Ghost,
                    size = ButtonSize.Xs,
                    leadingIcon = MmpIcons.RotateCcw,
                )
            },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = MmpSpacing.md, vertical = MmpSpacing.md),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                ConverterMode.entries.forEach { mode ->
                    CompactPillChip(
                        label = mode.shortPillLabelBn(),
                        selected = uiState.mode == mode,
                        accentColor = modeAccentColor(mode),
                        onClick = { viewModel.onModeSelected(mode) },
                    )
                }
            }

            when (uiState.mode) {
                ConverterMode.ALL_IN_ONE -> UnitAllInOneSection(
                    amount = uiState.allInOneAmount,
                    selectedUnit = uiState.allInOneUnit,
                    results = uiState.allInOneResults,
                    onAmountChange = viewModel::onAllInOneAmountChange,
                    onUnitChange = viewModel::onAllInOneUnitChange,
                    onSelectPreset = viewModel::onSelectQuickPreset,
                    onCopySingleResult = viewModel::onCopySingleResult,
                    onCopyAllInOneReport = viewModel::onCopyAllInOneReport,
                    onShareAllInOneReport = viewModel::onShareAllInOneReport,
                )

                ConverterMode.PAIR -> UnitPairConverterSection(
                    category = uiState.pairCategory,
                    amount = uiState.pairAmount,
                    fromAreaUnit = uiState.fromAreaUnit,
                    toAreaUnit = uiState.toAreaUnit,
                    fromLengthUnit = uiState.fromLengthUnit,
                    toLengthUnit = uiState.toLengthUnit,
                    pairResult = uiState.pairResult,
                    pairSteps = uiState.pairSteps,
                    onCategoryChange = viewModel::onPairCategoryChange,
                    onAmountChange = viewModel::onPairAmountChange,
                    onFromAreaUnitChange = viewModel::onFromAreaUnitChange,
                    onToAreaUnitChange = viewModel::onToAreaUnitChange,
                    onFromLengthUnitChange = viewModel::onFromLengthUnitChange,
                    onToLengthUnitChange = viewModel::onToLengthUnitChange,
                    onSwapUnits = viewModel::onSwapPairUnits,
                    onCopyPairResult = viewModel::onCopyPairResult,
                    onSharePairReport = viewModel::onSharePairReport,
                )

                ConverterMode.KHATIAN -> UnitKhatianShareSection(
                    input = uiState.khatianInput,
                    result = uiState.khatianResult,
                    onTotalLandChange = viewModel::onKhatianTotalLandChange,
                    onUnitChange = viewModel::onKhatianUnitChange,
                    onShareFieldChange = viewModel::onKhatianShareFieldChange,
                    onCopyKhatianReport = viewModel::onCopyKhatianReport,
                    onShareKhatianReport = viewModel::onShareKhatianReport,
                )

                ConverterMode.SURVEYOR -> UnitSurveyorChainSection(
                    input = uiState.surveyorInput,
                    result = uiState.surveyorResult,
                    onUnitTypeChange = viewModel::onSurveyorUnitTypeChange,
                    onLengthChange = viewModel::onSurveyorLengthChange,
                    onWidthChange = viewModel::onSurveyorWidthChange,
                    onCopySurveyorReport = viewModel::onCopySurveyorReport,
                    onShareSurveyorReport = viewModel::onShareSurveyorReport,
                )
            }

            UnitCheatsheetSection()
        }
    }
}
