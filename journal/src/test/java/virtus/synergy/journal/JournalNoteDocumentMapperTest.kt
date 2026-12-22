package virtus.synergy.journal

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import virtus.synergy.journal.domain.mapper.JournalNoteDocumentMapper
import virtus.synergy.journal.domain.mapper.JournalToolsStateMapper
import virtus.synergy.journal.screens.journal.details.JournalParagraphTools
import virtus.synergy.journal.screens.journal.details.journalTools
import virtus.synergy.repository.model.note.InlineTextStyle
import virtus.synergy.repository.model.note.JournalNoteDocument
import virtus.synergy.repository.model.note.NoteBlock

class JournalNoteDocumentMapperTest {

    private val documentMapper = JournalNoteDocumentMapper()
    private val toolsStateMapper = JournalToolsStateMapper()

    @Test
    fun toEditorContentCreatesDefaultH1RowWhenDocumentHasNoTextBlocks() {
        val audioOnly = JournalNoteDocument(
            blocks = listOf(
                NoteBlock.Audio(
                    id = "a-1",
                    mediaId = "m-1",
                    relativePath = "media/audio/e-1/m-1.m4a",
                    durationMs = 5000L,
                    recordedAt = "2026-06-01T10:00:00Z",
                ),
            ),
        )

        val mapped = documentMapper.toEditorContent(audioOnly)

        assertEquals(1, mapped.paragraphs.size)
        assertEquals(1, mapped.paragraphs.first().headingLevel)
        assertEquals("", mapped.paragraphs.first().data)
        assertEquals(1, mapped.preservedBlocks.size)
        assertEquals(null, mapped.preservedBlocks.first().afterTextBlockId)
    }

    @Test
    fun roundTripPreservesHeadingLevelsInlineHtmlAndInterleavedNonTextBlocks() {
        val leadingImage = NoteBlock.Image(
            id = "img-1",
            mediaId = "m-img",
            relativePath = "media/images/e-1/m-img.webp",
            widthPx = 800,
            heightPx = 600,
            capturedAt = "2026-06-01T09:00:00Z",
        )
        val midAudio = NoteBlock.Audio(
            id = "aud-1",
            mediaId = "m-aud",
            relativePath = "media/audio/e-1/m-aud.m4a",
            durationMs = 10000L,
            recordedAt = "2026-06-01T10:00:00Z",
        )
        val original = JournalNoteDocument(
            blocks = listOf(
                leadingImage,
                NoteBlock.Heading(id = "h-1", level = 2, contentHtml = "<b>Section</b>"),
                midAudio,
                NoteBlock.Paragraph(id = "p-1", contentHtml = "Line 1\n<i>Line 2</i>"),
            ),
        )

        val mapped = documentMapper.toEditorContent(original)
        val reencoded = documentMapper.toNoteDocument(mapped.paragraphs, mapped.preservedBlocks)

        assertEquals(original, reencoded)
    }

    @Test
    fun reanchorPreservedBlocksMovesAnchorFromOldBlockIdToNewBlockId() {
        val audio = NoteBlock.Audio(
            id = "aud-1",
            mediaId = "m-aud",
            relativePath = "media/audio/e-1/m-aud.m4a",
            durationMs = 4000L,
            recordedAt = "2026-06-01T10:00:00Z",
        )
        val mapped = documentMapper.toEditorContent(
            JournalNoteDocument(
                blocks = listOf(
                    NoteBlock.Paragraph(id = "p-1", contentHtml = "One"),
                    audio,
                )
            )
        )

        val reanchored = documentMapper.reanchorPreservedBlocks(
            preservedBlocks = mapped.preservedBlocks,
            fromBlockId = "p-1",
            toBlockId = "p-2",
        )

        assertEquals(1, reanchored.size)
        assertEquals("p-2", reanchored.first().afterTextBlockId)
        assertEquals(audio, reanchored.first().block)
    }

    @Test
    fun toolsStateMapperHighlightsActiveHeadingAndInlineStylesAccurately() {
        val mapped = toolsStateMapper.map(
            tools = journalTools,
            headingLevel = 2,
            activeStyles = setOf(InlineTextStyle.BOLD, InlineTextStyle.UNDERLINE),
        )

        assertTrue(mapped.first { it.type == JournalParagraphTools.Title }.isSelected)
        assertTrue(mapped.first { it.type == JournalParagraphTools.Bold }.isSelected)
        assertFalse(mapped.first { it.type == JournalParagraphTools.Italic }.isSelected)
        assertTrue(mapped.first { it.type == JournalParagraphTools.Underline }.isSelected)
        assertFalse(mapped.first { it.type == JournalParagraphTools.StrikeThrough }.isSelected)

        val bodyMapped = toolsStateMapper.map(
            tools = journalTools,
            headingLevel = null,
            activeStyles = emptySet(),
        )
        assertTrue(bodyMapped.none { it.isSelected })
    }
}
