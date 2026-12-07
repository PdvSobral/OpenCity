package com.example.opencity.storage

import android.app.Application
import android.content.Context
import androidx.room3.Room

class OpenCityApplication : Application() {
    lateinit var container: AppContainer
    override fun onCreate() {
        super.onCreate();
        container = AppContainer(this)
    }
}

class AppContainer(context: Context) {
    // Miscellaneous values
    private val database = Room.databaseBuilder(context,AppDatabase::class.java, "opencity.db").build()

    // Repositories
    val settingsRepository: AppSettingsInterface by lazy { AppSettingsRepository(context.applicationContext) }
    val languageRepository: LanguageRepositoryInterface by lazy { LanguageRepository() }
    val reportsRepository: ReportsRepositoryInterface by lazy { ReportsRepository(database.reportsDao()) }

    /*
    val sessionRepository: SessionRepository = InMemorySessionRepository()   // signed-in state
    val notificationRepository: NotificationRepository = InMemoryNotificationRepository()
    val markerRepository: MarkerRepository = InMemoryMarkerRepository()
    val serverAddressValidator: ServerAddressValidator = ServerAddressValidator()
    */
}
