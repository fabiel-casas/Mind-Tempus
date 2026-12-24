package virtus.synergy.journal

import org.koin.dsl.module
import virtus.synergy.journal.editor.editorModule
import virtus.synergy.journal.selector.selectorModule

val journalModule = module {
    includes(
        editorModule,
        selectorModule,
    )
}
