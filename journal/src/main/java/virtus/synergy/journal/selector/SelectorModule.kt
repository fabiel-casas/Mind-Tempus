package virtus.synergy.journal.selector

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val selectorModule = module {
    viewModel {
        EmotionsSelectorViewModel(journalRepository = get())
    }
}
