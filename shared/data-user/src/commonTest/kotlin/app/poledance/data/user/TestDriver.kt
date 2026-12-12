package app.poledance.data.user

import app.cash.sqldelight.db.SqlDriver

/** Świeża baza user.db w pamięci, ze schematem; osobna dla każdego testu. */
expect fun inMemoryUserDriver(): SqlDriver
