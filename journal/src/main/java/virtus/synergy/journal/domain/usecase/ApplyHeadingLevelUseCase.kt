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
import virtus.synergy.repository.model.note.InlineStyleSpan
import virtus.synergy.repository.model.note.NoteBlock

/**
 * Applies a heading level (`1..3`) or body (`null`) to the currently focused row.
 * When promoting a line inside a multi-line body paragraph to a heading, splits only the active
 * line(s) into distinct Heading row(s) so surrounding lines remain body paragraphs.
 */
class ApplyHeadingLevelUseCase(
    private val documentMapper: JournalNoteDocumentMapper,
    private val toolsStateMapper: JournalToolsStateMapper,
) {

    operator fun invoke(
        state: JournalDetailsState,
        preservedBlocks: List<PreservedNonTextBlock>,
        level: Int?,
    ): EditorMutationResult {
        val paragraphs = state.journalInfo.paragraph
        val focusedIndex = paragraphs.indexOfFirst { it.isFocused }
        if (focusedIndex == -1) {
            return EditorMutationResult(
                state = state.copy(isHeadingPickerVisible = false),
                preservedBlocks = preservedBlocks,
            )
        }

        val focusedParagraph = paragraphs[focusedIndex]
        val normalizedLevel = level?.coerceIn(
            NoteBlock.Heading.MIN_HEADING_LEVEL,
            NoteBlock.Heading.MAX_HEADING_LEVEL,
        )

        if (
            normalizedLevel != null &&
            focusedParagraph.headingLevel == null &&
            focusedParagraph.data.contains('\n')
        ) {
            return splitLineIntoHeading(
                state = state,
                preservedBlocks = preservedBlocks,
                focusedIndex = focusedIndex,
                focusedParagraph = focusedParagraph,
                headingLevel = normalizedLevel,
            )
        }

        val nextState = state.copy(
            journalInfo = state.journalInfo.copy(
                paragraph = paragraphs.map { paragraph ->
                    if (paragraph.index == focusedParagraph.index) {
                        paragraph.copy(headingLevel = normalizedLevel)
                    } else {
                        paragraph
                    }
                }
            ),
            activeHeadingLevel = normalizedLevel,
            isHeadingPickerVisible = false,
            focusRequestVersion = state.focusRequestVersion + 1,
            paragraphTools = toolsStateMapper.map(
                tools = state.paragraphTools,
                headingLevel = normalizedLevel,
                activeStyles = state.activeTypingStyles,
            ),
        )
        return EditorMutationResult(nextState, preservedBlocks)
    }

    private fun splitLineIntoHeading(
        state: JournalDetailsState,
        preservedBlocks: List<PreservedNonTextBlock>,
        focusedIndex: Int,
        focusedParagraph: Paragraph,
        headingLevel: Int,
    ): EditorMutationResult {
        val extracted = InlineSpanReducer.extractLineRangeAtSelection(
            plainText = focusedParagraph.data,
            spans = focusedParagraph.spans,
            selectionStart = focusedParagraph.textFieldValue.selection.start,
            selectionEnd = focusedParagraph.textFieldValue.selection.end,
        )

        val replacementRows = mutableListOf<Paragraph>()
        var reusedOriginalId = false

        fun buildRow(
            text: String,
            spans: List<InlineStyleSpan>,
            level: Int?,
            isFocused: Boolean,
            selection: TextRange,
        ): Paragraph = if (!reusedOriginalId) {
            reusedOriginalId = true
            focusedParagraph.copy(
                data = text,
                spans = spans,
                headingLevel = level,
                isFocused = isFocused,
                textFieldValue = TextFieldValue(text = text, selection = selection),
            )
        } else {
            Paragraph(
                data = text,
                spans = spans,
                headingLevel = level,
                isFocused = isFocused,
                textFieldValue = TextFieldValue(text = text, selection = selection),
            )
        }

        extracted.before?.let { before ->
            replacementRows.add(
                buildRow(
                    text = before.plainText,
                    spans = before.spans,
                    level = null,
                    isFocused = false,
                    selection = TextRange(before.plainText.length),
                )
            )
        }

        var focusedReplacement: Paragraph? = null
        extracted.targetLines.forEachIndexed { lineIdx, lineContent ->
            val isFocusedLine = lineIdx == extracted.focusedTargetLineIndex
            val selection = if (isFocusedLine) {
                TextRange(
                    start = extracted.selectionStartInFocusedLine.coerceIn(0, lineContent.plainText.length),
                    end = extracted.selectionEndInFocusedLine.coerceIn(0, lineContent.plainText.length),
                )
            } else {
                TextRange(lineContent.plainText.length)
            }
            val row = buildRow(
                text = lineContent.plainText,
                spans = lineContent.spans,
                level = headingLevel,
                isFocused = isFocusedLine,
                selection = selection,
            )
            if (isFocusedLine) {
                focusedReplacement = row
            }
            replacementRows.add(row)
        }

        extracted.after?.let { after ->
            replacementRows.add(
                buildRow(
                    text = after.plainText,
                    spans = after.spans,
                    level = null,
                    isFocused = false,
                    selection = TextRange(after.plainText.length),
                )
            )
        }

        val updatedPreserved = documentMapper.reanchorPreservedBlocks(
            preservedBlocks = preservedBlocks,
            fromBlockId = focusedParagraph.index,
            toBlockId = replacementRows.last().index,
        )

        val activeRow = focusedReplacement ?: replacementRows.first()
        val nextActiveStyles = InlineSpanReducer.resolveActiveStyles(
            spans = activeRow.spans,
            selectionStart = activeRow.textFieldValue.selection.start,
            selectionEnd = activeRow.textFieldValue.selection.end,
            textLength = activeRow.data.length,
        )

        val updatedList = state.journalInfo.paragraph
            .map { it.copy(isFocused = false) }
            .toMutableList()
        updatedList.removeAt(focusedIndex)
        updatedList.addAll(focusedIndex, replacementRows)

        val nextState = state.copy(
            journalInfo = state.journalInfo.copy(paragraph = updatedList),
            activeTypingStyles = nextActiveStyles,
            activeHeadingLevel = headingLevel,
            isHeadingPickerVisible = false,
            focusRequestVersion = state.focusRequestVersion + 1,
            paragraphTools = toolsStateMapper.map(
                tools = state.paragraphTools,
                headingLevel = headingLevel,
                activeStyles = nextActiveStyles,
            ),
        )
        return EditorMutationResult(nextState, updatedPreserved)
    }
}
