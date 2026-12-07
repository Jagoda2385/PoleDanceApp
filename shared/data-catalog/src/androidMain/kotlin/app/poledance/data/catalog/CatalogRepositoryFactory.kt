package app.poledance.data.catalog

import android.content.Context
import app.cash.sqldelight.driver.android.AndroidSqliteDriver

/** Repozytorium na pliku catalog.db w prywatnym katalogu aplikacji. Starsza wersja schematu jest przebudowywana od zera. */
fun createCatalogRepository(context: Context): CatalogRepository =
    CatalogRepository(AndroidSqliteDriver(catalogSchema, context, CATALOG_DATABASE_NAME))
