package com.mouzamappro.feature.calculation.domain

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import java.security.MessageDigest

/**
 * Produces the canonical SHA-256 hex digest matching backend
 * `calculation.service.ts::getCalculationPayloadHash`.
 */
object CalculationPayloadHasher {

    private val canonicalJsonFormatter = Json {
        explicitNulls = true
        encodeDefaults = true
        prettyPrint = false
    }

    fun canonicalJson(input: CreateCalculationInput): String {
        val root = buildCanonicalObject(input)
        return canonicalJsonFormatter.encodeToString(JsonObject.serializer(), root)
    }

    fun hash(input: CreateCalculationInput): String {
        val payloadBytes = canonicalJson(input).toByteArray(Charsets.UTF_8)
        val digest = MessageDigest.getInstance("SHA-256").digest(payloadBytes)
        return buildString(digest.size * 2) {
            for (byte in digest) {
                val value = byte.toInt() and 0xFF
                append(HEX_CHARS[value ushr 4])
                append(HEX_CHARS[value and 0x0F])
            }
        }
    }

    private fun buildCanonicalObject(input: CreateCalculationInput): JsonObject = buildJsonObject {
        put("name", JsonPrimitive(input.name))
        put("mapName", input.mapName?.let(::JsonPrimitive) ?: JsonNull)
        put("scaleType", JsonPrimitive(input.scaleType.ifBlank { "link" }))
        put("scalePxPerUnit", input.scalePxPerUnit?.let(::jsNumberPrimitive) ?: JsonNull)
        put("imageWidth", input.imageWidth?.let { JsonPrimitive(it) } ?: JsonNull)
        put("imageHeight", input.imageHeight?.let { JsonPrimitive(it) } ?: JsonNull)
        put("plots", buildCanonicalPlots(input.plots))
    }

    private fun buildCanonicalPlots(plots: List<PlotInput>): JsonArray = buildJsonArray {
        for (plot in plots) {
            add(
                buildJsonObject {
                    put("plotNumber", JsonPrimitive(plot.plotNumber))
                    put(
                        "points",
                        buildJsonArray {
                            for (point in plot.points) {
                                add(
                                    buildJsonObject {
                                        put("x", jsNumberPrimitive(point.x))
                                        put("y", jsNumberPrimitive(point.y))
                                    },
                                )
                            }
                        },
                    )
                    put("areaSqLink", jsNumberPrimitive(plot.areaSqLink))
                    put("areaShotok", jsNumberPrimitive(plot.areaShotok))
                    put("areaKatha", jsNumberPrimitive(plot.areaKatha))
                },
            )
        }
    }

    /** Matches JS `JSON.stringify` number formatting where integral doubles omit `.0`. */
    private fun jsNumberPrimitive(value: Double): JsonPrimitive {
        if (!value.isFinite()) {
            return JsonPrimitive(0)
        }
        val normalized = if (value == 0.0) 0.0 else value
        return if (
            normalized % 1.0 == 0.0 &&
            normalized >= Long.MIN_VALUE.toDouble() &&
            normalized <= Long.MAX_VALUE.toDouble()
        ) {
            JsonPrimitive(normalized.toLong())
        } else {
            JsonPrimitive(normalized)
        }
    }

    private const val HEX_CHARS = "0123456789abcdef"
}
