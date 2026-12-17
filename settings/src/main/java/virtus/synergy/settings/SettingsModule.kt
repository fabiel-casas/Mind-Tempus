package virtus.synergy.settings

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val settingsModule = module {
    viewModel {
        SettingsViewModel(
            settingsRepository = get(),
            notificationCreator = get(),
        )
    }
}
