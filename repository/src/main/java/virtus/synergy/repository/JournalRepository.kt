package virtus.synergy.repository

import kotlinx.coroutines.flow.Flow
import virtus.synergy.repository.model.JournalEntry
import virtus.synergy.repository.model.note.JournalNoteDocument

interface JournalRepository {
    fun observeEntries(): Flow<List<JournalEntry>>
    suspend fun getLastEntry(): JournalEntry?
    suspend fun getOrCreateEntry(journalId: String): JournalEntry
    suspend fun createEntry(emotionLevel: Int, emoji: String): String
    suspend fun updateNote(journalId: String, note: String)
    suspend fun updateNoteDocument(journalId: String, document: JournalNoteDocument)
    suspend fun deleteEntry(journalId: String)
}
