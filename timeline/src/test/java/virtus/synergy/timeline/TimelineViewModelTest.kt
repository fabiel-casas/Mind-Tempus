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
import virtus.synergy.repository.codec.JournalNoteCodec
import virtus.synergy.repository.model.JournalEntry
import virtus.synergy.repository.model.note.AudioTranscription
import virtus.synergy.repository.model.note.JournalNoteDocument
import virtus.synergy.repository.model.note.NoteBlock
import virtus.synergy.repository.model.note.TranscriptionStatus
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
        override suspend fun updateNoteDocument(journalId: String, document: JournalNoteDocument) = Unit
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

    @Test
    fun stripsInlineHtmlFromLegacyAndCanonicalNotePreviews() = runTest {
        val legacyHtmlEntry = JournalEntry(
            id = "legacy-entry",
            emotionalLevel = 3,
            emoji = "\uD83D\uDE10",
            note = """[{"index":"1","data":"Felt <b>calm</b> and <strike>worried</strike> & <i>steady</i>"}]""",
            creationTime = ZonedDateTime.of(2026, 4, 15, 10, 0, 0, 0, ZoneId.of("UTC")),
        )
        val canonicalJson = JournalNoteCodec.encode(
            JournalNoteDocument(
                blocks = listOf(
                    NoteBlock.Heading(
                        id = "h1",
                        level = 1,
                        contentHtml = "<u>Evening</u> &amp; <b>tea</b>",
                    ),
                ),
            ),
        )
        val canonicalEntry = JournalEntry(
            id = "canonical-entry",
            emotionalLevel = 5,
            emoji = "\uD83D\uDE0A",
            note = canonicalJson,
            creationTime = ZonedDateTime.of(2026, 4, 15, 18, 0, 0, 0, ZoneId.of("UTC")),
        )
        val audioJson = JournalNoteCodec.encode(
            JournalNoteDocument(
                blocks = listOf(
                    NoteBlock.Audio(
                        id = "a1",
                        mediaId = "m1",
                        relativePath = "media/audio/e3/m1.m4a",
                        durationMs = 15000L,
                        recordedAt = "2026-04-15T20:00:00Z",
                        transcription = AudioTranscription(
                            status = TranscriptionStatus.COMPLETED,
                            text = "Voice note reflection",
                        ),
                    ),
                ),
            ),
        )
        val audioEntry = JournalEntry(
            id = "audio-entry",
            emotionalLevel = 4,
            emoji = "\uD83D\uDE42",
            note = audioJson,
            creationTime = ZonedDateTime.of(2026, 4, 15, 20, 0, 0, 0, ZoneId.of("UTC")),
        )

        val viewModel = TimelineViewModel(
            FakeJournalRepository(listOf(legacyHtmlEntry, canonicalEntry, audioEntry))
        )
        advanceUntilIdle()

        val items = viewModel.state.value.groupedEntries.values.flatten().associateBy { it.id }
        assertEquals("Felt calm and worried & steady", items["legacy-entry"]?.description)
        assertEquals("Evening & tea", items["canonical-entry"]?.description)
        assertEquals("Voice note reflection", items["audio-entry"]?.description)
    }

    @Test
    fun handlesEmptyNotesAndLiteralAngleBracketsInTimelinePreviews() = runTest {
        val emptyEntry = JournalEntry(
            id = "empty-entry",
            emotionalLevel = 3,
            emoji = "\uD83D\uDE10",
            note = "",
            creationTime = ZonedDateTime.of(2026, 4, 15, 8, 0, 0, 0, ZoneId.of("UTC")),
        )
        val literalCharsJson = JournalNoteCodec.encode(
            JournalNoteDocument(
                blocks = listOf(
                    NoteBlock.Paragraph(
                        id = "p-1",
                        contentHtml = "Score 3 &lt; 5 &amp; &lt;b&gt;literal&lt;/b&gt;",
                    ),
                ),
            ),
        )
        val literalEntry = JournalEntry(
            id = "literal-entry",
            emotionalLevel = 4,
            emoji = "\uD83D\uDE42",
            note = literalCharsJson,
            creationTime = ZonedDateTime.of(2026, 4, 15, 9, 0, 0, 0, ZoneId.of("UTC")),
        )

        val viewModel = TimelineViewModel(FakeJournalRepository(listOf(emptyEntry, literalEntry)))
        advanceUntilIdle()

        val items = viewModel.state.value.groupedEntries.values.flatten().associateBy { it.id }
        assertEquals("", items["empty-entry"]?.description)
        assertEquals("Score 3 < 5 & <b>literal</b>", items["literal-entry"]?.description)
    }
}
