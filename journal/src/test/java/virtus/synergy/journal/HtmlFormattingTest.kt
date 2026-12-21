package virtus.synergy.journal

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.style.TextDecoration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import virtus.synergy.journal.extensions.InlineSpanReducer
import virtus.synergy.journal.ui.StyledSpanVisualTransformation
import virtus.synergy.repository.model.note.InlineStyleSpan
import virtus.synergy.repository.model.note.InlineTextStyle

class HtmlFormattingTest {

    @Test
    fun toggleStyleOnRangeAppliesAndRemovesAllFourStyles() {
        val text = "Hello world"
        for (style in InlineTextStyle.entries) {
            val applied = InlineSpanReducer.toggleStyleOnRange(
                spans = emptyList(),
                style = style,
                selectionStart = 6,
                selectionEnd = 11,
                textLength = text.length,
            )
            assertEquals(listOf(InlineStyleSpan(6, 11, style)), applied)

            val removed = InlineSpanReducer.toggleStyleOnRange(
                spans = applied,
                style = style,
                selectionStart = 6,
                selectionEnd = 11,
                textLength = text.length,
            )
            assertTrue(removed.isEmpty())
        }
    }

    @Test
    fun toggleStyleHandlesReversedSelectionAndSubRangeUnstyling() {
        val text = "Mind Tempus Journal"
        val boldFull = InlineSpanReducer.toggleStyleOnRange(
            spans = emptyList(),
            style = InlineTextStyle.BOLD,
            selectionStart = 11,
            selectionEnd = 0,
            textLength = text.length,
        )
        assertEquals(listOf(InlineStyleSpan(0, 11, InlineTextStyle.BOLD)), boldFull)

        val splitBold = InlineSpanReducer.toggleStyleOnRange(
            spans = boldFull,
            style = InlineTextStyle.BOLD,
            selectionStart = 4,
            selectionEnd = 8,
            textLength = text.length,
        )
        assertEquals(
            listOf(
                InlineStyleSpan(0, 4, InlineTextStyle.BOLD),
                InlineStyleSpan(8, 11, InlineTextStyle.BOLD),
            ),
            splitBold,
        )
    }

    @Test
    fun toggleStylePreservesOtherOverlappingStylesWhenRemovingOne() {
        val text = "Calm mind"
        val initial = listOf(
            InlineStyleSpan(0, 9, InlineTextStyle.BOLD),
            InlineStyleSpan(0, 9, InlineTextStyle.ITALIC),
            InlineStyleSpan(5, 9, InlineTextStyle.UNDERLINE),
        )

        val afterRemovingBold = InlineSpanReducer.toggleStyleOnRange(
            spans = initial,
            style = InlineTextStyle.BOLD,
            selectionStart = 0,
            selectionEnd = 4,
            textLength = text.length,
        )

        assertEquals(
            listOf(
                InlineStyleSpan(0, 9, InlineTextStyle.ITALIC),
                InlineStyleSpan(4, 9, InlineTextStyle.BOLD),
                InlineStyleSpan(5, 9, InlineTextStyle.UNDERLINE),
            ),
            afterRemovingBold,
        )
    }

    @Test
    fun applyTextEditAppliesActiveTypingStylesAndShiftsSubsequentSpans() {
        val afterFirstInsert = InlineSpanReducer.applyTextEdit(
            oldText = "Hello world",
            oldSpans = listOf(InlineStyleSpan(6, 11, InlineTextStyle.ITALIC)),
            newText = "Hello calm world",
            newCursorOffset = 11,
            activeTypingStyles = setOf(InlineTextStyle.BOLD, InlineTextStyle.UNDERLINE),
        )

        assertEquals(
            listOf(
                InlineStyleSpan(6, 11, InlineTextStyle.BOLD),
                InlineStyleSpan(6, 11, InlineTextStyle.UNDERLINE),
                InlineStyleSpan(11, 16, InlineTextStyle.ITALIC),
            ),
            afterFirstInsert,
        )

        val afterDeletingMiddle = InlineSpanReducer.applyTextEdit(
            oldText = "Hello calm world",
            oldSpans = afterFirstInsert,
            newText = "Hello world",
            newCursorOffset = 6,
            activeTypingStyles = emptySet(),
        )
        assertEquals(listOf(InlineStyleSpan(6, 11, InlineTextStyle.ITALIC)), afterDeletingMiddle)
    }

    @Test
    fun splitParagraphAtNewlinesPreservesStylesAcrossMultipleLines() {
        val text = "First\nSecond\nThird"
        val spans = listOf(
            InlineStyleSpan(0, 12, InlineTextStyle.BOLD),
            InlineStyleSpan(8, 18, InlineTextStyle.ITALIC),
        )

        val lines = InlineSpanReducer.splitParagraphAtNewlines(text, spans)

        assertEquals(3, lines.size)
        assertEquals("First", lines[0].plainText)
        assertEquals(listOf(InlineStyleSpan(0, 5, InlineTextStyle.BOLD)), lines[0].spans)

        assertEquals("Second", lines[1].plainText)
        assertEquals(
            listOf(
                InlineStyleSpan(0, 6, InlineTextStyle.BOLD),
                InlineStyleSpan(2, 6, InlineTextStyle.ITALIC),
            ),
            lines[1].spans,
        )

        assertEquals("Third", lines[2].plainText)
        assertEquals(listOf(InlineStyleSpan(0, 5, InlineTextStyle.ITALIC)), lines[2].spans)
    }

    @Test
    fun styledSpanVisualTransformationCombinesOverlappingStylesWithIdentityOffsets() {
        val text = "Bold Both Plain"
        val spans = listOf(
            InlineStyleSpan(0, 9, InlineTextStyle.BOLD),
            InlineStyleSpan(5, 9, InlineTextStyle.ITALIC),
            InlineStyleSpan(5, 9, InlineTextStyle.UNDERLINE),
            InlineStyleSpan(5, 9, InlineTextStyle.STRIKETHROUGH),
        )
        val transformed = StyledSpanVisualTransformation(spans).filter(AnnotatedString(text))

        assertEquals(text, transformed.text.text)
        assertEquals(OffsetMapping.Identity, transformed.offsetMapping)
        assertEquals(2, transformed.text.spanStyles.size)

        val firstStyle = transformed.text.spanStyles[0]
        assertEquals(0, firstStyle.start)
        assertEquals(5, firstStyle.end)
        assertEquals(FontWeight.Bold, firstStyle.item.fontWeight)

        val combinedStyle = transformed.text.spanStyles[1]
        assertEquals(5, combinedStyle.start)
        assertEquals(9, combinedStyle.end)
        assertEquals(FontWeight.Bold, combinedStyle.item.fontWeight)
        assertEquals(FontStyle.Italic, combinedStyle.item.fontStyle)
        assertEquals(
            TextDecoration.combine(listOf(TextDecoration.Underline, TextDecoration.LineThrough)),
            combinedStyle.item.textDecoration,
        )
    }

    @Test
    fun styledSpanVisualTransformationClampsOutOfBoundsSpansSafely() {
        val transformed = StyledSpanVisualTransformation(
            spans = listOf(InlineStyleSpan(-5, 999, InlineTextStyle.BOLD)),
        ).filter(AnnotatedString("Hi"))

        assertEquals("Hi", transformed.text.text)
        assertEquals(1, transformed.text.spanStyles.size)
        assertEquals(0, transformed.text.spanStyles.first().start)
        assertEquals(2, transformed.text.spanStyles.first().end)
    }
}
