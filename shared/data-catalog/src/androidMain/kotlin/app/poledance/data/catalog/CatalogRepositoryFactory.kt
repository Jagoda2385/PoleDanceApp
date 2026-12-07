package app.poledance.data.catalog

import android.content.Context
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import app.poledance.data.catalog.db.CatalogDatabase

/** Repozytorium na pliku catalog.db w prywatnym katalogu aplikacji. */
fun createCatalogRepository(context: Context): CatalogRepository =
    CatalogRepository(AndroidSqliteDriver(CatalogDatabase.Schema, context, CATALOG_DATABASE_NAME))
