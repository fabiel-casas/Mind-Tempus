package virtus.synergy.repository.model.note

/**
 * Canonical inline rich-text styles supported inside journal `contentHtml` and `captionHtml` fields.
 * Declaration order defines deterministic outer-to-inner HTML tag nesting (`<b>` -> `<i>` -> `<u>` -> `<s>`).
 */
enum class InlineTextStyle(
    val openTag: String,
    val closeTag: String,
) {
    BOLD("<b>", "</b>"),
    ITALIC("<i>", "</i>"),
    UNDERLINE("<u>", "</u>"),
    STRIKETHROUGH("<s>", "</s>"),
}

/**
 * Half-open character range `[start, end)` styled with [style] in a plain-text string.
 */
data class InlineStyleSpan(
    val start: Int,
    val end: Int,
    val style: InlineTextStyle,
)

/**
 * Pure-Kotlin representation of a rich-text block's plain text and normalized inline style spans.
 */
data class RichTextContent(
    val plainText: String,
    val spans: List<InlineStyleSpan> = emptyList(),
)

/**
 * Lossless, pure-Kotlin codec and sanitizer for MindTempus's allowlisted inline HTML subset
 * (`<b>`, `<i>`, `<u>`, `<s>`, plus legacy `<strike>`, `<strong>`, `<em>`, `<del>` on decode)
 * with `&`, `<`, `>` entity escaping.
 */
object InlineHtmlSanitizer {

    private enum class SupportedTag(
        val token: String,
        val style: InlineTextStyle,
        val isClosing: Boolean,
    ) {
        BoldOpen("<b>", InlineTextStyle.BOLD, false),
        BoldClose("</b>", InlineTextStyle.BOLD, true),
        StrongOpen("<strong>", InlineTextStyle.BOLD, false),
        StrongClose("</strong>", InlineTextStyle.BOLD, true),
        ItalicOpen("<i>", InlineTextStyle.ITALIC, false),
        ItalicClose("</i>", InlineTextStyle.ITALIC, true),
        EmOpen("<em>", InlineTextStyle.ITALIC, false),
        EmClose("</em>", InlineTextStyle.ITALIC, true),
        UnderlineOpen("<u>", InlineTextStyle.UNDERLINE, false),
        UnderlineClose("</u>", InlineTextStyle.UNDERLINE, true),
        StrikeShortOpen("<s>", InlineTextStyle.STRIKETHROUGH, false),
        StrikeShortClose("</s>", InlineTextStyle.STRIKETHROUGH, true),
        StrikeLegacyOpen("<strike>", InlineTextStyle.STRIKETHROUGH, false),
        StrikeLegacyClose("</strike>", InlineTextStyle.STRIKETHROUGH, true),
        DelOpen("<del>", InlineTextStyle.STRIKETHROUGH, false),
        DelClose("</del>", InlineTextStyle.STRIKETHROUGH, true);

        val length: Int get() = token.length
    }

    private enum class SupportedEntity(
        val token: String,
        val decoded: Char,
    ) {
        Amp("&amp;", '&'),
        Lt("&lt;", '<'),
        Gt("&gt;", '>');

        val length: Int get() = token.length
    }

    fun decode(rawHtml: String): RichTextContent {
        if (rawHtml.isEmpty()) return RichTextContent(plainText = "")

        val plainBuilder = StringBuilder(rawHtml.length)
        val styleCount = InlineTextStyle.entries.size
        val depths = IntArray(styleCount)
        val activeStarts = IntArray(styleCount) { -1 }
        val collectedSpans = mutableListOf<InlineStyleSpan>()

        var index = 0
        while (index < rawHtml.length) {
            val matchedTag = matchTag(rawHtml, index)
            if (matchedTag != null) {
                val styleOrdinal = matchedTag.style.ordinal
                val plainPos = plainBuilder.length
                if (matchedTag.isClosing) {
                    if (depths[styleOrdinal] > 0) {
                        depths[styleOrdinal]--
                        if (depths[styleOrdinal] == 0) {
                            val start = activeStarts[styleOrdinal]
                            if (start in 0 until plainPos) {
                                collectedSpans.add(InlineStyleSpan(start, plainPos, matchedTag.style))
                            }
                            activeStarts[styleOrdinal] = -1
                        }
                    }
                } else {
                    if (depths[styleOrdinal] == 0) {
                        activeStarts[styleOrdinal] = plainPos
                    }
                    depths[styleOrdinal]++
                }
                index += matchedTag.length
            } else {
                val matchedEntity = matchEntity(rawHtml, index)
                if (matchedEntity != null) {
                    plainBuilder.append(matchedEntity.decoded)
                    index += matchedEntity.length
                } else {
                    plainBuilder.append(rawHtml[index])
                    index++
                }
            }
        }

        val finalLength = plainBuilder.length
        for (style in InlineTextStyle.entries) {
            val styleOrdinal = style.ordinal
            val start = activeStarts[styleOrdinal]
            if (depths[styleOrdinal] > 0 && start in 0 until finalLength) {
                collectedSpans.add(InlineStyleSpan(start, finalLength, style))
            }
        }

        return RichTextContent(
            plainText = plainBuilder.toString(),
            spans = normalizeSpans(collectedSpans, finalLength),
        )
    }

    fun encode(plainText: String, spans: List<InlineStyleSpan>): String {
        if (plainText.isEmpty()) return ""
        val normalized = normalizeSpans(spans, plainText.length)
        if (normalized.isEmpty()) return escapeText(plainText)

        val boundaries = sortedSetOf(0, plainText.length)
        for (span in normalized) {
            boundaries.add(span.start)
            boundaries.add(span.end)
        }
        val points = boundaries.toList()

        val result = StringBuilder(plainText.length + normalized.size * 8)
        val openStack = mutableListOf<InlineTextStyle>()

        for (i in 0 until points.lastIndex) {
            val segStart = points[i]
            val segEnd = points[i + 1]
            if (segStart >= segEnd) continue

            val targetStyles = normalized
                .filter { it.start <= segStart && it.end >= segEnd }
                .mapTo(mutableSetOf()) { it.style }

            var closeFromIndex = openStack.size
            for (stackIdx in openStack.indices) {
                val openStyle = openStack[stackIdx]
                val needsClose = openStyle !in targetStyles ||
                    targetStyles.any { it !in openStack && it.ordinal < openStyle.ordinal }
                if (needsClose) {
                    closeFromIndex = stackIdx
                    break
                }
            }

            for (stackIdx in openStack.lastIndex downTo closeFromIndex) {
                result.append(openStack.removeAt(stackIdx).closeTag)
            }

            for (style in InlineTextStyle.entries) {
                if (style in targetStyles && style !in openStack) {
                    result.append(style.openTag)
                    openStack.add(style)
                }
            }

            result.append(escapeText(plainText.substring(segStart, segEnd)))
        }

        for (stackIdx in openStack.lastIndex downTo 0) {
            result.append(openStack[stackIdx].closeTag)
        }

        return result.toString()
    }

    fun normalize(rawHtml: String): String {
        val decoded = decode(rawHtml)
        return encode(decoded.plainText, decoded.spans)
    }

    fun stripToPlainText(rawHtml: String): String = decode(rawHtml).plainText

    fun escapeText(plainText: String): String {
        if (plainText.isEmpty()) return ""
        val builder = StringBuilder(plainText.length)
        for (ch in plainText) {
            when (ch) {
                '&' -> builder.append("&amp;")
                '<' -> builder.append("&lt;")
                '>' -> builder.append("&gt;")
                else -> builder.append(ch)
            }
        }
        return builder.toString()
    }

    fun normalizeSpans(
        spans: List<InlineStyleSpan>,
        textLength: Int,
    ): List<InlineStyleSpan> {
        if (spans.isEmpty() || textLength <= 0) return emptyList()

        val result = mutableListOf<InlineStyleSpan>()
        for (style in InlineTextStyle.entries) {
            val byStyle = spans
                .asSequence()
                .filter { it.style == style }
                .map { span ->
                    val s = span.start.coerceIn(0, textLength)
                    val e = span.end.coerceIn(0, textLength)
                    if (s <= e) InlineStyleSpan(s, e, style) else InlineStyleSpan(e, s, style)
                }
                .filter { it.start < it.end }
                .sortedWith(compareBy<InlineStyleSpan> { it.start }.thenBy { it.end })
                .toList()

            if (byStyle.isEmpty()) continue

            var current = byStyle.first()
            for (i in 1 until byStyle.size) {
                val next = byStyle[i]
                if (next.start <= current.end) {
                    current = current.copy(end = maxOf(current.end, next.end))
                } else {
                    result.add(current)
                    current = next
                }
            }
            result.add(current)
        }

        return result.sortedWith(
            compareBy<InlineStyleSpan> { it.start }
                .thenBy { it.end }
                .thenBy { it.style.ordinal }
        )
    }

    private fun matchTag(text: String, startIndex: Int): SupportedTag? {
        if (text[startIndex] != '<') return null
        return SupportedTag.entries.firstOrNull { tag ->
            text.regionMatches(
                thisOffset = startIndex,
                other = tag.token,
                otherOffset = 0,
                length = tag.length,
                ignoreCase = true,
            )
        }
    }

    private fun matchEntity(text: String, startIndex: Int): SupportedEntity? {
        if (text[startIndex] != '&') return null
        return SupportedEntity.entries.firstOrNull { entity ->
            text.regionMatches(
                thisOffset = startIndex,
                other = entity.token,
                otherOffset = 0,
                length = entity.length,
                ignoreCase = true,
            )
        }
    }
}
