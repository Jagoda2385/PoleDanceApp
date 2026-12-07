package app.poledance.data.catalog

import app.cash.sqldelight.db.SqlDriver
import app.poledance.domain.ElementId
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class CatalogSchemaTest {
    /** Baza w kształcie z wersji 1: bez tabeli combo_step, z zapisaną rewizją 5. */
    private fun versionOneDatabase(): SqlDriver {
        val driver = emptyInMemoryDriver()
        listOf(
            "CREATE TABLE catalog_meta (id INTEGER NOT NULL PRIMARY KEY, revision INTEGER NOT NULL)",
            "INSERT INTO catalog_meta(id, revision) VALUES (1, 5)",
            """CREATE TABLE element (id TEXT NOT NULL PRIMARY KEY, kind TEXT NOT NULL, level INTEGER NOT NULL,
               pole_static INTEGER NOT NULL, pole_spin INTEGER NOT NULL, name_pl TEXT NOT NULL, name_en TEXT)""",
            "CREATE VIRTUAL TABLE search_term USING fts4(element_id, source, text_normalized, display_text)",
        ).forEach { driver.execute(null, it, 0) }
        return driver
    }

    @Test
    fun olderSchemaIsRebuiltSoTheBundledCatalogLoadsAgain() =
        runTest {
            val driver = versionOneDatabase()

            catalogSchema.migrate(driver, oldVersion = 1, newVersion = CATALOG_SCHEMA_VERSION)
            val repository = CatalogRepository(driver)
            repository.loadBundledCatalog()

            val bundled = readBundledCatalog()
            assertEquals(bundled.elements.size, repository.elements(CatalogFilter()).size)
            val firstMove = bundled.elements.first { it.kind == app.poledance.domain.Kind.MOVE }.id
            repository.combosWith(ElementId(firstMove.value))
        }
}
