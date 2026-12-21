package virtus.synergy.journal.ui

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import virtus.synergy.repository.model.note.InlineHtmlSanitizer
import virtus.synergy.repository.model.note.InlineStyleSpan
import virtus.synergy.repository.model.note.InlineTextStyle

/**
 * Renders normalized [InlineStyleSpan] ranges onto plain text with [OffsetMapping.Identity],
 * eliminating raw HTML tags and cursor offset drift during editing.
 *
 * Overlapping styles (including [InlineTextStyle.UNDERLINE] + [InlineTextStyle.STRIKETHROUGH])
 * are combined per segment so [TextDecoration.combine] renders all active decorations together.
 */
data class StyledSpanVisualTransformation(
    val spans: List<InlineStyleSpan>,
) : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        if (raw.isEmpty() || spans.isEmpty()) {
            return TransformedText(
                text = text,
                offsetMapping = OffsetMapping.Identity,
            )
        }

        val normalized = InlineHtmlSanitizer.normalizeSpans(spans, raw.length)
        if (normalized.isEmpty()) {
            return TransformedText(
                text = text,
                offsetMapping = OffsetMapping.Identity,
            )
        }

        val boundaries = sortedSetOf(0, raw.length)
        for (span in normalized) {
            boundaries.add(span.start)
            boundaries.add(span.end)
        }
        val points = boundaries.toList()

        val styled = buildAnnotatedString {
            append(raw)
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
            offsetMapping = OffsetMapping.Identity,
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
