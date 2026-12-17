package virtus.synergy.repository

import kotlinx.coroutines.flow.Flow
import virtus.synergy.repository.model.JournalEntry

interface JournalRepository {
    fun observeEntries(): Flow<List<JournalEntry>>
    suspend fun getLastEntry(): JournalEntry?
    suspend fun getOrCreateEntry(journalId: String): JournalEntry
    suspend fun createEntry(emotionLevel: Int, emoji: String): String
    suspend fun updateNote(journalId: String, note: String)
    suspend fun deleteEntry(journalId: String)
}
