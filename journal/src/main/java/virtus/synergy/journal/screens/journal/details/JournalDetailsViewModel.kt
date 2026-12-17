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
import virtus.synergy.journal.extensions.NoteParagraphCodec
import virtus.synergy.journal.extensions.addOrRemoveHtmlFormatting
import virtus.synergy.repository.JournalRepository

class JournalDetailsViewModel(
    private val journalRepository: JournalRepository,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : MviViewModel<JournalDetailsState, JournalDetailsIntent, JournalDetailsEffect>(
    initialState = JournalDetailsState()
) {

    private var journalId: String = ""
    private var lastCursorPosition: TextRange? = null

    override fun onIntent(intent: JournalDetailsIntent) {
        when (intent) {
            is JournalDetailsIntent.LoadJournal -> loadJournal(intent.journalId)
            is JournalDetailsIntent.ParagraphTextChanged -> onParagraphTextChanged(
                newParagraph = intent.paragraph,
                textField = intent.textField,
            )
            is JournalDetailsIntent.ParagraphFocusChanged -> onParagraphFocusChanged(
                newSelectedParagraph = intent.paragraph,
                cursorSelection = intent.cursorSelection,
            )
            is JournalDetailsIntent.AddNewRow -> onAddNewRow(intent.index)
            is JournalDetailsIntent.ToolActionSelected -> onToolActionSelected(intent.tool)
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
                updateState {
                    copy(
                        journalInfo = JournalInfo(
                            title = entry.creationTime.toDayMonthYearTime(),
                            paragraph = NoteParagraphCodec.decode(entry.note),
                            emoji = entry.emoji,
                            emotionalIndex = entry.emotionalLevel,
                        )
                    )
                }
            }
        }
    }

    private fun onParagraphTextChanged(newParagraph: Paragraph, textField: TextFieldValue) {
        if (textField.text == newParagraph.data && textField.selection == lastCursorPosition) return

        if (textField.text.contains("\n")) {
            val parts = textField.text.split("\n", limit = 2)
            val firstPart = parts[0]
            val secondPart = parts[1]

            val updatedCurrent = newParagraph.copy(
                data = firstPart,
                textFieldValue = TextFieldValue(firstPart, TextRange(firstPart.length))
            )

            val addedParagraph = Paragraph(
                data = secondPart,
                isFocused = true,
                isTitle = false,
                textFieldValue = TextFieldValue(secondPart, TextRange(0))
            )

            lastCursorPosition = addedParagraph.textFieldValue.selection

            updateState {
                val index = journalInfo.paragraph.indexOfFirst { it.index == newParagraph.index }
                if (index == -1) {
                    this
                } else {
                    val newParagraphs = journalInfo.paragraph.toMutableList()
                    newParagraphs[index] = updatedCurrent.copy(isFocused = false)
                    newParagraphs.add(index + 1, addedParagraph)
                    copy(journalInfo = journalInfo.copy(paragraph = newParagraphs))
                }
            }
            return
        }

        lastCursorPosition = textField.selection
        updateState {
            copy(
                journalInfo = journalInfo.copy(
                    paragraph = journalInfo.paragraph.map { paragraph ->
                        if (newParagraph.index == paragraph.index) {
                            newParagraph.copy(
                                data = textField.text,
                                isFocused = true,
                                textFieldValue = textField
                            )
                        } else {
                            paragraph
                        }
                    }
                )
            )
        }
    }

    private fun onSaveJournalNotes() {
        val currentId = journalId
        val encodedNote = NoteParagraphCodec.encode(currentState.journalInfo.paragraph)
        viewModelScope.launch(ioDispatcher) {
            resultCatching {
                journalRepository.updateNote(
                    journalId = currentId,
                    note = encodedNote,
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
                        Paragraph(data = "", isFocused = true, textFieldValue = TextFieldValue())
                    )
                }
            copy(journalInfo = journalInfo.copy(paragraph = newParagraphs))
        }
    }

    private fun onToolActionSelected(journalParagraphTools: JournalParagraphToolsState) {
        val focusedParagraph = currentState.journalInfo.paragraph.firstOrNull { it.isFocused }
            ?: return
        val updatedParagraph = when (journalParagraphTools.type) {
            JournalParagraphTools.Bold -> applyBoldToSelection(focusedParagraph, lastCursorPosition)
            JournalParagraphTools.Italic -> applyItalicToSelection(focusedParagraph, lastCursorPosition)
            JournalParagraphTools.Underline -> applyUnderlineToSelection(focusedParagraph, lastCursorPosition)
            JournalParagraphTools.StrikeThrough -> applyStrikeToSelection(focusedParagraph, lastCursorPosition)
            JournalParagraphTools.Title -> makeTextTitle(focusedParagraph)
        }
        updateState {
            copy(
                journalInfo = journalInfo.copy(
                    paragraph = journalInfo.paragraph.map { paragraph ->
                        if (paragraph.index == updatedParagraph.index) {
                            val newTextField = updatedParagraph.newTextFieldValue(lastCursorPosition)
                            updatedParagraph.copy(textFieldValue = newTextField)
                        } else {
                            paragraph
                        }
                    }
                ),
                paragraphTools = highlightToolsFor(paragraphTools, updatedParagraph),
            )
        }
    }

    private fun makeTextTitle(paragraph: Paragraph) = paragraph.copy(isTitle = !paragraph.isTitle)

    private fun applyBoldToSelection(paragraph: Paragraph, selection: TextRange?): Paragraph {
        if (selection == null) return paragraph
        val regex = Regex("<b>(.*?)</b>")
        val textUpdated = regex.addOrRemoveHtmlFormatting(paragraph, selection, "<b>", "</b>")
        return paragraph.copy(data = textUpdated)
    }

    private fun applyItalicToSelection(paragraph: Paragraph, selection: TextRange?): Paragraph {
        if (selection == null) return paragraph
        val regex = Regex("<i>(.*?)</i>")
        val textUpdated = regex.addOrRemoveHtmlFormatting(paragraph, selection, "<i>", "</i>")
        return paragraph.copy(data = textUpdated)
    }

    private fun applyUnderlineToSelection(paragraph: Paragraph, selection: TextRange?): Paragraph {
        if (selection == null) return paragraph
        val regex = Regex("<u>(.*?)</u>")
        val textUpdated = regex.addOrRemoveHtmlFormatting(paragraph, selection, "<u>", "</u>")
        return paragraph.copy(data = textUpdated)
    }

    private fun applyStrikeToSelection(paragraph: Paragraph, selection: TextRange?): Paragraph {
        if (selection == null) return paragraph
        val regex = Regex("<strike>(.*?)</strike>")
        val textUpdated = regex.addOrRemoveHtmlFormatting(paragraph, selection, "<strike>", "</strike>")
        return paragraph.copy(data = textUpdated)
    }

    private fun onParagraphFocusChanged(
        newSelectedParagraph: Paragraph,
        cursorSelection: TextRange,
    ) {
        lastCursorPosition = cursorSelection
        updateState {
            copy(
                journalInfo = journalInfo.copy(
                    paragraph = journalInfo.paragraph.map { paragraph ->
                        paragraph.copy(isFocused = paragraph.index == newSelectedParagraph.index)
                    }
                ),
                paragraphTools = highlightToolsFor(paragraphTools, newSelectedParagraph),
            )
        }
    }

    private fun highlightToolsFor(
        tools: List<JournalParagraphToolsState>,
        paragraph: Paragraph,
    ): List<JournalParagraphToolsState> = tools.map { tool ->
        when (tool.type) {
            JournalParagraphTools.Bold -> tool.copy(isSelected = paragraph.isBold)
            JournalParagraphTools.Italic -> tool.copy(isSelected = paragraph.isItalic)
            JournalParagraphTools.Title -> tool.copy(isSelected = paragraph.isTitle)
            JournalParagraphTools.Underline -> tool.copy(isSelected = paragraph.isUnderline)
            JournalParagraphTools.StrikeThrough -> tool.copy(isSelected = paragraph.isStrike)
        }
    }
}
