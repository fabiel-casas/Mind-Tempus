package virtus.synergy.journal.editor

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import virtus.synergy.core.mvi.MviViewModel
import virtus.synergy.core.resultCatching
import virtus.synergy.journal.editor.editing.EditParagraphTextUseCase
import virtus.synergy.journal.editor.editing.FocusParagraphUseCase
import virtus.synergy.journal.editor.editing.MergeParagraphOnBackspaceUseCase
import virtus.synergy.journal.editor.formatting.ApplyHeadingLevelUseCase
import virtus.synergy.journal.editor.formatting.ToggleInlineStyleUseCase
import virtus.synergy.journal.editor.persistence.EditorMutationResult
import virtus.synergy.journal.editor.persistence.LoadJournalEntryUseCase
import virtus.synergy.journal.editor.persistence.PreservedNonTextBlock
import virtus.synergy.journal.editor.persistence.SaveJournalEntryUseCase
import virtus.synergy.repository.model.note.InlineTextStyle

class JournalDetailsViewModel(
    private val loadJournalEntry: LoadJournalEntryUseCase,
    private val saveJournalEntry: SaveJournalEntryUseCase,
    private val editParagraphText: EditParagraphTextUseCase,
    private val mergeParagraphOnBackspace: MergeParagraphOnBackspaceUseCase,
    private val applyHeadingLevel: ApplyHeadingLevelUseCase,
    private val toggleInlineStyle: ToggleInlineStyleUseCase,
    private val focusParagraph: FocusParagraphUseCase,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : MviViewModel<JournalDetailsState, JournalDetailsIntent, JournalDetailsEffect>(
    initialState = JournalDetailsState()
) {

    private var journalId: String = ""
    private var preservedNonTextBlocks: List<PreservedNonTextBlock> = emptyList()

    override fun onIntent(intent: JournalDetailsIntent) {
        when (intent) {
            is JournalDetailsIntent.LoadJournal -> loadJournal(intent.journalId)
            is JournalDetailsIntent.ParagraphTextChanged -> applyMutation {
                editParagraphText(
                    state = currentState,
                    preservedBlocks = preservedNonTextBlocks,
                    targetParagraph = intent.paragraph,
                    textField = intent.textField,
                )
            }
            is JournalDetailsIntent.ParagraphFocusChanged -> updateState {
                focusParagraph.focusParagraph(
                    state = this,
                    targetParagraph = intent.paragraph,
                    cursorSelection = intent.cursorSelection,
                    isFocused = intent.isFocused,
                )
            }
            is JournalDetailsIntent.BackspaceAtStart -> applyMutation {
                mergeParagraphOnBackspace(
                    state = currentState,
                    preservedBlocks = preservedNonTextBlocks,
                    paragraphId = intent.paragraphId,
                )
            }
            is JournalDetailsIntent.AddNewRow -> updateState {
                focusParagraph.addNewRow(
                    state = this,
                    afterIndex = intent.index,
                )
            }
            JournalDetailsIntent.FocusLastParagraph -> updateState {
                focusParagraph.focusLastParagraph(state = this)
            }
            is JournalDetailsIntent.ToolActionSelected -> onToolActionSelected(intent.tool)
            is JournalDetailsIntent.HeadingLevelSelected -> applyMutation {
                applyHeadingLevel(
                    state = currentState,
                    preservedBlocks = preservedNonTextBlocks,
                    level = intent.level,
                )
            }
            JournalDetailsIntent.HeadingPickerDismissed -> updateState {
                copy(
                    isHeadingPickerVisible = false,
                    focusRequestVersion = focusRequestVersion + 1,
                )
            }
            JournalDetailsIntent.SaveClicked -> saveJournalNotes()
            JournalDetailsIntent.BackClicked -> emitEffect(JournalDetailsEffect.NavigateBack)
        }
    }

    private fun loadJournal(journalId: String) {
        viewModelScope.launch(ioDispatcher) {
            resultCatching {
                loadJournalEntry(
                    journalId = journalId,
                    currentState = currentState,
                )
            }.onSuccess { loaded ->
                this@JournalDetailsViewModel.journalId = loaded.journalId
                preservedNonTextBlocks = loaded.preservedBlocks
                updateState { loaded.state }
            }
        }
    }

    private fun saveJournalNotes() {
        val currentId = journalId
        val paragraphs = currentState.journalInfo.paragraph
        val preserved = preservedNonTextBlocks
        viewModelScope.launch(ioDispatcher) {
            resultCatching {
                saveJournalEntry(
                    journalId = currentId,
                    paragraphs = paragraphs,
                    preservedBlocks = preserved,
                )
            }.onSuccess {
                emitEffect(JournalDetailsEffect.NavigateBack)
            }
        }
    }

    private fun onToolActionSelected(toolState: JournalParagraphToolsState) {
        if (currentState.journalInfo.paragraph.none { it.isFocused }) return

        when (toolState.type) {
            JournalParagraphTools.Title -> updateState {
                copy(isHeadingPickerVisible = !isHeadingPickerVisible)
            }
            JournalParagraphTools.Bold -> updateState {
                toggleInlineStyle(state = this, style = InlineTextStyle.BOLD)
            }
            JournalParagraphTools.Italic -> updateState {
                toggleInlineStyle(state = this, style = InlineTextStyle.ITALIC)
            }
            JournalParagraphTools.Underline -> updateState {
                toggleInlineStyle(state = this, style = InlineTextStyle.UNDERLINE)
            }
            JournalParagraphTools.StrikeThrough -> updateState {
                toggleInlineStyle(state = this, style = InlineTextStyle.STRIKETHROUGH)
            }
        }
    }

    private inline fun applyMutation(mutation: () -> EditorMutationResult) {
        val result = mutation()
        preservedNonTextBlocks = result.preservedBlocks
        updateState { result.state }
    }
}
