package app.poledance.feature.catalog

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import app.poledance.data.catalog.CatalogRepository
import app.poledance.data.catalog.db.CatalogDatabase
import app.poledance.data.user.LearningRepository
import app.poledance.data.user.db.UserDatabase
import kotlinx.coroutines.CoroutineDispatcher

actual fun inMemoryCatalogRepository(): CatalogRepository {
    val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
    CatalogDatabase.Schema.create(driver)
    return CatalogRepository(driver)
}

actual fun inMemoryLearningRepository(dispatcher: CoroutineDispatcher): LearningRepository {
    val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
    UserDatabase.Schema.create(driver)
    return LearningRepository(driver, dispatcher = dispatcher)
}

actual fun tempFilePath(name: String): String =
    java.nio.file.Files
        .createTempDirectory("poledance")
        .resolve(name)
        .toString()
