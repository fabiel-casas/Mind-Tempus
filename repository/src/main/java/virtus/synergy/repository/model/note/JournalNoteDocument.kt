package virtus.synergy.repository.model.note

const val CURRENT_NOTE_SCHEMA_VERSION = 1

/**
 * Versioned multimodal document stored in `JournalEntryTable.note`.
 */
data class JournalNoteDocument(
    val schemaVersion: Int = CURRENT_NOTE_SCHEMA_VERSION,
    val blocks: List<NoteBlock> = emptyList(),
) {

    /**
     * Extracts a clean plain-text preview with inline HTML stripped and entities unescaped.
     * Prioritizes the first non-blank [NoteBlock.Heading] or [NoteBlock.Paragraph], falling back
     * to a completed audio transcription or image caption for media-only entries.
     */
    fun toPlainTextPreview(maxChars: Int = DEFAULT_PREVIEW_MAX_CHARS): String {
        val textCandidate = blocks.firstNotNullOfOrNull { block ->
            when (block) {
                is NoteBlock.Heading -> InlineHtmlSanitizer.stripToPlainText(block.contentHtml)
                is NoteBlock.Paragraph -> InlineHtmlSanitizer.stripToPlainText(block.contentHtml)
                else -> null
            }?.normalizeWhitespace()?.takeIf { it.isNotEmpty() }
        }

        val preview = textCandidate ?: blocks.firstNotNullOfOrNull { block ->
            when (block) {
                is NoteBlock.Audio -> block.transcription
                    ?.takeIf { it.status == TranscriptionStatus.COMPLETED }
                    ?.text
                    ?.normalizeWhitespace()
                    ?.takeIf { it.isNotEmpty() }
                is NoteBlock.Image -> block.captionHtml
                    ?.let(InlineHtmlSanitizer::stripToPlainText)
                    ?.normalizeWhitespace()
                    ?.takeIf { it.isNotEmpty() }
                else -> null
            }
        }.orEmpty()

        return if (maxChars > 0 && preview.length > maxChars) {
            preview.take(maxChars).trimEnd()
        } else {
            preview
        }
    }

    fun extractSummaryMetadata(): NoteSummaryMetadata {
        var audioCount = 0
        var imageCount = 0
        var wordCount = 0

        for (block in blocks) {
            when (block) {
                is NoteBlock.Heading -> {
                    wordCount += countWords(InlineHtmlSanitizer.stripToPlainText(block.contentHtml))
                }
                is NoteBlock.Paragraph -> {
                    wordCount += countWords(InlineHtmlSanitizer.stripToPlainText(block.contentHtml))
                }
                is NoteBlock.Audio -> {
                    audioCount++
                    val transcript = block.transcription
                        ?.takeIf { it.status == TranscriptionStatus.COMPLETED }
                        ?.text
                    if (!transcript.isNullOrBlank()) {
                        wordCount += countWords(transcript)
                    }
                }
                is NoteBlock.Image -> {
                    imageCount++
                    val caption = block.captionHtml?.let(InlineHtmlSanitizer::stripToPlainText)
                    if (!caption.isNullOrBlank()) {
                        wordCount += countWords(caption)
                    }
                }
                is NoteBlock.Unknown -> Unit
            }
        }

        return NoteSummaryMetadata(
            hasAudio = audioCount > 0,
            hasImages = imageCount > 0,
            audioCount = audioCount,
            imageCount = imageCount,
            wordCount = wordCount,
        )
    }

    private fun String.normalizeWhitespace(): String =
        trim().replace(WHITESPACE_REGEX, " ")

    private fun countWords(text: String): Int {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return 0
        return trimmed.split(WHITESPACE_REGEX).size
    }

    companion object {
        const val DEFAULT_PREVIEW_MAX_CHARS = 160
        private val WHITESPACE_REGEX = Regex("\\s+")

        fun empty(): JournalNoteDocument = JournalNoteDocument(
            schemaVersion = CURRENT_NOTE_SCHEMA_VERSION,
            blocks = listOf(NoteBlock.Heading(level = 1, contentHtml = "")),
        )
    }
}
