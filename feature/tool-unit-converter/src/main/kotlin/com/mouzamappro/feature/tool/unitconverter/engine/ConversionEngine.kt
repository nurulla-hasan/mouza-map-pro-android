package com.mouzamappro.feature.tool.unitconverter.engine

/**
 * Pure-Kotlin conversion engine for Bangladesh land area and length units.
 */
object ConversionEngine {

    /** Converts [amount] from [fromKey] into all 16 supported area units. */
    fun convertAreaToAll(amount: Double, fromKey: AreaUnitKey): List<ConvertedAreaResult> {
        val fromDef = AREA_UNITS[fromKey] ?: AREA_UNITS.getValue(AreaUnitKey.SHOTOK)
        val validAmount = if (amount.isFinite()) amount else 0.0
        val baseSqFt = validAmount * fromDef.toSqFt

        return AREA_UNIT_LIST.map { targetUnit ->
            val convertedValue = if (targetUnit.toSqFt == 0.0) 0.0 else baseSqFt / targetUnit.toSqFt
            ConvertedAreaResult(
                unit = targetUnit,
                value = convertedValue,
                formattedBn = UnitNumberFormatter.formatBnValue(convertedValue, 4),
                formattedEn = UnitNumberFormatter.formatEnValue(convertedValue, 4),
            )
        }
    }

    /** Converts [amount] directly between two area units. */
    fun convertAreaPair(amount: Double, fromKey: AreaUnitKey, toKey: AreaUnitKey): Double {
        val fromDef = AREA_UNITS[fromKey] ?: AREA_UNITS.getValue(AreaUnitKey.SHOTOK)
        val toDef = AREA_UNITS[toKey] ?: AREA_UNITS.getValue(AreaUnitKey.SQFT)
        val validAmount = if (amount.isFinite()) amount else 0.0
        val baseSqFt = validAmount * fromDef.toSqFt
        return if (toDef.toSqFt == 0.0) 0.0 else baseSqFt / toDef.toSqFt
    }

    /** Converts [amount] directly between two length units. */
    fun convertLengthPair(amount: Double, fromKey: LengthUnitKey, toKey: LengthUnitKey): Double {
        val fromDef = LENGTH_UNITS[fromKey] ?: LENGTH_UNITS.getValue(LengthUnitKey.FOOT)
        val toDef = LENGTH_UNITS[toKey] ?: LENGTH_UNITS.getValue(LengthUnitKey.METER)
        val validAmount = if (amount.isFinite()) amount else 0.0
        val baseFeet = validAmount * fromDef.toFeet
        return if (toDef.toFeet == 0.0) 0.0 else baseFeet / toDef.toFeet
    }

    /** Converts [amount] from [fromKey] into all 11 supported length units. */
    fun convertLengthToAll(amount: Double, fromKey: LengthUnitKey): List<ConvertedLengthResult> {
        val fromDef = LENGTH_UNITS[fromKey] ?: LENGTH_UNITS.getValue(LengthUnitKey.FOOT)
        val validAmount = if (amount.isFinite()) amount else 0.0
        val baseFeet = validAmount * fromDef.toFeet

        return LENGTH_UNIT_LIST.map { targetUnit ->
            val convertedValue = if (targetUnit.toFeet == 0.0) 0.0 else baseFeet / targetUnit.toFeet
            ConvertedLengthResult(
                unit = targetUnit,
                value = convertedValue,
                formattedBn = UnitNumberFormatter.formatBnValue(convertedValue, 4),
                formattedEn = UnitNumberFormatter.formatEnValue(convertedValue, 4),
            )
        }
    }

    /** Builds the multiplier reference table for an area unit pair across [steps]. */
    fun buildAreaMultiplierTable(
        fromKey: AreaUnitKey,
        toKey: AreaUnitKey,
        steps: List<Int> = PAIR_MULTIPLIER_STEPS,
    ): List<MultiplierStepResult> {
        return steps.map { multiple ->
            val converted = convertAreaPair(multiple.toDouble(), fromKey, toKey)
            MultiplierStepResult(
                multiple = multiple,
                convertedValue = converted,
                formattedBn = UnitNumberFormatter.formatBnValue(converted, 4),
            )
        }
    }

    /** Builds the multiplier reference table for a length unit pair across [steps]. */
    fun buildLengthMultiplierTable(
        fromKey: LengthUnitKey,
        toKey: LengthUnitKey,
        steps: List<Int> = PAIR_MULTIPLIER_STEPS,
    ): List<MultiplierStepResult> {
        return steps.map { multiple ->
            val converted = convertLengthPair(multiple.toDouble(), fromKey, toKey)
            MultiplierStepResult(
                multiple = multiple,
                convertedValue = converted,
                formattedBn = UnitNumberFormatter.formatBnValue(converted, 4),
            )
        }
    }
}
