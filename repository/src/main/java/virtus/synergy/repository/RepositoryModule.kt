package virtus.synergy.repository

import androidx.room.Room
import org.koin.dsl.module
import virtus.synergy.repository.data.db.MindTempusDataBase

val repositoryModule = module {
    single {
        Room.databaseBuilder(
            get(),
            MindTempusDataBase::class.java,
            "mindTempus.db"
        ).build()
    }
    single {
        get<MindTempusDataBase>().journalDao()
    }
    single<JournalRepository> {
        JournalRepositoryImpl(journalDao = get())
    }
    single<SettingsRepository> {
        SettingsRepositoryImpl(sharedPreferences = get())
    }
}
