package virtus.synergy.journal.domain.usecase

import virtus.synergy.journal.domain.mapper.JournalNoteDocumentMapper
import virtus.synergy.journal.domain.mapper.PreservedNonTextBlock
import virtus.synergy.journal.screens.journal.details.Paragraph
import virtus.synergy.repository.JournalRepository

/**
 * Serializes the current editor rows and anchored non-text blocks back into a canonical
 * `schemaVersion = 1` document and persists it via [JournalRepository].
 */
class SaveJournalEntryUseCase(
    private val journalRepository: JournalRepository,
    private val documentMapper: JournalNoteDocumentMapper,
) {

    suspend operator fun invoke(
        journalId: String,
        paragraphs: List<Paragraph>,
        preservedBlocks: List<PreservedNonTextBlock>,
    ) {
        val document = documentMapper.toNoteDocument(
            paragraphs = paragraphs,
            preservedBlocks = preservedBlocks,
        )
        journalRepository.updateNoteDocument(
            journalId = journalId,
            document = document,
        )
    }
}
