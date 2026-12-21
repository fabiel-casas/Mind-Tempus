package virtus.synergy.journal.screens.journal.details

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import virtus.synergy.core.mvi.MviViewModel
import virtus.synergy.core.resultCatching
import virtus.synergy.core.toDayMonthYearTime
import virtus.synergy.journal.extensions.InlineSpanReducer
import virtus.synergy.repository.JournalRepository
import virtus.synergy.repository.model.note.CURRENT_NOTE_SCHEMA_VERSION
import virtus.synergy.repository.model.note.InlineHtmlSanitizer
import virtus.synergy.repository.model.note.InlineTextStyle
import virtus.synergy.repository.model.note.JournalNoteDocument
import virtus.synergy.repository.model.note.NoteBlock

class JournalDetailsViewModel(
    private val journalRepository: JournalRepository,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : MviViewModel<JournalDetailsState, JournalDetailsIntent, JournalDetailsEffect>(
    initialState = JournalDetailsState()
) {

    private data class PreservedBlock(
        val afterTextBlockId: String?,
        val block: NoteBlock,
    )

    private var journalId: String = ""
    private var preservedNonTextBlocks: List<PreservedBlock> = emptyList()

    override fun onIntent(intent: JournalDetailsIntent) {
        when (intent) {
            is JournalDetailsIntent.LoadJournal -> loadJournal(intent.journalId)
            is JournalDetailsIntent.ParagraphTextChanged -> onParagraphTextChanged(
                targetParagraph = intent.paragraph,
                textField = intent.textField,
            )
            is JournalDetailsIntent.ParagraphFocusChanged -> onParagraphFocusChanged(
                targetParagraph = intent.paragraph,
                cursorSelection = intent.cursorSelection,
                isFocused = intent.isFocused,
            )
            is JournalDetailsIntent.AddNewRow -> onAddNewRow(intent.index)
            is JournalDetailsIntent.ToolActionSelected -> onToolActionSelected(intent.tool)
            is JournalDetailsIntent.HeadingLevelSelected -> onHeadingLevelSelected(intent.level)
            JournalDetailsIntent.HeadingPickerDismissed -> updateState {
                copy(isHeadingPickerVisible = false)
            }
            JournalDetailsIntent.SaveClicked -> onSaveJournalNotes()
            JournalDetailsIntent.BackClicked -> emitEffect(JournalDetailsEffect.NavigateBack)
        }
    }

    private fun loadJournal(journalId: String) {
        viewModelScope.launch(ioDispatcher) {
            resultCatching {
                journalRepository.getOrCreateEntry(journalId)
            }.onSuccess { entry ->
                this@JournalDetailsViewModel.journalId = entry.id
                val (loadedParagraphs, nonTextBlocks) = mapDocumentToEditorState(entry.noteDocument)
                preservedNonTextBlocks = nonTextBlocks

                val paragraphsWithFocus = loadedParagraphs.mapIndexed { idx, paragraph ->
                    paragraph.copy(isFocused = idx == 0)
                }
                val first = paragraphsWithFocus.first()
                val initialActiveStyles = InlineSpanReducer.resolveActiveStyles(
                    spans = first.spans,
                    selectionStart = first.textFieldValue.selection.start,
                    selectionEnd = first.textFieldValue.selection.end,
                    textLength = first.data.length,
                )

                updateState {
                    copy(
                        journalInfo = JournalInfo(
                            title = entry.creationTime.toDayMonthYearTime(),
                            paragraph = paragraphsWithFocus,
                            emoji = entry.emoji,
                            emotionalIndex = entry.emotionalLevel,
                        ),
                        activeTypingStyles = initialActiveStyles,
                        activeHeadingLevel = first.headingLevel,
                        isHeadingPickerVisible = false,
                        paragraphTools = buildToolsState(
                            tools = paragraphTools,
                            headingLevel = first.headingLevel,
                            activeStyles = initialActiveStyles,
                        ),
                    )
                }
            }
        }
    }

    private fun onParagraphTextChanged(targetParagraph: Paragraph, textField: TextFieldValue) {
        val currentParagraph = currentState.journalInfo.paragraph
            .firstOrNull { it.index == targetParagraph.index }
            ?: return

        // Selection / cursor movement only — no text mutation
        if (textField.text == currentParagraph.data) {
            if (textField.selection == currentParagraph.textFieldValue.selection && currentParagraph.isFocused) {
                return
            }
            val activeStyles = InlineSpanReducer.resolveActiveStyles(
                spans = currentParagraph.spans,
                selectionStart = textField.selection.start,
                selectionEnd = textField.selection.end,
                textLength = currentParagraph.data.length,
            )
            updateState {
                copy(
                    journalInfo = journalInfo.copy(
                        paragraph = journalInfo.paragraph.map { paragraph ->
                            if (paragraph.index == currentParagraph.index) {
                                paragraph.copy(
                                    isFocused = true,
                                    textFieldValue = textField,
                                )
                            } else {
                                paragraph.copy(isFocused = false)
                            }
                        }
                    ),
                    activeTypingStyles = activeStyles,
                    activeHeadingLevel = currentParagraph.headingLevel,
                    isHeadingPickerVisible = false,
                    paragraphTools = buildToolsState(
                        tools = paragraphTools,
                        headingLevel = currentParagraph.headingLevel,
                        activeStyles = activeStyles,
                    ),
                )
            }
            return
        }

        val updatedSpans = InlineSpanReducer.applyTextEdit(
            oldText = currentParagraph.data,
            oldSpans = currentParagraph.spans,
            newText = textField.text,
            newCursorOffset = textField.selection.start,
            activeTypingStyles = currentState.activeTypingStyles,
        )

        if (textField.text.contains('\n')) {
            val splitLines = InlineSpanReducer.splitParagraphAtNewlines(
                plainText = textField.text,
                spans = updatedSpans,
            )
            val firstLine = splitLines.first()
            val updatedFirst = currentParagraph.copy(
                data = firstLine.plainText,
                spans = firstLine.spans,
                isFocused = false,
                textFieldValue = TextFieldValue(
                    text = firstLine.plainText,
                    selection = TextRange(firstLine.plainText.length),
                ),
            )

            val addedParagraphs = splitLines.drop(1).mapIndexed { offset, line ->
                val isLastAdded = offset == splitLines.size - 2
                val cursorOffset = if (splitLines.size == 2) 0 else line.plainText.length
                Paragraph(
                    data = line.plainText,
                    spans = line.spans,
                    isFocused = isLastAdded,
                    headingLevel = null,
                    textFieldValue = TextFieldValue(
                        text = line.plainText,
                        selection = TextRange(cursorOffset),
                    ),
                )
            }

            val focusedAdded = addedParagraphs.last()
            val nextActiveStyles = InlineSpanReducer.resolveActiveStyles(
                spans = focusedAdded.spans,
                selectionStart = focusedAdded.textFieldValue.selection.start,
                selectionEnd = focusedAdded.textFieldValue.selection.end,
                textLength = focusedAdded.data.length,
            )

            updateState {
                val index = journalInfo.paragraph.indexOfFirst { it.index == currentParagraph.index }
                if (index == -1) {
                    this
                } else {
                    val newParagraphs = journalInfo.paragraph
                        .map { it.copy(isFocused = false) }
                        .toMutableList()
                    newParagraphs[index] = updatedFirst
                    newParagraphs.addAll(index + 1, addedParagraphs)
                    copy(
                        journalInfo = journalInfo.copy(paragraph = newParagraphs),
                        activeTypingStyles = nextActiveStyles,
                        activeHeadingLevel = focusedAdded.headingLevel,
                        isHeadingPickerVisible = false,
                        paragraphTools = buildToolsState(
                            tools = paragraphTools,
                            headingLevel = focusedAdded.headingLevel,
                            activeStyles = nextActiveStyles,
                        ),
                    )
                }
            }
            return
        }

        val isInsertion = textField.text.length >= currentParagraph.data.length
        val nextTypingStyles = if (isInsertion) {
            currentState.activeTypingStyles
        } else {
            InlineSpanReducer.resolveActiveStyles(
                spans = updatedSpans,
                selectionStart = textField.selection.start,
                selectionEnd = textField.selection.end,
                textLength = textField.text.length,
            )
        }

        updateState {
            copy(
                journalInfo = journalInfo.copy(
                    paragraph = journalInfo.paragraph.map { paragraph ->
                        if (paragraph.index == currentParagraph.index) {
                            paragraph.copy(
                                data = textField.text,
                                spans = updatedSpans,
                                isFocused = true,
                                textFieldValue = textField,
                            )
                        } else {
                            paragraph.copy(isFocused = false)
                        }
                    }
                ),
                activeTypingStyles = nextTypingStyles,
                activeHeadingLevel = currentParagraph.headingLevel,
                isHeadingPickerVisible = false,
                paragraphTools = buildToolsState(
                    tools = paragraphTools,
                    headingLevel = currentParagraph.headingLevel,
                    activeStyles = nextTypingStyles,
                ),
            )
        }
    }

    private fun onSaveJournalNotes() {
        val currentId = journalId
        val document = buildNoteDocument(currentState.journalInfo.paragraph)
        viewModelScope.launch(ioDispatcher) {
            resultCatching {
                journalRepository.updateNoteDocument(
                    journalId = currentId,
                    document = document,
                )
            }.onSuccess {
                emitEffect(JournalDetailsEffect.NavigateBack)
            }
        }
    }

    private fun onAddNewRow(index: Int) {
        updateState {
            val newParagraphs = journalInfo.paragraph
                .map { it.copy(isFocused = false) }
                .toMutableList()
                .apply {
                    val insertIndex = (index + 1).coerceIn(0, size)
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
            copy(
                journalInfo = journalInfo.copy(paragraph = newParagraphs),
                activeTypingStyles = emptySet(),
                activeHeadingLevel = null,
                isHeadingPickerVisible = false,
                paragraphTools = buildToolsState(
                    tools = paragraphTools,
                    headingLevel = null,
                    activeStyles = emptySet(),
                ),
            )
        }
    }

    private fun onToolActionSelected(toolState: JournalParagraphToolsState) {
        val focusedParagraph = currentState.journalInfo.paragraph.firstOrNull { it.isFocused }
            ?: return

        when (toolState.type) {
            JournalParagraphTools.Title -> {
                updateState {
                    copy(isHeadingPickerVisible = !isHeadingPickerVisible)
                }
            }

            JournalParagraphTools.Bold -> toggleInlineStyle(focusedParagraph, InlineTextStyle.BOLD)
            JournalParagraphTools.Italic -> toggleInlineStyle(focusedParagraph, InlineTextStyle.ITALIC)
            JournalParagraphTools.Underline -> toggleInlineStyle(focusedParagraph, InlineTextStyle.UNDERLINE)
            JournalParagraphTools.StrikeThrough -> toggleInlineStyle(focusedParagraph, InlineTextStyle.STRIKETHROUGH)
        }
    }

    private fun onHeadingLevelSelected(level: Int?) {
        val focusedParagraph = currentState.journalInfo.paragraph.firstOrNull { it.isFocused }
            ?: run {
                updateState { copy(isHeadingPickerVisible = false) }
                return
            }

        val normalizedLevel = level?.coerceIn(
            NoteBlock.Heading.MIN_HEADING_LEVEL,
            NoteBlock.Heading.MAX_HEADING_LEVEL,
        )

        updateState {
            copy(
                journalInfo = journalInfo.copy(
                    paragraph = journalInfo.paragraph.map { paragraph ->
                        if (paragraph.index == focusedParagraph.index) {
                            paragraph.copy(headingLevel = normalizedLevel)
                        } else {
                            paragraph
                        }
                    }
                ),
                activeHeadingLevel = normalizedLevel,
                isHeadingPickerVisible = false,
                paragraphTools = buildToolsState(
                    tools = paragraphTools,
                    headingLevel = normalizedLevel,
                    activeStyles = activeTypingStyles,
                ),
            )
        }
    }

    private fun toggleInlineStyle(focusedParagraph: Paragraph, style: InlineTextStyle) {
        val selection = focusedParagraph.textFieldValue.selection
        if (selection.collapsed) {
            updateState {
                val nextTypingStyles = if (style in activeTypingStyles) {
                    activeTypingStyles - style
                } else {
                    activeTypingStyles + style
                }
                copy(
                    activeTypingStyles = nextTypingStyles,
                    isHeadingPickerVisible = false,
                    paragraphTools = buildToolsState(
                        tools = paragraphTools,
                        headingLevel = focusedParagraph.headingLevel,
                        activeStyles = nextTypingStyles,
                    ),
                )
            }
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
            updateState {
                copy(
                    journalInfo = journalInfo.copy(
                        paragraph = journalInfo.paragraph.map { paragraph ->
                            if (paragraph.index == focusedParagraph.index) {
                                paragraph.copy(spans = nextSpans)
                            } else {
                                paragraph
                            }
                        }
                    ),
                    activeTypingStyles = nextActiveStyles,
                    isHeadingPickerVisible = false,
                    paragraphTools = buildToolsState(
                        tools = paragraphTools,
                        headingLevel = focusedParagraph.headingLevel,
                        activeStyles = nextActiveStyles,
                    ),
                )
            }
        }
    }

    private fun onParagraphFocusChanged(
        targetParagraph: Paragraph,
        cursorSelection: TextRange,
        isFocused: Boolean,
    ) {
        if (!isFocused) return
        val currentParagraph = currentState.journalInfo.paragraph
            .firstOrNull { it.index == targetParagraph.index }
            ?: return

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

        updateState {
            copy(
                journalInfo = journalInfo.copy(
                    paragraph = journalInfo.paragraph.map { paragraph ->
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
                activeHeadingLevel = currentParagraph.headingLevel,
                isHeadingPickerVisible = false,
                paragraphTools = buildToolsState(
                    tools = paragraphTools,
                    headingLevel = currentParagraph.headingLevel,
                    activeStyles = activeStyles,
                ),
            )
        }
    }

    private fun mapDocumentToEditorState(
        document: JournalNoteDocument,
    ): Pair<List<Paragraph>, List<PreservedBlock>> {
        val editable = mutableListOf<Paragraph>()
        val preserved = mutableListOf<PreservedBlock>()
        var lastTextBlockId: String? = null

        for (block in document.blocks) {
            when (block) {
                is NoteBlock.Heading -> {
                    val decoded = InlineHtmlSanitizer.decode(block.contentHtml)
                    editable.add(
                        Paragraph(
                            index = block.id,
                            data = decoded.plainText,
                            spans = decoded.spans,
                            headingLevel = block.clampedLevel,
                            textFieldValue = TextFieldValue(
                                text = decoded.plainText,
                                selection = TextRange(decoded.plainText.length),
                            ),
                        )
                    )
                    lastTextBlockId = block.id
                }

                is NoteBlock.Paragraph -> {
                    val decoded = InlineHtmlSanitizer.decode(block.contentHtml)
                    editable.add(
                        Paragraph(
                            index = block.id,
                            data = decoded.plainText,
                            spans = decoded.spans,
                            headingLevel = null,
                            textFieldValue = TextFieldValue(
                                text = decoded.plainText,
                                selection = TextRange(decoded.plainText.length),
                            ),
                        )
                    )
                    lastTextBlockId = block.id
                }

                is NoteBlock.Audio,
                is NoteBlock.Image,
                is NoteBlock.Unknown -> {
                    preserved.add(PreservedBlock(afterTextBlockId = lastTextBlockId, block = block))
                }
            }
        }

        if (editable.isEmpty()) {
            editable.add(
                Paragraph(
                    data = "",
                    spans = emptyList(),
                    headingLevel = NoteBlock.Heading.MIN_HEADING_LEVEL,
                    textFieldValue = TextFieldValue(""),
                )
            )
        }

        return editable to preserved
    }

    private fun buildNoteDocument(paragraphs: List<Paragraph>): JournalNoteDocument {
        val blocks = mutableListOf<NoteBlock>()
        val remainingPreserved = preservedNonTextBlocks.toMutableList()

        fun appendPreservedAfter(textBlockId: String?) {
            val iterator = remainingPreserved.iterator()
            while (iterator.hasNext()) {
                val entry = iterator.next()
                if (entry.afterTextBlockId == textBlockId) {
                    blocks.add(entry.block)
                    iterator.remove()
                }
            }
        }

        appendPreservedAfter(null)
        for (paragraph in paragraphs) {
            val encodedHtml = InlineHtmlSanitizer.encode(paragraph.data, paragraph.spans)
            val level = paragraph.headingLevel
            if (level != null) {
                blocks.add(
                    NoteBlock.Heading(
                        id = paragraph.index,
                        level = level,
                        contentHtml = encodedHtml,
                    )
                )
            } else {
                blocks.add(
                    NoteBlock.Paragraph(
                        id = paragraph.index,
                        contentHtml = encodedHtml,
                    )
                )
            }
            appendPreservedAfter(paragraph.index)
        }

        for (entry in remainingPreserved) {
            blocks.add(entry.block)
        }

        return JournalNoteDocument(
            schemaVersion = CURRENT_NOTE_SCHEMA_VERSION,
            blocks = blocks,
        )
    }

    private fun buildToolsState(
        tools: List<JournalParagraphToolsState>,
        headingLevel: Int?,
        activeStyles: Set<InlineTextStyle>,
    ): List<JournalParagraphToolsState> = tools.map { tool ->
        when (tool.type) {
            JournalParagraphTools.Title -> tool.copy(isSelected = headingLevel != null)
            JournalParagraphTools.Bold -> tool.copy(isSelected = InlineTextStyle.BOLD in activeStyles)
            JournalParagraphTools.Italic -> tool.copy(isSelected = InlineTextStyle.ITALIC in activeStyles)
            JournalParagraphTools.Underline -> tool.copy(isSelected = InlineTextStyle.UNDERLINE in activeStyles)
            JournalParagraphTools.StrikeThrough -> tool.copy(isSelected = InlineTextStyle.STRIKETHROUGH in activeStyles)
        }
    }
}
