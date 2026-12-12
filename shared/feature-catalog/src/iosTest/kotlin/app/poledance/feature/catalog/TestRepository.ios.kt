package app.poledance.feature.catalog

import app.cash.sqldelight.driver.native.NativeSqliteDriver
import app.cash.sqldelight.driver.native.wrapConnection
import app.poledance.data.catalog.CatalogRepository
import app.poledance.data.catalog.db.CatalogDatabase
import app.poledance.data.user.LearningRepository
import app.poledance.data.user.db.UserDatabase
import co.touchlab.sqliter.DatabaseConfiguration
import kotlinx.coroutines.CoroutineDispatcher

actual fun inMemoryCatalogRepository(): CatalogRepository {
    val schema = CatalogDatabase.Schema
    val driver =
        NativeSqliteDriver(
            DatabaseConfiguration(
                name = null,
                inMemory = true,
                version = schema.version.toInt(),
                create = { connection -> wrapConnection(connection) { schema.create(it) } },
            ),
        )
    return CatalogRepository(driver)
}

actual fun inMemoryLearningRepository(dispatcher: CoroutineDispatcher): LearningRepository {
    val schema = UserDatabase.Schema
    val driver =
        NativeSqliteDriver(
            DatabaseConfiguration(
                name = null,
                inMemory = true,
                version = schema.version.toInt(),
                create = { connection -> wrapConnection(connection) { schema.create(it) } },
            ),
        )
    return LearningRepository(driver, dispatcher = dispatcher)
}

actual fun tempFilePath(name: String): String =
    platform.Foundation.NSTemporaryDirectory() + platform.Foundation.NSUUID().UUIDString() + "-" + name
