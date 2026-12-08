package com.mouzamappro.feature.tool.unitconverter.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mouzamappro.feature.tool.unitconverter.engine.AREA_UNITS
import com.mouzamappro.feature.tool.unitconverter.engine.AreaUnitKey
import com.mouzamappro.feature.tool.unitconverter.engine.ConversionEngine
import com.mouzamappro.feature.tool.unitconverter.engine.ConvertedAreaResult
import com.mouzamappro.feature.tool.unitconverter.engine.ConverterMode
import com.mouzamappro.feature.tool.unitconverter.engine.KhatianShareCalculator
import com.mouzamappro.feature.tool.unitconverter.engine.KhatianShareInput
import com.mouzamappro.feature.tool.unitconverter.engine.KhatianShareResult
import com.mouzamappro.feature.tool.unitconverter.engine.LENGTH_UNITS
import com.mouzamappro.feature.tool.unitconverter.engine.LengthUnitKey
import com.mouzamappro.feature.tool.unitconverter.engine.MultiplierStepResult
import com.mouzamappro.feature.tool.unitconverter.engine.QuickPreset
import com.mouzamappro.feature.tool.unitconverter.engine.SurveyorChainCalculator
import com.mouzamappro.feature.tool.unitconverter.engine.SurveyorChainInput
import com.mouzamappro.feature.tool.unitconverter.engine.SurveyorChainResult
import com.mouzamappro.feature.tool.unitconverter.engine.SurveyorChainUnitType
import com.mouzamappro.feature.tool.unitconverter.engine.UnitCategory
import com.mouzamappro.feature.tool.unitconverter.engine.UnitNumberFormatter
import com.mouzamappro.feature.tool.unitconverter.engine.UnitReportFormatter
import dagger.hilt.android.lifecycle.HiltViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Individual traditional Bengali Khatian share fields. */
enum class KhatianShareField {
    ANNA,
    GONDA,
    KORA,
    KRANTI,
    TIL,
}

/** One-shot UI effects emitted by [UnitConverterViewModel]. */
sealed interface UnitConverterEffect {
    data class CopyToClipboard(
        val text: String,
        val snackbarMessageBn: String,
    ) : UnitConverterEffect

    data class ShareText(
        val text: String,
        val chooserTitleBn: String,
    ) : UnitConverterEffect
}

/** Immutable UI state for the Unit Converter feature screen. */
data class UnitConverterUiState(
    val mode: ConverterMode = ConverterMode.ALL_IN_ONE,
    val allInOneAmount: Double = 1.0,
    val allInOneUnit: AreaUnitKey = AreaUnitKey.SHOTOK,
    val allInOneResults: List<ConvertedAreaResult> = ConversionEngine.convertAreaToAll(1.0, AreaUnitKey.SHOTOK),
    val pairCategory: UnitCategory = UnitCategory.AREA,
    val pairAmount: Double = 1.0,
    val fromAreaUnit: AreaUnitKey = AreaUnitKey.SHOTOK,
    val toAreaUnit: AreaUnitKey = AreaUnitKey.SQFT,
    val fromLengthUnit: LengthUnitKey = LengthUnitKey.CHAIN,
    val toLengthUnit: LengthUnitKey = LengthUnitKey.FOOT,
    val pairResult: Double = ConversionEngine.convertAreaPair(1.0, AreaUnitKey.SHOTOK, AreaUnitKey.SQFT),
    val pairSteps: List<MultiplierStepResult> = ConversionEngine.buildAreaMultiplierTable(
        AreaUnitKey.SHOTOK,
        AreaUnitKey.SQFT,
    ),
    val khatianInput: KhatianShareInput = KhatianShareInput(),
    val khatianResult: KhatianShareResult = KhatianShareCalculator.calculateKhatianShareToLand(KhatianShareInput()),
    val surveyorInput: SurveyorChainInput = SurveyorChainInput(),
    val surveyorResult: SurveyorChainResult = SurveyorChainCalculator.calculateSurveyorChainArea(SurveyorChainInput()),
)

@HiltViewModel
class UnitConverterViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(UnitConverterUiState())
    val uiState: StateFlow<UnitConverterUiState> = _uiState.asStateFlow()

    private val _effects = Channel<UnitConverterEffect>(Channel.BUFFERED)
    val effects: Flow<UnitConverterEffect> = _effects.receiveAsFlow()

    fun onModeSelected(mode: ConverterMode) {
        _uiState.update { it.copy(mode = mode) }
    }

    fun onAllInOneAmountChange(amount: Double) {
        val safeAmount = sanitizeNonNegative(amount)
        _uiState.update { state ->
            state.copy(
                allInOneAmount = safeAmount,
                allInOneResults = ConversionEngine.convertAreaToAll(safeAmount, state.allInOneUnit),
            )
        }
    }

    fun onAllInOneUnitChange(unit: AreaUnitKey) {
        _uiState.update { state ->
            state.copy(
                allInOneUnit = unit,
                allInOneResults = ConversionEngine.convertAreaToAll(state.allInOneAmount, unit),
            )
        }
    }

    fun onSelectQuickPreset(preset: QuickPreset) {
        val safeAmount = sanitizeNonNegative(preset.amount)
        _uiState.update { state ->
            state.copy(
                allInOneAmount = safeAmount,
                allInOneUnit = preset.unit,
                allInOneResults = ConversionEngine.convertAreaToAll(safeAmount, preset.unit),
            )
        }
    }

    fun onPairCategoryChange(category: UnitCategory) {
        _uiState.update { state ->
            recomputePairState(state.copy(pairCategory = category))
        }
    }

    fun onPairAmountChange(amount: Double) {
        val safeAmount = sanitizeNonNegative(amount)
        _uiState.update { state ->
            recomputePairState(state.copy(pairAmount = safeAmount))
        }
    }

    fun onFromAreaUnitChange(unit: AreaUnitKey) {
        _uiState.update { state ->
            recomputePairState(state.copy(fromAreaUnit = unit))
        }
    }

    fun onToAreaUnitChange(unit: AreaUnitKey) {
        _uiState.update { state ->
            recomputePairState(state.copy(toAreaUnit = unit))
        }
    }

    fun onFromLengthUnitChange(unit: LengthUnitKey) {
        _uiState.update { state ->
            recomputePairState(state.copy(fromLengthUnit = unit))
        }
    }

    fun onToLengthUnitChange(unit: LengthUnitKey) {
        _uiState.update { state ->
            recomputePairState(state.copy(toLengthUnit = unit))
        }
    }

    fun onSwapPairUnits() {
        _uiState.update { state ->
            val updated = when (state.pairCategory) {
                UnitCategory.AREA -> state.copy(
                    fromAreaUnit = state.toAreaUnit,
                    toAreaUnit = state.fromAreaUnit,
                )

                UnitCategory.LENGTH -> state.copy(
                    fromLengthUnit = state.toLengthUnit,
                    toLengthUnit = state.fromLengthUnit,
                )
            }
            recomputePairState(updated)
        }
    }

    fun onKhatianTotalLandChange(totalLand: Double) {
        val safeTotalLand = sanitizeNonNegative(totalLand)
        _uiState.update { state ->
            val nextInput = state.khatianInput.copy(totalLand = safeTotalLand)
            state.copy(
                khatianInput = nextInput,
                khatianResult = KhatianShareCalculator.calculateKhatianShareToLand(nextInput),
            )
        }
    }

    fun onKhatianUnitChange(unit: AreaUnitKey) {
        _uiState.update { state ->
            val nextInput = state.khatianInput.copy(unit = unit)
            state.copy(
                khatianInput = nextInput,
                khatianResult = KhatianShareCalculator.calculateKhatianShareToLand(nextInput),
            )
        }
    }

    fun onKhatianShareFieldChange(field: KhatianShareField, value: Int) {
        _uiState.update { state ->
            val current = state.khatianInput
            val nextInput = when (field) {
                KhatianShareField.ANNA -> current.copy(anna = value.coerceIn(0, 16))
                KhatianShareField.GONDA -> current.copy(gonda = value.coerceIn(0, 19))
                KhatianShareField.KORA -> current.copy(kora = value.coerceIn(0, 3))
                KhatianShareField.KRANTI -> current.copy(kranti = value.coerceIn(0, 2))
                KhatianShareField.TIL -> current.copy(til = value.coerceIn(0, 19))
            }
            state.copy(
                khatianInput = nextInput,
                khatianResult = KhatianShareCalculator.calculateKhatianShareToLand(nextInput),
            )
        }
    }

    fun onSurveyorUnitTypeChange(unitType: SurveyorChainUnitType) {
        _uiState.update { state ->
            val nextInput = state.surveyorInput.copy(unitType = unitType)
            state.copy(
                surveyorInput = nextInput,
                surveyorResult = SurveyorChainCalculator.calculateSurveyorChainArea(nextInput),
            )
        }
    }

    fun onSurveyorLengthChange(length: Double) {
        val safeLength = sanitizeNonNegative(length)
        _uiState.update { state ->
            val nextInput = state.surveyorInput.copy(length = safeLength)
            state.copy(
                surveyorInput = nextInput,
                surveyorResult = SurveyorChainCalculator.calculateSurveyorChainArea(nextInput),
            )
        }
    }

    fun onSurveyorWidthChange(width: Double) {
        val safeWidth = sanitizeNonNegative(width)
        _uiState.update { state ->
            val nextInput = state.surveyorInput.copy(width = safeWidth)
            state.copy(
                surveyorInput = nextInput,
                surveyorResult = SurveyorChainCalculator.calculateSurveyorChainArea(nextInput),
            )
        }
    }

    fun onResetCurrentMode() {
        _uiState.update { state ->
            when (state.mode) {
                ConverterMode.ALL_IN_ONE -> state.copy(
                    allInOneAmount = 1.0,
                    allInOneUnit = AreaUnitKey.SHOTOK,
                    allInOneResults = ConversionEngine.convertAreaToAll(1.0, AreaUnitKey.SHOTOK),
                )

                ConverterMode.PAIR -> recomputePairState(
                    state.copy(
                        pairCategory = UnitCategory.AREA,
                        pairAmount = 1.0,
                        fromAreaUnit = AreaUnitKey.SHOTOK,
                        toAreaUnit = AreaUnitKey.SQFT,
                        fromLengthUnit = LengthUnitKey.CHAIN,
                        toLengthUnit = LengthUnitKey.FOOT,
                    ),
                )

                ConverterMode.KHATIAN -> {
                    val defaultKhatian = KhatianShareInput()
                    state.copy(
                        khatianInput = defaultKhatian,
                        khatianResult = KhatianShareCalculator.calculateKhatianShareToLand(defaultKhatian),
                    )
                }

                ConverterMode.SURVEYOR -> {
                    val defaultSurveyor = SurveyorChainInput()
                    state.copy(
                        surveyorInput = defaultSurveyor,
                        surveyorResult = SurveyorChainCalculator.calculateSurveyorChainArea(defaultSurveyor),
                    )
                }
            }
        }
    }

    fun onCopyAllInOneReport() {
        emitCopy(
            text = buildAllInOneReportText(_uiState.value),
            snackbarMessageBn = "সকল এককের রূপান্তর বিবরণী কপি হয়েছে",
        )
    }

    fun onShareAllInOneReport() {
        emitShare(
            text = buildAllInOneReportText(_uiState.value),
            chooserTitleBn = "একক রূপান্তর বিবরণী শেয়ার করুন",
        )
    }

    fun onCopySingleResult(result: ConvertedAreaResult) {
        emitCopy(
            text = "${result.formattedBn} ${result.unit.labelBn}",
            snackbarMessageBn = "${result.unit.labelBn} এর মান কপি হয়েছে",
        )
    }

    fun onCopyPairResult() {
        emitCopy(
            text = buildPairReportText(_uiState.value),
            snackbarMessageBn = "ডুয়াল রূপান্তর বিবরণী কপি হয়েছে",
        )
    }

    fun onSharePairReport() {
        emitShare(
            text = buildPairReportText(_uiState.value),
            chooserTitleBn = "ডুয়াল রূপান্তর বিবরণী শেয়ার করুন",
        )
    }

    fun onCopyKhatianReport() {
        emitCopy(
            text = buildKhatianReportText(_uiState.value),
            snackbarMessageBn = "খতিয়ান হিস্যা বিবরণী কপি হয়েছে",
        )
    }

    fun onShareKhatianReport() {
        emitShare(
            text = buildKhatianReportText(_uiState.value),
            chooserTitleBn = "খতিয়ান হিস্যা বিবরণী শেয়ার করুন",
        )
    }

    fun onCopySurveyorReport() {
        emitCopy(
            text = buildSurveyorReportText(_uiState.value),
            snackbarMessageBn = "সার্ভেয়ার চেইন বিবরণী কপি হয়েছে",
        )
    }

    fun onShareSurveyorReport() {
        emitShare(
            text = buildSurveyorReportText(_uiState.value),
            chooserTitleBn = "সার্ভেয়ার চেইন বিবরণী শেয়ার করুন",
        )
    }

    private fun recomputePairState(state: UnitConverterUiState): UnitConverterUiState {
        return when (state.pairCategory) {
            UnitCategory.AREA -> state.copy(
                pairResult = ConversionEngine.convertAreaPair(
                    amount = state.pairAmount,
                    fromKey = state.fromAreaUnit,
                    toKey = state.toAreaUnit,
                ),
                pairSteps = ConversionEngine.buildAreaMultiplierTable(
                    fromKey = state.fromAreaUnit,
                    toKey = state.toAreaUnit,
                ),
            )

            UnitCategory.LENGTH -> state.copy(
                pairResult = ConversionEngine.convertLengthPair(
                    amount = state.pairAmount,
                    fromKey = state.fromLengthUnit,
                    toKey = state.toLengthUnit,
                ),
                pairSteps = ConversionEngine.buildLengthMultiplierTable(
                    fromKey = state.fromLengthUnit,
                    toKey = state.toLengthUnit,
                ),
            )
        }
    }

    private fun buildAllInOneReportText(state: UnitConverterUiState): String {
        val unitLabelBn = AREA_UNITS[state.allInOneUnit]?.labelBn ?: "শতক (Decimal)"
        val dateBn = UnitNumberFormatter.toBnDigits(
            SimpleDateFormat("dd/MM/yyyy", Locale.US).format(Date()),
        )
        return UnitReportFormatter.generateAllInOneReport(
            inputValue = state.allInOneAmount,
            inputUnitLabelBn = unitLabelBn,
            results = state.allInOneResults,
            dateLabelBn = dateBn,
        )
    }

    private fun buildPairReportText(state: UnitConverterUiState): String {
        val (fromLabelBn, toLabelBn) = when (state.pairCategory) {
            UnitCategory.AREA -> {
                val from = AREA_UNITS[state.fromAreaUnit]?.labelBn ?: "শতক (Decimal)"
                val to = AREA_UNITS[state.toAreaUnit]?.labelBn ?: "বর্গফুট"
                from to to
            }

            UnitCategory.LENGTH -> {
                val from = LENGTH_UNITS[state.fromLengthUnit]?.labelBn ?: "চেইন (শিকল)"
                val to = LENGTH_UNITS[state.toLengthUnit]?.labelBn ?: "ফুট"
                from to to
            }
        }
        return UnitReportFormatter.generatePairReport(
            amount = state.pairAmount,
            fromLabelBn = fromLabelBn,
            result = state.pairResult,
            toLabelBn = toLabelBn,
        )
    }

    private fun buildKhatianReportText(state: UnitConverterUiState): String {
        val unitLabelBn = AREA_UNITS[state.khatianInput.unit]?.labelBn ?: "শতক (Decimal)"
        return UnitReportFormatter.generateKhatianReport(
            input = state.khatianInput,
            unitLabelBn = unitLabelBn,
            result = state.khatianResult,
        )
    }

    private fun buildSurveyorReportText(state: UnitConverterUiState): String {
        return UnitReportFormatter.generateSurveyorChainReport(
            input = state.surveyorInput,
            unitLabelBn = state.surveyorInput.unitType.unitLabelBn,
            result = state.surveyorResult,
        )
    }

    private fun emitCopy(text: String, snackbarMessageBn: String) {
        viewModelScope.launch {
            _effects.send(
                UnitConverterEffect.CopyToClipboard(
                    text = text,
                    snackbarMessageBn = snackbarMessageBn,
                ),
            )
        }
    }

    private fun emitShare(text: String, chooserTitleBn: String) {
        viewModelScope.launch {
            _effects.send(
                UnitConverterEffect.ShareText(
                    text = text,
                    chooserTitleBn = chooserTitleBn,
                ),
            )
        }
    }

    private fun sanitizeNonNegative(value: Double): Double =
        if (value.isFinite()) maxOf(0.0, value) else 0.0
}
