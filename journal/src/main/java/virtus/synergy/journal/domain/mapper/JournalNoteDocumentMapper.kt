package virtus.synergy.journal.domain.mapper

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import virtus.synergy.journal.screens.journal.details.JournalDetailsState
import virtus.synergy.journal.screens.journal.details.Paragraph
import virtus.synergy.repository.model.note.CURRENT_NOTE_SCHEMA_VERSION
import virtus.synergy.repository.model.note.InlineHtmlSanitizer
import virtus.synergy.repository.model.note.JournalNoteDocument
import virtus.synergy.repository.model.note.NoteBlock

/**
 * Anchors a non-text [NoteBlock] (such as `Audio`, `Image`, or forward-compatible `Unknown`)
 * relative to the preceding editable text block ID so text edits, splits, and merges preserve
 * exact multimodal document order.
 */
data class PreservedNonTextBlock(
    val afterTextBlockId: String?,
    val block: NoteBlock,
)

/**
 * Result of mapping a persisted [JournalNoteDocument] into editable editor rows plus anchored
 * non-text blocks.
 */
data class MappedEditorContent(
    val paragraphs: List<Paragraph>,
    val preservedBlocks: List<PreservedNonTextBlock>,
)

/**
 * Immutable result emitted by editor use cases that may split, merge, or reorder rows alongside
 * updating [JournalDetailsState].
 */
data class EditorMutationResult(
    val state: JournalDetailsState,
    val preservedBlocks: List<PreservedNonTextBlock>,
)

/**
 * Maps between `:repository`'s canonical [JournalNoteDocument] (`schemaVersion = 1`) and
 * `:journal`'s editable [Paragraph] UI state without leaking Compose state into persistence.
 */
class JournalNoteDocumentMapper {

    fun toEditorContent(document: JournalNoteDocument): MappedEditorContent {
        val editable = mutableListOf<Paragraph>()
        val preserved = mutableListOf<PreservedNonTextBlock>()
        var lastTextBlockId: String? = null

        for (block in document.blocks) {
            when (block) {
                is NoteBlock.Heading -> {
                    val decoded = InlineHtmlSanitizer.decode(block.contentHtml)
                    editable.add(
                        Paragraph(
                            index = block.id,
                            data = decoded.plainText,
                            spans = decoded.spans,
                            headingLevel = block.clampedLevel,
                            textFieldValue = TextFieldValue(
                                text = decoded.plainText,
                                selection = TextRange(decoded.plainText.length),
                            ),
                        )
                    )
                    lastTextBlockId = block.id
                }

                is NoteBlock.Paragraph -> {
                    val decoded = InlineHtmlSanitizer.decode(block.contentHtml)
                    editable.add(
                        Paragraph(
                            index = block.id,
                            data = decoded.plainText,
                            spans = decoded.spans,
                            headingLevel = null,
                            textFieldValue = TextFieldValue(
                                text = decoded.plainText,
                                selection = TextRange(decoded.plainText.length),
                            ),
                        )
                    )
                    lastTextBlockId = block.id
                }

                is NoteBlock.Audio,
                is NoteBlock.Image,
                is NoteBlock.Unknown -> {
                    preserved.add(
                        PreservedNonTextBlock(
                            afterTextBlockId = lastTextBlockId,
                            block = block,
                        )
                    )
                }
            }
        }

        if (editable.isEmpty()) {
            editable.add(
                Paragraph(
                    data = "",
                    spans = emptyList(),
                    headingLevel = NoteBlock.Heading.MIN_HEADING_LEVEL,
                    textFieldValue = TextFieldValue(""),
                )
            )
        }

        return MappedEditorContent(
            paragraphs = editable,
            preservedBlocks = preserved,
        )
    }

    fun toNoteDocument(
        paragraphs: List<Paragraph>,
        preservedBlocks: List<PreservedNonTextBlock>,
    ): JournalNoteDocument {
        val blocks = mutableListOf<NoteBlock>()
        val remainingPreserved = preservedBlocks.toMutableList()

        fun appendPreservedAfter(textBlockId: String?) {
            val iterator = remainingPreserved.iterator()
            while (iterator.hasNext()) {
                val entry = iterator.next()
                if (entry.afterTextBlockId == textBlockId) {
                    blocks.add(entry.block)
                    iterator.remove()
                }
            }
        }

        appendPreservedAfter(null)
        for (paragraph in paragraphs) {
            val encodedHtml = InlineHtmlSanitizer.encode(paragraph.data, paragraph.spans)
            val level = paragraph.headingLevel
            if (level != null) {
                blocks.add(
                    NoteBlock.Heading(
                        id = paragraph.index,
                        level = level,
                        contentHtml = encodedHtml,
                    )
                )
            } else {
                blocks.add(
                    NoteBlock.Paragraph(
                        id = paragraph.index,
                        contentHtml = encodedHtml,
                    )
                )
            }
            appendPreservedAfter(paragraph.index)
        }

        for (entry in remainingPreserved) {
            blocks.add(entry.block)
        }

        return JournalNoteDocument(
            schemaVersion = CURRENT_NOTE_SCHEMA_VERSION,
            blocks = blocks,
        )
    }

    fun reanchorPreservedBlocks(
        preservedBlocks: List<PreservedNonTextBlock>,
        fromBlockId: String,
        toBlockId: String,
    ): List<PreservedNonTextBlock> {
        if (fromBlockId == toBlockId || preservedBlocks.isEmpty()) return preservedBlocks
        return preservedBlocks.map { entry ->
            if (entry.afterTextBlockId == fromBlockId) {
                entry.copy(afterTextBlockId = toBlockId)
            } else {
                entry
            }
        }
    }
}
