package app.poledance.data.catalog

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import app.cash.sqldelight.driver.native.wrapConnection
import app.poledance.data.catalog.db.CatalogDatabase
import co.touchlab.sqliter.DatabaseConfiguration

actual fun inMemoryCatalogDriver(): SqlDriver {
    val schema = CatalogDatabase.Schema
    return NativeSqliteDriver(
        DatabaseConfiguration(
            name = null,
            inMemory = true,
            version = schema.version.toInt(),
            create = { connection -> wrapConnection(connection) { schema.create(it) } },
        ),
    )
}
