package virtus.synergy.journal

import org.koin.core.module.dsl.viewModel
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

val journalModule = module {
    factory { JournalNoteDocumentMapper() }
    factory { JournalToolsStateMapper() }

    factory {
        LoadJournalEntryUseCase(
            journalRepository = get(),
            documentMapper = get(),
            toolsStateMapper = get(),
        )
    }
    factory {
        SaveJournalEntryUseCase(
            journalRepository = get(),
            documentMapper = get(),
        )
    }
    factory {
        EditParagraphTextUseCase(
            documentMapper = get(),
            toolsStateMapper = get(),
        )
    }
    factory {
        MergeParagraphOnBackspaceUseCase(
            documentMapper = get(),
            toolsStateMapper = get(),
        )
    }
    factory {
        ApplyHeadingLevelUseCase(
            documentMapper = get(),
            toolsStateMapper = get(),
        )
    }
    factory {
        ToggleInlineStyleUseCase(
            toolsStateMapper = get(),
        )
    }
    factory {
        FocusParagraphUseCase(
            toolsStateMapper = get(),
        )
    }

    viewModel {
        JournalDetailsViewModel(
            loadJournalEntry = get(),
            saveJournalEntry = get(),
            editParagraphText = get(),
            mergeParagraphOnBackspace = get(),
            applyHeadingLevel = get(),
            toggleInlineStyle = get(),
            focusParagraph = get(),
        )
    }
    viewModel {
        EmotionsSelectorViewModel(journalRepository = get())
    }
}
