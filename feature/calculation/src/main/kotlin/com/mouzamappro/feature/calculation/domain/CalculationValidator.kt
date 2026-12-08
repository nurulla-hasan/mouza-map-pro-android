package com.mouzamappro.feature.calculation.domain

/** Pure-Kotlin validation rules for calculations and sharing with 100% Bengali error messages. */
object CalculationValidator {

    const val MAX_NAME_LENGTH = 200
    const val MAX_MAP_NAME_LENGTH = 200
    const val MIN_PLOTS = 1
    const val MAX_PLOTS = 500
    const val MAX_PLOT_NUMBER_LENGTH = 100
    const val MIN_PLOT_POINTS = 3
    const val MAX_PLOT_POINTS = 2000
    const val MIN_SHARE_QUERY_LENGTH = 2
    const val MAX_SHARE_QUERY_LENGTH = 120

    const val ERROR_NAME_BLANK = "হিসাবের নাম লিখুন"
    const val ERROR_NAME_TOO_LONG = "হিসাবের নাম ২০০ অক্ষরের মধ্যে রাখুন"
    const val ERROR_MAP_NAME_TOO_LONG = "ম্যাপের নাম ২০০ অক্ষরের মধ্যে রাখুন"
    const val ERROR_PLOTS_EMPTY = "কমপক্ষে একটি দাগ যোগ করুন"
    const val ERROR_PLOTS_TOO_MANY = "একটি হিসাবে সর্বোচ্চ ৫০০টি দাগ যোগ করা যাবে"
    const val ERROR_PLOT_NUMBER_BLANK = "দাগ নম্বর লিখুন"
    const val ERROR_PLOT_NUMBER_TOO_LONG = "দাগ নম্বর ১০০ অক্ষরের মধ্যে রাখুন"
    const val ERROR_PLOT_POINTS_TOO_FEW = "প্রতিটি দাগে কমপক্ষে ৩টি বিন্দু থাকতে হবে"
    const val ERROR_PLOT_POINTS_TOO_MANY = "একটি দাগে সর্বোচ্চ ২০০০টি বিন্দু থাকতে পারবে"
    const val ERROR_SHARE_QUERY_TOO_SHORT = "খুঁজতে অন্তত ২টি অক্ষর লিখুন"
    const val ERROR_SHARE_QUERY_TOO_LONG = "খোঁজার লেখা ১২০ অক্ষরের মধ্যে রাখুন"

    data class ValidationResult(
        val isValid: Boolean,
        val fieldErrors: Map<String, String> = emptyMap(),
        val message: String? = null,
    )

    fun validateMetadata(name: String, mapName: String?): ValidationResult {
        val errors = linkedMapOf<String, String>()
        val trimmedName = name.trim()
        when {
            trimmedName.isEmpty() -> errors["name"] = ERROR_NAME_BLANK
            trimmedName.length > MAX_NAME_LENGTH -> errors["name"] = ERROR_NAME_TOO_LONG
        }

        val trimmedMapName = mapName?.trim()
        if (!trimmedMapName.isNullOrEmpty() && trimmedMapName.length > MAX_MAP_NAME_LENGTH) {
            errors["mapName"] = ERROR_MAP_NAME_TOO_LONG
        }

        return buildResult(errors)
    }

    fun validateCreateInput(input: CreateCalculationInput): ValidationResult {
        val errors = linkedMapOf<String, String>()
        val metadataCheck = validateMetadata(input.name, input.mapName)
        errors.putAll(metadataCheck.fieldErrors)

        when {
            input.plots.size < MIN_PLOTS -> errors["plots"] = ERROR_PLOTS_EMPTY
            input.plots.size > MAX_PLOTS -> errors["plots"] = ERROR_PLOTS_TOO_MANY
        }

        input.plots.forEachIndexed { index, plot ->
            val trimmedNumber = plot.plotNumber.trim()
            when {
                trimmedNumber.isEmpty() -> errors["plots[$index].plotNumber"] = ERROR_PLOT_NUMBER_BLANK
                trimmedNumber.length > MAX_PLOT_NUMBER_LENGTH -> {
                    errors["plots[$index].plotNumber"] = ERROR_PLOT_NUMBER_TOO_LONG
                }
            }

            when {
                plot.points.size < MIN_PLOT_POINTS -> {
                    errors["plots[$index].points"] = ERROR_PLOT_POINTS_TOO_FEW
                }

                plot.points.size > MAX_PLOT_POINTS -> {
                    errors["plots[$index].points"] = ERROR_PLOT_POINTS_TOO_MANY
                }
            }
        }

        return buildResult(errors)
    }

    fun validateShareSearch(query: String): ValidationResult {
        val trimmed = query.trim()
        val error = when {
            trimmed.length < MIN_SHARE_QUERY_LENGTH -> ERROR_SHARE_QUERY_TOO_SHORT
            trimmed.length > MAX_SHARE_QUERY_LENGTH -> ERROR_SHARE_QUERY_TOO_LONG
            else -> null
        }
        return if (error == null) {
            ValidationResult(isValid = true)
        } else {
            ValidationResult(
                isValid = false,
                fieldErrors = mapOf("searchTerm" to error),
                message = error,
            )
        }
    }

    private fun buildResult(errors: Map<String, String>): ValidationResult =
        if (errors.isEmpty()) {
            ValidationResult(isValid = true)
        } else {
            ValidationResult(
                isValid = false,
                fieldErrors = errors,
                message = errors.values.first(),
            )
        }
}
