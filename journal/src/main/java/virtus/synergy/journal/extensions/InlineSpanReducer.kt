package virtus.synergy.journal.extensions

import virtus.synergy.repository.model.note.InlineHtmlSanitizer
import virtus.synergy.repository.model.note.InlineStyleSpan
import virtus.synergy.repository.model.note.InlineTextStyle
import virtus.synergy.repository.model.note.RichTextContent

/**
 * Pure-Kotlin reducer for inline rich-text spans during editing.
 * Maintains normalized, non-overlapping, coalesced spans per [InlineTextStyle].
 */
internal object InlineSpanReducer {

    fun resolveActiveStyles(
        spans: List<InlineStyleSpan>,
        selectionStart: Int,
        selectionEnd: Int,
        textLength: Int,
    ): Set<InlineTextStyle> {
        if (textLength <= 0 || spans.isEmpty()) return emptySet()

        val normalized = InlineHtmlSanitizer.normalizeSpans(spans, textLength)
        val start = minOf(selectionStart, selectionEnd).coerceIn(0, textLength)
        val end = maxOf(selectionStart, selectionEnd).coerceIn(0, textLength)

        return if (start < end) {
            InlineTextStyle.entries
                .filter { style -> isStyleFullyActiveInRange(normalized, style, start, end) }
                .toSet()
        } else if (start > 0) {
            normalized
                .filter { span -> span.start < start && span.end >= start }
                .mapTo(mutableSetOf()) { it.style }
        } else {
            normalized
                .filter { span -> span.start == 0 && span.end > 0 }
                .mapTo(mutableSetOf()) { it.style }
        }
    }

    fun toggleStyleOnRange(
        spans: List<InlineStyleSpan>,
        style: InlineTextStyle,
        selectionStart: Int,
        selectionEnd: Int,
        textLength: Int,
    ): List<InlineStyleSpan> {
        val normalized = InlineHtmlSanitizer.normalizeSpans(spans, textLength)
        val start = minOf(selectionStart, selectionEnd).coerceIn(0, textLength)
        val end = maxOf(selectionStart, selectionEnd).coerceIn(0, textLength)
        if (start >= end) return normalized

        return if (isStyleFullyActiveInRange(normalized, style, start, end)) {
            removeStyleFromRange(normalized, style, start, end, textLength)
        } else {
            InlineHtmlSanitizer.normalizeSpans(
                spans = normalized + InlineStyleSpan(start = start, end = end, style = style),
                textLength = textLength,
            )
        }
    }

    fun applyTextEdit(
        oldText: String,
        oldSpans: List<InlineStyleSpan>,
        newText: String,
        newCursorOffset: Int,
        activeTypingStyles: Set<InlineTextStyle>,
    ): List<InlineStyleSpan> {
        val normalizedOld = InlineHtmlSanitizer.normalizeSpans(oldSpans, oldText.length)
        if (oldText == newText) return normalizedOld

        val maxPrefix = minOf(oldText.length, newText.length)
        var prefixLen = 0
        while (prefixLen < maxPrefix && oldText[prefixLen] == newText[prefixLen]) {
            prefixLen++
        }

        val netInserted = newText.length - oldText.length
        if (netInserted > 0 && newCursorOffset in netInserted..newText.length) {
            val cursorAlignedPrefix = newCursorOffset - netInserted
            if (cursorAlignedPrefix < prefixLen) {
                prefixLen = cursorAlignedPrefix
            }
        }

        val maxSuffix = minOf(oldText.length - prefixLen, newText.length - prefixLen)
        var suffixLen = 0
        while (
            suffixLen < maxSuffix &&
            oldText[oldText.length - 1 - suffixLen] == newText[newText.length - 1 - suffixLen]
        ) {
            suffixLen++
        }

        val editStart = prefixLen
        val oldEditEnd = oldText.length - suffixLen
        val newEditEnd = newText.length - suffixLen
        val delta = newEditEnd - oldEditEnd

        val updated = mutableListOf<InlineStyleSpan>()
        for (span in normalizedOld) {
            when {
                span.end <= editStart -> updated.add(span)
                span.start >= oldEditEnd -> updated.add(
                    span.copy(start = span.start + delta, end = span.end + delta)
                )
                else -> {
                    if (span.start < editStart) {
                        updated.add(InlineStyleSpan(span.start, editStart, span.style))
                    }
                    if (span.end > oldEditEnd) {
                        updated.add(InlineStyleSpan(newEditEnd, span.end + delta, span.style))
                    }
                }
            }
        }

        if (newEditEnd > editStart) {
            for (style in activeTypingStyles) {
                updated.add(InlineStyleSpan(editStart, newEditEnd, style))
            }
        }

        return InlineHtmlSanitizer.normalizeSpans(updated, newText.length)
    }

    fun splitParagraphAtNewlines(
        plainText: String,
        spans: List<InlineStyleSpan>,
    ): List<RichTextContent> {
        val normalized = InlineHtmlSanitizer.normalizeSpans(spans, plainText.length)
        val lines = plainText.split("\n")
        val result = ArrayList<RichTextContent>(lines.size)
        var offset = 0

        for (line in lines) {
            val lineStart = offset
            val lineEnd = lineStart + line.length
            val lineSpans = normalized.mapNotNull { span ->
                val clippedStart = maxOf(span.start, lineStart)
                val clippedEnd = minOf(span.end, lineEnd)
                if (clippedStart < clippedEnd) {
                    InlineStyleSpan(
                        start = clippedStart - lineStart,
                        end = clippedEnd - lineStart,
                        style = span.style,
                    )
                } else {
                    null
                }
            }
            result.add(
                RichTextContent(
                    plainText = line,
                    spans = InlineHtmlSanitizer.normalizeSpans(lineSpans, line.length),
                )
            )
            offset = lineEnd + 1
        }

        return result
    }

    private fun isStyleFullyActiveInRange(
        normalizedSpans: List<InlineStyleSpan>,
        style: InlineTextStyle,
        start: Int,
        end: Int,
    ): Boolean = normalizedSpans.any { span ->
        span.style == style && span.start <= start && span.end >= end
    }

    private fun removeStyleFromRange(
        normalizedSpans: List<InlineStyleSpan>,
        style: InlineTextStyle,
        start: Int,
        end: Int,
        textLength: Int,
    ): List<InlineStyleSpan> {
        val updated = mutableListOf<InlineStyleSpan>()
        for (span in normalizedSpans) {
            if (span.style != style || span.end <= start || span.start >= end) {
                updated.add(span)
            } else {
                if (span.start < start) {
                    updated.add(InlineStyleSpan(span.start, start, style))
                }
                if (span.end > end) {
                    updated.add(InlineStyleSpan(end, span.end, style))
                }
            }
        }
        return InlineHtmlSanitizer.normalizeSpans(updated, textLength)
    }
}
