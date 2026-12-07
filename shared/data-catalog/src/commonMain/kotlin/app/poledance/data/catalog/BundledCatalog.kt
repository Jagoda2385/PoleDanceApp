package app.poledance.data.catalog

import app.poledance.data.catalog.resources.Res

/** Wbudowana kopia katalogu, dołączona do aplikacji (zasób files/catalog.json). */
suspend fun readBundledCatalog(): CatalogSnapshot = parseCatalog(Res.readBytes("files/catalog.json").decodeToString())

/**
 * Wczytuje wbudowaną kopię przy starcie aplikacji. Zastępuje katalog w bazie tylko wtedy,
 * gdy nowsza wersja aplikacji przyniosła wyższą Rewizję katalogu (kryterium 19).
 */
suspend fun CatalogRepository.loadBundledCatalog() {
    val snapshot = readBundledCatalog()
    load(snapshot.revision, snapshot.elements)
}
