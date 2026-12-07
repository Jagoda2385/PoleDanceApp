package app.poledance.data.catalog

import app.cash.sqldelight.driver.native.NativeSqliteDriver

/** Repozytorium na pliku catalog.db w katalogu aplikacji. Starsza wersja schematu jest przebudowywana od zera. */
fun createCatalogRepository(): CatalogRepository =
    CatalogRepository(NativeSqliteDriver(catalogSchema, CATALOG_DATABASE_NAME))
