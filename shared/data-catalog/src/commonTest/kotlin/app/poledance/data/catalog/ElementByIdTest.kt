package app.poledance.data.catalog

import app.poledance.domain.Alias
import app.poledance.domain.Combo
import app.poledance.domain.ElementId
import app.poledance.domain.LocalizedText
import app.poledance.domain.Move
import app.poledance.domain.Pole
import app.poledance.domain.Transition
import app.poledance.domain.Trick
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ElementByIdTest {
    private val both = setOf(Pole.STATIC, Pole.SPIN)

    private val gemini =
        Move(
            id = ElementId("gemini"),
            poles = setOf(Pole.STATIC),
            level = 3,
            name = LocalizedText("Gemini", "Gemini"),
            aliases = listOf(Alias("Seahorse", "en")),
            videoUrl = "https://example.com/gemini",
            instructions = listOf(LocalizedText("Chwyt", "Grip"), LocalizedText("Wejście")),
            cautions = LocalizedText("Uwaga na kolano"),
        )
    private val fonji =
        Trick(
            id = ElementId("fonji"),
            poles = setOf(Pole.STATIC),
            level = 5,
            name = LocalizedText("Fonji"),
            instructions = listOf(LocalizedText("Wejście"), LocalizedText("Wykonanie"), LocalizedText("Lądowanie")),
            spotting = LocalizedText("Asekuruj biodra", "Spot the hips"),
        )
    private val geminiToFonji =
        Transition(
            id = ElementId("gemini-to-fonji"),
            poles = both,
            level = 4,
            name = LocalizedText("Gemini → Fonji"),
            fromId = ElementId("gemini"),
            toId = ElementId("fonji"),
            instructions = listOf(LocalizedText("Zmiana chwytu")),
            cautions = LocalizedText("Nie puszczaj rurki"),
        )
    private val combo =
        Combo(
            id = ElementId("combo"),
            poles = both,
            level = 4,
            name = LocalizedText("Combo", "Combo"),
            steps = listOf(ElementId("gemini"), ElementId("gemini-to-fonji"), ElementId("fonji")),
            tips = LocalizedText("Płynnie"),
        )

    @Test
    fun returnsWholeElementOfEveryKindAndNullForUnknownId() =
        runTest {
            val repository = CatalogRepository(inMemoryCatalogDriver())
            repository.load(revision = 1, elements = listOf(gemini, fonji, geminiToFonji, combo))

            listOf(gemini, fonji, geminiToFonji, combo).forEach { assertEquals(it, repository.element(it.id)) }
            assertNull(repository.element(ElementId("missing")))
        }
}
