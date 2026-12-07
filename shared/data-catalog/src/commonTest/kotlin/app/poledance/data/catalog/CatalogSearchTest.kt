package app.poledance.data.catalog

import app.poledance.domain.Element
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class CatalogSearchTest {
    private suspend fun repositoryWith(vararg elements: Element) =
        CatalogRepository(inMemoryCatalogDriver()).also { it.load(revision = 1, elements = elements.toList()) }

    private suspend fun CatalogRepository.foundIds(query: String) = search(query).map { it.element.id.value }

    @Test
    fun findsPolishNameRegardlessOfCaseAndPolishLetters() =
        runTest {
            val repository = repositoryWith(move("spider", pl = "Pająk"), move("boat", pl = "Łódź"))

            assertEquals(listOf("spider"), repository.foundIds("pajak"))
            assertEquals(listOf("spider"), repository.foundIds("Pająk"))
            assertEquals(listOf("spider"), repository.foundIds("PAJĄK"))
            assertEquals(listOf("boat"), repository.foundIds("lodz"))
        }

    @Test
    fun findsEnglishNameAndEveryAlias() =
        runTest {
            val repository =
                repositoryWith(
                    move("gemini", pl = "Gemini", en = "Gemini", aliases = listOf("Seahorse", "Outside leg hang")),
                    move("spider", pl = "Pająk", en = "Spider"),
                )

            assertEquals(listOf("spider"), repository.foundIds("spider"))
            assertEquals(listOf("gemini"), repository.foundIds("seahorse"))
            assertEquals(listOf("gemini"), repository.foundIds("outside leg"))
        }

    @Test
    fun matchesBeginningsOfWordsAndNeedsEveryWord() =
        runTest {
            val repository =
                repositoryWith(
                    move("scorpio", pl = "Closed Scorpio"),
                    move("gemini", pl = "Gemini", aliases = listOf("Seahorse")),
                )

            assertEquals(listOf("gemini"), repository.foundIds("sea"))
            assertEquals(listOf("scorpio"), repository.foundIds("Closed Sco"))
            assertEquals(listOf("scorpio"), repository.foundIds("sco"))
            assertEquals(emptyList(), repository.foundIds("orpio"))
            assertEquals(emptyList(), repository.foundIds("closed gemini"))
            assertEquals(emptyList(), repository.foundIds("  "))
        }

    @Test
    fun elementMatchingSeveralNamesAppearsOnce() =
        runTest {
            val repository =
                repositoryWith(move("gemini", pl = "Gemini", en = "Gemini", aliases = listOf("Gemini hang")))

            assertEquals(listOf("gemini"), repository.foundIds("gemini"))
        }

    @Test
    fun hitFoundOnlyThroughAliasCarriesThatAlias() =
        runTest {
            val repository =
                repositoryWith(
                    move("gemini", pl = "Gemini", aliases = listOf("Seahorse")),
                    move("seat", pl = "Siedzenie", en = "Seat", aliases = listOf("Sea chair")),
                )

            val hits = repository.search("sea").associate { it.element.id.value to it.matchedAlias }

            assertEquals(mapOf("gemini" to "Seahorse", "seat" to null), hits)
        }

    @Test
    fun ordersExactNameThenNameStartThenOtherNameThenAliasEachAlphabetically() =
        runTest {
            val repository =
                repositoryWith(
                    move("seahorse", pl = "Konik morski", aliases = listOf("Gemini split")),
                    move("inverted-gemini", pl = "Inverted Gemini"),
                    move("gemini-cupid", pl = "Gemini Cupid"),
                    move("gemini-ayesha", pl = "Gemini Ayesha"),
                    move("gemini", pl = "Bliźnięta", en = "Gemini"),
                )

            assertEquals(
                listOf("gemini", "gemini-ayesha", "gemini-cupid", "inverted-gemini", "seahorse"),
                repository.foundIds("gemini"),
            )
        }

    @Test
    fun tiesAreAlphabeticalInInterfaceLanguage() =
        runTest {
            val repository =
                repositoryWith(
                    move("first-in-polish", pl = "Anioł spin", en = "Wing spin"),
                    move("first-in-english", pl = "Wiatrak spin", en = "Angel spin"),
                )

            assertEquals(listOf("first-in-polish", "first-in-english"), repository.foundIds("spin"))
            assertEquals(
                listOf("first-in-english", "first-in-polish"),
                repository.search("spin", language = "en").map { it.element.id.value },
            )
        }
}
