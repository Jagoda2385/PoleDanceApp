package app.poledance.feature.catalog

import app.poledance.data.catalog.CatalogRepository

/** Repozytorium na świeżej bazie w pamięci. */
expect fun inMemoryCatalogRepository(): CatalogRepository

/** Ścieżka do nowego pliku w katalogu tymczasowym (plik jeszcze nie istnieje). */
expect fun tempFilePath(name: String): String
