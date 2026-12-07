package app.poledance.feature.catalog

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import app.poledance.domain.Alias
import app.poledance.domain.ElementId
import app.poledance.domain.LocalizedText
import app.poledance.domain.Move
import app.poledance.domain.Pole
import kotlinx.coroutines.runBlocking
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class ElementScreenTest {
    @Test
    fun moveCardShowsNameOtherNamesAndInstructions() =
        runComposeUiTest {
            val repository = inMemoryCatalogRepository()
            val gemini =
                Move(
                    id = ElementId("gemini"),
                    poles = setOf(Pole.STATIC),
                    level = 3,
                    name = LocalizedText("Gemini"),
                    aliases = listOf(Alias("Closed Scorpio", "en"), Alias("Seahorse", "en")),
                    instructions = listOf(LocalizedText("Chwyt nad głową", "Grip above your head")),
                )
            runBlocking { repository.load(revision = 1, elements = listOf(gemini)) }
            setContent { ElementRoute(ElementViewModel(repository, gemini.id), onBack = {}, onElementClick = {}) }

            waitUntil(timeoutMillis = 5_000) { onAllNodesWithText("Gemini").fetchSemanticsNodes().isNotEmpty() }
            onNodeWithText("Closed Scorpio, Seahorse", substring = true).assertIsDisplayed()
            // Instrukcja w języku maszyny: polska albo angielska.
            onAllNodesWithText("Grip above your head")
                .fetchSemanticsNodes()
                .ifEmpty {
                    onAllNodesWithText("Chwyt nad głową").fetchSemanticsNodes()
                }.let { check(it.isNotEmpty()) { "Brak punktu Instrukcji na karcie" } }
        }
}
