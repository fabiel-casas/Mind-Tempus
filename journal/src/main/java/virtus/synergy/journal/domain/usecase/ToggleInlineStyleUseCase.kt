package virtus.synergy.journal.domain.usecase

import virtus.synergy.journal.domain.mapper.JournalToolsStateMapper
import virtus.synergy.journal.extensions.InlineSpanReducer
import virtus.synergy.journal.screens.journal.details.JournalDetailsState
import virtus.synergy.repository.model.note.InlineTextStyle

/**
 * Toggles an inline rich-text style (`Bold`, `Italic`, `Underline`, `Strikethrough`) on either
 * the active typing mode (when selection is collapsed) or the selected character range.
 */
class ToggleInlineStyleUseCase(
    private val toolsStateMapper: JournalToolsStateMapper,
) {

    operator fun invoke(
        state: JournalDetailsState,
        style: InlineTextStyle,
    ): JournalDetailsState {
        val focusedParagraph = state.journalInfo.paragraph.firstOrNull { it.isFocused }
            ?: return state

        val selection = focusedParagraph.textFieldValue.selection
        return if (selection.collapsed) {
            val nextTypingStyles = if (style in state.activeTypingStyles) {
                state.activeTypingStyles - style
            } else {
                state.activeTypingStyles + style
            }
            state.copy(
                activeTypingStyles = nextTypingStyles,
                isHeadingPickerVisible = false,
                focusRequestVersion = state.focusRequestVersion + 1,
                paragraphTools = toolsStateMapper.map(
                    tools = state.paragraphTools,
                    headingLevel = focusedParagraph.headingLevel,
                    activeStyles = nextTypingStyles,
                ),
            )
        } else {
            val nextSpans = InlineSpanReducer.toggleStyleOnRange(
                spans = focusedParagraph.spans,
                style = style,
                selectionStart = selection.start,
                selectionEnd = selection.end,
                textLength = focusedParagraph.data.length,
            )
            val nextActiveStyles = InlineSpanReducer.resolveActiveStyles(
                spans = nextSpans,
                selectionStart = selection.start,
                selectionEnd = selection.end,
                textLength = focusedParagraph.data.length,
            )
            state.copy(
                journalInfo = state.journalInfo.copy(
                    paragraph = state.journalInfo.paragraph.map { paragraph ->
                        if (paragraph.index == focusedParagraph.index) {
                            paragraph.copy(spans = nextSpans)
                        } else {
                            paragraph
                        }
                    }
                ),
                activeTypingStyles = nextActiveStyles,
                isHeadingPickerVisible = false,
                focusRequestVersion = state.focusRequestVersion + 1,
                paragraphTools = toolsStateMapper.map(
                    tools = state.paragraphTools,
                    headingLevel = focusedParagraph.headingLevel,
                    activeStyles = nextActiveStyles,
                ),
            )
        }
    }
}
