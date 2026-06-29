package virtus.synergy.journal.screens.journal.details

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import virtus.synergy.core.resultCatching
import virtus.synergy.journal.extensions.addOrRemoveHtmlFormatting
import virtus.synergy.journal.usecases.JournalUseCase

class JournalDetailsViewModel(
    private val journalUseCase: JournalUseCase,
) : ViewModel() {

    private val journalInfo = mutableStateOf(JournalInfo())
    private val paragraphTools = mutableStateOf(journalTools)
    val state = JournalDetailsState(
        journalInfo = journalInfo,
        paragraphTools = paragraphTools,
    )
    private var journalId: String = ""
    private var lastCursorPosition: TextRange? = null

    fun loadJournal(journalId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            resultCatching {
                journalUseCase.getOrCreateJournalEntryBy(journalId)
            }.onSuccess {
                this@JournalDetailsViewModel.journalId = journalId
                journalInfo.value = it
            }
        }
    }

    fun onParagraphTextChanged(newParagraph: Paragraph, textField: TextFieldValue) {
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

            journalInfo.apply {
                val index = value.paragraph.indexOfFirst { it.index == newParagraph.index }
                if (index != -1) {
                    val newParagraphs = value.paragraph.toMutableList()
                    newParagraphs[index] = updatedCurrent.copy(isFocused = false)
                    newParagraphs.add(index + 1, addedParagraph)
                    value = value.copy(paragraph = newParagraphs)
                }
            }
            return
        }

        lastCursorPosition = textField.selection
        journalInfo.apply {
            value = value.copy(
                paragraph = value.paragraph.map { paragraph ->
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
        }
    }

    fun onSaveJournalNotes() {
        viewModelScope.launch(Dispatchers.IO) {
            journalUseCase.updateJournalNote(
                journalId = journalId,
                note = Gson().toJson(journalInfo.value.paragraph)
            )
        }
    }

    fun onAddNewRow(index: Int) {
        val newParagraphs = journalInfo.value.paragraph
            .map { it.copy(isFocused = false) }
            .toMutableList()
            .apply {
                add(
                    index + 1,
                    Paragraph(data = "", isFocused = true, textFieldValue = TextFieldValue())
                )
            }
        journalInfo.apply {
            value = value.copy(
                paragraph = newParagraphs
            )
        }
    }

    fun onToolActionSelected(journalParagraphTools: JournalParagraphToolsState) {
        journalInfo.value.paragraph
            .firstOrNull { it.isFocused }
            ?.let { paragraph ->
                val updatedParagraph = when (journalParagraphTools.type) {
                    JournalParagraphTools.Bold -> applyBoldToSelection(
                        paragraph,
                        lastCursorPosition
                    )

                    JournalParagraphTools.Italic -> applyItalicToSelection(
                        paragraph,
                        lastCursorPosition
                    )

                    JournalParagraphTools.Underline -> applyUnderlineToSelection(
                        paragraph,
                        lastCursorPosition
                    )

                    JournalParagraphTools.StrikeThrough -> applyStrikeToSelection(
                        paragraph,
                        lastCursorPosition
                    )

                    JournalParagraphTools.Title -> makeTextTitle(paragraph)
                }
                journalInfo.value = journalInfo.value.copy(
                    paragraph = journalInfo.value.paragraph.map {
                        if (it.index == updatedParagraph.index) {
                            val newTextField =
                                updatedParagraph.newTextFieldValue(lastCursorPosition)
                            updatedParagraph.copy(
                                textFieldValue = newTextField
                            )
                        } else {
                            it
                        }
                    }
                )
                highlightToolsBaseOnParagraph(paragraph)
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

    fun onParagraphFocusChanged(
        newSelectedParagraph: Paragraph,
        cursorSelection: TextRange
    ) {
        lastCursorPosition = cursorSelection
        changeParagraphFocus(newSelectedParagraph)
        highlightToolsBaseOnParagraph(newSelectedParagraph)
    }

    private fun changeParagraphFocus(newSelectedParagraph: Paragraph) {
        journalInfo.value = journalInfo.value.copy(
            paragraph = journalInfo.value.paragraph.map { paragraph ->
                paragraph.copy(isFocused = paragraph.index == newSelectedParagraph.index)
            }
        )
    }

    private fun highlightToolsBaseOnParagraph(newSelectedParagraph: Paragraph) {
        paragraphTools.value = paragraphTools.value.map { tool ->
            when (tool.type) {
                JournalParagraphTools.Bold -> tool.copy(isSelected = newSelectedParagraph.isBold)
                JournalParagraphTools.Italic -> tool.copy(isSelected = newSelectedParagraph.isItalic)
                JournalParagraphTools.Title -> tool.copy(isSelected = newSelectedParagraph.isTitle)
                JournalParagraphTools.Underline -> tool.copy(isSelected = newSelectedParagraph.isUnderline)
                JournalParagraphTools.StrikeThrough -> tool.copy(isSelected = newSelectedParagraph.isStrike)
            }
        }
    }
}
