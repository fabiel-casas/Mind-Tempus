package virtus.synergy.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import virtus.synergy.repository.data.db.JournalDao
import virtus.synergy.repository.data.tables.JournalEntryTable
import virtus.synergy.repository.model.note.JournalNoteDocument
import virtus.synergy.repository.model.note.NoteBlock
import java.time.Clock
import java.time.Instant
import java.time.ZoneId

class JournalRepositoryImplTest {

    private val fixedClock = Clock.fixed(
        Instant.parse("2026-06-01T10:00:00Z"),
        ZoneId.of("UTC"),
    )

    private class FakeJournalDao : JournalDao {
        private val entries = MutableStateFlow<List<JournalEntryTable>>(emptyList())

        override suspend fun createJournalEntry(journalEntryTable: JournalEntryTable) {
            val updated = entries.value.filterNot { it.id == journalEntryTable.id } + journalEntryTable
            entries.value = updated.sortedByDescending { it.creationTime }
        }

        override fun getJournalListFlow(): Flow<List<JournalEntryTable>> = entries

        override suspend fun getLastJournalEntry(): JournalEntryTable? = entries.value.firstOrNull()

        override suspend fun getJournalBy(journalId: String): JournalEntryTable? =
            entries.value.firstOrNull { it.id == journalId }

        override suspend fun deleteEmotion(journalEntryTable: JournalEntryTable) {
            entries.value = entries.value.filterNot { it.id == journalEntryTable.id }
        }

        override suspend fun updateEmotion(journalEntryTable: JournalEntryTable) {
            createJournalEntry(journalEntryTable)
        }
    }

    @Test
    fun createAndUpdateEntryPersistsNoteAndUpdateTime() = runTest {
        val repository = JournalRepositoryImpl(
            journalDao = FakeJournalDao(),
            clock = fixedClock,
        )

        val id = repository.createEntry(emotionLevel = 4, emoji = "\uD83D\uDE00")
        repository.updateNote(journalId = id, note = "Calm morning walk")

        val entries = repository.observeEntries().first()
        assertEquals(1, entries.size)
        assertEquals("Calm morning walk", entries.first().note)
        assertEquals(4, entries.first().emotionalLevel)
        assertNotNull(entries.first().updateTime)
    }

    @Test
    fun getOrCreateEntryCreatesRowWhenMissing() = runTest {
        val repository = JournalRepositoryImpl(
            journalDao = FakeJournalDao(),
            clock = fixedClock,
        )

        val entry = repository.getOrCreateEntry("custom-id")

        assertEquals("custom-id", entry.id)
        assertEquals("", entry.note)
        assertEquals(1, repository.observeEntries().first().size)
    }

    @Test
    fun deleteEntryRemovesExistingRow() = runTest {
        val repository = JournalRepositoryImpl(
            journalDao = FakeJournalDao(),
            clock = fixedClock,
        )
        val id = repository.createEntry(emotionLevel = 3, emoji = "\uD83D\uDE10")

        repository.deleteEntry(id)

        assertNull(repository.getLastEntry())
    }

    @Test
    fun updateNoteDocumentEncodesV1SchemaAndDecodesOnRead() = runTest {
        val repository = JournalRepositoryImpl(
            journalDao = FakeJournalDao(),
            clock = fixedClock,
        )
        val id = repository.createEntry(emotionLevel = 5, emoji = "\uD83D\uDE0A")
        val document = JournalNoteDocument(
            blocks = listOf(
                NoteBlock.Heading(id = "h1", level = 1, contentHtml = "Good day"),
                NoteBlock.Paragraph(id = "p1", contentHtml = "Felt <b>energized</b>"),
            ),
        )

        repository.updateNoteDocument(journalId = id, document = document)

        val saved = repository.getOrCreateEntry(id)
        assertEquals(document, saved.noteDocument)
        assertEquals("Good day", saved.noteDocument.toPlainTextPreview())
    }
}
