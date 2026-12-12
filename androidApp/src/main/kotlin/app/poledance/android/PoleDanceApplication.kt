package app.poledance.android

import android.app.Application
import app.poledance.data.catalog.CatalogRepository
import app.poledance.data.catalog.createCatalogRepository
import app.poledance.data.user.LearningRepository
import app.poledance.data.user.createLearningRepository
import app.poledance.feature.catalog.CatalogFilterStore
import app.poledance.feature.catalog.SETTINGS_FILE_NAME
import app.poledance.feature.catalog.StartStore
import app.poledance.feature.catalog.createCatalogFilterStore
import app.poledance.feature.catalog.createSettings
import app.poledance.feature.catalog.createStartStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Zależności na cały proces, także po obrocie ekranu: po jednym połączeniu z catalog.db i user.db
 * i jeden DataStore na plik ustawień (dwa na ten sam plik DataStore zgłasza jako błąd).
 */
class PoleDanceApplication : Application() {
    val catalogRepository: CatalogRepository by lazy { createCatalogRepository(this) }
    val learningRepository: LearningRepository by lazy { createLearningRepository(this) }

    /** Zakres na cały proces: zapis notatki dokańcza się w nim, nawet gdy karta już się zamknęła. */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val settings by lazy { createSettings(filesDir.resolve(SETTINGS_FILE_NAME).absolutePath) }
    val catalogFilterStore: CatalogFilterStore by lazy { createCatalogFilterStore(settings) }
    val startStore: StartStore by lazy { createStartStore(settings) }
}
