package app.poledance.data.catalog

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class CatalogRevisionTest {
    private suspend fun CatalogRepository.ids() = elements(CatalogFilter()).map { it.id.value }

    @Test
    fun higherRevisionReplacesWholeCatalog() =
        runTest {
            val repository = CatalogRepository(inMemoryCatalogDriver())
            repository.load(revision = 1, elements = listOf(move("gemini"), move("butterfly")))

            repository.load(revision = 2, elements = listOf(move("gemini", pl = "Gemini nowy"), move("cupid")))

            assertEquals(listOf("cupid", "gemini"), repository.ids())
            assertEquals(listOf("gemini"), repository.search("nowy").map { it.element.id.value })
            assertEquals(emptyList(), repository.search("butterfly"))
        }

    @Test
    fun sameOrLowerRevisionChangesNothing() =
        runTest {
            val repository = CatalogRepository(inMemoryCatalogDriver())
            repository.load(revision = 2, elements = listOf(move("gemini")))

            repository.load(revision = 2, elements = listOf(move("cupid")))
            repository.load(revision = 1, elements = listOf(move("butterfly")))

            assertEquals(listOf("gemini"), repository.ids())
            assertEquals(emptyList(), repository.search("cupid"))
        }
}
