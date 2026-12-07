package app.poledance.feature.catalog

import app.poledance.data.catalog.CatalogRepository

/** Repozytorium na świeżej bazie w pamięci. */
expect fun inMemoryCatalogRepository(): CatalogRepository
