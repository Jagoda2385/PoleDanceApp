package app.poledance.feature.mine

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import app.poledance.data.catalog.CatalogRepository
import app.poledance.data.catalog.db.CatalogDatabase
import app.poledance.data.user.LearningRepository
import app.poledance.data.user.db.UserDatabase
import kotlinx.coroutines.CoroutineDispatcher
import kotlin.time.Clock

actual fun inMemoryCatalogRepository(): CatalogRepository =
    CatalogRepository(JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY).also { CatalogDatabase.Schema.create(it) })

actual fun inMemoryLearningRepository(
    dispatcher: CoroutineDispatcher,
    clock: Clock,
): LearningRepository =
    LearningRepository(
        JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY).also {
            UserDatabase.Schema.create(it)
        },
        clock,
        dispatcher,
    )
