package app.poledance.data.user

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import app.cash.sqldelight.driver.native.wrapConnection
import app.poledance.data.user.db.UserDatabase
import co.touchlab.sqliter.DatabaseConfiguration

actual fun inMemoryUserDriver(): SqlDriver =
    NativeSqliteDriver(
        DatabaseConfiguration(
            name = null,
            inMemory = true,
            version = 1,
            create = { connection -> wrapConnection(connection) { UserDatabase.Schema.create(it) } },
        ),
    )
