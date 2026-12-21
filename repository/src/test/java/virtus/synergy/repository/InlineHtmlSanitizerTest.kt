package virtus.synergy.repository

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import virtus.synergy.repository.model.note.InlineHtmlSanitizer
import virtus.synergy.repository.model.note.InlineStyleSpan
import virtus.synergy.repository.model.note.InlineTextStyle

class InlineHtmlSanitizerTest {

    @Test
    fun decodeNormalizesAllLegacyAndCaseInsensitiveTags() {
        val raw = "<STRONG>Bold</STRONG> <EM>Italic</EM> <U>Under</U> <STRIKE>Old</STRIKE> <del>Del</del>"

        val decoded = InlineHtmlSanitizer.decode(raw)

        assertEquals("Bold Italic Under Old Del", decoded.plainText)
        assertEquals(
            listOf(
                InlineStyleSpan(0, 4, InlineTextStyle.BOLD),
                InlineStyleSpan(5, 11, InlineTextStyle.ITALIC),
                InlineStyleSpan(12, 17, InlineTextStyle.UNDERLINE),
                InlineStyleSpan(18, 21, InlineTextStyle.STRIKETHROUGH),
                InlineStyleSpan(22, 25, InlineTextStyle.STRIKETHROUGH),
            ),
            decoded.spans,
        )
        assertEquals(
            "<b>Bold</b> <i>Italic</i> <u>Under</u> <s>Old</s> <s>Del</s>",
            InlineHtmlSanitizer.encode(decoded.plainText, decoded.spans),
        )
    }

    @Test
    fun normalizeFixesMalformedCrossNestedTagsIntoCanonicalNesting() {
        val malformed = "<b>Hello <i>world</b> again</i>"

        val normalized = InlineHtmlSanitizer.normalize(malformed)

        assertEquals("<b>Hello <i>world</i></b><i> again</i>", normalized)
        val decoded = InlineHtmlSanitizer.decode(normalized)
        assertEquals("Hello world again", decoded.plainText)
        assertEquals(
            listOf(
                InlineStyleSpan(0, 11, InlineTextStyle.BOLD),
                InlineStyleSpan(6, 17, InlineTextStyle.ITALIC),
            ),
            decoded.spans,
        )
    }

    @Test
    fun decodeHandlesUnclosedAndStrayClosingTagsSafely() {
        val raw = "</b>Start <b>bold to end"

        val decoded = InlineHtmlSanitizer.decode(raw)

        assertEquals("Start bold to end", decoded.plainText)
        assertEquals(listOf(InlineStyleSpan(6, 17, InlineTextStyle.BOLD)), decoded.spans)
        assertEquals("Start <b>bold to end</b>", InlineHtmlSanitizer.encode(decoded.plainText, decoded.spans))
    }

    @Test
    fun literalAngleBracketsAndAmpersandsRoundTripWithoutBecomingTags() {
        val literalUserInput = "2 < 3 & 4 > 1 and <b>not bold</b>"

        val encoded = InlineHtmlSanitizer.encode(literalUserInput, emptyList())
        assertEquals("2 &lt; 3 &amp; 4 &gt; 1 and &lt;b&gt;not bold&lt;/b&gt;", encoded)

        val decoded = InlineHtmlSanitizer.decode(encoded)
        assertEquals(literalUserInput, decoded.plainText)
        assertTrue(decoded.spans.isEmpty())
    }

    @Test
    fun encodeCoalescesAdjacentAndOverlappingSameStyleSpans() {
        val encoded = InlineHtmlSanitizer.encode(
            plainText = "MindTempus",
            spans = listOf(
                InlineStyleSpan(0, 4, InlineTextStyle.BOLD),
                InlineStyleSpan(4, 10, InlineTextStyle.BOLD),
                InlineStyleSpan(2, 6, InlineTextStyle.BOLD),
            ),
        )

        assertEquals("<b>MindTempus</b>", encoded)
    }

    @Test
    fun normalizeSpansDropsEmptyAndClampsOutOfRangeSpans() {
        val normalized = InlineHtmlSanitizer.normalizeSpans(
            spans = listOf(
                InlineStyleSpan(3, 3, InlineTextStyle.BOLD),
                InlineStyleSpan(-10, 2, InlineTextStyle.ITALIC),
                InlineStyleSpan(4, 50, InlineTextStyle.UNDERLINE),
                InlineStyleSpan(5, 2, InlineTextStyle.STRIKETHROUGH),
            ),
            textLength = 6,
        )

        assertEquals(
            listOf(
                InlineStyleSpan(0, 2, InlineTextStyle.ITALIC),
                InlineStyleSpan(2, 5, InlineTextStyle.STRIKETHROUGH),
                InlineStyleSpan(4, 6, InlineTextStyle.UNDERLINE),
            ),
            normalized,
        )
    }
}
