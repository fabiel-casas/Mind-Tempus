package virtus.synergy.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import virtus.synergy.repository.codec.JournalNoteCodec
import virtus.synergy.repository.data.db.JournalDao
import virtus.synergy.repository.data.tables.JournalEntryTable
import virtus.synergy.repository.model.JournalEntry
import virtus.synergy.repository.model.note.JournalNoteDocument
import java.time.Clock
import java.time.ZonedDateTime
import java.util.UUID

class JournalRepositoryImpl(
    private val journalDao: JournalDao,
    private val clock: Clock = Clock.systemDefaultZone(),
) : JournalRepository {

    override fun observeEntries(): Flow<List<JournalEntry>> {
        return journalDao.getJournalListFlow().map { rows ->
            rows.map { it.toDomain() }
        }
    }

    override suspend fun getLastEntry(): JournalEntry? {
        return journalDao.getLastJournalEntry()?.toDomain()
    }

    override suspend fun getOrCreateEntry(journalId: String): JournalEntry {
        val existing = journalDao.getJournalBy(journalId = journalId)
        if (existing != null) {
            return existing.toDomain()
        }
        val created = JournalEntryTable(
            id = journalId,
            emotionalLevel = -1,
            emoji = "",
            note = "",
            creationTime = ZonedDateTime.now(clock),
        )
        journalDao.createJournalEntry(created)
        return created.toDomain()
    }

    override suspend fun createEntry(emotionLevel: Int, emoji: String): String {
        val row = JournalEntryTable(
            id = UUID.randomUUID().toString(),
            emotionalLevel = emotionLevel,
            emoji = emoji,
            note = "",
            creationTime = ZonedDateTime.now(clock),
        )
        journalDao.createJournalEntry(row)
        return row.id
    }

    override suspend fun updateNote(journalId: String, note: String) {
        val existing = journalDao.getJournalBy(journalId = journalId)
            ?: throw NoSuchElementException("Journal entry not found")
        journalDao.updateEmotion(
            existing.copy(
                note = note,
                updateTime = ZonedDateTime.now(clock),
            )
        )
    }

    override suspend fun updateNoteDocument(journalId: String, document: JournalNoteDocument) {
        updateNote(
            journalId = journalId,
            note = JournalNoteCodec.encode(document),
        )
    }

    override suspend fun deleteEntry(journalId: String) {
        val existing = journalDao.getJournalBy(journalId = journalId) ?: return
        journalDao.deleteEmotion(existing)
    }

    private fun JournalEntryTable.toDomain(): JournalEntry = JournalEntry(
        id = id,
        emotionalLevel = emotionalLevel,
        emoji = emoji,
        note = note,
        creationTime = creationTime,
        updateTime = updateTime,
        noteDocument = JournalNoteCodec.decode(note),
    )
}
