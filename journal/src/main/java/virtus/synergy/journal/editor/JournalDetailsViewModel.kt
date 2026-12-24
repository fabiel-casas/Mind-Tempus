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
import virtus.synergy.journal.editor.persistence.EditorMutationResult
import virtus.synergy.journal.editor.persistence.LoadJournalEntryUseCase
import virtus.synergy.journal.editor.persistence.PreservedNonTextBlock
import virtus.synergy.journal.editor.persistence.SaveJournalEntryUseCase
import virtus.synergy.journal.editor.toolbar.EditorToolbarDelegate

class JournalDetailsViewModel(
    private val loadJournalEntry: LoadJournalEntryUseCase,
    private val saveJournalEntry: SaveJournalEntryUseCase,
    private val editParagraphText: EditParagraphTextUseCase,
    private val mergeParagraphOnBackspace: MergeParagraphOnBackspaceUseCase,
    private val focusParagraph: FocusParagraphUseCase,
    private val toolbarDelegate: EditorToolbarDelegate,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : MviViewModel<JournalDetailsState, JournalDetailsIntent, JournalDetailsEffect>(
    initialState = JournalDetailsState(
        toolbar = toolbarDelegate.initialState(),
    )
) {

    private var journalId: String = ""
    private var preservedNonTextBlocks: List<PreservedNonTextBlock> = emptyList()

    override fun onIntent(intent: JournalDetailsIntent) {
        when (intent) {
            is JournalDetailsIntent.LoadJournal -> loadJournal(intent.journalId)
            is JournalDetailsIntent.ParagraphTextChanged -> applyEditorMutation {
                editParagraphText(
                    state = currentState,
                    preservedBlocks = preservedNonTextBlocks,
                    targetParagraph = intent.paragraph,
                    textField = intent.textField,
                )
            }
            is JournalDetailsIntent.ParagraphFocusChanged -> applyEditorStateChange {
                focusParagraph.focusParagraph(
                    state = this,
                    targetParagraph = intent.paragraph,
                    cursorSelection = intent.cursorSelection,
                    isFocused = intent.isFocused,
                )
            }
            is JournalDetailsIntent.BackspaceAtStart -> applyEditorMutation {
                mergeParagraphOnBackspace(
                    state = currentState,
                    preservedBlocks = preservedNonTextBlocks,
                    paragraphId = intent.paragraphId,
                )
            }
            is JournalDetailsIntent.AddNewRow -> applyEditorStateChange {
                focusParagraph.addNewRow(
                    state = this,
                    afterIndex = intent.index,
                )
            }
            JournalDetailsIntent.FocusLastParagraph -> applyEditorStateChange {
                focusParagraph.focusLastParagraph(state = this)
            }
            is JournalDetailsIntent.Toolbar -> {
                val result = toolbarDelegate.onIntent(
                    intent = intent.intent,
                    state = currentState,
                    preservedBlocks = preservedNonTextBlocks,
                )
                preservedNonTextBlocks = result.preservedBlocks
                updateState { result.state }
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
                updateState { toolbarDelegate.syncWithEditor(loaded.state) }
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

    private inline fun applyEditorMutation(mutation: () -> EditorMutationResult) {
        val previous = currentState
        val result = mutation()
        preservedNonTextBlocks = result.preservedBlocks
        if (result.state != previous) {
            updateState { toolbarDelegate.syncWithEditor(result.state) }
        }
    }

    private inline fun applyEditorStateChange(
        crossinline transform: JournalDetailsState.() -> JournalDetailsState,
    ) {
        updateState {
            val next = transform()
            if (next == this) this else toolbarDelegate.syncWithEditor(next)
        }
    }
}
