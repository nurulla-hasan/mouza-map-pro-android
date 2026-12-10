package com.mouzamappro.feature.tool.bontok.engine

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull
import java.time.LocalDate
import kotlin.math.roundToInt

/**
 * Pure-Kotlin JSON codec for v2 backups, v1/state-wrapped legacy payload normalization,
 * and cross-platform Bontok export filenames.
 */
object BontokBackupCodec {

    val json: Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

    private val UNSAFE_FILE_CHARS_REGEX = Regex("""[<>:"/\\|?*\u0000-\u001F]""")
    private val WHITESPACE_REGEX = Regex("""\s+""")
    private val MULTI_UNDERSCORE_REGEX = Regex("""_+""")
    private val EDGE_UNDERSCORE_REGEX = Regex("""^_+|_+$""")

    private val RECOGNIZED_PAYLOAD_KEYS = setOf(
        "rows",
        "columns",
        "metadata",
        "printOptions",
        "sharers",
    )

    /** Validates raw backup byte size against the 2 MB import guard. */
    fun validateBackupSize(byteCount: Long): Result<Unit> {
        return if (byteCount > BontokConstants.MAX_BACKUP_BYTES) {
            Result.failure(
                IllegalArgumentException("ব্যাকআপ ফাইলের আকার ২ মেগাবাইটের বেশি হতে পারবে না।"),
            )
        } else {
            Result.success(Unit)
        }
    }

    /** Encodes [snapshot] into a v2 JSON backup string matching web `exportBontokBackup`. */
    fun encodeBackupJson(
        snapshot: BontokSheetSnapshot,
        exportedAtIso: String,
    ): String {
        val envelope = BontokBackupEnvelope(
            version = BontokConstants.BACKUP_VERSION,
            appName = BontokConstants.APP_NAME,
            exportedAt = exportedAtIso,
            metadata = snapshot.metadata,
            columns = snapshot.columns,
            rows = snapshot.rows,
            printOptions = snapshot.printOptions,
            isRestored = snapshot.isRestored,
        )
        return json.encodeToString(envelope)
    }

    /**
     * Parses and normalizes v2, legacy v1, or `state`-wrapped JSON into a schema-safe
     * [BontokSheetSnapshot], enforcing the 2 MB size limit, numeric/string cell normalization,
     * print-option clamping, and fallback columns.
     */
    fun decodeBackupJson(
        rawJson: String,
        fallbackDate: String = "",
        forceRestored: Boolean? = null,
        fallbackColumns: List<BontokColumn> = BontokConstants.DEFAULT_BONTOK_COLUMNS,
    ): Result<BontokSheetSnapshot> {
        val byteSize = rawJson.toByteArray(Charsets.UTF_8).size.toLong()
        validateBackupSize(byteSize).onFailure { return Result.failure(it) }

        val parsedElement: JsonElement = try {
            json.parseToJsonElement(rawJson)
        } catch (err: Throwable) {
            return Result.failure(
                IllegalArgumentException("ফাইলের তথ্য পড়া যায়নি", err),
            )
        }

        val rootObject = parsedElement as? JsonObject
            ?: return Result.failure(
                IllegalArgumentException("ফাইলের কাঠামো সঠিক JSON অবজেক্ট নয়"),
            )

        val unwrapped = (rootObject["state"] as? JsonObject) ?: rootObject
        val hasRecognizedKey = RECOGNIZED_PAYLOAD_KEYS.any { it in unwrapped }
        if (!hasRecognizedKey) {
            return Result.failure(
                IllegalArgumentException("ফাইলে বৈধ বণ্টক শিটের কোনো তথ্য পাওয়া যায়নি"),
            )
        }

        val snapshot = normalizeObject(
            data = unwrapped,
            fallbackDate = fallbackDate,
            fallbackColumns = fallbackColumns.ifEmpty { BontokConstants.DEFAULT_BONTOK_COLUMNS },
            forceRestored = forceRestored,
        )
        return Result.success(snapshot)
    }

    private fun normalizeObject(
        data: JsonObject,
        fallbackDate: String,
        fallbackColumns: List<BontokColumn>,
        forceRestored: Boolean?,
    ): BontokSheetSnapshot {
        val metadata = normalizeMetadata(data["metadata"] as? JsonObject, fallbackDate)
        val columns = normalizeColumns(data["columns"] as? JsonArray, fallbackColumns)
        val rows = normalizeRows(data["rows"] as? JsonArray)
        val printOptions = normalizePrintOptions(data["printOptions"] as? JsonObject)
        val isRestored = forceRestored ?: readBoolean(data, "isRestored") ?: false

        return BontokSheetSnapshot(
            metadata = metadata,
            columns = columns,
            rows = rows,
            printOptions = printOptions,
            isRestored = isRestored,
        )
    }

    private fun normalizeMetadata(
        source: JsonObject?,
        fallbackDate: String,
    ): BontokMetadata {
        val defaults = BontokConstants.DEFAULT_BONTOK_METADATA
        if (source == null) {
            return defaults.copy(surveyDate = fallbackDate)
        }
        val rawDate = readString(source, "surveyDate")?.trim().orEmpty()
        return BontokMetadata(
            mouza = readString(source, "mouza") ?: defaults.mouza,
            jlNo = readString(source, "jlNo") ?: defaults.jlNo,
            ownerName = readString(source, "ownerName") ?: defaults.ownerName,
            thana = readString(source, "thana") ?: defaults.thana,
            district = readString(source, "district") ?: defaults.district,
            tofshil = readString(source, "tofshil") ?: defaults.tofshil,
            surveyDate = rawDate.ifEmpty { fallbackDate },
            title = readString(source, "title") ?: defaults.title,
            surveyorName = readString(source, "surveyorName") ?: defaults.surveyorName,
            surveyorPhone = readString(source, "surveyorPhone") ?: defaults.surveyorPhone,
        )
    }

    private fun normalizeColumns(
        raw: JsonArray?,
        fallbackColumns: List<BontokColumn>,
    ): List<BontokColumn> {
        if (raw == null) return fallbackColumns

        val normalized = ArrayList<BontokColumn>(raw.size)
        for (element in raw) {
            val item = element as? JsonObject ?: continue
            val id = readString(item, "id")?.takeIf { it.isNotBlank() } ?: continue
            val key = readString(item, "key")?.takeIf { it.isNotBlank() } ?: continue
            val label = readString(item, "label") ?: continue

            val visible = readBoolean(item, "visible") ?: true
            val isCustom = readBoolean(item, "isCustom")
            val widthPercent = readFiniteDouble(item, "widthPercent")?.takeIf { it > 0.0 }

            normalized += BontokColumn(
                id = id,
                key = key,
                label = label,
                visible = visible,
                isCustom = isCustom,
                widthPercent = widthPercent,
            )
        }

        return normalized.ifEmpty { fallbackColumns }
    }

    private fun normalizeRows(raw: JsonArray?): List<BontokRow> {
        if (raw == null) return emptyList()

        val normalized = ArrayList<BontokRow>(raw.size)
        val usedIds = HashSet<String>(raw.size)
        for ((index, element) in raw.withIndex()) {
            val item = element as? JsonObject ?: continue
            val rawId = readString(item, "id")?.takeIf { it.isNotBlank() }
            val id = if (rawId != null && usedIds.add(rawId)) {
                rawId
            } else {
                var suffix = index + 1
                var candidate = "row-$suffix"
                while (!usedIds.add(candidate)) {
                    suffix += 1
                    candidate = "row-$suffix"
                }
                candidate
            }

            val values = LinkedHashMap<String, String>()
            val rawValues = item["values"] as? JsonObject
            if (rawValues != null) {
                for ((key, valueElement) in rawValues) {
                    val primitive = valueElement as? JsonPrimitive ?: continue
                    if (primitive is JsonNull) continue
                    when {
                        primitive.isString -> values[key] = primitive.content
                        primitive.booleanOrNull == null -> {
                            val num = primitive.doubleOrNull
                            if (num != null && num.isFinite()) {
                                values[key] = primitive.content
                            }
                        }
                    }
                }
            }

            normalized += BontokRow(id = id, values = values)
        }

        return normalized
    }

    private fun normalizePrintOptions(source: JsonObject?): BontokPrintOptions {
        val defaults = BontokConstants.DEFAULT_BONTOK_PRINT_OPTIONS
        if (source == null) return defaults

        val density = BontokDensity.fromWire(readString(source, "density"))
        val rawMinRows = readFiniteDouble(source, "minRowsCount")
        val minRowsCount = if (rawMinRows != null) {
            rawMinRows.roundToInt().coerceIn(
                BontokConstants.MIN_ROWS_LIMIT,
                BontokConstants.MAX_ROWS_LIMIT,
            )
        } else {
            defaults.minRowsCount
        }

        val pageBreakElement = source["pageBreakAfterRow"]
        val pageBreakAfterRow = when {
            pageBreakElement is JsonNull -> null
            else -> {
                val rawBreak = readFiniteDouble(source, "pageBreakAfterRow")
                if (rawBreak != null && rawBreak >= 1.0) {
                    rawBreak.roundToInt().coerceIn(
                        BontokConstants.MIN_ROWS_LIMIT,
                        BontokConstants.MAX_ROWS_LIMIT,
                    )
                } else {
                    defaults.pageBreakAfterRow
                }
            }
        }

        return BontokPrintOptions(
            density = density,
            showSurveyorSign = readBoolean(source, "showSurveyorSign") ?: defaults.showSurveyorSign,
            showClientSign = readBoolean(source, "showClientSign") ?: defaults.showClientSign,
            showSealBox = readBoolean(source, "showSealBox") ?: defaults.showSealBox,
            showTotalRow = readBoolean(source, "showTotalRow") ?: defaults.showTotalRow,
            fillBlankRows = readBoolean(source, "fillBlankRows") ?: defaults.fillBlankRows,
            minRowsCount = minRowsCount,
            pageBreakAfterRow = pageBreakAfterRow,
        )
    }

    private fun readString(obj: JsonObject, key: String): String? {
        val primitive = obj[key] as? JsonPrimitive ?: return null
        return if (primitive.isString) primitive.content else null
    }

    private fun readBoolean(obj: JsonObject, key: String): Boolean? {
        val primitive = obj[key] as? JsonPrimitive ?: return null
        return if (!primitive.isString) primitive.booleanOrNull else null
    }

    private fun readFiniteDouble(obj: JsonObject, key: String): Double? {
        val primitive = obj[key] as? JsonPrimitive ?: return null
        if (primitive.isString || primitive.booleanOrNull != null) return null
        return primitive.doubleOrNull?.takeIf { it.isFinite() }
    }

    /** Sanitizes a single filename segment matching web `cleanFileSegment`. */
    fun cleanFileSegment(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        return raw.trim()
            .replace(UNSAFE_FILE_CHARS_REGEX, "")
            .replace(WHITESPACE_REGEX, "_")
            .replace(MULTI_UNDERSCORE_REGEX, "_")
            .replace(EDGE_UNDERSCORE_REGEX, "")
    }

    /**
     * Builds standard Bontok filename: `[ownerName]_[mouza]_[jlNo][_restore]_YYYY-MM-DD`,
     * falling back to `"চিঠা_বণ্টক"` when owner, mouza, and JL No are all blank.
     */
    fun buildBontokFileName(
        metadata: BontokMetadata?,
        isRestored: Boolean = false,
        dateStr: String = "",
    ): String {
        val parts = mutableListOf<String>()
        cleanFileSegment(metadata?.ownerName).takeIf { it.isNotEmpty() }?.let(parts::add)
        cleanFileSegment(metadata?.mouza).takeIf { it.isNotEmpty() }?.let(parts::add)
        cleanFileSegment(metadata?.jlNo).takeIf { it.isNotEmpty() }?.let(parts::add)

        if (parts.isEmpty()) {
            parts.add("চিঠা_বণ্টক")
        }
        if (isRestored) {
            parts.add("restore")
        }

        val resolvedDate = cleanFileSegment(dateStr).ifEmpty { LocalDate.now().toString() }
        parts.add(resolvedDate)

        return parts.joinToString("_")
    }
}
