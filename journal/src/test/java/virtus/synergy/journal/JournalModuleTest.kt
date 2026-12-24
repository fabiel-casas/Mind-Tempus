package virtus.synergy.journal

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import virtus.synergy.journal.editor.JournalDetailsViewModel
import virtus.synergy.journal.editor.editorModule
import virtus.synergy.journal.editor.editing.EditParagraphTextUseCase
import virtus.synergy.journal.editor.editing.FocusParagraphUseCase
import virtus.synergy.journal.editor.editing.MergeParagraphOnBackspaceUseCase
import virtus.synergy.journal.editor.formatting.ApplyHeadingLevelUseCase
import virtus.synergy.journal.editor.formatting.ToggleInlineStyleUseCase
import virtus.synergy.journal.editor.persistence.JournalNoteDocumentMapper
import virtus.synergy.journal.editor.persistence.LoadJournalEntryUseCase
import virtus.synergy.journal.editor.persistence.SaveJournalEntryUseCase
import virtus.synergy.journal.editor.toolbar.EditorToolbarDelegate
import virtus.synergy.journal.editor.toolbar.EditorToolbarStateMapper
import virtus.synergy.journal.selector.EmotionsSelectorViewModel
import virtus.synergy.journal.selector.selectorModule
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
        assertNotNull(koin.get<EditorToolbarStateMapper>())
        assertNotNull(koin.get<LoadJournalEntryUseCase>())
        assertNotNull(koin.get<SaveJournalEntryUseCase>())
        assertNotNull(koin.get<EditParagraphTextUseCase>())
        assertNotNull(koin.get<MergeParagraphOnBackspaceUseCase>())
        assertNotNull(koin.get<ApplyHeadingLevelUseCase>())
        assertNotNull(koin.get<ToggleInlineStyleUseCase>())
        assertNotNull(koin.get<FocusParagraphUseCase>())
        assertNotNull(koin.get<EditorToolbarDelegate>())
        assertNotNull(koin.get<JournalDetailsViewModel>())
        assertNotNull(koin.get<EmotionsSelectorViewModel>())
    }

    @Test
    fun sliceModulesResolveIndependently() {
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

        val editorApp = startKoin {
            modules(
                module { single<JournalRepository> { fakeRepository } },
                editorModule,
            )
        }
        assertNotNull(editorApp.koin.get<JournalDetailsViewModel>())
        stopKoin()

        val selectorApp = startKoin {
            modules(
                module { single<JournalRepository> { fakeRepository } },
                selectorModule,
            )
        }
        assertNotNull(selectorApp.koin.get<EmotionsSelectorViewModel>())
    }
}
