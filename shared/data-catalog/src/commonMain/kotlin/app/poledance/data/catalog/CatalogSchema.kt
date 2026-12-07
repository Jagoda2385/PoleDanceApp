package app.poledance.data.catalog

import app.cash.sqldelight.db.AfterVersion
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import app.poledance.data.catalog.db.CatalogDatabase

/**
 * Wersja schematu catalog.db. Podnieś ją przy każdej zmianie plików .sq; pilnuje tego
 * CatalogSchemaTest, który porównuje schemat z zapisanym wzorcem.
 */
const val CATALOG_SCHEMA_VERSION = 3L

/**
 * Schemat catalog.db bez migracji: baza jest tylko kopią wbudowanego katalogu (i później
 * serwera), więc przy zmianie wersji usuwamy wszystko i tworzymy ją od nowa. Pusta baza ma
 * rewizję 0, więc aplikacja przy starcie wczyta wbudowany katalog. Dane użytkowniczki będą
 * w osobnej user.db z prawdziwymi migracjami, bo tam niczego nie wolno stracić.
 */
internal val catalogSchema =
    object : SqlSchema<QueryResult.Value<Unit>> {
        override val version: Long = CATALOG_SCHEMA_VERSION

        override fun create(driver: SqlDriver) = CatalogDatabase.Schema.create(driver)

        override fun migrate(
            driver: SqlDriver,
            oldVersion: Long,
            newVersion: Long,
            vararg callbacks: AfterVersion,
        ): QueryResult.Value<Unit> {
            dropAllTables(driver)
            return create(driver)
        }
    }

private fun dropAllTables(driver: SqlDriver) {
    // Najpierw tabele wirtualne (FTS): ich DROP usuwa też tabele pomocnicze, których nie wolno
    // usuwać osobno. Potem zwykłe tabele; indeksy znikają razem z nimi.
    tableNames(driver, virtual = true).forEach { driver.execute(null, "DROP TABLE IF EXISTS \"$it\"", 0) }
    tableNames(driver, virtual = false).forEach { driver.execute(null, "DROP TABLE IF EXISTS \"$it\"", 0) }
}

private fun tableNames(
    driver: SqlDriver,
    virtual: Boolean,
): List<String> {
    val condition = if (virtual) "sql LIKE 'CREATE VIRTUAL TABLE%'" else "name NOT LIKE 'sqlite_%'"
    return driver
        .executeQuery(
            identifier = null,
            sql = "SELECT name FROM sqlite_master WHERE type = 'table' AND $condition",
            mapper = { cursor ->
                QueryResult.Value(
                    buildList {
                        while (cursor.next().value) add(cursor.getString(0)!!)
                    },
                )
            },
            parameters = 0,
        ).value
}
