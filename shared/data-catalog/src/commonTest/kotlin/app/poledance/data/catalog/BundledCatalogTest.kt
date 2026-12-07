package app.poledance.data.catalog

import app.poledance.domain.validate
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Kryterium 21: błędny wbudowany plik katalogu nie przejdzie CI. */
class BundledCatalogTest {
    @Test
    fun bundledCatalogPassesValidation() =
        runTest {
            val snapshot = readBundledCatalog()

            assertTrue(snapshot.elements.isNotEmpty())
            assertEquals(emptyList(), validate(snapshot.elements))
        }

    @Test
    fun bundledCatalogFillsEmptyDatabase() =
        runTest {
            val repository = CatalogRepository(inMemoryCatalogDriver())

            repository.loadBundledCatalog()

            assertEquals(readBundledCatalog().elements.size, repository.elements(CatalogFilter()).size)
        }
}
