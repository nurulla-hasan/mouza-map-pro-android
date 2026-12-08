package com.mouzamappro.feature.tool.unitconverter.presentation

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.mouzamappro.feature.tool.unitconverter.engine.AreaUnitKey
import com.mouzamappro.feature.tool.unitconverter.engine.ConverterMode
import com.mouzamappro.feature.tool.unitconverter.engine.LengthUnitKey
import com.mouzamappro.feature.tool.unitconverter.engine.QUICK_PRESETS
import com.mouzamappro.feature.tool.unitconverter.engine.SurveyorChainUnitType
import com.mouzamappro.feature.tool.unitconverter.engine.UnitCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class UnitConverterViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var viewModel: UnitConverterViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = UnitConverterViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialState_hasExpectedDefaultsAcrossAllModes() {
        val state = viewModel.uiState.value
        assertThat(state.mode).isEqualTo(ConverterMode.ALL_IN_ONE)
        assertThat(state.allInOneAmount).isEqualTo(1.0)
        assertThat(state.allInOneUnit).isEqualTo(AreaUnitKey.SHOTOK)
        assertThat(state.allInOneResults).hasSize(16)
        assertThat(state.pairCategory).isEqualTo(UnitCategory.AREA)
        assertThat(state.pairAmount).isEqualTo(1.0)
        assertThat(state.fromAreaUnit).isEqualTo(AreaUnitKey.SHOTOK)
        assertThat(state.toAreaUnit).isEqualTo(AreaUnitKey.SQFT)
        assertThat(state.pairResult).isWithin(0.0001).of(435.6)
        assertThat(state.pairSteps).hasSize(7)
        assertThat(state.khatianInput.anna).isEqualTo(8)
        assertThat(state.khatianResult.ownerLandInShotok).isWithin(0.0001).of(50.0)
        assertThat(state.surveyorInput.unitType).isEqualTo(SurveyorChainUnitType.LINK)
        assertThat(state.surveyorResult.shotok).isWithin(0.0001).of(5.0)
    }

    @Test
    fun modeAndAllInOneUpdates_recomputeAll16Results() {
        viewModel.onModeSelected(ConverterMode.PAIR)
        assertThat(viewModel.uiState.value.mode).isEqualTo(ConverterMode.PAIR)

        viewModel.onModeSelected(ConverterMode.ALL_IN_ONE)
        viewModel.onAllInOneAmountChange(2.0)
        viewModel.onAllInOneUnitChange(AreaUnitKey.KATHA)

        val sqftResult = viewModel.uiState.value.allInOneResults
            .first { it.unit.key == AreaUnitKey.SQFT }
        assertThat(sqftResult.value).isWithin(0.0001).of(1440.0)

        val preset = QUICK_PRESETS.first { it.unit == AreaUnitKey.BIGHA }
        viewModel.onSelectQuickPreset(preset)
        assertThat(viewModel.uiState.value.allInOneAmount).isEqualTo(preset.amount)
        assertThat(viewModel.uiState.value.allInOneUnit).isEqualTo(preset.unit)
    }

    @Test
    fun pairMode_switchesCategoriesAndSwapsUnits() {
        viewModel.onModeSelected(ConverterMode.PAIR)
        viewModel.onPairAmountChange(2.0)
        viewModel.onFromAreaUnitChange(AreaUnitKey.KATHA)
        viewModel.onToAreaUnitChange(AreaUnitKey.SQFT)
        assertThat(viewModel.uiState.value.pairResult).isWithin(0.0001).of(1440.0)

        viewModel.onSwapPairUnits()
        assertThat(viewModel.uiState.value.fromAreaUnit).isEqualTo(AreaUnitKey.SQFT)
        assertThat(viewModel.uiState.value.toAreaUnit).isEqualTo(AreaUnitKey.KATHA)
        assertThat(viewModel.uiState.value.pairResult).isWithin(0.0001).of(2.0 / 720.0)

        viewModel.onPairCategoryChange(UnitCategory.LENGTH)
        viewModel.onFromLengthUnitChange(LengthUnitKey.CHAIN)
        viewModel.onToLengthUnitChange(LengthUnitKey.FOOT)
        assertThat(viewModel.uiState.value.pairResult).isWithin(0.0001).of(132.0)

        viewModel.onSwapPairUnits()
        assertThat(viewModel.uiState.value.fromLengthUnit).isEqualTo(LengthUnitKey.FOOT)
        assertThat(viewModel.uiState.value.toLengthUnit).isEqualTo(LengthUnitKey.CHAIN)
        assertThat(viewModel.uiState.value.pairResult).isWithin(0.0001).of(2.0 / 66.0)
    }

    @Test
    fun khatianMode_clampsShareFieldsWithinTraditionalBounds() {
        viewModel.onModeSelected(ConverterMode.KHATIAN)
        viewModel.onKhatianTotalLandChange(200.0)
        viewModel.onKhatianUnitChange(AreaUnitKey.SHOTOK)

        viewModel.onKhatianShareFieldChange(KhatianShareField.ANNA, 99)
        viewModel.onKhatianShareFieldChange(KhatianShareField.GONDA, 25)
        viewModel.onKhatianShareFieldChange(KhatianShareField.KORA, 9)
        viewModel.onKhatianShareFieldChange(KhatianShareField.KRANTI, 5)
        viewModel.onKhatianShareFieldChange(KhatianShareField.TIL, -3)

        val input = viewModel.uiState.value.khatianInput
        assertThat(input.anna).isEqualTo(16)
        assertThat(input.gonda).isEqualTo(19)
        assertThat(input.kora).isEqualTo(3)
        assertThat(input.kranti).isEqualTo(2)
        assertThat(input.til).isEqualTo(0)
        assertThat(viewModel.uiState.value.khatianResult.ownerLandInShotok).isGreaterThan(200.0)
    }

    @Test
    fun surveyorMode_updatesUnitTypeAndDimensions() {
        viewModel.onModeSelected(ConverterMode.SURVEYOR)
        viewModel.onSurveyorUnitTypeChange(SurveyorChainUnitType.FOOT)
        viewModel.onSurveyorLengthChange(43.56)
        viewModel.onSurveyorWidthChange(20.0)

        val result = viewModel.uiState.value.surveyorResult
        assertThat(result.totalSqFeet).isWithin(0.01).of(871.2)
        assertThat(result.shotok).isWithin(0.001).of(2.0)
    }

    @Test
    fun resetCurrentMode_resetsOnlyActiveModeState() {
        viewModel.onAllInOneAmountChange(12.0)
        viewModel.onModeSelected(ConverterMode.KHATIAN)
        viewModel.onKhatianTotalLandChange(50.0)
        viewModel.onKhatianShareFieldChange(KhatianShareField.ANNA, 4)

        viewModel.onResetCurrentMode()

        val state = viewModel.uiState.value
        assertThat(state.khatianInput.totalLand).isEqualTo(100.0)
        assertThat(state.khatianInput.anna).isEqualTo(8)
        assertThat(state.allInOneAmount).isEqualTo(12.0)
    }

    @Test
    fun copyAndShareActions_emitExpectedEffectsForAllModes() = runTest {
        viewModel.effects.test {
            viewModel.onCopyAllInOneReport()
            assertThat(awaitItem()).isInstanceOf(UnitConverterEffect.CopyToClipboard::class.java)

            viewModel.onShareAllInOneReport()
            assertThat(awaitItem()).isInstanceOf(UnitConverterEffect.ShareText::class.java)

            val firstResult = viewModel.uiState.value.allInOneResults.first()
            viewModel.onCopySingleResult(firstResult)
            val singleCopy = awaitItem() as UnitConverterEffect.CopyToClipboard
            assertThat(singleCopy.text).contains(firstResult.unit.labelBn)

            viewModel.onCopyPairResult()
            assertThat(awaitItem()).isInstanceOf(UnitConverterEffect.CopyToClipboard::class.java)

            viewModel.onSharePairReport()
            assertThat(awaitItem()).isInstanceOf(UnitConverterEffect.ShareText::class.java)

            viewModel.onCopyKhatianReport()
            assertThat(awaitItem()).isInstanceOf(UnitConverterEffect.CopyToClipboard::class.java)

            viewModel.onShareKhatianReport()
            assertThat(awaitItem()).isInstanceOf(UnitConverterEffect.ShareText::class.java)

            viewModel.onCopySurveyorReport()
            assertThat(awaitItem()).isInstanceOf(UnitConverterEffect.CopyToClipboard::class.java)

            viewModel.onShareSurveyorReport()
            assertThat(awaitItem()).isInstanceOf(UnitConverterEffect.ShareText::class.java)

            cancelAndIgnoreRemainingEvents()
        }
    }
}
