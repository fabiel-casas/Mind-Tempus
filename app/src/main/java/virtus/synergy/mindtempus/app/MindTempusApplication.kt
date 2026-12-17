package virtus.synergy.mindtempus.app

import android.app.Application
import com.google.firebase.FirebaseApp
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import virtus.synergy.analytics.AnalyticsHandler
import virtus.synergy.journal.journalModule
import virtus.synergy.repository.repositoryModule
import virtus.synergy.settings.settingsModule
import virtus.synergy.timeline.timelineModule

/**
 * MindTempus
 * Created on 02/07/2023.
 * Author: johan
 */
class MindTempusApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        AnalyticsHandler.init()
        startKoin {
            androidLogger()
            androidContext(this@MindTempusApplication)
            modules(
                mainModule,
                repositoryModule,
                journalModule,
                timelineModule,
                settingsModule,
            )
        }
    }
}
