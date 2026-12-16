package virtus.synergy.journal

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import virtus.synergy.journal.extensions.addOrRemoveHtmlFormatting
import virtus.synergy.journal.screens.journal.details.Paragraph
import virtus.synergy.journal.ui.HtmlVisualTransformation

class HtmlFormattingTest {

    private val transformation = HtmlVisualTransformation()

    private fun createParagraph(text: String) = Paragraph(
        data = text,
        textFieldValue = TextFieldValue(text),
    )

    @Test
    fun addBoldFormattingWrapsSelectedText() {
        val paragraph = createParagraph("Hello world")
        val regex = Regex("<b>(.*?)</b>")

        val result = regex.addOrRemoveHtmlFormatting(
            paragraph = paragraph,
            selection = TextRange(6, 11),
            openTag = "<b>",
            closeTag = "</b>",
        )

        assertEquals("Hello <b>world</b>", result)
    }

    @Test
    fun removeBoldFormattingUnwrapsWhenInnerTextSelected() {
        val paragraph = createParagraph("Hello <b>world</b>!")
        val regex = Regex("<b>(.*?)</b>")

        val result = regex.addOrRemoveHtmlFormatting(
            paragraph = paragraph,
            selection = TextRange(9, 14),
            openTag = "<b>",
            closeTag = "</b>",
        )

        assertEquals("Hello world!", result)
    }

    @Test
    fun removeBoldFormattingUnwrapsWhenFullTagSelected() {
        val paragraph = createParagraph("Hello <b>world</b>!")
        val regex = Regex("<b>(.*?)</b>")

        val result = regex.addOrRemoveHtmlFormatting(
            paragraph = paragraph,
            selection = TextRange(6, 18),
            openTag = "<b>",
            closeTag = "</b>",
        )

        assertEquals("Hello world!", result)
    }

    @Test
    fun addFormattingHandlesReversedSelectionRange() {
        val paragraph = createParagraph("Mind Tempus")
        val regex = Regex("<i>(.*?)</i>")

        val result = regex.addOrRemoveHtmlFormatting(
            paragraph = paragraph,
            selection = TextRange(11, 5),
            openTag = "<i>",
            closeTag = "</i>",
        )

        assertEquals("Mind <i>Tempus</i>", result)
    }

    @Test
    fun addFormattingIgnoresCollapsedSelectionOutsideTag() {
        val paragraph = createParagraph("Calm mind")
        val regex = Regex("<u>(.*?)</u>")

        val result = regex.addOrRemoveHtmlFormatting(
            paragraph = paragraph,
            selection = TextRange(4, 4),
            openTag = "<u>",
            closeTag = "</u>",
        )

        assertEquals("Calm mind", result)
    }

    @Test
    fun addAndRemoveStrikeFormattingRoundTripsCleanly() {
        val paragraph = createParagraph("Draft note")
        val regex = Regex("<strike>(.*?)</strike>")

        val wrapped = regex.addOrRemoveHtmlFormatting(
            paragraph = paragraph,
            selection = TextRange(0, 5),
            openTag = "<strike>",
            closeTag = "</strike>",
        )
        assertEquals("<strike>Draft</strike> note", wrapped)

        val unwrapped = regex.addOrRemoveHtmlFormatting(
            paragraph = createParagraph(wrapped),
            selection = TextRange(8, 13),
            openTag = "<strike>",
            closeTag = "</strike>",
        )
        assertEquals("Draft note", unwrapped)
    }

    @Test
    fun htmlVisualTransformationRendersAllSupportedTags() {
        val raw = "<b>Bold</b> <i>Italic</i> <u>Under</u> <strike>Strike</strike>"
        val transformed = transformation.filter(AnnotatedString(raw))

        assertEquals("Bold Italic Under Strike", transformed.text.text)
        val styles = transformed.text.spanStyles
        assertEquals(4, styles.size)

        assertEquals(0, styles[0].start)
        assertEquals(4, styles[0].end)
        assertEquals(FontWeight.Bold, styles[0].item.fontWeight)

        assertEquals(5, styles[1].start)
        assertEquals(11, styles[1].end)
        assertEquals(FontStyle.Italic, styles[1].item.fontStyle)

        assertEquals(12, styles[2].start)
        assertEquals(17, styles[2].end)
        assertEquals(TextDecoration.Underline, styles[2].item.textDecoration)

        assertEquals(18, styles[3].start)
        assertEquals(24, styles[3].end)
        assertEquals(TextDecoration.LineThrough, styles[3].item.textDecoration)
    }

    @Test
    fun htmlVisualTransformationCombinesNestedTags() {
        val raw = "<b><i><u><strike>All</strike></u></i></b>"
        val transformed = transformation.filter(AnnotatedString(raw))

        assertEquals("All", transformed.text.text)
        assertEquals(1, transformed.text.spanStyles.size)
        val style = transformed.text.spanStyles.first().item
        assertEquals(FontWeight.Bold, style.fontWeight)
        assertEquals(FontStyle.Italic, style.fontStyle)
        assertEquals(
            TextDecoration.combine(listOf(TextDecoration.Underline, TextDecoration.LineThrough)),
            style.textDecoration,
        )
    }

    @Test
    fun htmlVisualTransformationPreservesUnrelatedAngleBrackets() {
        val raw = "Mood 3 < 5 && 5 > 1"
        val transformed = transformation.filter(AnnotatedString(raw))

        assertEquals(raw, transformed.text.text)
        assertTrue(transformed.text.spanStyles.isEmpty())
    }

    @Test
    fun htmlVisualTransformationOffsetMappingIsBoundsSafeAndMonotonic() {
        val raw = "Hi <b>there</b>!"
        val transformed = transformation.filter(AnnotatedString(raw))
        val mapping = transformed.offsetMapping
        val transformedLength = transformed.text.length

        assertEquals("Hi there!", transformed.text.text)

        var previousTransformed = 0
        for (originalOffset in 0..raw.length) {
            val mapped = mapping.originalToTransformed(originalOffset)
            assertTrue(mapped in 0..transformedLength)
            assertTrue(mapped >= previousTransformed)
            previousTransformed = mapped
        }

        var previousOriginal = 0
        for (transformedOffset in 0..transformedLength) {
            val mapped = mapping.transformedToOriginal(transformedOffset)
            assertTrue(mapped in 0..raw.length)
            assertTrue(mapped >= previousOriginal)
            previousOriginal = mapped
        }

        // Verify out-of-range offsets clamp safely without throwing
        assertEquals(0, mapping.originalToTransformed(-5))
        assertEquals(transformedLength, mapping.originalToTransformed(raw.length + 100))
        assertEquals(0, mapping.transformedToOriginal(-5))
        assertEquals(raw.length, mapping.transformedToOriginal(transformedLength + 100))
    }

    @Test
    fun htmlVisualTransformationHandlesEmptyAndUnmatchedTagsSafely() {
        val emptyTransformed = transformation.filter(AnnotatedString(""))
        assertEquals("", emptyTransformed.text.text)
        assertEquals(0, emptyTransformed.offsetMapping.originalToTransformed(0))
        assertEquals(0, emptyTransformed.offsetMapping.transformedToOriginal(0))

        val unmatched = transformation.filter(AnnotatedString("</b>Hello <b>world"))
        assertEquals("Hello world", unmatched.text.text)
        assertEquals(1, unmatched.text.spanStyles.size)
        assertEquals(6, unmatched.text.spanStyles.first().start)
        assertEquals(11, unmatched.text.spanStyles.first().end)
        assertEquals(FontWeight.Bold, unmatched.text.spanStyles.first().item.fontWeight)
    }
}
