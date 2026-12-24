package virtus.synergy.journal.editor.persistence

import virtus.synergy.core.toDayMonthYearTime
import virtus.synergy.journal.editor.JournalDetailsState
import virtus.synergy.journal.editor.JournalInfo
import virtus.synergy.journal.editor.formatting.InlineSpanReducer
import virtus.synergy.repository.JournalRepository

data class LoadedJournalEntry(
    val journalId: String,
    val state: JournalDetailsState,
    val preservedBlocks: List<PreservedNonTextBlock>,
)

/**
 * Loads (or creates) a journal entry from [JournalRepository] and maps its [virtus.synergy.repository.model.note.JournalNoteDocument]
 * into the initial editor [JournalDetailsState] with focus on the first block.
 */
class LoadJournalEntryUseCase(
    private val journalRepository: JournalRepository,
    private val documentMapper: JournalNoteDocumentMapper,
) {

    suspend operator fun invoke(
        journalId: String,
        currentState: JournalDetailsState,
    ): LoadedJournalEntry {
        val entry = journalRepository.getOrCreateEntry(journalId)
        val mapped = documentMapper.toEditorContent(entry.noteDocument)
        val paragraphsWithFocus = mapped.paragraphs.mapIndexed { idx, paragraph ->
            paragraph.copy(isFocused = idx == 0)
        }
        val first = paragraphsWithFocus.first()
        val initialActiveStyles = InlineSpanReducer.resolveActiveStyles(
            spans = first.spans,
            selectionStart = first.textFieldValue.selection.start,
            selectionEnd = first.textFieldValue.selection.end,
            textLength = first.data.length,
        )

        val nextState = currentState.copy(
            journalInfo = JournalInfo(
                title = entry.creationTime.toDayMonthYearTime(),
                paragraph = paragraphsWithFocus,
                emoji = entry.emoji,
                emotionalIndex = entry.emotionalLevel,
            ),
            activeTypingStyles = initialActiveStyles,
            focusRequestVersion = 0L,
        )

        return LoadedJournalEntry(
            journalId = entry.id,
            state = nextState,
            preservedBlocks = mapped.preservedBlocks,
        )
    }
}
