package virtus.synergy.timeline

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
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import virtus.synergy.repository.JournalRepository
import virtus.synergy.repository.model.JournalEntry
import java.time.ZoneId
import java.time.ZonedDateTime

@OptIn(ExperimentalCoroutinesApi::class)
class TimelineViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class FakeJournalRepository(
        initialEntries: List<JournalEntry> = emptyList(),
    ) : JournalRepository {
        private val entriesFlow = MutableStateFlow(initialEntries)

        override fun observeEntries(): Flow<List<JournalEntry>> = entriesFlow
        override suspend fun getLastEntry(): JournalEntry? = entriesFlow.value.firstOrNull()
        override suspend fun getOrCreateEntry(journalId: String): JournalEntry =
            entriesFlow.value.first { it.id == journalId }
        override suspend fun createEntry(emotionLevel: Int, emoji: String): String = "new-id"
        override suspend fun updateNote(journalId: String, note: String) = Unit
        override suspend fun deleteEntry(journalId: String) = Unit
    }

    @Test
    fun observesEntriesAndGroupsByMonthYear() = runTest {
        val entry = JournalEntry(
            id = "entry-1",
            emotionalLevel = 4,
            emoji = "\uD83D\uDE00",
            note = """[{"data":"Calm afternoon"}]""",
            creationTime = ZonedDateTime.of(2026, 4, 15, 14, 30, 0, 0, ZoneId.of("UTC")),
        )
        val viewModel = TimelineViewModel(FakeJournalRepository(listOf(entry)))
        advanceUntilIdle()

        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertEquals(1, state.groupedEntries.size)
        val item = state.groupedEntries.values.first().first()
        assertEquals("entry-1", item.id)
        assertEquals("Calm afternoon", item.description)
    }

    @Test
    fun intentsEmitCorrespondingNavigationEffects() = runTest {
        val viewModel = TimelineViewModel(FakeJournalRepository())
        advanceUntilIdle()

        viewModel.onIntent(TimelineIntent.CreateEntryClicked)
        advanceUntilIdle()
        assertEquals(TimelineEffect.NavigateToCreateEntry, viewModel.effects.first())

        viewModel.onIntent(TimelineIntent.SettingsClicked)
        advanceUntilIdle()
        assertEquals(TimelineEffect.NavigateToSettings, viewModel.effects.first())

        viewModel.onIntent(TimelineIntent.EntryClicked("entry-42"))
        advanceUntilIdle()
        assertEquals(TimelineEffect.NavigateToEntry("entry-42"), viewModel.effects.first())
    }
}
