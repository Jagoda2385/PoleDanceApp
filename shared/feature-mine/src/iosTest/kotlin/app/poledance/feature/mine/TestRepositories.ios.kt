package app.poledance.feature.mine

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import app.cash.sqldelight.driver.native.wrapConnection
import app.poledance.data.catalog.CatalogRepository
import app.poledance.data.catalog.db.CatalogDatabase
import app.poledance.data.user.LearningRepository
import app.poledance.data.user.db.UserDatabase
import co.touchlab.sqliter.DatabaseConfiguration
import kotlinx.coroutines.CoroutineDispatcher
import kotlin.time.Clock

actual fun inMemoryCatalogRepository(): CatalogRepository = CatalogRepository(inMemoryDriver(CatalogDatabase.Schema))

actual fun inMemoryLearningRepository(
    dispatcher: CoroutineDispatcher,
    clock: Clock,
): LearningRepository = LearningRepository(inMemoryDriver(UserDatabase.Schema), clock, dispatcher)

private fun inMemoryDriver(schema: SqlSchema<QueryResult.Value<Unit>>): SqlDriver =
    NativeSqliteDriver(
        DatabaseConfiguration(
            name = null,
            inMemory = true,
            version = schema.version.toInt(),
            create = { connection -> wrapConnection(connection) { schema.create(it) } },
        ),
    )
