package virtus.synergy.journal.editor.formatting

import virtus.synergy.repository.model.note.InlineHtmlSanitizer
import virtus.synergy.repository.model.note.InlineStyleSpan
import virtus.synergy.repository.model.note.InlineTextStyle
import virtus.synergy.repository.model.note.RichTextContent

/**
 * A sliced rich-text segment together with its original character range `[startOffsetInSource, endOffsetInSource]`
 * in the source string prior to splitting.
 */
internal data class SplitSegment(
    val content: RichTextContent,
    val startOffsetInSource: Int,
    val endOffsetInSource: Int,
)

/**
 * Result of splitting a multi-line body paragraph around the line(s) covered by the current selection
 * when applying a block-level type (e.g., Heading H1–H3).
 */
internal data class ExtractedLineSplit(
    val before: RichTextContent?,
    val targetLines: List<RichTextContent>,
    val after: RichTextContent?,
    val focusedTargetLineIndex: Int,
    val selectionStartInFocusedLine: Int,
    val selectionEndInFocusedLine: Int,
)

/**
 * Pure-Kotlin reducer for inline rich-text spans during editing.
 * Maintains normalized, non-overlapping, coalesced spans per [InlineTextStyle].
 */
internal object InlineSpanReducer {

    private val BLANK_LINE_SEPARATOR_REGEX = Regex("\n{2,}")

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

    fun sliceRichText(
        plainText: String,
        spans: List<InlineStyleSpan>,
        start: Int,
        end: Int,
    ): RichTextContent {
        val safeStart = start.coerceIn(0, plainText.length)
        val safeEnd = end.coerceIn(safeStart, plainText.length)
        val slicedText = plainText.substring(safeStart, safeEnd)
        if (slicedText.isEmpty() || spans.isEmpty()) {
            return RichTextContent(plainText = slicedText)
        }
        val normalized = InlineHtmlSanitizer.normalizeSpans(spans, plainText.length)
        val slicedSpans = normalized.mapNotNull { span ->
            val clippedStart = maxOf(span.start, safeStart)
            val clippedEnd = minOf(span.end, safeEnd)
            if (clippedStart < clippedEnd) {
                InlineStyleSpan(
                    start = clippedStart - safeStart,
                    end = clippedEnd - safeStart,
                    style = span.style,
                )
            } else {
                null
            }
        }
        return RichTextContent(
            plainText = slicedText,
            spans = InlineHtmlSanitizer.normalizeSpans(slicedSpans, slicedText.length),
        )
    }

    fun mergeRichText(
        firstText: String,
        firstSpans: List<InlineStyleSpan>,
        secondText: String,
        secondSpans: List<InlineStyleSpan>,
    ): RichTextContent {
        val mergedText = firstText + secondText
        val joinOffset = firstText.length
        val shiftedSecond = secondSpans.map { span ->
            span.copy(start = span.start + joinOffset, end = span.end + joinOffset)
        }
        return RichTextContent(
            plainText = mergedText,
            spans = InlineHtmlSanitizer.normalizeSpans(firstSpans + shiftedSecond, mergedText.length),
        )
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
            val lineEnd = offset + line.length
            result.add(sliceRichText(plainText, normalized, offset, lineEnd))
            offset = lineEnd + 1
        }

        return result
    }

    /**
     * Splits a heading at its first `\n` into the heading segment (index `0`) followed by one or more
     * body paragraph segments split on blank lines (`\n\n+`).
     */
    fun splitHeadingAtNewline(
        plainText: String,
        spans: List<InlineStyleSpan>,
    ): List<SplitSegment> {
        val firstNewline = plainText.indexOf('\n')
        if (firstNewline == -1) {
            return listOf(
                SplitSegment(
                    content = sliceRichText(plainText, spans, 0, plainText.length),
                    startOffsetInSource = 0,
                    endOffsetInSource = plainText.length,
                )
            )
        }

        val normalized = InlineHtmlSanitizer.normalizeSpans(spans, plainText.length)
        val segments = mutableListOf(
            SplitSegment(
                content = sliceRichText(plainText, normalized, 0, firstNewline),
                startOffsetInSource = 0,
                endOffsetInSource = firstNewline,
            )
        )
        val bodyOffset = firstNewline + 1
        val bodyText = plainText.substring(bodyOffset)
        val bodySpans = sliceRichText(plainText, normalized, bodyOffset, plainText.length).spans
        val bodySegments = splitParagraphAtBlankLines(bodyText, bodySpans).map { segment ->
            segment.copy(
                startOffsetInSource = segment.startOffsetInSource + bodyOffset,
                endOffsetInSource = segment.endOffsetInSource + bodyOffset,
            )
        }
        segments.addAll(bodySegments)
        return segments
    }

    /**
     * Splits a body paragraph on blank-line separators (`\n\n+`), preserving single `\n` soft line breaks
     * inside each resulting paragraph segment.
     */
    fun splitParagraphAtBlankLines(
        plainText: String,
        spans: List<InlineStyleSpan>,
    ): List<SplitSegment> {
        val normalized = InlineHtmlSanitizer.normalizeSpans(spans, plainText.length)
        val matches = BLANK_LINE_SEPARATOR_REGEX.findAll(plainText).toList()
        if (matches.isEmpty()) {
            return listOf(
                SplitSegment(
                    content = RichTextContent(plainText = plainText, spans = normalized),
                    startOffsetInSource = 0,
                    endOffsetInSource = plainText.length,
                )
            )
        }

        val segments = ArrayList<SplitSegment>(matches.size + 1)
        var cursor = 0
        for (match in matches) {
            val segStart = cursor
            val segEnd = match.range.first
            segments.add(
                SplitSegment(
                    content = sliceRichText(plainText, normalized, segStart, segEnd),
                    startOffsetInSource = segStart,
                    endOffsetInSource = segEnd,
                )
            )
            cursor = match.range.last + 1
        }
        segments.add(
            SplitSegment(
                content = sliceRichText(plainText, normalized, cursor, plainText.length),
                startOffsetInSource = cursor,
                endOffsetInSource = plainText.length,
            )
        )
        return segments
    }

    /**
     * Maps a cursor offset in the pre-split source text to `(segmentIndex, offsetInSegment)`.
     * If the cursor falls inside a consumed separator gap, snaps to offset `0` of the following segment.
     */
    fun resolveCursorInSegments(
        segments: List<SplitSegment>,
        cursorOffset: Int,
    ): Pair<Int, Int> {
        if (segments.isEmpty()) return 0 to 0

        for (index in segments.indices) {
            val segment = segments[index]
            if (cursorOffset < segment.startOffsetInSource) {
                return index to 0
            }
            if (cursorOffset in segment.startOffsetInSource..segment.endOffsetInSource) {
                return index to (cursorOffset - segment.startOffsetInSource)
            }
        }
        val last = segments.last()
        return segments.lastIndex to last.content.plainText.length
    }

    /**
     * Extracts the line(s) covered by `[selectionStart, selectionEnd]` from a multi-line body paragraph
     * so applying a block-level type (e.g., Heading) promotes only the active line(s) to new row(s)
     * while leaving surrounding lines intact as separate body paragraphs.
     */
    fun extractLineRangeAtSelection(
        plainText: String,
        spans: List<InlineStyleSpan>,
        selectionStart: Int,
        selectionEnd: Int,
    ): ExtractedLineSplit {
        val normalized = InlineHtmlSanitizer.normalizeSpans(spans, plainText.length)
        val selMin = minOf(selectionStart, selectionEnd).coerceIn(0, plainText.length)
        val selMax = maxOf(selectionStart, selectionEnd).coerceIn(0, plainText.length)

        val lineStart = if (selMin == 0) {
            0
        } else {
            val prevNewline = plainText.lastIndexOf('\n', startIndex = selMin - 1)
            if (prevNewline == -1) 0 else prevNewline + 1
        }
        val lineEnd = plainText.indexOf('\n', startIndex = selMax).let { nextNewline ->
            if (nextNewline == -1) plainText.length else nextNewline
        }

        val before = if (lineStart > 0) {
            sliceRichText(plainText, normalized, 0, lineStart - 1)
        } else {
            null
        }
        val targetSlice = sliceRichText(plainText, normalized, lineStart, lineEnd)
        val after = if (lineEnd < plainText.length) {
            sliceRichText(plainText, normalized, lineEnd + 1, plainText.length)
        } else {
            null
        }

        val targetLines = splitParagraphAtNewlines(targetSlice.plainText, targetSlice.spans)
        val relativeSelStart = selMin - lineStart
        val relativeSelEnd = selMax - lineStart

        return if (targetLines.size <= 1) {
            ExtractedLineSplit(
                before = before,
                targetLines = targetLines,
                after = after,
                focusedTargetLineIndex = 0,
                selectionStartInFocusedLine = relativeSelStart.coerceIn(0, targetSlice.plainText.length),
                selectionEndInFocusedLine = relativeSelEnd.coerceIn(0, targetSlice.plainText.length),
            )
        } else {
            val lastLineLength = targetLines.last().plainText.length
            ExtractedLineSplit(
                before = before,
                targetLines = targetLines,
                after = after,
                focusedTargetLineIndex = targetLines.lastIndex,
                selectionStartInFocusedLine = lastLineLength,
                selectionEndInFocusedLine = lastLineLength,
            )
        }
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
