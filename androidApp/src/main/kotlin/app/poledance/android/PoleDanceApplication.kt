package app.poledance.android

import android.app.Application
import app.poledance.data.catalog.CatalogRepository
import app.poledance.data.catalog.createCatalogRepository

/** Jedno repozytorium (jedno połączenie z catalog.db) na cały proces, także po obrocie ekranu. */
class PoleDanceApplication : Application() {
    val catalogRepository: CatalogRepository by lazy { createCatalogRepository(this) }
}
