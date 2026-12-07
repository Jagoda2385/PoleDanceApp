package app.poledance.android

import android.app.Application
import app.poledance.data.catalog.CatalogRepository
import app.poledance.data.catalog.createCatalogRepository
import app.poledance.feature.catalog.CatalogFilterStore
import app.poledance.feature.catalog.SETTINGS_FILE_NAME
import app.poledance.feature.catalog.createCatalogFilterStore

/**
 * Zależności na cały proces, także po obrocie ekranu: jedno połączenie z catalog.db i jeden
 * DataStore na plik ustawień (dwa na ten sam plik DataStore zgłasza jako błąd).
 */
class PoleDanceApplication : Application() {
    val catalogRepository: CatalogRepository by lazy { createCatalogRepository(this) }
    val catalogFilterStore: CatalogFilterStore by lazy {
        createCatalogFilterStore(filesDir.resolve(SETTINGS_FILE_NAME).absolutePath)
    }
}
