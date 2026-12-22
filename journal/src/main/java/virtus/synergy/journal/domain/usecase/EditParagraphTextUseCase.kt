package virtus.synergy.journal.domain.usecase

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import virtus.synergy.journal.domain.mapper.EditorMutationResult
import virtus.synergy.journal.domain.mapper.JournalNoteDocumentMapper
import virtus.synergy.journal.domain.mapper.JournalToolsStateMapper
import virtus.synergy.journal.domain.mapper.PreservedNonTextBlock
import virtus.synergy.journal.extensions.InlineSpanReducer
import virtus.synergy.journal.extensions.RowSentinelCodec
import virtus.synergy.journal.extensions.SplitSegment
import virtus.synergy.journal.screens.journal.details.JournalDetailsState
import virtus.synergy.journal.screens.journal.details.Paragraph

/**
 * Applies text and cursor changes to a single editable row, handling:
 * - Cursor/selection-only movement with live toolbar style resolution.
 * - Inline span updates during typing, replacement, and deletion.
 * - Single Enter inside a Heading splitting immediately into a new body paragraph row.
 * - Single Enter inside a body paragraph staying as a soft `\n` line break, while double Enter
 *   (`\n\n`) or multi-paragraph paste splits transparently into new paragraph rows.
 */
class EditParagraphTextUseCase(
    private val documentMapper: JournalNoteDocumentMapper,
    private val toolsStateMapper: JournalToolsStateMapper,
) {

    operator fun invoke(
        state: JournalDetailsState,
        preservedBlocks: List<PreservedNonTextBlock>,
        targetParagraph: Paragraph,
        textField: TextFieldValue,
    ): EditorMutationResult {
        val currentParagraph = state.journalInfo.paragraph
            .firstOrNull { it.index == targetParagraph.index }
            ?: return EditorMutationResult(state, preservedBlocks)

        val cleanedField = RowSentinelCodec.stripSentinelAndNormalizeLineEndings(textField)

        // Selection / cursor movement only — no text mutation
        if (cleanedField.text == currentParagraph.data) {
            return handleSelectionOnlyChange(
                state = state,
                preservedBlocks = preservedBlocks,
                currentParagraph = currentParagraph,
                cleanedField = cleanedField,
            )
        }

        val updatedSpans = InlineSpanReducer.applyTextEdit(
            oldText = currentParagraph.data,
            oldSpans = currentParagraph.spans,
            newText = cleanedField.text,
            newCursorOffset = cleanedField.selection.start,
            activeTypingStyles = state.activeTypingStyles,
        )

        // Heading: single Enter immediately splits into a new body paragraph row below
        if (currentParagraph.headingLevel != null && cleanedField.text.contains('\n')) {
            val segments = InlineSpanReducer.splitHeadingAtNewline(
                plainText = cleanedField.text,
                spans = updatedSpans,
            )
            return applySplitSegments(
                state = state,
                preservedBlocks = preservedBlocks,
                sourceParagraph = currentParagraph,
                segments = segments,
                keepFirstHeadingLevel = true,
                cursorOffsetInSource = cleanedField.selection.start,
            )
        }

        // Body paragraph: double Enter (\n\n) splits transparently into new paragraph row(s);
        // single Enter (\n) remains a soft line break inside the same paragraph block.
        if (currentParagraph.headingLevel == null && cleanedField.text.contains("\n\n")) {
            val segments = InlineSpanReducer.splitParagraphAtBlankLines(
                plainText = cleanedField.text,
                spans = updatedSpans,
            )
            if (segments.size > 1) {
                return applySplitSegments(
                    state = state,
                    preservedBlocks = preservedBlocks,
                    sourceParagraph = currentParagraph,
                    segments = segments,
                    keepFirstHeadingLevel = false,
                    cursorOffsetInSource = cleanedField.selection.start,
                )
            }
        }

        val isInsertion = cleanedField.text.length >= currentParagraph.data.length
        val nextTypingStyles = if (isInsertion) {
            state.activeTypingStyles
        } else {
            InlineSpanReducer.resolveActiveStyles(
                spans = updatedSpans,
                selectionStart = cleanedField.selection.start,
                selectionEnd = cleanedField.selection.end,
                textLength = cleanedField.text.length,
            )
        }

        val nextState = state.copy(
            journalInfo = state.journalInfo.copy(
                paragraph = state.journalInfo.paragraph.map { paragraph ->
                    if (paragraph.index == currentParagraph.index) {
                        paragraph.copy(
                            data = cleanedField.text,
                            spans = updatedSpans,
                            isFocused = true,
                            textFieldValue = cleanedField,
                        )
                    } else {
                        paragraph.copy(isFocused = false)
                    }
                }
            ),
            activeTypingStyles = nextTypingStyles,
            activeHeadingLevel = currentParagraph.headingLevel,
            isHeadingPickerVisible = false,
            paragraphTools = toolsStateMapper.map(
                tools = state.paragraphTools,
                headingLevel = currentParagraph.headingLevel,
                activeStyles = nextTypingStyles,
            ),
        )
        return EditorMutationResult(nextState, preservedBlocks)
    }

    private fun handleSelectionOnlyChange(
        state: JournalDetailsState,
        preservedBlocks: List<PreservedNonTextBlock>,
        currentParagraph: Paragraph,
        cleanedField: TextFieldValue,
    ): EditorMutationResult {
        if (cleanedField.selection == currentParagraph.textFieldValue.selection && currentParagraph.isFocused) {
            return EditorMutationResult(state, preservedBlocks)
        }
        val activeStyles = InlineSpanReducer.resolveActiveStyles(
            spans = currentParagraph.spans,
            selectionStart = cleanedField.selection.start,
            selectionEnd = cleanedField.selection.end,
            textLength = currentParagraph.data.length,
        )
        val nextState = state.copy(
            journalInfo = state.journalInfo.copy(
                paragraph = state.journalInfo.paragraph.map { paragraph ->
                    if (paragraph.index == currentParagraph.index) {
                        paragraph.copy(
                            isFocused = true,
                            textFieldValue = cleanedField,
                        )
                    } else {
                        paragraph.copy(isFocused = false)
                    }
                }
            ),
            activeTypingStyles = activeStyles,
            activeHeadingLevel = currentParagraph.headingLevel,
            isHeadingPickerVisible = false,
            paragraphTools = toolsStateMapper.map(
                tools = state.paragraphTools,
                headingLevel = currentParagraph.headingLevel,
                activeStyles = activeStyles,
            ),
        )
        return EditorMutationResult(nextState, preservedBlocks)
    }

    private fun applySplitSegments(
        state: JournalDetailsState,
        preservedBlocks: List<PreservedNonTextBlock>,
        sourceParagraph: Paragraph,
        segments: List<SplitSegment>,
        keepFirstHeadingLevel: Boolean,
        cursorOffsetInSource: Int,
    ): EditorMutationResult {
        if (segments.isEmpty()) return EditorMutationResult(state, preservedBlocks)

        val index = state.journalInfo.paragraph.indexOfFirst { it.index == sourceParagraph.index }
        if (index == -1) return EditorMutationResult(state, preservedBlocks)

        val (focusedSegmentIdx, cursorOffsetInFocused) = InlineSpanReducer.resolveCursorInSegments(
            segments = segments,
            cursorOffset = cursorOffsetInSource,
        )

        val builtParagraphs = segments.mapIndexed { segIdx, segment ->
            val isFirst = segIdx == 0
            val isFocused = segIdx == focusedSegmentIdx
            val text = segment.content.plainText
            val cursor = if (isFocused) cursorOffsetInFocused.coerceIn(0, text.length) else text.length
            val headingLevel = if (isFirst && keepFirstHeadingLevel) sourceParagraph.headingLevel else null
            if (isFirst) {
                sourceParagraph.copy(
                    data = text,
                    spans = segment.content.spans,
                    isFocused = isFocused,
                    headingLevel = headingLevel,
                    textFieldValue = TextFieldValue(
                        text = text,
                        selection = TextRange(cursor),
                    ),
                )
            } else {
                Paragraph(
                    data = text,
                    spans = segment.content.spans,
                    isFocused = isFocused,
                    headingLevel = headingLevel,
                    textFieldValue = TextFieldValue(
                        text = text,
                        selection = TextRange(cursor),
                    ),
                )
            }
        }

        val updatedPreserved = documentMapper.reanchorPreservedBlocks(
            preservedBlocks = preservedBlocks,
            fromBlockId = sourceParagraph.index,
            toBlockId = builtParagraphs.last().index,
        )

        val focusedParagraph = builtParagraphs[focusedSegmentIdx]
        val nextActiveStyles = InlineSpanReducer.resolveActiveStyles(
            spans = focusedParagraph.spans,
            selectionStart = focusedParagraph.textFieldValue.selection.start,
            selectionEnd = focusedParagraph.textFieldValue.selection.end,
            textLength = focusedParagraph.data.length,
        )

        val newParagraphs = state.journalInfo.paragraph
            .map { it.copy(isFocused = false) }
            .toMutableList()
        newParagraphs[index] = builtParagraphs.first()
        if (builtParagraphs.size > 1) {
            newParagraphs.addAll(index + 1, builtParagraphs.drop(1))
        }

        val nextState = state.copy(
            journalInfo = state.journalInfo.copy(paragraph = newParagraphs),
            activeTypingStyles = nextActiveStyles,
            activeHeadingLevel = focusedParagraph.headingLevel,
            isHeadingPickerVisible = false,
            focusRequestVersion = state.focusRequestVersion + 1,
            paragraphTools = toolsStateMapper.map(
                tools = state.paragraphTools,
                headingLevel = focusedParagraph.headingLevel,
                activeStyles = nextActiveStyles,
            ),
        )
        return EditorMutationResult(nextState, updatedPreserved)
    }
}
