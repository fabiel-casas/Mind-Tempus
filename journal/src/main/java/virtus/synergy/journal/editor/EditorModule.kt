package virtus.synergy.journal.editor

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import virtus.synergy.journal.editor.editing.EditParagraphTextUseCase
import virtus.synergy.journal.editor.editing.FocusParagraphUseCase
import virtus.synergy.journal.editor.editing.MergeParagraphOnBackspaceUseCase
import virtus.synergy.journal.editor.formatting.ApplyHeadingLevelUseCase
import virtus.synergy.journal.editor.formatting.ToggleInlineStyleUseCase
import virtus.synergy.journal.editor.persistence.JournalNoteDocumentMapper
import virtus.synergy.journal.editor.persistence.LoadJournalEntryUseCase
import virtus.synergy.journal.editor.persistence.SaveJournalEntryUseCase
import virtus.synergy.journal.editor.toolbar.EditorToolbarDelegate
import virtus.synergy.journal.editor.toolbar.EditorToolbarDelegateImpl
import virtus.synergy.journal.editor.toolbar.EditorToolbarStateMapper

val editorModule = module {
    factory { JournalNoteDocumentMapper() }
    factory { EditorToolbarStateMapper() }

    factory {
        LoadJournalEntryUseCase(
            journalRepository = get(),
            documentMapper = get(),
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
        )
    }
    factory {
        MergeParagraphOnBackspaceUseCase(
            documentMapper = get(),
        )
    }
    factory {
        ApplyHeadingLevelUseCase(
            documentMapper = get(),
        )
    }
    factory {
        ToggleInlineStyleUseCase()
    }
    factory {
        FocusParagraphUseCase()
    }
    factory<EditorToolbarDelegate> {
        EditorToolbarDelegateImpl(
            toolbarStateMapper = get(),
            applyHeadingLevel = get(),
            toggleInlineStyle = get(),
        )
    }

    viewModel {
        JournalDetailsViewModel(
            loadJournalEntry = get(),
            saveJournalEntry = get(),
            editParagraphText = get(),
            mergeParagraphOnBackspace = get(),
            focusParagraph = get(),
            toolbarDelegate = get(),
        )
    }
}
