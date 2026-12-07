package app.poledance.data.catalog

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Strażnik wersji: gdy zmienisz pliki .sq, ten test nie przejdzie. Podnieś wtedy
 * CATALOG_SCHEMA_VERSION, a tu EXPECTED_VERSION i nowy schemat z komunikatu testu. Bez podniesienia wersji
 * telefony ze starą bazą nie przebudowałyby jej i aplikacja trafiłaby na brakujące tabele.
 */
class CatalogSchemaGuardTest {
    @Test
    fun schemaMatchesItsVersion() {
        assertEquals(
            expected = EXPECTED_VERSION to EXPECTED_SCHEMA,
            actual = CATALOG_SCHEMA_VERSION to schemaOf(inMemoryCatalogDriver()),
            message = "Schemat catalog.db się zmienił: podnieś CATALOG_SCHEMA_VERSION i zaktualizuj EXPECTED_SCHEMA.",
        )
    }

    /** Polecenia CREATE z sqlite_master, bez tabel pomocniczych FTS (zależą od wersji SQLite). */
    private fun schemaOf(driver: SqlDriver): String {
        val rows =
            driver
                .executeQuery(
                    identifier = null,
                    sql = "SELECT name, sql FROM sqlite_master WHERE sql IS NOT NULL ORDER BY name",
                    mapper = { cursor ->
                        QueryResult.Value(
                            buildList {
                                while (cursor.next().value) {
                                    add(cursor.getString(0)!! to cursor.getString(1)!!)
                                }
                            },
                        )
                    },
                    parameters = 0,
                ).value
        val virtualTables = rows.filter { (_, sql) -> sql.startsWith("CREATE VIRTUAL TABLE") }.map { it.first }
        return rows
            .filterNot { (name, _) -> virtualTables.any { name.startsWith("${it}_") } }
            .joinToString("\n") { it.second.replace(Regex("\\s+"), " ") }
    }
}

/** Wersja, której odpowiada [EXPECTED_SCHEMA]. */
private const val EXPECTED_VERSION = 3L

private val EXPECTED_SCHEMA =
    listOf(
        "CREATE TABLE catalog_meta ( id INTEGER NOT NULL PRIMARY KEY CHECK (id = 1), revision INTEGER NOT NULL )",
        "CREATE TABLE combo_step ( combo_id TEXT NOT NULL, position INTEGER NOT NULL, element_id TEXT NOT NULL, " +
            "PRIMARY KEY (combo_id, position) )",
        "CREATE INDEX combo_step_element ON combo_step(element_id)",
        "CREATE TABLE element ( id TEXT NOT NULL PRIMARY KEY, kind TEXT NOT NULL, level INTEGER NOT NULL, " +
            "pole_static INTEGER NOT NULL, pole_spin INTEGER NOT NULL, name_pl TEXT NOT NULL, name_en TEXT, body TEXT NOT NULL )",
        "CREATE VIRTUAL TABLE search_term USING fts4( element_id TEXT NOT NULL, source TEXT NOT NULL, " +
            "text_normalized TEXT NOT NULL, display_text TEXT NOT NULL, notindexed=element_id, notindexed=source, " +
            "notindexed=display_text )",
    ).joinToString("\n")
