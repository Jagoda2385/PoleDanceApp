package app.poledance.data.catalog

import app.poledance.domain.ElementId
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class SummariesTest {
    @Test
    fun keepsTheRequestedOrderAndSkipsElementsMissingFromTheCatalog() =
        runTest {
            val repository = CatalogRepository(inMemoryCatalogDriver())
            repository.load(revision = 1, elements = listOf(move("gemini"), move("cupid"), trick("fonji")))

            val summaries = repository.summaries(listOf("fonji", "withdrawn", "gemini").map(::ElementId))

            assertEquals(listOf("fonji", "gemini"), summaries.map { it.id.value })
        }

    @Test
    fun handlesMoreIdsThanOneQueryAccepts() =
        runTest {
            val repository = CatalogRepository(inMemoryCatalogDriver())
            val elements = (1..1200).map { move("m$it") }
            repository.load(revision = 1, elements = elements)

            val summaries = repository.summaries(elements.map { it.id }.reversed())

            assertEquals(elements.map { it.id }.reversed(), summaries.map { it.id })
        }
}
