package app.poledance.data.user

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import app.poledance.data.user.db.UserDatabase

actual fun inMemoryUserDriver(): SqlDriver =
    JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY).also {
        UserDatabase.Schema.create(it)
    }
