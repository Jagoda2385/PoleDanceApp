package app.poledance.feature.catalog

import app.poledance.data.catalog.CatalogRepository
import app.poledance.data.user.LearningRepository
import kotlinx.coroutines.CoroutineDispatcher

/** Repozytorium na świeżej bazie w pamięci. */
expect fun inMemoryCatalogRepository(): CatalogRepository

/** Repozytorium statusów i notatek na świeżej user.db w pamięci; [dispatcher] testu daje przewidywalną kolejność. */
expect fun inMemoryLearningRepository(dispatcher: CoroutineDispatcher): LearningRepository

/** Ścieżka do nowego pliku w katalogu tymczasowym (plik jeszcze nie istnieje). */
expect fun tempFilePath(name: String): String
