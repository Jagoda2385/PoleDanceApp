package app.poledance.data.catalog

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import app.poledance.data.catalog.db.CatalogDatabase

actual fun inMemoryCatalogDriver(): SqlDriver = emptyInMemoryDriver().also { CatalogDatabase.Schema.create(it) }

actual fun emptyInMemoryDriver(): SqlDriver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
