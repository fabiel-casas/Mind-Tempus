package virtus.synergy.journal.editor.editing

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

/**
 * Decoded result of an IME [TextFieldValue] update on an editable journal row.
 */
internal sealed interface RowImeEditResult {
    data object BackspaceAtStart : RowImeEditResult
    data class Updated(val value: TextFieldValue) : RowImeEditResult
}

/**
 * Pure-Kotlin IME adapter for non-first journal rows.
 *
 * Android soft keyboards (Gboard, Samsung Keyboard, SwiftKey) often send
 * `InputConnection.deleteSurroundingText(1, 0)` instead of hardware `KeyEvent.KEYCODE_DEL`,
 * which produces no `onValueChange` when the cursor is at offset `0` of a `TextField`.
 * Prepending an invisible zero-width sentinel (`\u200B`) strictly inside the IME field (stripped
 * visually by [virtus.synergy.journal.editor.formatting.StyledSpanVisualTransformation] and never persisted or
 * exposed in ViewModel state) guarantees soft-keyboard Backspace at offset `0` is detected reliably.
 */
internal object RowSentinelCodec {

    const val SENTINEL_CHAR: Char = '\u200B'

    fun wrapForIme(
        logicalValue: TextFieldValue,
        enableSentinel: Boolean,
    ): TextFieldValue {
        if (!enableSentinel) return logicalValue

        val wrappedText = SENTINEL_CHAR + logicalValue.text
        val wrappedSelection = TextRange(
            start = (logicalValue.selection.start + 1).coerceIn(1, wrappedText.length),
            end = (logicalValue.selection.end + 1).coerceIn(1, wrappedText.length),
        )
        val wrappedComposition = logicalValue.composition?.let { comp ->
            val start = (comp.start + 1).coerceIn(1, wrappedText.length)
            val end = (comp.end + 1).coerceIn(1, wrappedText.length)
            if (start < end) TextRange(start, end) else null
        }
        return TextFieldValue(
            text = wrappedText,
            selection = wrappedSelection,
            composition = wrappedComposition,
        )
    }

    fun decodeFromIme(
        previousLogical: TextFieldValue,
        rawIncoming: TextFieldValue,
        enableSentinel: Boolean,
    ): RowImeEditResult {
        val sentinelDeleted = enableSentinel && !rawIncoming.text.startsWith(SENTINEL_CHAR)
        val stripped = stripSentinelAndNormalizeLineEndings(rawIncoming)

        if (
            sentinelDeleted &&
            previousLogical.selection == TextRange(0) &&
            stripped.text == previousLogical.text
        ) {
            return RowImeEditResult.BackspaceAtStart
        }

        return RowImeEditResult.Updated(stripped)
    }

    /**
     * Strips any [SENTINEL_CHAR] occurrences and normalizes `\r\n` / `\r` line endings to `\n`,
     * mapping [TextFieldValue.selection] and [TextFieldValue.composition] accurately.
     */
    fun stripSentinelAndNormalizeLineEndings(value: TextFieldValue): TextFieldValue {
        val raw = value.text
        val needsCleaning = raw.indexOf(SENTINEL_CHAR) != -1 || raw.indexOf('\r') != -1
        if (!needsCleaning) return value

        val cleaned = StringBuilder(raw.length)
        val offsetMap = IntArray(raw.length + 1)
        var i = 0
        while (i < raw.length) {
            offsetMap[i] = cleaned.length
            when (val ch = raw[i]) {
                SENTINEL_CHAR -> {
                    i++
                }
                '\r' -> {
                    cleaned.append('\n')
                    if (i + 1 < raw.length && raw[i + 1] == '\n') {
                        offsetMap[i + 1] = cleaned.length
                        i += 2
                    } else {
                        i++
                    }
                }
                else -> {
                    cleaned.append(ch)
                    i++
                }
            }
        }
        offsetMap[raw.length] = cleaned.length

        val cleanedText = cleaned.toString()
        val mappedSelection = TextRange(
            start = offsetMap[value.selection.start.coerceIn(0, raw.length)],
            end = offsetMap[value.selection.end.coerceIn(0, raw.length)],
        )
        val mappedComposition = value.composition?.let { comp ->
            val start = offsetMap[comp.start.coerceIn(0, raw.length)]
            val end = offsetMap[comp.end.coerceIn(0, raw.length)]
            if (start < end) TextRange(start, end) else null
        }

        return TextFieldValue(
            text = cleanedText,
            selection = mappedSelection,
            composition = mappedComposition,
        )
    }
}
