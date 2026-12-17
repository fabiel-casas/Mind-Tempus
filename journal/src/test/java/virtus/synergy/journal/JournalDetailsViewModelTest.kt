package virtus.synergy.journal

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import virtus.synergy.journal.screens.journal.details.JournalDetailsEffect
import virtus.synergy.journal.screens.journal.details.JournalDetailsIntent
import virtus.synergy.journal.screens.journal.details.JournalDetailsViewModel
import virtus.synergy.repository.JournalRepository
import virtus.synergy.repository.model.JournalEntry
import java.time.ZoneId
import java.time.ZonedDateTime

@OptIn(ExperimentalCoroutinesApi::class)
class JournalDetailsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class FakeJournalRepository : JournalRepository {
        var savedNote: String? = null
        private val sampleEntry = JournalEntry(
            id = "journal-1",
            emotionalLevel = 4,
            emoji = "\uD83D\uDE00",
            note = "",
            creationTime = ZonedDateTime.of(2026, 6, 1, 10, 0, 0, 0, ZoneId.of("UTC")),
        )

        override fun observeEntries(): Flow<List<JournalEntry>> = MutableStateFlow(listOf(sampleEntry))
        override suspend fun getLastEntry(): JournalEntry = sampleEntry
        override suspend fun getOrCreateEntry(journalId: String): JournalEntry = sampleEntry.copy(id = journalId)
        override suspend fun createEntry(emotionLevel: Int, emoji: String): String = sampleEntry.id
        override suspend fun updateNote(journalId: String, note: String) {
            savedNote = note
        }
        override suspend fun deleteEntry(journalId: String) = Unit
    }

    @Test
    fun loadAndSaveJournalUpdatesNoteAndEmitsNavigateBack() = runTest {
        val repository = FakeJournalRepository()
        val viewModel = JournalDetailsViewModel(
            journalRepository = repository,
            ioDispatcher = testDispatcher,
        )

        viewModel.onIntent(JournalDetailsIntent.LoadJournal("journal-1"))
        advanceUntilIdle()

        val initialParagraph = viewModel.state.value.journalInfo.paragraph.first()
        viewModel.onIntent(
            JournalDetailsIntent.ParagraphTextChanged(
                paragraph = initialParagraph,
                textField = TextFieldValue("Grateful today", TextRange(14)),
            )
        )
        viewModel.onIntent(JournalDetailsIntent.SaveClicked)
        advanceUntilIdle()

        assertTrue(repository.savedNote.orEmpty().contains("Grateful today"))
        assertEquals(JournalDetailsEffect.NavigateBack, viewModel.effects.first())
    }
}
