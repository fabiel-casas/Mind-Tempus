package virtus.synergy.journal

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import virtus.synergy.journal.screens.journal.details.JournalDetailsViewModel
import virtus.synergy.journal.screens.journal.selector.EmotionsSelectorViewModel

val journalModule = module {
    viewModel {
        JournalDetailsViewModel(journalRepository = get())
    }
    viewModel {
        EmotionsSelectorViewModel(journalRepository = get())
    }
}
