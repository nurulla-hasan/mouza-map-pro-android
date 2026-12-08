package com.mouzamappro.feature.surveyor.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mouzamappro.core.common.AppError
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.common.toBengaliMessage
import com.mouzamappro.feature.surveyor.domain.PublicSurveyor
import com.mouzamappro.feature.surveyor.domain.ReviewSubmissionInput
import com.mouzamappro.feature.surveyor.domain.SurveyorRepository
import com.mouzamappro.feature.surveyor.domain.SurveyorValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** UI state for the surveyor detail & customer reviews screen. */
data class SurveyorDetailUiState(
    val slug: String = "",
    val surveyor: PublicSurveyor? = null,
    val isLoading: Boolean = false,
    val errorMessageBn: String? = null,
    val isWriteReviewSheetOpen: Boolean = false,
    val reviewRating: Int = 5,
    val reviewServiceName: String = "",
    val reviewComment: String = "",
    val reviewFieldErrors: Map<String, String> = emptyMap(),
    val reviewBannerError: String? = null,
    val isSubmittingReview: Boolean = false,
)

/** One-shot UI effects emitted by [SurveyorDetailViewModel]. */
sealed interface SurveyorDetailEffect {
    data class ShowSnackbar(val messageBn: String, val isError: Boolean = false) : SurveyorDetailEffect
    data object ReviewSubmitted : SurveyorDetailEffect
}

/**
 * ViewModel for viewing a verified surveyor's full profile, service areas, pricing,
 * approved customer reviews, and submitting new reviews.
 */
@HiltViewModel
class SurveyorDetailViewModel @Inject constructor(
    private val repository: SurveyorRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SurveyorDetailUiState())
    val uiState: StateFlow<SurveyorDetailUiState> = _uiState.asStateFlow()

    private val _effects = Channel<SurveyorDetailEffect>(Channel.BUFFERED)
    val effects: Flow<SurveyorDetailEffect> = _effects.receiveAsFlow()

    private var loadJob: Job? = null

    fun loadSurveyor(slug: String, forceRefresh: Boolean = false) {
        val normalizedSlug = slug.trim()
        val current = _uiState.value
        val isNewSlug = current.slug != normalizedSlug
        if (!forceRefresh &&
            !isNewSlug &&
            (current.surveyor != null || current.isLoading)
        ) {
            return
        }

        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    slug = normalizedSlug,
                    surveyor = if (isNewSlug) null else it.surveyor,
                    isLoading = true,
                    errorMessageBn = null,
                    isWriteReviewSheetOpen = if (isNewSlug) false else it.isWriteReviewSheetOpen,
                )
            }
            when (val result = repository.getSurveyorBySlug(normalizedSlug)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            surveyor = result.data,
                            isLoading = false,
                            errorMessageBn = null,
                        )
                    }
                }
                is AppResult.Error -> {
                    val message = (result.error as? AppError.ValidationError)
                        ?.serverMessage
                        ?.takeIf { it.isNotBlank() }
                        ?: result.error.toBengaliMessage()
                    val hasExistingSurveyor = _uiState.value.surveyor != null
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessageBn = message,
                        )
                    }
                    if (hasExistingSurveyor) {
                        _effects.send(
                            SurveyorDetailEffect.ShowSnackbar(
                                messageBn = message,
                                isError = true,
                            ),
                        )
                    }
                }
            }
        }
    }

    fun refresh() {
        val currentSlug = _uiState.value.slug
        if (currentSlug.isNotBlank()) {
            loadSurveyor(currentSlug, forceRefresh = true)
        }
    }

    fun openWriteReviewSheet() {
        _uiState.update {
            it.copy(
                isWriteReviewSheetOpen = true,
                reviewRating = 5,
                reviewServiceName = "",
                reviewComment = "",
                reviewFieldErrors = emptyMap(),
                reviewBannerError = null,
            )
        }
    }

    fun dismissWriteReviewSheet() {
        if (_uiState.value.isSubmittingReview) return
        _uiState.update {
            it.copy(
                isWriteReviewSheetOpen = false,
                reviewFieldErrors = emptyMap(),
                reviewBannerError = null,
            )
        }
    }

    fun onReviewRatingChanged(rating: Int) {
        _uiState.update {
            it.copy(
                reviewRating = rating,
                reviewFieldErrors = it.reviewFieldErrors - "rating",
                reviewBannerError = null,
            )
        }
    }

    fun onReviewServiceNameChanged(serviceName: String) {
        _uiState.update {
            it.copy(
                reviewServiceName = serviceName,
                reviewFieldErrors = it.reviewFieldErrors - "serviceName",
                reviewBannerError = null,
            )
        }
    }

    fun onReviewCommentChanged(comment: String) {
        _uiState.update {
            it.copy(
                reviewComment = comment,
                reviewFieldErrors = it.reviewFieldErrors - "comment",
                reviewBannerError = null,
            )
        }
    }

    fun submitReview() {
        val current = _uiState.value
        if (current.isSubmittingReview) return
        val surveyorId = current.surveyor?.id.orEmpty()

        val input = ReviewSubmissionInput(
            surveyorProfileId = surveyorId,
            rating = current.reviewRating,
            comment = current.reviewComment,
            serviceName = current.reviewServiceName.trim().takeIf { it.isNotEmpty() },
        )
        val validationErrors = SurveyorValidator.validateReview(input)
        if (validationErrors.isNotEmpty()) {
            _uiState.update {
                it.copy(
                    reviewFieldErrors = validationErrors,
                    reviewBannerError = validationErrors["surveyorProfileId"],
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmittingReview = true,
                    reviewFieldErrors = emptyMap(),
                    reviewBannerError = null,
                )
            }
            when (val result = repository.submitReview(input)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmittingReview = false,
                            isWriteReviewSheetOpen = false,
                            reviewRating = 5,
                            reviewServiceName = "",
                            reviewComment = "",
                            reviewFieldErrors = emptyMap(),
                            reviewBannerError = null,
                        )
                    }
                    _effects.send(SurveyorDetailEffect.ReviewSubmitted)
                    _effects.send(
                        SurveyorDetailEffect.ShowSnackbar(
                            messageBn = "আপনার রিভিউ সফলভাবে জমা হয়েছে",
                            isError = false,
                        ),
                    )
                    if (current.slug.isNotBlank()) {
                        loadSurveyor(current.slug, forceRefresh = true)
                    }
                }
                is AppResult.Error -> {
                    val fieldErrors = (result.error as? AppError.ValidationError)?.fieldErrors.orEmpty()
                    val bannerMessage = when (val err = result.error) {
                        is AppError.ValidationError ->
                            err.serverMessage?.takeIf { it.isNotBlank() } ?: err.toBengaliMessage()
                        else -> err.toBengaliMessage()
                    }
                    _uiState.update {
                        it.copy(
                            isSubmittingReview = false,
                            reviewFieldErrors = fieldErrors,
                            reviewBannerError = bannerMessage,
                        )
                    }
                    _effects.send(
                        SurveyorDetailEffect.ShowSnackbar(
                            messageBn = bannerMessage,
                            isError = true,
                        ),
                    )
                }
            }
        }
    }
}
