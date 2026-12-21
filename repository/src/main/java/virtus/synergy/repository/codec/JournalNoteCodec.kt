package virtus.synergy.repository.codec

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.floatOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put
import virtus.synergy.repository.model.note.AudioTranscription
import virtus.synergy.repository.model.note.CURRENT_NOTE_SCHEMA_VERSION
import virtus.synergy.repository.model.note.InlineHtmlSanitizer
import virtus.synergy.repository.model.note.JournalNoteDocument
import virtus.synergy.repository.model.note.NoteBlock
import virtus.synergy.repository.model.note.TranscriptionStatus
import java.util.UUID

/**
 * Canonical JSON serializer/deserializer for `JournalEntryTable.note`.
 *
 * - Encodes strictly to the `schemaVersion = 1` envelope format (`docs/JOURNAL_NOTE_SCHEMA.md`).
 * - Decodes canonical v1+ JSON envelopes, legacy Gson `Paragraph[]` JSON arrays, empty strings,
 *   and raw plain text losslessly without ever logging sensitive note content.
 */
object JournalNoteCodec {

    private const val FIELD_SCHEMA_VERSION = "schemaVersion"
    private const val FIELD_BLOCKS = "blocks"
    private const val FIELD_ID = "id"
    private const val FIELD_TYPE = "type"
    private const val FIELD_LEVEL = "level"
    private const val FIELD_CONTENT_HTML = "contentHtml"
    private const val FIELD_MEDIA_ID = "mediaId"
    private const val FIELD_RELATIVE_PATH = "relativePath"
    private const val FIELD_MIME_TYPE = "mimeType"
    private const val FIELD_DURATION_MS = "durationMs"
    private const val FIELD_RECORDED_AT = "recordedAt"
    private const val FIELD_WAVEFORM_PEAKS = "waveformPeaks"
    private const val FIELD_TRANSCRIPTION = "transcription"
    private const val FIELD_STATUS = "status"
    private const val FIELD_TEXT = "text"
    private const val FIELD_LANGUAGE_TAG = "languageTag"
    private const val FIELD_UPDATED_AT = "updatedAt"
    private const val FIELD_WIDTH_PX = "widthPx"
    private const val FIELD_HEIGHT_PX = "heightPx"
    private const val FIELD_CAPTION_HTML = "captionHtml"
    private const val FIELD_ALT_TEXT = "altText"
    private const val FIELD_CAPTURED_AT = "capturedAt"

    // Legacy Gson Paragraph fields
    private const val LEGACY_FIELD_INDEX = "index"
    private const val LEGACY_FIELD_DATA = "data"
    private const val LEGACY_FIELD_IS_TITLE = "isTitle"

    private const val TYPE_HEADING = "heading"
    private const val TYPE_PARAGRAPH = "paragraph"
    private const val TYPE_AUDIO = "audio"
    private const val TYPE_IMAGE = "image"

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }

    fun encode(document: JournalNoteDocument): String {
        val root = buildJsonObject {
            put(FIELD_SCHEMA_VERSION, CURRENT_NOTE_SCHEMA_VERSION)
            put(
                FIELD_BLOCKS,
                buildJsonArray {
                    for (block in document.blocks) {
                        add(encodeBlock(block))
                    }
                },
            )
        }
        return json.encodeToString(JsonObject.serializer(), root)
    }

    fun decode(rawNote: String): JournalNoteDocument {
        if (rawNote.isBlank()) {
            return JournalNoteDocument.empty()
        }

        val trimmed = rawNote.trim()
        return try {
            when {
                trimmed.startsWith("{") -> decodeEnvelope(json.parseToJsonElement(trimmed).jsonObject)
                trimmed.startsWith("[") -> decodeLegacyArray(json.parseToJsonElement(trimmed).jsonArray)
                else -> decodePlainTextFallback(rawNote)
            }
        } catch (_: SerializationException) {
            decodePlainTextFallback(rawNote)
        } catch (_: IllegalArgumentException) {
            decodePlainTextFallback(rawNote)
        }
    }

    private fun encodeBlock(block: NoteBlock): JsonObject = when (block) {
        is NoteBlock.Heading -> buildJsonObject {
            put(FIELD_ID, block.id)
            put(FIELD_TYPE, TYPE_HEADING)
            put(FIELD_LEVEL, block.clampedLevel)
            put(FIELD_CONTENT_HTML, InlineHtmlSanitizer.normalize(block.contentHtml))
        }

        is NoteBlock.Paragraph -> buildJsonObject {
            put(FIELD_ID, block.id)
            put(FIELD_TYPE, TYPE_PARAGRAPH)
            put(FIELD_CONTENT_HTML, InlineHtmlSanitizer.normalize(block.contentHtml))
        }

        is NoteBlock.Audio -> buildJsonObject {
            put(FIELD_ID, block.id)
            put(FIELD_TYPE, TYPE_AUDIO)
            put(FIELD_MEDIA_ID, block.mediaId)
            put(FIELD_RELATIVE_PATH, block.relativePath)
            put(FIELD_MIME_TYPE, block.mimeType)
            put(FIELD_DURATION_MS, block.durationMs.coerceAtLeast(0L))
            put(FIELD_RECORDED_AT, block.recordedAt)
            if (block.waveformPeaks.isNotEmpty()) {
                put(
                    FIELD_WAVEFORM_PEAKS,
                    buildJsonArray {
                        for (peak in block.waveformPeaks) {
                            add(JsonPrimitive(peak.coerceIn(0f, 1f)))
                        }
                    },
                )
            }
            block.transcription?.let { transcription ->
                put(
                    FIELD_TRANSCRIPTION,
                    buildJsonObject {
                        put(FIELD_STATUS, transcription.status.wireValue)
                        transcription.text?.let { put(FIELD_TEXT, it) }
                        transcription.languageTag?.let { put(FIELD_LANGUAGE_TAG, it) }
                        transcription.updatedAt?.let { put(FIELD_UPDATED_AT, it) }
                    },
                )
            }
        }

        is NoteBlock.Image -> buildJsonObject {
            put(FIELD_ID, block.id)
            put(FIELD_TYPE, TYPE_IMAGE)
            put(FIELD_MEDIA_ID, block.mediaId)
            put(FIELD_RELATIVE_PATH, block.relativePath)
            put(FIELD_MIME_TYPE, block.mimeType)
            put(FIELD_WIDTH_PX, block.widthPx)
            put(FIELD_HEIGHT_PX, block.heightPx)
            block.captionHtml?.let { put(FIELD_CAPTION_HTML, InlineHtmlSanitizer.normalize(it)) }
            block.altText?.let { put(FIELD_ALT_TEXT, it) }
            put(FIELD_CAPTURED_AT, block.capturedAt)
        }

        is NoteBlock.Unknown -> {
            try {
                json.parseToJsonElement(block.rawPayloadJson).jsonObject
            } catch (_: SerializationException) {
                buildJsonObject {
                    put(FIELD_ID, block.id)
                    put(FIELD_TYPE, block.rawType)
                }
            } catch (_: IllegalArgumentException) {
                buildJsonObject {
                    put(FIELD_ID, block.id)
                    put(FIELD_TYPE, block.rawType)
                }
            }
        }
    }

    private fun decodeEnvelope(root: JsonObject): JournalNoteDocument {
        val blocksElement = root[FIELD_BLOCKS] as? JsonArray
            ?: throw IllegalArgumentException("Missing blocks array")

        val schemaVersion = root[FIELD_SCHEMA_VERSION]?.jsonPrimitive?.intOrNull
            ?: CURRENT_NOTE_SCHEMA_VERSION

        val blocks = blocksElement.mapNotNull { element ->
            (element as? JsonObject)?.let(::decodeBlock)
        }

        return JournalNoteDocument(
            schemaVersion = schemaVersion,
            blocks = blocks,
        )
    }

    private fun decodeBlock(obj: JsonObject): NoteBlock {
        val id = obj.stringOrNull(FIELD_ID)?.takeIf { it.isNotBlank() }
            ?: UUID.randomUUID().toString()
        val type = obj.stringOrNull(FIELD_TYPE).orEmpty()

        return when (type) {
            TYPE_HEADING -> {
                val level = (obj.intOrNull(FIELD_LEVEL) ?: 1)
                    .coerceIn(NoteBlock.Heading.MIN_HEADING_LEVEL, NoteBlock.Heading.MAX_HEADING_LEVEL)
                val contentHtml = InlineHtmlSanitizer.normalize(obj.stringOrNull(FIELD_CONTENT_HTML).orEmpty())
                NoteBlock.Heading(id = id, level = level, contentHtml = contentHtml)
            }

            TYPE_PARAGRAPH -> {
                val contentHtml = InlineHtmlSanitizer.normalize(obj.stringOrNull(FIELD_CONTENT_HTML).orEmpty())
                NoteBlock.Paragraph(id = id, contentHtml = contentHtml)
            }

            TYPE_AUDIO -> {
                val mediaId = obj.stringOrNull(FIELD_MEDIA_ID)
                val relativePath = obj.stringOrNull(FIELD_RELATIVE_PATH)
                val recordedAt = obj.stringOrNull(FIELD_RECORDED_AT)
                if (mediaId.isNullOrBlank() || relativePath.isNullOrBlank() || recordedAt.isNullOrBlank()) {
                    unknownBlock(id, type, obj)
                } else {
                    val waveform = (obj[FIELD_WAVEFORM_PEAKS] as? JsonArray)
                        ?.mapNotNull { it.jsonPrimitive.floatOrNull?.coerceIn(0f, 1f) }
                        .orEmpty()
                    val transcription = (obj[FIELD_TRANSCRIPTION] as? JsonObject)?.let { txObj ->
                        AudioTranscription(
                            status = TranscriptionStatus.fromWireValue(txObj.stringOrNull(FIELD_STATUS)),
                            text = txObj.stringOrNull(FIELD_TEXT),
                            languageTag = txObj.stringOrNull(FIELD_LANGUAGE_TAG),
                            updatedAt = txObj.stringOrNull(FIELD_UPDATED_AT),
                        )
                    }
                    NoteBlock.Audio(
                        id = id,
                        mediaId = mediaId,
                        relativePath = relativePath,
                        mimeType = obj.stringOrNull(FIELD_MIME_TYPE) ?: NoteBlock.Audio.DEFAULT_AUDIO_MIME_TYPE,
                        durationMs = (obj.longOrNull(FIELD_DURATION_MS) ?: 0L).coerceAtLeast(0L),
                        recordedAt = recordedAt,
                        waveformPeaks = waveform,
                        transcription = transcription,
                    )
                }
            }

            TYPE_IMAGE -> {
                val mediaId = obj.stringOrNull(FIELD_MEDIA_ID)
                val relativePath = obj.stringOrNull(FIELD_RELATIVE_PATH)
                val capturedAt = obj.stringOrNull(FIELD_CAPTURED_AT)
                val widthPx = obj.intOrNull(FIELD_WIDTH_PX)
                val heightPx = obj.intOrNull(FIELD_HEIGHT_PX)
                if (
                    mediaId.isNullOrBlank() ||
                    relativePath.isNullOrBlank() ||
                    capturedAt.isNullOrBlank() ||
                    widthPx == null ||
                    heightPx == null
                ) {
                    unknownBlock(id, type, obj)
                } else {
                    NoteBlock.Image(
                        id = id,
                        mediaId = mediaId,
                        relativePath = relativePath,
                        mimeType = obj.stringOrNull(FIELD_MIME_TYPE) ?: NoteBlock.Image.DEFAULT_IMAGE_MIME_TYPE,
                        widthPx = widthPx,
                        heightPx = heightPx,
                        captionHtml = obj.stringOrNull(FIELD_CAPTION_HTML)?.let(InlineHtmlSanitizer::normalize),
                        altText = obj.stringOrNull(FIELD_ALT_TEXT),
                        capturedAt = capturedAt,
                    )
                }
            }

            else -> unknownBlock(id, type, obj)
        }
    }

    private fun decodeLegacyArray(array: JsonArray): JournalNoteDocument {
        val blocks = array.mapNotNull { element ->
            val obj = element as? JsonObject ?: return@mapNotNull null
            val id = obj.stringOrNull(LEGACY_FIELD_INDEX)?.takeIf { it.isNotBlank() }
                ?: UUID.randomUUID().toString()
            val rawData = obj.stringOrNull(LEGACY_FIELD_DATA).orEmpty()
            val isTitle = obj.booleanOrNull(LEGACY_FIELD_IS_TITLE) ?: false
            val normalizedHtml = InlineHtmlSanitizer.normalize(rawData)
            if (isTitle) {
                NoteBlock.Heading(id = id, level = 1, contentHtml = normalizedHtml)
            } else {
                NoteBlock.Paragraph(id = id, contentHtml = normalizedHtml)
            }
        }
        return if (blocks.isEmpty()) {
            JournalNoteDocument.empty()
        } else {
            JournalNoteDocument(
                schemaVersion = CURRENT_NOTE_SCHEMA_VERSION,
                blocks = blocks,
            )
        }
    }

    private fun decodePlainTextFallback(rawNote: String): JournalNoteDocument {
        return JournalNoteDocument(
            schemaVersion = CURRENT_NOTE_SCHEMA_VERSION,
            blocks = listOf(
                NoteBlock.Paragraph(
                    contentHtml = InlineHtmlSanitizer.escapeText(rawNote),
                )
            ),
        )
    }

    private fun unknownBlock(id: String, rawType: String, obj: JsonObject): NoteBlock.Unknown {
        return NoteBlock.Unknown(
            id = id,
            rawType = rawType,
            rawPayloadJson = json.encodeToString(JsonObject.serializer(), obj),
        )
    }

    private fun JsonObject.stringOrNull(key: String): String? =
        (this[key] as? JsonPrimitive)?.takeIf { it.isString }?.contentOrNull

    private fun JsonObject.intOrNull(key: String): Int? =
        (this[key] as? JsonPrimitive)?.intOrNull

    private fun JsonObject.longOrNull(key: String): Long? =
        (this[key] as? JsonPrimitive)?.longOrNull

    private fun JsonObject.booleanOrNull(key: String): Boolean? =
        (this[key] as? JsonPrimitive)?.booleanOrNull
}
