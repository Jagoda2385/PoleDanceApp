package app.poledance.data.catalog

import app.cash.sqldelight.driver.native.NativeSqliteDriver
import app.poledance.data.catalog.db.CatalogDatabase

/** Repozytorium na pliku catalog.db w katalogu aplikacji. */
fun createCatalogRepository(): CatalogRepository =
    CatalogRepository(NativeSqliteDriver(CatalogDatabase.Schema, CATALOG_DATABASE_NAME))
