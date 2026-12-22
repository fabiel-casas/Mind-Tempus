package virtus.synergy.journal.domain.usecase

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import virtus.synergy.journal.domain.mapper.EditorMutationResult
import virtus.synergy.journal.domain.mapper.JournalNoteDocumentMapper
import virtus.synergy.journal.domain.mapper.JournalToolsStateMapper
import virtus.synergy.journal.domain.mapper.PreservedNonTextBlock
import virtus.synergy.journal.extensions.InlineSpanReducer
import virtus.synergy.journal.screens.journal.details.JournalDetailsState
import virtus.synergy.journal.screens.journal.details.Paragraph

/**
 * Handles pressing Backspace at offset `0` of a journal row:
 * - Row `0`: safe no-op.
 * - Empty non-first row: removes the row and focuses the end of the previous row.
 * - Non-empty row after a Heading with multiple lines: pulls only the first line into the Heading
 *   so headings remain single-line while preserving remaining body lines below.
 * - Any other non-empty non-first row: merges text and spans onto the previous row at the exact
 *   join boundary and re-anchors any preserved multimodal blocks.
 */
class MergeParagraphOnBackspaceUseCase(
    private val documentMapper: JournalNoteDocumentMapper,
    private val toolsStateMapper: JournalToolsStateMapper,
) {

    operator fun invoke(
        state: JournalDetailsState,
        preservedBlocks: List<PreservedNonTextBlock>,
        paragraphId: String,
    ): EditorMutationResult {
        val paragraphs = state.journalInfo.paragraph
        val index = paragraphs.indexOfFirst { it.index == paragraphId }
        if (index <= 0) return EditorMutationResult(state, preservedBlocks)

        val previous = paragraphs[index - 1]
        val current = paragraphs[index]

        if (previous.headingLevel != null && current.data.contains('\n')) {
            return mergeFirstLineIntoHeading(
                state = state,
                preservedBlocks = preservedBlocks,
                previousIndex = index - 1,
                previous = previous,
                current = current,
            )
        }

        val joinOffset = previous.data.length
        val merged = if (current.data.isEmpty()) {
            previous.copy(
                isFocused = true,
                textFieldValue = TextFieldValue(
                    text = previous.data,
                    selection = TextRange(joinOffset),
                ),
            )
        } else {
            val mergedContent = InlineSpanReducer.mergeRichText(
                firstText = previous.data,
                firstSpans = previous.spans,
                secondText = current.data,
                secondSpans = current.spans,
            )
            previous.copy(
                data = mergedContent.plainText,
                spans = mergedContent.spans,
                isFocused = true,
                textFieldValue = TextFieldValue(
                    text = mergedContent.plainText,
                    selection = TextRange(joinOffset),
                ),
            )
        }

        val updatedPreserved = documentMapper.reanchorPreservedBlocks(
            preservedBlocks = preservedBlocks,
            fromBlockId = current.index,
            toBlockId = previous.index,
        )

        val activeStyles = InlineSpanReducer.resolveActiveStyles(
            spans = merged.spans,
            selectionStart = joinOffset,
            selectionEnd = joinOffset,
            textLength = merged.data.length,
        )

        val updatedList = paragraphs
            .map { it.copy(isFocused = false) }
            .toMutableList()
        updatedList[index - 1] = merged
        updatedList.removeAt(index)

        val nextState = state.copy(
            journalInfo = state.journalInfo.copy(paragraph = updatedList),
            activeTypingStyles = activeStyles,
            activeHeadingLevel = merged.headingLevel,
            isHeadingPickerVisible = false,
            focusRequestVersion = state.focusRequestVersion + 1,
            paragraphTools = toolsStateMapper.map(
                tools = state.paragraphTools,
                headingLevel = merged.headingLevel,
                activeStyles = activeStyles,
            ),
        )
        return EditorMutationResult(nextState, updatedPreserved)
    }

    private fun mergeFirstLineIntoHeading(
        state: JournalDetailsState,
        preservedBlocks: List<PreservedNonTextBlock>,
        previousIndex: Int,
        previous: Paragraph,
        current: Paragraph,
    ): EditorMutationResult {
        val firstNewline = current.data.indexOf('\n')
        val firstLine = InlineSpanReducer.sliceRichText(
            plainText = current.data,
            spans = current.spans,
            start = 0,
            end = firstNewline,
        )
        val remaining = InlineSpanReducer.sliceRichText(
            plainText = current.data,
            spans = current.spans,
            start = firstNewline + 1,
            end = current.data.length,
        )
        val joinOffset = previous.data.length
        val mergedHeading = InlineSpanReducer.mergeRichText(
            firstText = previous.data,
            firstSpans = previous.spans,
            secondText = firstLine.plainText,
            secondSpans = firstLine.spans,
        )
        val updatedPrevious = previous.copy(
            data = mergedHeading.plainText,
            spans = mergedHeading.spans,
            isFocused = true,
            textFieldValue = TextFieldValue(
                text = mergedHeading.plainText,
                selection = TextRange(joinOffset),
            ),
        )
        val updatedCurrent = current.copy(
            data = remaining.plainText,
            spans = remaining.spans,
            isFocused = false,
            textFieldValue = TextFieldValue(
                text = remaining.plainText,
                selection = TextRange(0),
            ),
        )
        val activeStyles = InlineSpanReducer.resolveActiveStyles(
            spans = updatedPrevious.spans,
            selectionStart = joinOffset,
            selectionEnd = joinOffset,
            textLength = updatedPrevious.data.length,
        )

        val updatedList = state.journalInfo.paragraph
            .map { it.copy(isFocused = false) }
            .toMutableList()
        updatedList[previousIndex] = updatedPrevious
        updatedList[previousIndex + 1] = updatedCurrent

        val nextState = state.copy(
            journalInfo = state.journalInfo.copy(paragraph = updatedList),
            activeTypingStyles = activeStyles,
            activeHeadingLevel = updatedPrevious.headingLevel,
            isHeadingPickerVisible = false,
            focusRequestVersion = state.focusRequestVersion + 1,
            paragraphTools = toolsStateMapper.map(
                tools = state.paragraphTools,
                headingLevel = updatedPrevious.headingLevel,
                activeStyles = activeStyles,
            ),
        )
        return EditorMutationResult(nextState, preservedBlocks)
    }
}
