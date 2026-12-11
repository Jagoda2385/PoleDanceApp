package app.poledance.feature.catalog

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import app.poledance.domain.Alias
import app.poledance.domain.ElementId
import app.poledance.domain.LearningStatus
import app.poledance.domain.LocalizedText
import app.poledance.domain.Move
import app.poledance.domain.Pole
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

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
            val learning = inMemoryLearningRepository(Dispatchers.IO)
            val viewModel = ElementViewModel(repository, learning, gemini.id, appScope = CoroutineScope(Dispatchers.IO))
            setContent { ElementRoute(viewModel, onBack = {}, onElementClick = {}) }

            waitUntil(timeoutMillis = 5_000) { onAllNodesWithText("Gemini").fetchSemanticsNodes().isNotEmpty() }
            onNodeWithText("Closed Scorpio, Seahorse", substring = true).assertIsDisplayed()
            // Instrukcja w języku maszyny: polska albo angielska.
            onAllNodesWithText("Grip above your head")
                .fetchSemanticsNodes()
                .ifEmpty {
                    onAllNodesWithText("Chwyt nad głową").fetchSemanticsNodes()
                }.let { check(it.isNotEmpty()) { "Brak punktu Instrukcji na karcie" } }
        }

    @Test
    fun tappingAStatusOnTheCardSelectsItAndTappingAgainClearsIt() =
        runComposeUiTest {
            val repository = inMemoryCatalogRepository()
            val gemini = Move(ElementId("gemini"), setOf(Pole.STATIC), 3, LocalizedText("Gemini"))
            runBlocking { repository.load(revision = 1, elements = listOf(gemini)) }
            val learning = inMemoryLearningRepository(Dispatchers.IO)
            val viewModel = ElementViewModel(repository, learning, gemini.id, appScope = CoroutineScope(Dispatchers.IO))
            setContent { ElementRoute(viewModel, onBack = {}, onElementClick = {}) }

            val tag = statusTag(LearningStatus.LEARNING)

            fun learningSelected(selected: Boolean) =
                onAllNodesWithTag(tag).fetchSemanticsNodes().any {
                    it.config.getOrNull(SemanticsProperties.Selected) ==
                        selected
                }

            waitUntil(timeoutMillis = 5_000) { learningSelected(false) }
            onNodeWithTag(tag).performClick()
            waitUntil(timeoutMillis = 5_000) { learningSelected(true) }
            assertEquals(LearningStatus.LEARNING, runBlocking { learning.status(gemini.id).first() })

            onNodeWithTag(tag).performClick()
            waitUntil(timeoutMillis = 5_000) { learningSelected(false) }
            assertNull(runBlocking { learning.status(gemini.id).first() })
        }
}
