package app.poledance.data.catalog

import app.poledance.domain.Element
import app.poledance.domain.Kind
import app.poledance.domain.Pole
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class CatalogFilterTest {
    private suspend fun repositoryWith(vararg elements: Element) =
        CatalogRepository(inMemoryCatalogDriver()).also { it.load(revision = 1, elements = elements.toList()) }

    private suspend fun CatalogRepository.ids(filter: CatalogFilter) = elements(filter).map { it.id.value }

    @Test
    fun withoutFiltersListsEveryElementAlphabeticallyByPolishName() =
        runTest {
            val repository =
                repositoryWith(
                    move("scorpio", pl = "Skorpion"),
                    move("boat", pl = "Łódź"),
                    move("gemini", pl = "Gemini"),
                    move("lady", pl = "Lady"),
                    move("mermaid", pl = "Mermaid"),
                )

            assertEquals(listOf("gemini", "lady", "boat", "mermaid", "scorpio"), repository.ids(CatalogFilter()))
        }

    @Test
    fun kindFilterShowsOnlyThatKind() =
        runTest {
            val repository = repositoryWith(move("gemini"), trick("fonji"), combo("spin-combo"), move("butterfly"))

            assertEquals(listOf("butterfly", "gemini"), repository.ids(CatalogFilter(kind = Kind.MOVE)))
            assertEquals(listOf("fonji"), repository.ids(CatalogFilter(kind = Kind.TRICK)))
            assertEquals(emptyList(), repository.ids(CatalogFilter(kind = Kind.TRANSITION)))
        }

    @Test
    fun poleFilterShowsElementsForThatPoleIncludingBoth() =
        runTest {
            val repository =
                repositoryWith(
                    move("static-only", poles = setOf(Pole.STATIC)),
                    move("spin-only", poles = setOf(Pole.SPIN)),
                    move("both", poles = setOf(Pole.STATIC, Pole.SPIN)),
                )

            assertEquals(listOf("both", "static-only"), repository.ids(CatalogFilter(pole = Pole.STATIC)))
            assertEquals(listOf("both", "spin-only"), repository.ids(CatalogFilter(pole = Pole.SPIN)))
        }

    @Test
    fun levelFilterShowsOnlyThatLevel() =
        runTest {
            val repository =
                repositoryWith(move("easy", level = 1), move("medium", level = 3), trick("hard", level = 3))

            assertEquals(listOf("hard", "medium"), repository.ids(CatalogFilter(level = 3)))
            assertEquals(emptyList(), repository.ids(CatalogFilter(level = 6)))
        }

    @Test
    fun filtersCombineAndCanLeaveNothing() =
        runTest {
            val repository =
                repositoryWith(
                    move("match", poles = setOf(Pole.SPIN), level = 2),
                    move("wrong-level", poles = setOf(Pole.SPIN), level = 3),
                    move("wrong-pole", poles = setOf(Pole.STATIC), level = 2),
                    trick("wrong-kind", poles = setOf(Pole.SPIN), level = 2),
                )

            assertEquals(listOf("match"), repository.ids(CatalogFilter(Kind.MOVE, Pole.SPIN, level = 2)))
            assertEquals(emptyList(), repository.ids(CatalogFilter(Kind.TRICK, Pole.STATIC, level = 2)))
        }

    @Test
    fun englishListIsAlphabeticalByEnglishNameOrPolishWhenMissing() =
        runTest {
            val repository =
                repositoryWith(
                    move("spin-combo", pl = "Combo spinów", en = "Spin combo"),
                    move("flowing-spin", pl = "Płynny spin", en = "Flowing spin"),
                    move("gemini", pl = "Gemini"),
                )

            assertEquals(
                listOf("flowing-spin", "gemini", "spin-combo"),
                repository.elements(CatalogFilter(), language = "en").map { it.id.value },
            )
        }
}
