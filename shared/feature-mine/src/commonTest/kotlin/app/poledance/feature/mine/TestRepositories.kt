package app.poledance.feature.mine

import app.poledance.data.catalog.CatalogRepository
import app.poledance.data.user.LearningRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlin.time.Clock

/** Repozytorium katalogu na świeżej bazie w pamięci. */
expect fun inMemoryCatalogRepository(): CatalogRepository

/** Repozytorium statusów na świeżej user.db w pamięci. */
expect fun inMemoryLearningRepository(
    dispatcher: CoroutineDispatcher,
    clock: Clock,
): LearningRepository
