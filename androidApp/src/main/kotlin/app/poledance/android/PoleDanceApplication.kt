package app.poledance.android

import android.app.Application
import app.poledance.data.catalog.CatalogRepository
import app.poledance.data.catalog.createCatalogRepository
import app.poledance.feature.catalog.CatalogFilterStore
import app.poledance.feature.catalog.SETTINGS_FILE_NAME
import app.poledance.feature.catalog.StartStore
import app.poledance.feature.catalog.createCatalogFilterStore
import app.poledance.feature.catalog.createSettings
import app.poledance.feature.catalog.createStartStore

/**
 * Zależności na cały proces, także po obrocie ekranu: jedno połączenie z catalog.db i jeden
 * DataStore na plik ustawień (dwa na ten sam plik DataStore zgłasza jako błąd).
 */
class PoleDanceApplication : Application() {
    val catalogRepository: CatalogRepository by lazy { createCatalogRepository(this) }
    private val settings by lazy { createSettings(filesDir.resolve(SETTINGS_FILE_NAME).absolutePath) }
    val catalogFilterStore: CatalogFilterStore by lazy { createCatalogFilterStore(settings) }
    val startStore: StartStore by lazy { createStartStore(settings) }
}
