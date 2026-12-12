package app.poledance.feature.catalog

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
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

    @Test
    fun goingToTheBackgroundSavesTheNoteAtOnce() =
        runComposeUiTest {
            val repository = inMemoryCatalogRepository()
            val gemini = Move(ElementId("gemini"), setOf(Pole.STATIC), 3, LocalizedText("Gemini"))
            runBlocking { repository.load(revision = 1, elements = listOf(gemini)) }
            val learning = inMemoryLearningRepository(Dispatchers.IO)
            // Zapis po przerwie w pisaniu dopiero po minucie: w czasie testu notatkę może zapisać tylko przejście w tło.
            val viewModel =
                ElementViewModel(
                    repository,
                    learning,
                    gemini.id,
                    CoroutineScope(Dispatchers.IO),
                    noteSaveDelayMs = 60_000,
                )
            // Własny cykl życia, żeby udać przejście aplikacji w tło.
            val owner = TestLifecycleOwner()
            setContent {
                CompositionLocalProvider(LocalLifecycleOwner provides owner) {
                    ElementRoute(viewModel, onBack = {}, onElementClick = {})
                }
            }
            waitUntil(timeoutMillis = 5_000) { onAllNodesWithTag(NOTE_FIELD_TAG).fetchSemanticsNodes().isNotEmpty() }

            onNodeWithTag(NOTE_FIELD_TAG).performTextInput("Tuż przed wyjściem")
            runOnIdle { owner.registry.currentState = Lifecycle.State.CREATED }

            waitUntil(
                timeoutMillis = 5_000,
            ) { runBlocking { learning.note(gemini.id).first() } == "Tuż przed wyjściem" }
        }
}

private class TestLifecycleOwner : LifecycleOwner {
    val registry = LifecycleRegistry.createUnsafe(this).apply { currentState = Lifecycle.State.RESUMED }
    override val lifecycle: Lifecycle get() = registry
}
