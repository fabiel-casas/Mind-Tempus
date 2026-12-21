package virtus.synergy.journal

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
import virtus.synergy.journal.screens.journal.selector.EmotionsSelectorEffect
import virtus.synergy.journal.screens.journal.selector.EmotionsSelectorIntent
import virtus.synergy.journal.screens.journal.selector.EmotionsSelectorViewModel
import virtus.synergy.repository.JournalRepository
import virtus.synergy.repository.model.EmotionCatalog
import virtus.synergy.repository.model.JournalEntry
import virtus.synergy.repository.model.note.JournalNoteDocument

@OptIn(ExperimentalCoroutinesApi::class)
class EmotionsSelectorViewModelTest {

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
        var lastCreatedLevel: Int? = null
        var lastCreatedEmoji: String? = null

        override fun observeEntries(): Flow<List<JournalEntry>> = MutableStateFlow(emptyList())
        override suspend fun getLastEntry(): JournalEntry? = null
        override suspend fun getOrCreateEntry(journalId: String): JournalEntry = error("Unused")
        override suspend fun createEntry(emotionLevel: Int, emoji: String): String {
            lastCreatedLevel = emotionLevel
            lastCreatedEmoji = emoji
            return "created-entry-id"
        }
        override suspend fun updateNote(journalId: String, note: String) = Unit
        override suspend fun updateNoteDocument(journalId: String, document: JournalNoteDocument) = Unit
        override suspend fun deleteEntry(journalId: String) = Unit
    }

    @Test
    fun selectingLevelUpdatesEmojiClusterFromCatalog() {
        val viewModel = EmotionsSelectorViewModel(
            journalRepository = FakeJournalRepository(),
            ioDispatcher = testDispatcher,
        )

        viewModel.onIntent(EmotionsSelectorIntent.EmotionLevelChanged(4f))

        assertEquals(4f, viewModel.state.value.emotionalLevel)
        assertEquals(EmotionCatalog.emojisForLevel(4), viewModel.state.value.emojis)
    }

    @Test
    fun selectingEmojiPersistsEntryAndEmitsNavigationEffect() = runTest {
        val repository = FakeJournalRepository()
        val viewModel = EmotionsSelectorViewModel(
            journalRepository = repository,
            ioDispatcher = testDispatcher,
        )

        viewModel.onIntent(EmotionsSelectorIntent.EmotionLevelChanged(5f))
        viewModel.onIntent(EmotionsSelectorIntent.EmojiSelected("\uD83D\uDE0A"))
        advanceUntilIdle()

        assertEquals(5, repository.lastCreatedLevel)
        assertEquals("\uD83D\uDE0A", repository.lastCreatedEmoji)
        assertEquals(
            EmotionsSelectorEffect.NavigateToJournal("created-entry-id"),
            viewModel.effects.first()
        )
    }

    @Test
    fun backIntentEmitsNavigateBackEffect() = runTest {
        val viewModel = EmotionsSelectorViewModel(
            journalRepository = FakeJournalRepository(),
            ioDispatcher = testDispatcher,
        )

        viewModel.onIntent(EmotionsSelectorIntent.BackClicked)
        advanceUntilIdle()

        assertTrue(viewModel.effects.first() is EmotionsSelectorEffect.NavigateBack)
    }
}
