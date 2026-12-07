package app.poledance.data.catalog

import app.poledance.domain.ElementId
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class CombosWithTest {
    @Test
    fun listsEachComboContainingTheElementOnceAlphabetically() =
        runTest {
            val repository = CatalogRepository(inMemoryCatalogDriver())
            repository.load(
                revision = 1,
                elements =
                    listOf(
                        move("gemini"),
                        move("cupid"),
                        combo("gemini-twice", "gemini", "cupid", "gemini"),
                        combo("cupid-only", "cupid"),
                        combo("gemini-cupid", "gemini", "cupid"),
                    ),
            )

            assertEquals(
                listOf("gemini-cupid", "gemini-twice"),
                repository.combosWith(ElementId("gemini")).map { it.id.value },
            )
        }
}
