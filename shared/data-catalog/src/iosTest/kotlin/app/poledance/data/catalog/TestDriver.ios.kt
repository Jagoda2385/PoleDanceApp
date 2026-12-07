package app.poledance.data.catalog

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import app.cash.sqldelight.driver.native.wrapConnection
import app.poledance.data.catalog.db.CatalogDatabase
import co.touchlab.sqliter.DatabaseConfiguration

actual fun inMemoryCatalogDriver(): SqlDriver = emptyInMemoryDriver().also { CatalogDatabase.Schema.create(it) }

actual fun emptyInMemoryDriver(): SqlDriver =
    NativeSqliteDriver(
        DatabaseConfiguration(
            name = null,
            inMemory = true,
            version = 1,
            create = { connection -> wrapConnection(connection) { } },
        ),
    )
