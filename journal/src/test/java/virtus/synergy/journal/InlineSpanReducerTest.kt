package virtus.synergy.journal

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import virtus.synergy.journal.extensions.InlineSpanReducer
import virtus.synergy.repository.model.note.InlineStyleSpan
import virtus.synergy.repository.model.note.InlineTextStyle

class InlineSpanReducerTest {

    @Test
    fun resolveActiveStylesDistinguishesCollapsedCursorPositions() {
        val text = "Hello world"
        val spans = listOf(
            InlineStyleSpan(0, 5, InlineTextStyle.BOLD),
            InlineStyleSpan(6, 11, InlineTextStyle.ITALIC),
        )

        // Offset 0 before a bold span inherits start-of-text bold
        assertEquals(
            setOf(InlineTextStyle.BOLD),
            InlineSpanReducer.resolveActiveStyles(spans, 0, 0, text.length),
        )
        // Inside "Hello" and right at its end (offset 5)
        assertEquals(
            setOf(InlineTextStyle.BOLD),
            InlineSpanReducer.resolveActiveStyles(spans, 3, 3, text.length),
        )
        assertEquals(
            setOf(InlineTextStyle.BOLD),
            InlineSpanReducer.resolveActiveStyles(spans, 5, 5, text.length),
        )
        // After space (offset 6): preceding char is space (unstyled)
        assertEquals(
            emptySet<InlineTextStyle>(),
            InlineSpanReducer.resolveActiveStyles(spans, 6, 6, text.length),
        )
        // Inside "world" (offset 8) and at end (offset 11)
        assertEquals(
            setOf(InlineTextStyle.ITALIC),
            InlineSpanReducer.resolveActiveStyles(spans, 8, 8, text.length),
        )
        assertEquals(
            setOf(InlineTextStyle.ITALIC),
            InlineSpanReducer.resolveActiveStyles(spans, 11, 11, text.length),
        )
    }

    @Test
    fun resolveActiveStylesRequiresFullCoverageForNonCollapsedSelection() {
        val text = "Hello world"
        val spans = listOf(InlineStyleSpan(0, 5, InlineTextStyle.BOLD))

        // Full selection inside bold -> active
        assertEquals(
            setOf(InlineTextStyle.BOLD),
            InlineSpanReducer.resolveActiveStyles(spans, 1, 4, text.length),
        )
        // Reversed full selection inside bold -> active
        assertEquals(
            setOf(InlineTextStyle.BOLD),
            InlineSpanReducer.resolveActiveStyles(spans, 5, 0, text.length),
        )
        // Partial overlap extending past bold -> NOT active (tapping Bold should apply to whole range)
        assertEquals(
            emptySet<InlineTextStyle>(),
            InlineSpanReducer.resolveActiveStyles(spans, 3, 8, text.length),
        )
    }

    @Test
    fun toggleStyleOnPartialOverlapExpandsAndCoalescesThenRemovesRange() {
        val text = "Hello world"
        val initial = listOf(InlineStyleSpan(0, 5, InlineTextStyle.BOLD))

        // Selecting "lo world" (3..11) is only partially bold -> toggling extends bold across 0..11
        val expanded = InlineSpanReducer.toggleStyleOnRange(
            spans = initial,
            style = InlineTextStyle.BOLD,
            selectionStart = 3,
            selectionEnd = 11,
            textLength = text.length,
        )
        assertEquals(listOf(InlineStyleSpan(0, 11, InlineTextStyle.BOLD)), expanded)

        // Toggling again on "lo world" (3..11) unstyles only 3..11, keeping "Hel" (0..3) bold
        val trimmed = InlineSpanReducer.toggleStyleOnRange(
            spans = expanded,
            style = InlineTextStyle.BOLD,
            selectionStart = 3,
            selectionEnd = 11,
            textLength = text.length,
        )
        assertEquals(listOf(InlineStyleSpan(0, 3, InlineTextStyle.BOLD)), trimmed)
    }

    @Test
    fun toggleStyleOnCollapsedSelectionLeavesSpansUnchanged() {
        val initial = listOf(InlineStyleSpan(0, 5, InlineTextStyle.BOLD))

        val result = InlineSpanReducer.toggleStyleOnRange(
            spans = initial,
            style = InlineTextStyle.BOLD,
            selectionStart = 2,
            selectionEnd = 2,
            textLength = 10,
        )

        assertEquals(initial, result)
    }

    @Test
    fun applyTextEditHandlesDuplicateCharacterInsertionUsingCursorOffset() {
        // "aa" where only the second 'a' (1..2) is bold; user types 'a' at start (cursor moves to 1)
        val result = InlineSpanReducer.applyTextEdit(
            oldText = "aa",
            oldSpans = listOf(InlineStyleSpan(1, 2, InlineTextStyle.BOLD)),
            newText = "aaa",
            newCursorOffset = 1,
            activeTypingStyles = emptySet(),
        )

        assertEquals(listOf(InlineStyleSpan(2, 3, InlineTextStyle.BOLD)), result)
    }

    @Test
    fun applyTextEditReplacesSelectedRangeAndAppliesActiveTypingStyles() {
        // Replace "calm" (5..9) inside "Very calm day" with "bright" while Italic is active
        val result = InlineSpanReducer.applyTextEdit(
            oldText = "Very calm day",
            oldSpans = listOf(
                InlineStyleSpan(0, 4, InlineTextStyle.BOLD),
                InlineStyleSpan(5, 9, InlineTextStyle.UNDERLINE),
                InlineStyleSpan(10, 13, InlineTextStyle.STRIKETHROUGH),
            ),
            newText = "Very bright day",
            newCursorOffset = 11,
            activeTypingStyles = setOf(InlineTextStyle.ITALIC),
        )

        assertEquals(
            listOf(
                InlineStyleSpan(0, 4, InlineTextStyle.BOLD),
                InlineStyleSpan(5, 11, InlineTextStyle.ITALIC),
                InlineStyleSpan(12, 15, InlineTextStyle.STRIKETHROUGH),
            ),
            result,
        )
    }

    @Test
    fun applyTextEditDeletesAcrossSpanBoundariesWithoutCorruptingSpans() {
        // Delete "lo wo" (3..8) from "Hello world" where "Hello" is bold and "world" is italic
        val result = InlineSpanReducer.applyTextEdit(
            oldText = "Hello world",
            oldSpans = listOf(
                InlineStyleSpan(0, 5, InlineTextStyle.BOLD),
                InlineStyleSpan(6, 11, InlineTextStyle.ITALIC),
            ),
            newText = "Helrld",
            newCursorOffset = 3,
            activeTypingStyles = emptySet(),
        )

        assertEquals(
            listOf(
                InlineStyleSpan(0, 3, InlineTextStyle.BOLD),
                InlineStyleSpan(3, 6, InlineTextStyle.ITALIC),
            ),
            result,
        )

        // Deleting all text clears all spans cleanly
        val cleared = InlineSpanReducer.applyTextEdit(
            oldText = "Helrld",
            oldSpans = result,
            newText = "",
            newCursorOffset = 0,
            activeTypingStyles = emptySet(),
        )
        assertTrue(cleared.isEmpty())
    }
}
