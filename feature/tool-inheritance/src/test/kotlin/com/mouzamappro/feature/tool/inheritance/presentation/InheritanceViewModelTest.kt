package com.mouzamappro.feature.tool.inheritance.presentation

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.mouzamappro.feature.tool.inheritance.engine.DeceasedGender
import com.mouzamappro.feature.tool.inheritance.engine.InheritanceConstants
import com.mouzamappro.feature.tool.inheritance.engine.InheritanceLandUnitKey
import com.mouzamappro.feature.tool.inheritance.engine.InheritanceMode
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
class InheritanceViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var viewModel: InheritanceViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = InheritanceViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialState_hasExpectedDefaultsAndFaraezSummary() {
        val state = viewModel.uiState.value
        assertThat(state.mode).isEqualTo(InheritanceMode.FARAEZ)
        assertThat(state.totalLand).isEqualTo(33.0)
        assertThat(state.unit).isEqualTo(InheritanceLandUnitKey.SHOTOK)
        assertThat(state.annaTotalTil).isEqualTo(InheritanceConstants.TOTAL_TIL_IN_16_ANNA)
        assertThat(state.summary.mode).isEqualTo(InheritanceMode.FARAEZ)
        assertThat(state.summary.totalDistributedPercentage).isWithin(0.01).of(100.0)
        assertThat(state.summary.heirs.map { it.id }).containsExactly("wife", "son", "daughter")
    }

    @Test
    fun sharedLandUnitAndPresets_recomputeSummaryAcrossModes() {
        viewModel.onTotalLandChange(-5.0)
        assertThat(viewModel.uiState.value.totalLand).isEqualTo(0.0)

        viewModel.onTotalLandChange(Double.NaN)
        assertThat(viewModel.uiState.value.totalLand).isEqualTo(0.0)

        val bighaPreset = InheritanceConstants.QUICK_LAND_PRESETS
            .first { it.unit == InheritanceLandUnitKey.BIGHA }
        viewModel.onSelectQuickPreset(bighaPreset)

        val state = viewModel.uiState.value
        assertThat(state.totalLand).isEqualTo(1.0)
        assertThat(state.unit).isEqualTo(InheritanceLandUnitKey.BIGHA)
        assertThat(state.summary.totalSqFeet).isWithin(0.01).of(14400.0)

        viewModel.onModeSelected(InheritanceMode.HINDU)
        assertThat(viewModel.uiState.value.summary.mode).isEqualTo(InheritanceMode.HINDU)
        assertThat(viewModel.uiState.value.summary.totalLand).isEqualTo(1.0)
        assertThat(viewModel.uiState.value.summary.unit).isEqualTo(InheritanceLandUnitKey.BIGHA)
    }

    @Test
    fun faraezGenderToggleAndCounts_enforceBoundsAndSpouseRules() {
        viewModel.onFaraezGenderChange(DeceasedGender.FEMALE)
        var faraez = viewModel.uiState.value.faraezInput
        assertThat(faraez.deceasedGender).isEqualTo(DeceasedGender.FEMALE)
        assertThat(faraez.wivesCount).isEqualTo(0)
        assertThat(faraez.husband).isTrue()

        viewModel.onFaraezGenderChange(DeceasedGender.MALE)
        faraez = viewModel.uiState.value.faraezInput
        assertThat(faraez.deceasedGender).isEqualTo(DeceasedGender.MALE)
        assertThat(faraez.husband).isFalse()
        assertThat(faraez.wivesCount).isEqualTo(1)

        viewModel.onFaraezWivesCountChange(10)
        viewModel.onFaraezSonsCountChange(99)
        viewModel.onFaraezDaughtersCountChange(-2)
        viewModel.onFaraezBrothersCountChange(30)
        viewModel.onFaraezSistersCountChange(-1)
        viewModel.onFaraezFatherChange(true)
        viewModel.onFaraezMotherChange(true)

        faraez = viewModel.uiState.value.faraezInput
        assertThat(faraez.wivesCount).isEqualTo(4)
        assertThat(faraez.sonsCount).isEqualTo(25)
        assertThat(faraez.daughtersCount).isEqualTo(0)
        assertThat(faraez.brothersCount).isEqualTo(20)
        assertThat(faraez.sistersCount).isEqualTo(0)
        assertThat(faraez.father).isTrue()
        assertThat(faraez.mother).isTrue()
    }

    @Test
    fun hinduModeUpdates_clampBoundsAndApply1937Act() {
        viewModel.onModeSelected(InheritanceMode.HINDU)
        viewModel.onHinduWidowsCountChange(9)
        viewModel.onHinduSonsCountChange(30)
        viewModel.onHinduPredeceasedSonsCountChange(15)
        viewModel.onHinduUnmarriedDaughtersCountChange(20)
        viewModel.onHinduMarriedDaughtersWithSonCountChange(-1)
        viewModel.onHinduDaughterSonsCountChange(22)
        viewModel.onHinduFatherChange(true)
        viewModel.onHinduMotherChange(true)
        viewModel.onHinduFullBrothersCountChange(25)

        val state = viewModel.uiState.value
        assertThat(state.hinduInput.widowsCount).isEqualTo(4)
        assertThat(state.hinduInput.sonsCount).isEqualTo(20)
        assertThat(state.hinduInput.predeceasedSonsCount).isEqualTo(10)
        assertThat(state.hinduInput.unmarriedDaughtersCount).isEqualTo(15)
        assertThat(state.hinduInput.marriedDaughtersWithSonCount).isEqualTo(0)
        assertThat(state.hinduInput.daughterSonsCount).isEqualTo(15)
        assertThat(state.hinduInput.father).isTrue()
        assertThat(state.hinduInput.mother).isTrue()
        assertThat(state.hinduInput.fullBrothersCount).isEqualTo(20)
        assertThat(state.summary.isSpecialApplied).isTrue()
        assertThat(state.summary.specialNoteTitleBn).contains("১৯৩৭")
    }

    @Test
    fun annaMode_managesMonotonicIdsClampsFieldsAndPresets() {
        viewModel.onModeSelected(InheritanceMode.ANNA)
        viewModel.onAddAnnaPartner()
        viewModel.onAddAnnaPartner()

        val addedIds = viewModel.uiState.value.annaInput.partners.map { it.id }
        assertThat(addedIds).hasSize(4)
        assertThat(addedIds).containsNoDuplicates()
        assertThat(addedIds[2]).isNotEqualTo(addedIds[3])

        val thirdId = addedIds[2]
        viewModel.onAnnaPartnerNameChange(thirdId, "রহিম")
        viewModel.onAnnaPartnerPartChange(thirdId, AnnaSharePartField.ANNA, 20)
        viewModel.onAnnaPartnerPartChange(thirdId, AnnaSharePartField.GONDA, 25)
        viewModel.onAnnaPartnerPartChange(thirdId, AnnaSharePartField.KORA, 8)
        viewModel.onAnnaPartnerPartChange(thirdId, AnnaSharePartField.KRANTI, 5)
        viewModel.onAnnaPartnerPartChange(thirdId, AnnaSharePartField.TIL, -4)

        val edited = viewModel.uiState.value.annaInput.partners.first { it.id == thirdId }
        assertThat(edited.name).isEqualTo("রহিম")
        assertThat(edited.anna).isEqualTo(16)
        assertThat(edited.gonda).isEqualTo(19)
        assertThat(edited.kora).isEqualTo(3)
        assertThat(edited.kranti).isEqualTo(2)
        assertThat(edited.til).isEqualTo(0)
        assertThat(viewModel.uiState.value.summary.isSpecialWarning).isTrue()

        viewModel.onSetAnnaEqualPreset(4)
        assertThat(viewModel.uiState.value.annaInput.partners).hasSize(4)
        assertThat(viewModel.uiState.value.annaInput.partners.all { it.anna == 4 }).isTrue()
        assertThat(viewModel.uiState.value.annaTotalTil).isEqualTo(InheritanceConstants.TOTAL_TIL_IN_16_ANNA)

        // Guarded remove stops at size == 1
        repeat(5) {
            val firstId = viewModel.uiState.value.annaInput.partners.first().id
            viewModel.onRemoveAnnaPartner(firstId)
        }
        assertThat(viewModel.uiState.value.annaInput.partners).hasSize(1)
    }

    @Test
    fun customMode_managesMonotonicIdsRatiosAndPresets() {
        viewModel.onModeSelected(InheritanceMode.CUSTOM)
        viewModel.onAddCustomPartner()
        viewModel.onAddCustomPartner()

        val ids = viewModel.uiState.value.customInput.partners.map { it.id }
        assertThat(ids).hasSize(5)
        assertThat(ids).containsNoDuplicates()

        viewModel.onCustomPartnerNameChange(ids[0], "করিম")
        viewModel.onCustomPartnerRatioChange(ids[0], -10.0)
        assertThat(viewModel.uiState.value.customInput.partners[0].ratio).isEqualTo(0.0)

        viewModel.onSetCustomEqualPreset(3)
        val presetPartners = viewModel.uiState.value.customInput.partners
        assertThat(presetPartners).hasSize(3)
        assertThat(presetPartners.all { it.ratio == 1.0 }).isTrue()

        repeat(5) {
            val firstId = viewModel.uiState.value.customInput.partners.first().id
            viewModel.onRemoveCustomPartner(firstId)
        }
        assertThat(viewModel.uiState.value.customInput.partners).hasSize(1)
    }

    @Test
    fun resetCurrentMode_resetsOnlyActiveModeAndRestoresSharedLandDefaults() {
        viewModel.onFaraezSonsCountChange(7)
        viewModel.onModeSelected(InheritanceMode.ANNA)
        viewModel.onTotalLandChange(100.0)
        viewModel.onUnitChange(InheritanceLandUnitKey.ACRE)
        viewModel.onAddAnnaPartner()

        viewModel.onResetCurrentMode()

        val state = viewModel.uiState.value
        assertThat(state.totalLand).isEqualTo(33.0)
        assertThat(state.unit).isEqualTo(InheritanceLandUnitKey.SHOTOK)
        assertThat(state.annaInput.partners).hasSize(2)
        assertThat(state.faraezInput.sonsCount).isEqualTo(7)
    }

    @Test
    fun copyAndShareReport_emitFormattedBengaliEffects() = runTest {
        viewModel.onModeSelected(InheritanceMode.HINDU)
        viewModel.onTotalLandChange(50.0)

        viewModel.effects.test {
            viewModel.onCopyReport()
            val copyEffect = awaitItem() as InheritanceEffect.CopyToClipboard
            assertThat(copyEffect.text).contains("হিন্দু উত্তরাধিকার আইন")
            assertThat(copyEffect.text).contains("৫০.০০")

            viewModel.onShareReport()
            val shareEffect = awaitItem() as InheritanceEffect.ShareText
            assertThat(shareEffect.text).contains("মৌজা ম্যাপ প্রো")
            assertThat(shareEffect.chooserTitleBn).isNotEmpty()

            cancelAndIgnoreRemainingEvents()
        }
    }
}
