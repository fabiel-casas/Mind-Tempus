package virtus.synergy.journal.editor

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import virtus.synergy.journal.editor.editing.EditParagraphTextUseCase
import virtus.synergy.journal.editor.editing.FocusParagraphUseCase
import virtus.synergy.journal.editor.editing.MergeParagraphOnBackspaceUseCase
import virtus.synergy.journal.editor.formatting.ApplyHeadingLevelUseCase
import virtus.synergy.journal.editor.formatting.JournalToolsStateMapper
import virtus.synergy.journal.editor.formatting.ToggleInlineStyleUseCase
import virtus.synergy.journal.editor.persistence.JournalNoteDocumentMapper
import virtus.synergy.journal.editor.persistence.LoadJournalEntryUseCase
import virtus.synergy.journal.editor.persistence.SaveJournalEntryUseCase

val editorModule = module {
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
}
