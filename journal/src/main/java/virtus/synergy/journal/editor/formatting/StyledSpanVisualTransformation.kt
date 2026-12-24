package virtus.synergy.journal.editor.formatting

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import virtus.synergy.journal.editor.editing.RowSentinelCodec
import virtus.synergy.repository.model.note.InlineHtmlSanitizer
import virtus.synergy.repository.model.note.InlineStyleSpan
import virtus.synergy.repository.model.note.InlineTextStyle

/**
 * Renders normalized [InlineStyleSpan] ranges onto plain text with [OffsetMapping.Identity]
 * (or [LeadingSentinelOffsetMapping] when [stripLeadingSentinel] hides an internal IME sentinel),
 * eliminating raw HTML tags and cursor offset drift during editing.
 *
 * Overlapping styles (including [InlineTextStyle.UNDERLINE] + [InlineTextStyle.STRIKETHROUGH])
 * are combined per segment so [TextDecoration.combine] renders all active decorations together.
 */
data class StyledSpanVisualTransformation(
    val spans: List<InlineStyleSpan>,
    val stripLeadingSentinel: Boolean = false,
) : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val hasSentinel = stripLeadingSentinel && raw.startsWith(RowSentinelCodec.SENTINEL_CHAR)
        val visible = if (hasSentinel) raw.substring(1) else raw
        val offsetMapping: OffsetMapping = if (hasSentinel) {
            LeadingSentinelOffsetMapping(
                originalLength = raw.length,
                transformedLength = visible.length,
            )
        } else {
            OffsetMapping.Identity
        }

        if (visible.isEmpty() || spans.isEmpty()) {
            return TransformedText(
                text = AnnotatedString(visible),
                offsetMapping = offsetMapping,
            )
        }

        val normalized = InlineHtmlSanitizer.normalizeSpans(spans, visible.length)
        if (normalized.isEmpty()) {
            return TransformedText(
                text = AnnotatedString(visible),
                offsetMapping = offsetMapping,
            )
        }

        val boundaries = sortedSetOf(0, visible.length)
        for (span in normalized) {
            boundaries.add(span.start)
            boundaries.add(span.end)
        }
        val points = boundaries.toList()

        val styled = buildAnnotatedString {
            append(visible)
            for (i in 0 until points.lastIndex) {
                val segStart = points[i]
                val segEnd = points[i + 1]
                if (segStart >= segEnd) continue

                val activeStyles = normalized
                    .filter { it.start <= segStart && it.end >= segEnd }
                    .mapTo(mutableSetOf()) { it.style }

                val spanStyle = buildSpanStyle(activeStyles)
                if (spanStyle != null) {
                    addStyle(spanStyle, segStart, segEnd)
                }
            }
        }

        return TransformedText(
            text = styled,
            offsetMapping = offsetMapping,
        )
    }

    private fun buildSpanStyle(styles: Set<InlineTextStyle>): SpanStyle? {
        if (styles.isEmpty()) return null
        val isBold = InlineTextStyle.BOLD in styles
        val isItalic = InlineTextStyle.ITALIC in styles
        val isUnderline = InlineTextStyle.UNDERLINE in styles
        val isStrike = InlineTextStyle.STRIKETHROUGH in styles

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
}

private class LeadingSentinelOffsetMapping(
    private val originalLength: Int,
    private val transformedLength: Int,
) : OffsetMapping {

    override fun originalToTransformed(offset: Int): Int =
        (offset - 1).coerceIn(0, transformedLength)

    override fun transformedToOriginal(offset: Int): Int =
        if (originalLength <= 0) 0 else (offset + 1).coerceIn(1, originalLength)
}
