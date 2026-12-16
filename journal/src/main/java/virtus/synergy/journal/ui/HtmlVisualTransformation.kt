package virtus.synergy.journal.ui

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle

/**
 * Renders inline HTML formatting tags (`<b>`, `<i>`, `<u>`, `<strike>`) as styled spans
 * while hiding the raw tags and maintaining a bounds-safe bidirectional [OffsetMapping].
 */
class HtmlVisualTransformation : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val original = text.text
        if (original.isEmpty()) {
            return TransformedText(
                text = AnnotatedString(""),
                offsetMapping = OffsetMapping.Identity,
            )
        }

        val builder = AnnotatedString.Builder()
        val originalToTransformed = IntArray(original.length + 1)
        val transformedToOriginal = ArrayList<Int>(original.length + 1)

        var boldDepth = 0
        var italicDepth = 0
        var underlineDepth = 0
        var strikeDepth = 0

        var index = 0
        var transformedLength = 0

        while (index < original.length) {
            val matchedTag = matchSupportedTag(original, index)
            if (matchedTag != null) {
                for (offset in index until (index + matchedTag.length)) {
                    originalToTransformed[offset] = transformedLength
                }
                when (matchedTag) {
                    HtmlTag.BoldOpen -> boldDepth++
                    HtmlTag.BoldClose -> boldDepth = (boldDepth - 1).coerceAtLeast(0)
                    HtmlTag.ItalicOpen -> italicDepth++
                    HtmlTag.ItalicClose -> italicDepth = (italicDepth - 1).coerceAtLeast(0)
                    HtmlTag.UnderlineOpen -> underlineDepth++
                    HtmlTag.UnderlineClose -> underlineDepth = (underlineDepth - 1).coerceAtLeast(0)
                    HtmlTag.StrikeOpen -> strikeDepth++
                    HtmlTag.StrikeClose -> strikeDepth = (strikeDepth - 1).coerceAtLeast(0)
                }
                index += matchedTag.length
            } else {
                val segmentStart = index
                while (index < original.length && matchSupportedTag(original, index) == null) {
                    originalToTransformed[index] = transformedLength
                    transformedToOriginal.add(index)
                    transformedLength++
                    index++
                }
                val segment = original.substring(segmentStart, index)
                val style = buildSpanStyle(
                    isBold = boldDepth > 0,
                    isItalic = italicDepth > 0,
                    isUnderline = underlineDepth > 0,
                    isStrike = strikeDepth > 0,
                )
                if (style != null) {
                    builder.withStyle(style) { append(segment) }
                } else {
                    builder.append(segment)
                }
            }
        }

        originalToTransformed[original.length] = transformedLength
        transformedToOriginal.add(original.length)

        val transformedAnnotated = builder.toAnnotatedString()
        return TransformedText(
            text = transformedAnnotated,
            offsetMapping = HtmlOffsetMapping(
                originalToTransformedMap = originalToTransformed,
                transformedToOriginalMap = transformedToOriginal.toIntArray(),
            ),
        )
    }

    private fun matchSupportedTag(text: String, startIndex: Int): HtmlTag? {
        if (text[startIndex] != '<') return null
        return HtmlTag.entries.firstOrNull { tag ->
            text.regionMatches(
                thisOffset = startIndex,
                other = tag.token,
                otherOffset = 0,
                length = tag.length,
                ignoreCase = true,
            )
        }
    }

    private fun buildSpanStyle(
        isBold: Boolean,
        isItalic: Boolean,
        isUnderline: Boolean,
        isStrike: Boolean,
    ): SpanStyle? {
        if (!isBold && !isItalic && !isUnderline && !isStrike) return null
        val decorations = buildList {
            if (isUnderline) add(TextDecoration.Underline)
            if (isStrike) add(TextDecoration.LineThrough)
        }
        val textDecoration = when (decorations.size) {
            0 -> null
            1 -> decorations[0]
            else -> TextDecoration.combine(decorations)
        }
        return SpanStyle(
            fontWeight = if (isBold) FontWeight.Bold else null,
            fontStyle = if (isItalic) FontStyle.Italic else null,
            textDecoration = textDecoration,
        )
    }

    private enum class HtmlTag(val token: String) {
        BoldOpen("<b>"),
        BoldClose("</b>"),
        ItalicOpen("<i>"),
        ItalicClose("</i>"),
        UnderlineOpen("<u>"),
        UnderlineClose("</u>"),
        StrikeOpen("<strike>"),
        StrikeClose("</strike>");

        val length: Int get() = token.length
    }
}

internal class HtmlOffsetMapping(
    private val originalToTransformedMap: IntArray,
    private val transformedToOriginalMap: IntArray,
) : OffsetMapping {

    override fun originalToTransformed(offset: Int): Int {
        val safeOffset = offset.coerceIn(0, originalToTransformedMap.lastIndex)
        return originalToTransformedMap[safeOffset]
    }

    override fun transformedToOriginal(offset: Int): Int {
        val safeOffset = offset.coerceIn(0, transformedToOriginalMap.lastIndex)
        return transformedToOriginalMap[safeOffset]
    }
}
