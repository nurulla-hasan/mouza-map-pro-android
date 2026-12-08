package com.mouzamappro.feature.surveyor.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mouzamappro.core.common.AppError
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.common.toBengaliMessage
import com.mouzamappro.feature.surveyor.domain.DistrictOption
import com.mouzamappro.feature.surveyor.domain.ServiceCategory
import com.mouzamappro.feature.surveyor.domain.SurveyorApplication
import com.mouzamappro.feature.surveyor.domain.SurveyorProfileInput
import com.mouzamappro.feature.surveyor.domain.SurveyorRepository
import com.mouzamappro.feature.surveyor.domain.SurveyorServiceArea
import com.mouzamappro.feature.surveyor.domain.SurveyorServicePricingInput
import com.mouzamappro.feature.surveyor.domain.SurveyorValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.roundToLong

enum class SurveyorFormMode {
    APPLY,
    MANAGE,
}

/** UI state shared by `JoinAsSurveyorScreen` (`APPLY`) and `ManageSurveyorProfileScreen` (`MANAGE`). */
data class SurveyorOnboardingUiState(
    val mode: SurveyorFormMode = SurveyorFormMode.APPLY,
    val isLoadingProfile: Boolean = false,
    val loadErrorMessageBn: String? = null,
    val existingApplication: SurveyorApplication? = null,
    val districts: List<DistrictOption> = emptyList(),
    val services: List<ServiceCategory> = emptyList(),
    val isLoadingMetadata: Boolean = false,
    val metadataErrorBn: String? = null,
    val headline: String = "",
    val bio: String = "",
    val experienceYearsText: String = "",
    val serviceAreas: List<SurveyorServiceArea> = emptyList(),
    val selectedServices: Map<String, String> = emptyMap(),
    val certificateUrl: String? = null,
    val certificatePublicId: String? = null,
    val certificateFileName: String? = null,
    val isUploadingCertificate: Boolean = false,
    val isDeletingCertificate: Boolean = false,
    val certificateErrorBn: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val bannerErrorBn: String? = null,
    val isSubmitting: Boolean = false,
    val hasSubmittedSuccessfully: Boolean = false,
)

/** One-shot UI effects emitted by [SurveyorOnboardingViewModel]. */
sealed interface SurveyorOnboardingEffect {
    data class ShowSnackbar(val messageBn: String, val isError: Boolean = false) : SurveyorOnboardingEffect
    data object ApplicationSubmitted : SurveyorOnboardingEffect
    data object ProfileUpdated : SurveyorOnboardingEffect
}

/**
 * Presentation ViewModel backing both surveyor onboarding (`POST /surveyor/profile`) and
 * surveyor self-profile management (`GET /surveyor/profile` & `PATCH /surveyor/profile`).
 */
@HiltViewModel
class SurveyorOnboardingViewModel @Inject constructor(
    private val repository: SurveyorRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SurveyorOnboardingUiState())
    val uiState: StateFlow<SurveyorOnboardingUiState> = _uiState.asStateFlow()

    private val _effects = Channel<SurveyorOnboardingEffect>(Channel.BUFFERED)
    val effects: Flow<SurveyorOnboardingEffect> = _effects.receiveAsFlow()

    private var loadProfileJob: Job? = null
    private var metadataRefreshJob: Job? = null

    init {
        viewModelScope.launch {
            repository.observeDistricts().collect { districts ->
                _uiState.update { it.copy(districts = districts) }
            }
        }
        viewModelScope.launch {
            repository.observeServices().collect { services ->
                _uiState.update { it.copy(services = services) }
            }
        }
        refreshMetadata()
    }

    fun initApplyMode() {
        val current = _uiState.value
        if (current.mode == SurveyorFormMode.APPLY && current.existingApplication == null) {
            return
        }
        _uiState.update {
            SurveyorOnboardingUiState(
                mode = SurveyorFormMode.APPLY,
                districts = it.districts,
                services = it.services,
                isLoadingMetadata = it.isLoadingMetadata,
                metadataErrorBn = it.metadataErrorBn,
            )
        }
    }

    fun loadMyProfile(forceReload: Boolean = false) {
        val current = _uiState.value
        if (!forceReload &&
            current.mode == SurveyorFormMode.MANAGE &&
            (current.existingApplication != null || current.isLoadingProfile)
        ) {
            return
        }

        loadProfileJob?.cancel()
        loadProfileJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    mode = SurveyorFormMode.MANAGE,
                    isLoadingProfile = true,
                    loadErrorMessageBn = null,
                    bannerErrorBn = null,
                )
            }

            when (val result = repository.getMySurveyorProfile()) {
                is AppResult.Success -> {
                    val app = result.data
                    _uiState.update { state ->
                        state.copy(
                            mode = SurveyorFormMode.MANAGE,
                            isLoadingProfile = false,
                            loadErrorMessageBn = null,
                            existingApplication = app,
                            headline = app.headline,
                            bio = app.bio.orEmpty(),
                            experienceYearsText = app.experienceYears.toString(),
                            serviceAreas = app.serviceAreas,
                            selectedServices = app.services.associate { service ->
                                service.serviceId to formatEditablePrice(service.startingPrice)
                            },
                            certificateUrl = app.certificateUrl?.takeIf { it.isNotBlank() },
                            certificatePublicId = null,
                            certificateFileName = extractCertificateFileName(app.certificateUrl),
                            certificateErrorBn = null,
                            fieldErrors = emptyMap(),
                            bannerErrorBn = null,
                        )
                    }
                }

                is AppResult.Error -> {
                    val message = extractErrorMessage(result.error)
                    _uiState.update { state ->
                        state.copy(
                            mode = SurveyorFormMode.MANAGE,
                            isLoadingProfile = false,
                            loadErrorMessageBn = message,
                        )
                    }
                }
            }
        }
    }

    fun refreshMetadata() {
        metadataRefreshJob?.cancel()
        metadataRefreshJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingMetadata = true,
                    metadataErrorBn = null,
                )
            }
            val districtsDeferred = async { repository.refreshDistricts() }
            val servicesDeferred = async { repository.refreshServices() }
            val districtsResult = districtsDeferred.await()
            val servicesResult = servicesDeferred.await()

            val errorMessage = (districtsResult as? AppResult.Error)?.error?.let(::extractErrorMessage)
                ?: (servicesResult as? AppResult.Error)?.error?.let(::extractErrorMessage)

            _uiState.update {
                it.copy(
                    isLoadingMetadata = false,
                    metadataErrorBn = errorMessage,
                )
            }
        }
    }

    fun onHeadlineChanged(headline: String) {
        _uiState.update {
            it.copy(
                headline = headline,
                fieldErrors = it.fieldErrors - "headline",
                bannerErrorBn = null,
            )
        }
    }

    fun onBioChanged(bio: String) {
        _uiState.update {
            it.copy(
                bio = bio,
                fieldErrors = it.fieldErrors - "bio",
                bannerErrorBn = null,
            )
        }
    }

    fun onExperienceYearsChanged(rawYears: String) {
        _uiState.update {
            it.copy(
                experienceYearsText = rawYears,
                fieldErrors = it.fieldErrors - "experienceYears",
                bannerErrorBn = null,
            )
        }
    }

    fun addOrUpdateServiceArea(district: String, upazilas: List<String>) {
        val cleanDistrict = district.trim()
        if (cleanDistrict.isEmpty()) return
        val cleanUpazilas = upazilas.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        val updatedArea = SurveyorServiceArea(
            district = cleanDistrict,
            upazilas = cleanUpazilas,
        )
        _uiState.update { state ->
            val index = state.serviceAreas.indexOfFirst {
                it.district.equals(cleanDistrict, ignoreCase = true)
            }
            val nextAreas = if (index >= 0) {
                state.serviceAreas.toMutableList().apply { set(index, updatedArea) }
            } else {
                state.serviceAreas + updatedArea
            }
            state.copy(
                serviceAreas = nextAreas,
                fieldErrors = state.fieldErrors - "serviceAreas",
                bannerErrorBn = null,
            )
        }
    }

    fun removeServiceArea(district: String) {
        _uiState.update { state ->
            state.copy(
                serviceAreas = state.serviceAreas.filterNot {
                    it.district.equals(district.trim(), ignoreCase = true)
                },
                fieldErrors = state.fieldErrors - "serviceAreas",
                bannerErrorBn = null,
            )
        }
    }

    fun toggleService(
        serviceId: String,
        defaultStartingPrice: String = DEFAULT_STARTING_PRICE,
    ) {
        val cleanId = serviceId.trim()
        if (cleanId.isEmpty()) return
        _uiState.update { state ->
            val nextServices = state.selectedServices.toMutableMap()
            if (nextServices.containsKey(cleanId)) {
                nextServices.remove(cleanId)
            } else {
                nextServices[cleanId] = defaultStartingPrice
            }
            state.copy(
                selectedServices = nextServices,
                fieldErrors = state.fieldErrors - "services",
                bannerErrorBn = null,
            )
        }
    }

    fun onServicePriceChanged(serviceId: String, rawPrice: String) {
        val cleanId = serviceId.trim()
        if (cleanId.isEmpty()) return
        _uiState.update { state ->
            if (!state.selectedServices.containsKey(cleanId)) {
                return@update state
            }
            val nextServices = state.selectedServices.toMutableMap().apply {
                put(cleanId, rawPrice)
            }
            state.copy(
                selectedServices = nextServices,
                fieldErrors = state.fieldErrors - "services",
                bannerErrorBn = null,
            )
        }
    }

    fun uploadCertificate(
        bytes: ByteArray,
        mimeType: String,
        fileName: String,
    ) {
        val current = _uiState.value
        if (current.isUploadingCertificate || current.isDeletingCertificate) return

        if (bytes.isEmpty()) {
            reportCertificateError("অনুগ্রহ করে একটি বৈধ সার্টিফিকেট ফাইল নির্বাচন করুন")
            return
        }

        val normalizedMime = mimeType.trim().lowercase().let {
            if (it == "image/jpg") "image/jpeg" else it
        }
        if (normalizedMime !in ALLOWED_CERTIFICATE_UPLOAD_MIME_TYPES) {
            reportCertificateError("শুধুমাত্র PDF অথবা ছবি (JPG, PNG, WebP) ফাইল গ্রহণযোগ্য।")
            return
        }

        if (bytes.size > MAX_CERTIFICATE_BYTES) {
            reportCertificateError("সার্টিফিকেটের আকার সর্বোচ্চ ৫ মেগাবাইট হতে পারবে।")
            return
        }

        val safeFileName = fileName.trim().ifEmpty {
            if (normalizedMime == "application/pdf") "certificate.pdf" else "certificate.jpg"
        }

        viewModelScope.launch {
            val previousPublicId = _uiState.value.certificatePublicId
            _uiState.update {
                it.copy(
                    isUploadingCertificate = true,
                    certificateErrorBn = null,
                    fieldErrors = it.fieldErrors - "certificateUrl",
                )
            }

            when (val result = repository.uploadCertificateAsset(bytes, normalizedMime, safeFileName)) {
                is AppResult.Success -> {
                    val uploaded = result.data
                    _uiState.update {
                        it.copy(
                            certificateUrl = uploaded.url,
                            certificatePublicId = uploaded.publicId.takeIf { id -> id.isNotBlank() },
                            certificateFileName = safeFileName,
                            isUploadingCertificate = false,
                            certificateErrorBn = null,
                            fieldErrors = it.fieldErrors - "certificateUrl",
                        )
                    }
                    if (!previousPublicId.isNullOrBlank() && previousPublicId != uploaded.publicId) {
                        repository.deleteCertificate(previousPublicId)
                    }
                    _effects.send(
                        SurveyorOnboardingEffect.ShowSnackbar(
                            messageBn = "সার্টিফিকেট সফলভাবে আপলোড হয়েছে",
                            isError = false,
                        ),
                    )
                }

                is AppResult.Error -> {
                    val message = extractErrorMessage(result.error)
                    _uiState.update {
                        it.copy(
                            isUploadingCertificate = false,
                            certificateErrorBn = message,
                        )
                    }
                    _effects.send(
                        SurveyorOnboardingEffect.ShowSnackbar(
                            messageBn = message,
                            isError = true,
                        ),
                    )
                }
            }
        }
    }

    fun onCertificatePreparationError(messageBn: String) {
        reportCertificateError(messageBn)
    }

    fun deleteCertificate() {
        val current = _uiState.value
        if (current.isUploadingCertificate || current.isDeletingCertificate) return
        val publicId = current.certificatePublicId?.trim().takeIf { !it.isNullOrEmpty() }

        viewModelScope.launch {
            if (publicId == null) {
                _uiState.update {
                    it.copy(
                        certificateUrl = null,
                        certificatePublicId = null,
                        certificateFileName = null,
                        certificateErrorBn = null,
                        fieldErrors = it.fieldErrors - "certificateUrl",
                    )
                }
                _effects.send(
                    SurveyorOnboardingEffect.ShowSnackbar(
                        messageBn = "সার্টিফিকেট সরানো হয়েছে",
                        isError = false,
                    ),
                )
                return@launch
            }

            _uiState.update {
                it.copy(
                    isDeletingCertificate = true,
                    certificateErrorBn = null,
                )
            }
            when (val result = repository.deleteCertificate(publicId)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            certificateUrl = null,
                            certificatePublicId = null,
                            certificateFileName = null,
                            isDeletingCertificate = false,
                            certificateErrorBn = null,
                            fieldErrors = it.fieldErrors - "certificateUrl",
                        )
                    }
                    _effects.send(
                        SurveyorOnboardingEffect.ShowSnackbar(
                            messageBn = "সার্টিফিকেট মুছে ফেলা হয়েছে",
                            isError = false,
                        ),
                    )
                }

                is AppResult.Error -> {
                    val message = extractErrorMessage(result.error)
                    _uiState.update {
                        it.copy(
                            isDeletingCertificate = false,
                            certificateErrorBn = message,
                        )
                    }
                    _effects.send(
                        SurveyorOnboardingEffect.ShowSnackbar(
                            messageBn = message,
                            isError = true,
                        ),
                    )
                }
            }
        }
    }

    fun submitApplication() {
        submit(isUpdate = false)
    }

    fun submitProfileUpdate() {
        submit(isUpdate = true)
    }

    private fun submit(isUpdate: Boolean) {
        val current = _uiState.value
        if (current.isLoadingProfile ||
            current.isSubmitting ||
            current.isUploadingCertificate ||
            current.isDeletingCertificate
        ) {
            return
        }

        val parsedExperience = if (current.experienceYearsText.isBlank()) {
            0
        } else {
            SurveyorValidator.parseInt(current.experienceYearsText) ?: -1
        }

        val parsedServices = current.selectedServices.map { (serviceId, rawPrice) ->
            val price = if (rawPrice.isBlank()) {
                -1.0
            } else {
                SurveyorValidator.parseDouble(rawPrice) ?: -1.0
            }
            SurveyorServicePricingInput(
                serviceId = serviceId,
                startingPrice = price,
            )
        }

        val input = SurveyorProfileInput(
            headline = current.headline,
            bio = current.bio.trim().takeIf { it.isNotEmpty() },
            experienceYears = parsedExperience,
            certificateUrl = current.certificateUrl?.trim()?.takeIf { it.isNotEmpty() },
            serviceAreas = current.serviceAreas,
            services = parsedServices,
        )

        val validationErrors = SurveyorValidator.validateProfileInput(
            input = input,
            isUpdate = isUpdate,
        )
        if (validationErrors.isNotEmpty()) {
            _uiState.update {
                it.copy(
                    fieldErrors = validationErrors,
                    bannerErrorBn = validationErrors.values.first(),
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    fieldErrors = emptyMap(),
                    bannerErrorBn = null,
                )
            }

            val result = if (isUpdate) {
                repository.updateMySurveyorProfile(input)
            } else {
                repository.applyAsSurveyor(input)
            }

            when (result) {
                is AppResult.Success -> {
                    val updatedApp = result.data
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            existingApplication = updatedApp,
                            certificateUrl = updatedApp.certificateUrl?.takeIf { url -> url.isNotBlank() }
                                ?: it.certificateUrl,
                            certificatePublicId = null,
                            certificateFileName = extractCertificateFileName(updatedApp.certificateUrl)
                                ?: it.certificateFileName,
                            fieldErrors = emptyMap(),
                            bannerErrorBn = null,
                            hasSubmittedSuccessfully = !isUpdate,
                        )
                    }
                    if (isUpdate) {
                        _effects.send(SurveyorOnboardingEffect.ProfileUpdated)
                        _effects.send(
                            SurveyorOnboardingEffect.ShowSnackbar(
                                messageBn = "সার্ভেয়ার প্রোফাইল সফলভাবে আপডেট হয়েছে",
                                isError = false,
                            ),
                        )
                    } else {
                        _effects.send(SurveyorOnboardingEffect.ApplicationSubmitted)
                        _effects.send(
                            SurveyorOnboardingEffect.ShowSnackbar(
                                messageBn = "সার্ভেয়ার আবেদন সফলভাবে জমা হয়েছে",
                                isError = false,
                            ),
                        )
                    }
                }

                is AppResult.Error -> {
                    val fieldErrors = (result.error as? AppError.ValidationError)?.fieldErrors.orEmpty()
                    val bannerMessage = extractErrorMessage(result.error)
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            fieldErrors = fieldErrors,
                            bannerErrorBn = bannerMessage,
                        )
                    }
                    _effects.send(
                        SurveyorOnboardingEffect.ShowSnackbar(
                            messageBn = bannerMessage,
                            isError = true,
                        ),
                    )
                }
            }
        }
    }

    private fun reportCertificateError(messageBn: String) {
        _uiState.update { it.copy(certificateErrorBn = messageBn) }
        viewModelScope.launch {
            _effects.send(
                SurveyorOnboardingEffect.ShowSnackbar(
                    messageBn = messageBn,
                    isError = true,
                ),
            )
        }
    }

    private fun extractErrorMessage(error: AppError): String = when (error) {
        is AppError.ValidationError ->
            error.serverMessage?.takeIf { it.isNotBlank() } ?: error.toBengaliMessage()
        else -> error.toBengaliMessage()
    }

    private fun formatEditablePrice(price: Double): String {
        val rounded = price.roundToLong()
        return if (price == rounded.toDouble()) {
            rounded.toString()
        } else {
            price.toString()
        }
    }

    private fun extractCertificateFileName(url: String?): String? {
        val clean = url?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val withoutQuery = clean.substringBefore('?')
        val lastSegment = withoutQuery.substringAfterLast('/')
        return lastSegment.takeIf { it.isNotBlank() } ?: "সার্টিফিকেট"
    }

    private companion object {
        const val DEFAULT_STARTING_PRICE = "1000"
        val ALLOWED_CERTIFICATE_UPLOAD_MIME_TYPES = setOf(
            "application/pdf",
            "image/jpeg",
            "image/png",
            "image/webp",
        )
    }
}
