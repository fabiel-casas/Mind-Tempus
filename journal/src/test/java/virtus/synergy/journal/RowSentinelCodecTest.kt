package virtus.synergy.journal

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import virtus.synergy.journal.extensions.RowImeEditResult
import virtus.synergy.journal.extensions.RowSentinelCodec
import virtus.synergy.journal.ui.StyledSpanVisualTransformation
import virtus.synergy.repository.model.note.InlineStyleSpan
import virtus.synergy.repository.model.note.InlineTextStyle

class RowSentinelCodecTest {

    @Test
    fun wrapForImePrependsSentinelAndShiftsSelectionAndComposition() {
        val logical = TextFieldValue(
            text = "Calm",
            selection = TextRange(0, 4),
            composition = TextRange(1, 3),
        )

        val wrapped = RowSentinelCodec.wrapForIme(logical, enableSentinel = true)
        assertEquals("${RowSentinelCodec.SENTINEL_CHAR}Calm", wrapped.text)
        assertEquals(TextRange(1, 5), wrapped.selection)
        assertEquals(TextRange(2, 4), wrapped.composition)

        val unwrapped = RowSentinelCodec.wrapForIme(logical, enableSentinel = false)
        assertEquals(logical, unwrapped)
    }

    @Test
    fun decodeFromImeDetectsBackspaceAtStartOnEmptyAndNonEmptyRows() {
        val emptyPrevious = TextFieldValue("", TextRange(0))
        val emptyBackspaceResult = RowSentinelCodec.decodeFromIme(
            previousLogical = emptyPrevious,
            rawIncoming = TextFieldValue("", TextRange(0)),
            enableSentinel = true,
        )
        assertEquals(RowImeEditResult.BackspaceAtStart, emptyBackspaceResult)

        val nonEmptyPrevious = TextFieldValue("Hello", TextRange(0))
        val nonEmptyBackspaceResult = RowSentinelCodec.decodeFromIme(
            previousLogical = nonEmptyPrevious,
            rawIncoming = TextFieldValue("Hello", TextRange(0)),
            enableSentinel = true,
        )
        assertEquals(RowImeEditResult.BackspaceAtStart, nonEmptyBackspaceResult)
    }

    @Test
    fun decodeFromImeDoesNotTriggerBackspaceOnSelectAllDeleteOrReplace() {
        val previousSelectedAll = TextFieldValue("Hello", TextRange(0, 5))

        val clearedResult = RowSentinelCodec.decodeFromIme(
            previousLogical = previousSelectedAll,
            rawIncoming = TextFieldValue("", TextRange(0)),
            enableSentinel = true,
        )
        assertTrue(clearedResult is RowImeEditResult.Updated)
        assertEquals(TextFieldValue("", TextRange(0)), (clearedResult as RowImeEditResult.Updated).value)

        val replacedResult = RowSentinelCodec.decodeFromIme(
            previousLogical = previousSelectedAll,
            rawIncoming = TextFieldValue("X", TextRange(1)),
            enableSentinel = true,
        )
        assertTrue(replacedResult is RowImeEditResult.Updated)
        assertEquals(TextFieldValue("X", TextRange(1)), (replacedResult as RowImeEditResult.Updated).value)
    }

    @Test
    fun decodeFromImeStripsEmbeddedSentinelsAndNormalizesCrlfLineEndings() {
        val incoming = TextFieldValue(
            text = "${RowSentinelCodec.SENTINEL_CHAR}Line 1\r\n${RowSentinelCodec.SENTINEL_CHAR}Line 2\rEnd",
            selection = TextRange(10),
        )

        val decoded = RowSentinelCodec.decodeFromIme(
            previousLogical = TextFieldValue("", TextRange(0)),
            rawIncoming = incoming,
            enableSentinel = true,
        )
        assertTrue(decoded is RowImeEditResult.Updated)
        val value = (decoded as RowImeEditResult.Updated).value
        assertEquals("Line 1\nLine 2\nEnd", value.text)
        assertFalse(value.text.contains(RowSentinelCodec.SENTINEL_CHAR))
        assertEquals(TextRange(7), value.selection)
    }

    @Test
    fun styledSpanVisualTransformationStripsLeadingSentinelWithValidOffsetMapping() {
        val rawWithSentinel = "${RowSentinelCodec.SENTINEL_CHAR}Hello"
        val transformed = StyledSpanVisualTransformation(
            spans = listOf(InlineStyleSpan(0, 5, InlineTextStyle.BOLD)),
            stripLeadingSentinel = true,
        ).filter(AnnotatedString(rawWithSentinel))

        assertEquals("Hello", transformed.text.text)
        assertEquals(1, transformed.text.spanStyles.size)
        assertEquals(0, transformed.text.spanStyles.first().start)
        assertEquals(5, transformed.text.spanStyles.first().end)

        assertEquals(0, transformed.offsetMapping.originalToTransformed(0))
        assertEquals(0, transformed.offsetMapping.originalToTransformed(1))
        assertEquals(5, transformed.offsetMapping.originalToTransformed(6))
        assertEquals(1, transformed.offsetMapping.transformedToOriginal(0))
        assertEquals(6, transformed.offsetMapping.transformedToOriginal(5))
    }
}
