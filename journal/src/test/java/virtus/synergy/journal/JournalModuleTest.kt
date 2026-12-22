package virtus.synergy.journal

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import virtus.synergy.journal.domain.mapper.JournalNoteDocumentMapper
import virtus.synergy.journal.domain.mapper.JournalToolsStateMapper
import virtus.synergy.journal.domain.usecase.ApplyHeadingLevelUseCase
import virtus.synergy.journal.domain.usecase.EditParagraphTextUseCase
import virtus.synergy.journal.domain.usecase.FocusParagraphUseCase
import virtus.synergy.journal.domain.usecase.LoadJournalEntryUseCase
import virtus.synergy.journal.domain.usecase.MergeParagraphOnBackspaceUseCase
import virtus.synergy.journal.domain.usecase.SaveJournalEntryUseCase
import virtus.synergy.journal.domain.usecase.ToggleInlineStyleUseCase
import virtus.synergy.journal.screens.journal.details.JournalDetailsViewModel
import virtus.synergy.journal.screens.journal.selector.EmotionsSelectorViewModel
import virtus.synergy.repository.JournalRepository
import virtus.synergy.repository.model.JournalEntry
import virtus.synergy.repository.model.note.JournalNoteDocument
import java.time.ZoneId
import java.time.ZonedDateTime

class JournalModuleTest {

    @After
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun journalModuleResolvesAllMappersUseCasesAndViewModels() {
        val fakeRepository = object : JournalRepository {
            private val entry = JournalEntry(
                id = "j-1",
                emotionalLevel = 3,
                emoji = "\uD83D\uDE42",
                note = "",
                creationTime = ZonedDateTime.of(2026, 6, 1, 10, 0, 0, 0, ZoneId.of("UTC")),
            )

            override fun observeEntries(): Flow<List<JournalEntry>> = MutableStateFlow(listOf(entry))
            override suspend fun getLastEntry(): JournalEntry = entry
            override suspend fun getOrCreateEntry(journalId: String): JournalEntry = entry
            override suspend fun createEntry(emotionLevel: Int, emoji: String): String = entry.id
            override suspend fun updateNote(journalId: String, note: String) = Unit
            override suspend fun updateNoteDocument(journalId: String, document: JournalNoteDocument) = Unit
            override suspend fun deleteEntry(journalId: String) = Unit
        }

        val app = startKoin {
            modules(
                module { single<JournalRepository> { fakeRepository } },
                journalModule,
            )
        }
        val koin = app.koin

        assertNotNull(koin.get<JournalNoteDocumentMapper>())
        assertNotNull(koin.get<JournalToolsStateMapper>())
        assertNotNull(koin.get<LoadJournalEntryUseCase>())
        assertNotNull(koin.get<SaveJournalEntryUseCase>())
        assertNotNull(koin.get<EditParagraphTextUseCase>())
        assertNotNull(koin.get<MergeParagraphOnBackspaceUseCase>())
        assertNotNull(koin.get<ApplyHeadingLevelUseCase>())
        assertNotNull(koin.get<ToggleInlineStyleUseCase>())
        assertNotNull(koin.get<FocusParagraphUseCase>())
        assertNotNull(koin.get<JournalDetailsViewModel>())
        assertNotNull(koin.get<EmotionsSelectorViewModel>())
    }
}
