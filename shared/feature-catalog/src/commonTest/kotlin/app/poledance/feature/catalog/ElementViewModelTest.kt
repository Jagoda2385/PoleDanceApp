package app.poledance.feature.catalog

import app.poledance.domain.Combo
import app.poledance.domain.Element
import app.poledance.domain.ElementId
import app.poledance.domain.LocalizedText
import app.poledance.domain.Move
import app.poledance.domain.Pole
import app.poledance.domain.Transition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

// setMain/resetMain są oznaczone jako eksperymentalne w kotlinx-coroutines-test.
@OptIn(ExperimentalCoroutinesApi::class)
class ElementViewModelTest {
    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private val static = setOf(Pole.STATIC)
    private val gemini = Move(ElementId("gemini"), static, 3, LocalizedText("Gemini"))
    private val cupid = Move(ElementId("cupid"), static, 3, LocalizedText("Cupid"))
    private val geminiToCupid =
        Transition(ElementId("gemini-to-cupid"), static, 3, LocalizedText("Gemini → Cupid"), gemini.id, cupid.id)
    private val loveStory =
        Combo(
            ElementId("love-story"),
            static,
            3,
            LocalizedText("Love story"),
            listOf(gemini.id, geminiToCupid.id, cupid.id),
        )

    private suspend fun viewModelFor(
        id: ElementId,
        vararg catalog: Element,
    ): ElementViewModel {
        val repository = inMemoryCatalogRepository().also { it.load(revision = 1, elements = catalog.toList()) }
        return ElementViewModel(repository, id)
    }

    private suspend fun ElementViewModel.loaded() = state.first { it !is ElementUiState.Loading }

    @Test
    fun moveCardShowsTheMoveAndCombosWithIt() =
        runTest {
            val state =
                viewModelFor(
                    gemini.id,
                    gemini,
                    cupid,
                    geminiToCupid,
                    loveStory,
                ).loaded() as ElementUiState.Loaded

            assertEquals(gemini, state.element)
            assertEquals(listOf("love-story"), state.combos.map { it.id.value })
        }

    @Test
    fun transitionGetsItsEndsAndComboGetsItsStepsInOrder() =
        runTest {
            val transition =
                viewModelFor(
                    geminiToCupid.id,
                    gemini,
                    cupid,
                    geminiToCupid,
                    loveStory,
                ).loaded() as ElementUiState.Loaded
            assertEquals(mapOf(gemini.id to gemini, cupid.id to cupid), transition.related)
            assertEquals(listOf("love-story"), transition.combos.map { it.id.value })

            val combo =
                viewModelFor(
                    loveStory.id,
                    gemini,
                    cupid,
                    geminiToCupid,
                    loveStory,
                ).loaded() as ElementUiState.Loaded
            assertEquals(listOf(gemini, geminiToCupid, cupid), loveStory.steps.map { combo.related.getValue(it) })
        }

    @Test
    fun unknownIdEndsInNotFound() =
        runTest {
            assertEquals(ElementUiState.NotFound, viewModelFor(ElementId("missing"), gemini).loaded())
        }
}
