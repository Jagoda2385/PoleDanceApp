package app.poledance.data.catalog

import app.cash.sqldelight.db.SqlDriver

/** Świeża baza katalogu w pamięci, ze schematem; osobna dla każdego testu. */
expect fun inMemoryCatalogDriver(): SqlDriver
