package virtus.synergy.journal.editor.editing

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import virtus.synergy.journal.editor.JournalDetailsState
import virtus.synergy.journal.editor.Paragraph
import virtus.synergy.journal.editor.formatting.InlineSpanReducer

/**
 * Coordinates focus transitions across editable journal rows (focusing a specific row, focusing
 * the trailing row when tapping blank canvas space, and inserting a new blank row).
 */
class FocusParagraphUseCase {

    fun focusParagraph(
        state: JournalDetailsState,
        targetParagraph: Paragraph,
        cursorSelection: TextRange,
        isFocused: Boolean,
    ): JournalDetailsState {
        if (!isFocused) return state
        val currentParagraph = state.journalInfo.paragraph
            .firstOrNull { it.index == targetParagraph.index }
            ?: return state

        val safeSelection = TextRange(
            start = cursorSelection.start.coerceIn(0, currentParagraph.data.length),
            end = cursorSelection.end.coerceIn(0, currentParagraph.data.length),
        )
        val activeStyles = InlineSpanReducer.resolveActiveStyles(
            spans = currentParagraph.spans,
            selectionStart = safeSelection.start,
            selectionEnd = safeSelection.end,
            textLength = currentParagraph.data.length,
        )

        return state.copy(
            journalInfo = state.journalInfo.copy(
                paragraph = state.journalInfo.paragraph.map { paragraph ->
                    if (paragraph.index == currentParagraph.index) {
                        paragraph.copy(
                            isFocused = true,
                            textFieldValue = paragraph.textFieldValue.copy(selection = safeSelection),
                        )
                    } else {
                        paragraph.copy(isFocused = false)
                    }
                }
            ),
            activeTypingStyles = activeStyles,
        )
    }

    fun focusLastParagraph(state: JournalDetailsState): JournalDetailsState {
        val last = state.journalInfo.paragraph.lastOrNull() ?: return state
        val endOffset = last.data.length
        val activeStyles = InlineSpanReducer.resolveActiveStyles(
            spans = last.spans,
            selectionStart = endOffset,
            selectionEnd = endOffset,
            textLength = last.data.length,
        )
        return state.copy(
            journalInfo = state.journalInfo.copy(
                paragraph = state.journalInfo.paragraph.map { paragraph ->
                    if (paragraph.index == last.index) {
                        paragraph.copy(
                            isFocused = true,
                            textFieldValue = TextFieldValue(
                                text = paragraph.data,
                                selection = TextRange(endOffset),
                            ),
                        )
                    } else {
                        paragraph.copy(isFocused = false)
                    }
                }
            ),
            activeTypingStyles = activeStyles,
            focusRequestVersion = state.focusRequestVersion + 1,
        )
    }

    fun addNewRow(
        state: JournalDetailsState,
        afterIndex: Int,
    ): JournalDetailsState {
        val newParagraphs = state.journalInfo.paragraph
            .map { it.copy(isFocused = false) }
            .toMutableList()
            .apply {
                val insertIndex = (afterIndex + 1).coerceIn(0, size)
                add(
                    insertIndex,
                    Paragraph(
                        data = "",
                        spans = emptyList(),
                        isFocused = true,
                        headingLevel = null,
                        textFieldValue = TextFieldValue(""),
                    ),
                )
            }
        return state.copy(
            journalInfo = state.journalInfo.copy(paragraph = newParagraphs),
            activeTypingStyles = emptySet(),
            focusRequestVersion = state.focusRequestVersion + 1,
        )
    }
}
