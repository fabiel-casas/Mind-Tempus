package virtus.synergy.repository.model.note

import java.util.UUID

/**
 * Polymorphic document block hierarchy stored in `JournalEntryTable.note` (`schemaVersion = 1`).
 * See `docs/JOURNAL_NOTE_SCHEMA.md` and `ADR-005` in `docs/ARCHITECTURE.md`.
 */
sealed interface NoteBlock {
    val id: String

    data class Heading(
        override val id: String = UUID.randomUUID().toString(),
        val level: Int = 1,
        val contentHtml: String = "",
    ) : NoteBlock {
        val clampedLevel: Int get() = level.coerceIn(MIN_HEADING_LEVEL, MAX_HEADING_LEVEL)

        companion object {
            const val MIN_HEADING_LEVEL = 1
            const val MAX_HEADING_LEVEL = 3
        }
    }

    data class Paragraph(
        override val id: String = UUID.randomUUID().toString(),
        val contentHtml: String = "",
    ) : NoteBlock

    data class Audio(
        override val id: String = UUID.randomUUID().toString(),
        val mediaId: String,
        val relativePath: String,
        val mimeType: String = DEFAULT_AUDIO_MIME_TYPE,
        val durationMs: Long,
        val recordedAt: String,
        val waveformPeaks: List<Float> = emptyList(),
        val transcription: AudioTranscription? = null,
    ) : NoteBlock {
        companion object {
            const val DEFAULT_AUDIO_MIME_TYPE = "audio/mp4"
        }
    }

    data class Image(
        override val id: String = UUID.randomUUID().toString(),
        val mediaId: String,
        val relativePath: String,
        val mimeType: String = DEFAULT_IMAGE_MIME_TYPE,
        val widthPx: Int,
        val heightPx: Int,
        val captionHtml: String? = null,
        val altText: String? = null,
        val capturedAt: String,
    ) : NoteBlock {
        companion object {
            const val DEFAULT_IMAGE_MIME_TYPE = "image/webp"
        }
    }

    /**
     * Forward-compatibility fallback preserving unrecognized block types verbatim on round-trip.
     */
    data class Unknown(
        override val id: String,
        val rawType: String,
        val rawPayloadJson: String,
    ) : NoteBlock
}

data class AudioTranscription(
    val status: TranscriptionStatus = TranscriptionStatus.NONE,
    val text: String? = null,
    val languageTag: String? = null,
    val updatedAt: String? = null,
)

enum class TranscriptionStatus(val wireValue: String) {
    NONE("none"),
    IN_PROGRESS("in_progress"),
    COMPLETED("completed"),
    FAILED("failed"),
    UNAVAILABLE("unavailable");

    companion object {
        fun fromWireValue(value: String?): TranscriptionStatus {
            return entries.firstOrNull { it.wireValue.equals(value, ignoreCase = true) } ?: NONE
        }
    }
}

data class NoteSummaryMetadata(
    val hasAudio: Boolean,
    val hasImages: Boolean,
    val audioCount: Int,
    val imageCount: Int,
    val wordCount: Int,
)
