package app.poledance.data.catalog

import app.cash.sqldelight.db.SqlDriver

/** Świeża baza katalogu w pamięci, ze schematem; osobna dla każdego testu. */
expect fun inMemoryCatalogDriver(): SqlDriver

/** Pusta baza w pamięci, bez schematu: do budowania starych wersji bazy w testach. */
expect fun emptyInMemoryDriver(): SqlDriver
