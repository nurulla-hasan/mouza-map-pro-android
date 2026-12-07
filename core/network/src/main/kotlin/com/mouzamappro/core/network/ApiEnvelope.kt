package com.mouzamappro.core.network

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.decodeFromJsonElement

/**
 * Standard response envelope matching `new/backend/src/utils/send-response.ts` and
 * `new/backend/src/middlewares/global-error-handler.ts`.
 */
@Serializable
data class ApiEnvelope<T>(
    val success: Boolean = false,
    val statusCode: Int = 200,
    val message: String = "",
    val data: T? = null,
    val meta: PaginationMeta? = null,
    val error: ApiErrorBody? = null,
)

@Serializable
data class PaginationMeta(
    val page: Int = 1,
    val limit: Int = 10,
    val total: Int = 0,
    val totalPages: Int = 0,
)

@Serializable
data class FieldErrorDto(
    val path: String = "",
    val message: String = "",
    val field: String? = null,
) {
    fun resolvedFieldName(): String = field?.takeIf { it.isNotBlank() } ?: path
}

@Serializable
data class ApiErrorBody(
    val code: String? = null,
    val message: String? = null,
    @Serializable(with = FlexibleFieldErrorListSerializer::class)
    val details: List<FieldErrorDto> = emptyList(),
)

/**
 * Tolerates both Zod-style `details` arrays and non-array debug payloads without failing error decoding.
 */
object FlexibleFieldErrorListSerializer : KSerializer<List<FieldErrorDto>> {
    private val delegate = ListSerializer(FieldErrorDto.serializer())
    override val descriptor: SerialDescriptor = delegate.descriptor

    override fun serialize(encoder: Encoder, value: List<FieldErrorDto>) {
        delegate.serialize(encoder, value)
    }

    override fun deserialize(decoder: Decoder): List<FieldErrorDto> {
        val jsonDecoder = decoder as? JsonDecoder ?: return delegate.deserialize(decoder)
        val element = jsonDecoder.decodeJsonElement()
        if (element !is JsonArray) return emptyList()
        return element.mapNotNull { item ->
            runCatching {
                jsonDecoder.json.decodeFromJsonElement<FieldErrorDto>(item)
            }.getOrNull()
        }
    }
}
