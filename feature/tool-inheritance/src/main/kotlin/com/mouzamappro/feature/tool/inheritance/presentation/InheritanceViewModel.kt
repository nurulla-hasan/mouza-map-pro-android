package com.mouzamappro.feature.tool.inheritance.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mouzamappro.feature.tool.inheritance.engine.AnnaInput
import com.mouzamappro.feature.tool.inheritance.engine.AnnaPartner
import com.mouzamappro.feature.tool.inheritance.engine.AnnaShareCalculator
import com.mouzamappro.feature.tool.inheritance.engine.CalculationSummary
import com.mouzamappro.feature.tool.inheritance.engine.CustomInput
import com.mouzamappro.feature.tool.inheritance.engine.CustomPartner
import com.mouzamappro.feature.tool.inheritance.engine.CustomShareCalculator
import com.mouzamappro.feature.tool.inheritance.engine.DeceasedGender
import com.mouzamappro.feature.tool.inheritance.engine.FaraezCalculator
import com.mouzamappro.feature.tool.inheritance.engine.FaraezInput
import com.mouzamappro.feature.tool.inheritance.engine.HinduInheritanceCalculator
import com.mouzamappro.feature.tool.inheritance.engine.HinduInput
import com.mouzamappro.feature.tool.inheritance.engine.InheritanceConstants
import com.mouzamappro.feature.tool.inheritance.engine.InheritanceLandUnitKey
import com.mouzamappro.feature.tool.inheritance.engine.InheritanceMode
import com.mouzamappro.feature.tool.inheritance.engine.InheritanceNumberFormatter
import com.mouzamappro.feature.tool.inheritance.engine.InheritanceReportFormatter
import com.mouzamappro.feature.tool.inheritance.engine.QuickLandPreset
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

/** Traditional 16-anna Khatian share component fields for partner rows. */
enum class AnnaSharePartField(val labelBn: String, val max: Int) {
    ANNA(labelBn = "আনা (০-১৬)", max = 16),
    GONDA(labelBn = "গণ্ডা (০-১৯)", max = 19),
    KORA(labelBn = "কড়া (০-৩)", max = 3),
    KRANTI(labelBn = "ক্রান্তি (০-২)", max = 2),
    TIL(labelBn = "তিল (০-১৯)", max = 19),
}

/** One-shot UI side effects emitted by [InheritanceViewModel]. */
sealed interface InheritanceEffect {
    data class CopyToClipboard(
        val text: String,
        val snackbarMessageBn: String,
    ) : InheritanceEffect

    data class ShareText(
        val text: String,
        val chooserTitleBn: String,
    ) : InheritanceEffect
}

/** Immutable UI state for the Inheritance & Faraez Calculator screen. */
data class InheritanceUiState(
    val mode: InheritanceMode = InheritanceMode.FARAEZ,
    val totalLand: Double = InheritanceConstants.DEFAULT_TOTAL_LAND,
    val unit: InheritanceLandUnitKey = InheritanceConstants.DEFAULT_UNIT,
    val faraezInput: FaraezInput = InheritanceConstants.INITIAL_FARAEZ,
    val hinduInput: HinduInput = InheritanceConstants.INITIAL_HINDU,
    val annaInput: AnnaInput = InheritanceConstants.INITIAL_ANNA,
    val customInput: CustomInput = InheritanceConstants.INITIAL_CUSTOM,
    val summary: CalculationSummary = FaraezCalculator.calculateFaraez(InheritanceConstants.INITIAL_FARAEZ),
    val annaTotalTil: Int = calculateTotalAnnaTil(InheritanceConstants.INITIAL_ANNA.partners),
)

private fun calculateTotalAnnaTil(partners: List<AnnaPartner>): Int =
    partners.sumOf { partner ->
        AnnaShareCalculator.convertAnnaPartsToTil(
            anna = partner.anna,
            gonda = partner.gonda,
            kora = partner.kora,
            kranti = partner.kranti,
            til = partner.til,
        )
    }

/** ViewModel managing all 4 inheritance calculation modes, partner editing, and report export. */
@HiltViewModel
class InheritanceViewModel @Inject constructor() : ViewModel() {

    private var annaPartnerSeq = 0
    private var customPartnerSeq = 0

    private val _uiState = MutableStateFlow(InheritanceUiState())
    val uiState: StateFlow<InheritanceUiState> = _uiState.asStateFlow()

    private val _effects = Channel<InheritanceEffect>(Channel.BUFFERED)
    val effects: Flow<InheritanceEffect> = _effects.receiveAsFlow()

    fun onModeSelected(mode: InheritanceMode) {
        updateAndRecompute { it.copy(mode = mode) }
    }

    fun onTotalLandChange(totalLand: Double) {
        val safeTotalLand = InheritanceConstants.sanitizeNonNegative(totalLand)
        updateAndRecompute { it.copy(totalLand = safeTotalLand) }
    }

    fun onUnitChange(unit: InheritanceLandUnitKey) {
        updateAndRecompute { it.copy(unit = unit) }
    }

    fun onSelectQuickPreset(preset: QuickLandPreset) {
        val safeTotalLand = InheritanceConstants.sanitizeNonNegative(preset.value)
        updateAndRecompute {
            it.copy(
                totalLand = safeTotalLand,
                unit = preset.unit,
            )
        }
    }

    fun onResetCurrentMode() {
        updateAndRecompute { state ->
            val baseReset = state.copy(
                totalLand = InheritanceConstants.DEFAULT_TOTAL_LAND,
                unit = InheritanceConstants.DEFAULT_UNIT,
            )
            when (state.mode) {
                InheritanceMode.FARAEZ -> baseReset.copy(faraezInput = InheritanceConstants.INITIAL_FARAEZ)
                InheritanceMode.HINDU -> baseReset.copy(hinduInput = InheritanceConstants.INITIAL_HINDU)
                InheritanceMode.ANNA -> baseReset.copy(annaInput = InheritanceConstants.INITIAL_ANNA)
                InheritanceMode.CUSTOM -> baseReset.copy(customInput = InheritanceConstants.INITIAL_CUSTOM)
            }
        }
    }

    // --- Faraez Actions ---

    fun onFaraezGenderChange(gender: DeceasedGender) {
        updateFaraez { current ->
            when (gender) {
                DeceasedGender.MALE -> current.copy(
                    deceasedGender = DeceasedGender.MALE,
                    husband = false,
                    wivesCount = if (current.wivesCount > 0) current.wivesCount else 1,
                )

                DeceasedGender.FEMALE -> current.copy(
                    deceasedGender = DeceasedGender.FEMALE,
                    wivesCount = 0,
                    husband = true,
                )
            }
        }
    }

    fun onFaraezWivesCountChange(count: Int) {
        updateFaraez { it.copy(wivesCount = count.coerceIn(0, 4)) }
    }

    fun onFaraezHusbandChange(alive: Boolean) {
        updateFaraez { it.copy(husband = alive) }
    }

    fun onFaraezFatherChange(alive: Boolean) {
        updateFaraez { it.copy(father = alive) }
    }

    fun onFaraezMotherChange(alive: Boolean) {
        updateFaraez { it.copy(mother = alive) }
    }

    fun onFaraezSonsCountChange(count: Int) {
        updateFaraez { it.copy(sonsCount = count.coerceIn(0, 25)) }
    }

    fun onFaraezDaughtersCountChange(count: Int) {
        updateFaraez { it.copy(daughtersCount = count.coerceIn(0, 25)) }
    }

    fun onFaraezBrothersCountChange(count: Int) {
        updateFaraez { it.copy(brothersCount = count.coerceIn(0, 20)) }
    }

    fun onFaraezSistersCountChange(count: Int) {
        updateFaraez { it.copy(sistersCount = count.coerceIn(0, 20)) }
    }

    // --- Hindu Actions ---

    fun onHinduWidowsCountChange(count: Int) {
        updateHindu { it.copy(widowsCount = count.coerceIn(0, 4)) }
    }

    fun onHinduSonsCountChange(count: Int) {
        updateHindu { it.copy(sonsCount = count.coerceIn(0, 20)) }
    }

    fun onHinduPredeceasedSonsCountChange(count: Int) {
        updateHindu { it.copy(predeceasedSonsCount = count.coerceIn(0, 10)) }
    }

    fun onHinduUnmarriedDaughtersCountChange(count: Int) {
        updateHindu { it.copy(unmarriedDaughtersCount = count.coerceIn(0, 15)) }
    }

    fun onHinduMarriedDaughtersWithSonCountChange(count: Int) {
        updateHindu { it.copy(marriedDaughtersWithSonCount = count.coerceIn(0, 15)) }
    }

    fun onHinduDaughterSonsCountChange(count: Int) {
        updateHindu { it.copy(daughterSonsCount = count.coerceIn(0, 15)) }
    }

    fun onHinduFatherChange(alive: Boolean) {
        updateHindu { it.copy(father = alive) }
    }

    fun onHinduMotherChange(alive: Boolean) {
        updateHindu { it.copy(mother = alive) }
    }

    fun onHinduFullBrothersCountChange(count: Int) {
        updateHindu { it.copy(fullBrothersCount = count.coerceIn(0, 20)) }
    }

    // --- Anna Actions ---

    fun onAddAnnaPartner() {
        updateAnna { current ->
            val nextIndex = current.partners.size + 1
            val newPartner = AnnaPartner(
                id = "anna-p-added-${++annaPartnerSeq}",
                name = "অংশীদার ${InheritanceNumberFormatter.toBnDigits(nextIndex)}",
            )
            current.copy(partners = current.partners + newPartner)
        }
    }

    fun onRemoveAnnaPartner(partnerId: String) {
        updateAnna { current ->
            if (current.partners.size <= 1) return@updateAnna current
            current.copy(partners = current.partners.filterNot { it.id == partnerId })
        }
    }

    fun onAnnaPartnerNameChange(partnerId: String, name: String) {
        updateAnna { current ->
            current.copy(
                partners = current.partners.map { partner ->
                    if (partner.id == partnerId) partner.copy(name = name) else partner
                },
            )
        }
    }

    fun onAnnaPartnerPartChange(partnerId: String, field: AnnaSharePartField, value: Int) {
        val clamped = value.coerceIn(0, field.max)
        updateAnna { current ->
            current.copy(
                partners = current.partners.map { partner ->
                    if (partner.id != partnerId) {
                        partner
                    } else {
                        when (field) {
                            AnnaSharePartField.ANNA -> partner.copy(anna = clamped)
                            AnnaSharePartField.GONDA -> partner.copy(gonda = clamped)
                            AnnaSharePartField.KORA -> partner.copy(kora = clamped)
                            AnnaSharePartField.KRANTI -> partner.copy(kranti = clamped)
                            AnnaSharePartField.TIL -> partner.copy(til = clamped)
                        }
                    }
                },
            )
        }
    }

    fun onSetAnnaEqualPreset(count: Int) {
        val safeCount = count.coerceAtLeast(1)
        val annaPerPartner = 16 / safeCount
        val presetPartners = List(safeCount) { idx ->
            AnnaPartner(
                id = "p-${idx + 1}",
                name = "অংশীদার ${InheritanceNumberFormatter.toBnDigits(idx + 1)}",
                anna = annaPerPartner,
            )
        }
        updateAnna { current -> current.copy(partners = presetPartners) }
    }

    // --- Custom Actions ---

    fun onAddCustomPartner() {
        updateCustom { current ->
            val nextIndex = current.partners.size + 1
            val newPartner = CustomPartner(
                id = "custom-p-added-${++customPartnerSeq}",
                name = "অংশীদার ${InheritanceNumberFormatter.toBnDigits(nextIndex)}",
                ratio = 1.0,
            )
            current.copy(partners = current.partners + newPartner)
        }
    }

    fun onRemoveCustomPartner(partnerId: String) {
        updateCustom { current ->
            if (current.partners.size <= 1) return@updateCustom current
            current.copy(partners = current.partners.filterNot { it.id == partnerId })
        }
    }

    fun onCustomPartnerNameChange(partnerId: String, name: String) {
        updateCustom { current ->
            current.copy(
                partners = current.partners.map { partner ->
                    if (partner.id == partnerId) partner.copy(name = name) else partner
                },
            )
        }
    }

    fun onCustomPartnerRatioChange(partnerId: String, ratio: Double) {
        val safeRatio = InheritanceConstants.sanitizeNonNegative(ratio)
        updateCustom { current ->
            current.copy(
                partners = current.partners.map { partner ->
                    if (partner.id == partnerId) partner.copy(ratio = safeRatio) else partner
                },
            )
        }
    }

    fun onSetCustomEqualPreset(count: Int) {
        val safeCount = count.coerceAtLeast(1)
        val presetPartners = List(safeCount) { idx ->
            CustomPartner(
                id = "custom-p-${idx + 1}",
                name = "অংশীদার ${InheritanceNumberFormatter.toBnDigits(idx + 1)}",
                ratio = 1.0,
            )
        }
        updateCustom { current -> current.copy(partners = presetPartners) }
    }

    // --- Report Actions ---

    fun onCopyReport() {
        val report = buildReportText(_uiState.value)
        viewModelScope.launch {
            _effects.send(
                InheritanceEffect.CopyToClipboard(
                    text = report,
                    snackbarMessageBn = "উত্তরাধিকার হিসাব বিবরণী কপি হয়েছে",
                ),
            )
        }
    }

    fun onShareReport() {
        val report = buildReportText(_uiState.value)
        viewModelScope.launch {
            _effects.send(
                InheritanceEffect.ShareText(
                    text = report,
                    chooserTitleBn = "উত্তরাধিকার হিসাব বিবরণী শেয়ার করুন",
                ),
            )
        }
    }

    private fun buildReportText(state: InheritanceUiState): String {
        val dateBn = InheritanceNumberFormatter.toBnDigits(
            SimpleDateFormat("dd/MM/yyyy", Locale.US).format(Date()),
        )
        return InheritanceReportFormatter.generateInheritanceReport(
            summary = state.summary,
            dateLabelBn = dateBn,
        )
    }

    private inline fun updateFaraez(crossinline transform: (FaraezInput) -> FaraezInput) {
        updateAndRecompute { state -> state.copy(faraezInput = transform(state.faraezInput)) }
    }

    private inline fun updateHindu(crossinline transform: (HinduInput) -> HinduInput) {
        updateAndRecompute { state -> state.copy(hinduInput = transform(state.hinduInput)) }
    }

    private inline fun updateAnna(crossinline transform: (AnnaInput) -> AnnaInput) {
        updateAndRecompute { state -> state.copy(annaInput = transform(state.annaInput)) }
    }

    private inline fun updateCustom(crossinline transform: (CustomInput) -> CustomInput) {
        updateAndRecompute { state -> state.copy(customInput = transform(state.customInput)) }
    }

    private inline fun updateAndRecompute(crossinline transform: (InheritanceUiState) -> InheritanceUiState) {
        _uiState.update { current ->
            val next = transform(current)
            recomputeState(next)
        }
    }

    private fun recomputeState(state: InheritanceUiState): InheritanceUiState {
        val summary = when (state.mode) {
            InheritanceMode.FARAEZ -> FaraezCalculator.calculateFaraez(
                state.faraezInput.copy(totalLand = state.totalLand, unit = state.unit),
            )

            InheritanceMode.HINDU -> HinduInheritanceCalculator.calculateHinduInheritance(
                state.hinduInput.copy(totalLand = state.totalLand, unit = state.unit),
            )

            InheritanceMode.ANNA -> AnnaShareCalculator.calculateAnnaInheritance(
                state.annaInput.copy(totalLand = state.totalLand, unit = state.unit),
            )

            InheritanceMode.CUSTOM -> CustomShareCalculator.calculateCustomInheritance(
                state.customInput.copy(totalLand = state.totalLand, unit = state.unit),
            )
        }
        return state.copy(
            summary = summary,
            annaTotalTil = calculateTotalAnnaTil(state.annaInput.partners),
        )
    }
}
