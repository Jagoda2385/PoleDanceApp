package app.poledance.feature.catalog

import androidx.lifecycle.ViewModelStore
import app.poledance.data.user.LearningRepository
import app.poledance.domain.Combo
import app.poledance.domain.Element
import app.poledance.domain.ElementId
import app.poledance.domain.LearningStatus
import app.poledance.domain.LocalizedText
import app.poledance.domain.Move
import app.poledance.domain.NOTE_MAX_LENGTH
import app.poledance.domain.Pole
import app.poledance.domain.Transition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

// setMain/resetMain są oznaczone jako eksperymentalne w kotlinx-coroutines-test.
@OptIn(ExperimentalCoroutinesApi::class)
class ElementViewModelTest {
    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    /**
     * ViewModele testu. Karta nasłuchuje statusu bez końca, więc każdy ViewModel trzeba zamknąć
     * przed resetMain: inaczej jego praca w tle trafia na zresetowany Main w następnym teście.
     */
    private val viewModels = ViewModelStore()

    @AfterTest
    fun tearDown() {
        viewModels.clear()
        Dispatchers.resetMain()
    }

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

    private suspend fun TestScope.viewModelFor(
        id: ElementId,
        vararg catalog: Element,
        learning: LearningRepository = inMemoryLearningRepository(UnconfinedTestDispatcher(testScheduler)),
    ): ElementViewModel {
        val repository = inMemoryCatalogRepository().also { it.load(revision = 1, elements = catalog.toList()) }
        return ElementViewModel(repository, learning, id, appScope = this).also {
            viewModels.put("card-${viewModels.keys().size}", it)
        }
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
    fun tappingAStatusSetsItAndTappingItAgainClearsIt() =
        runTest {
            val learning = inMemoryLearningRepository(UnconfinedTestDispatcher(testScheduler))
            val viewModel = viewModelFor(gemini.id, gemini, learning = learning)
            viewModel.loaded()

            viewModel.onStatusClick(LearningStatus.LEARNING)
            assertEquals(LearningStatus.LEARNING, (viewModel.state.value as ElementUiState.Loaded).status)

            viewModel.onStatusClick(LearningStatus.KNOW)
            assertEquals(LearningStatus.KNOW, learning.status(gemini.id).first())

            viewModel.onStatusClick(LearningStatus.KNOW)
            assertNull((viewModel.state.value as ElementUiState.Loaded).status)
            assertNull(learning.status(gemini.id).first())
        }

    @Test
    fun noteIsSavedAfterAPauseInTyping() =
        runTest {
            val learning = inMemoryLearningRepository(UnconfinedTestDispatcher(testScheduler))
            val viewModel = viewModelFor(gemini.id, gemini, learning = learning)

            viewModel.onNoteChange("Na lewą")
            advanceTimeBy(NOTE_SAVE_DELAY_MS - 1)
            viewModel.onNoteChange("Na lewą stronę lepiej")
            advanceTimeBy(NOTE_SAVE_DELAY_MS - 1)
            // Pisanie trwa, więc jeszcze nic nie zapisano.
            assertNull(learning.note(gemini.id).first())

            advanceTimeBy(2)
            assertEquals("Na lewą stronę lepiej", learning.note(gemini.id).first())
        }

    @Test
    fun leavingTheCardSavesTheNoteAtOnce() =
        runTest {
            val learning = inMemoryLearningRepository(UnconfinedTestDispatcher(testScheduler))
            val viewModel = viewModelFor(gemini.id, gemini, learning = learning)

            viewModel.onNoteChange("Tuż przed wyjściem")
            // Zamknięcie karty: ViewModelStore woła onCleared.
            viewModels.clear()
            // Zapis idzie w zakresie aplikacji (tu: testu), już po zamknięciu karty.
            runCurrent()

            assertEquals("Tuż przed wyjściem", learning.note(gemini.id).first())
        }

    @Test
    fun goingToTheBackgroundSavesWithoutWaitingForAPause() =
        runTest {
            val learning = inMemoryLearningRepository(UnconfinedTestDispatcher(testScheduler))
            val viewModel = viewModelFor(gemini.id, gemini, learning = learning)

            viewModel.onNoteChange("Zaraz zamknę aplikację")
            viewModel.saveNoteNow()
            runCurrent()
            assertEquals("Zaraz zamknę aplikację", learning.note(gemini.id).first())

            // Zaplanowany wcześniej zapis nie wraca później ze starszym tekstem.
            advanceTimeBy(NOTE_SAVE_DELAY_MS * 2)
            assertEquals("Zaraz zamknę aplikację", learning.note(gemini.id).first())
        }

    @Test
    fun savedNoteIsShownAndTooLongTextIsCut() =
        runTest {
            val learning = inMemoryLearningRepository(UnconfinedTestDispatcher(testScheduler))
            learning.setNote(gemini.id, "Zapisana wcześniej")
            val viewModel = viewModelFor(gemini.id, gemini, learning = learning)
            assertEquals("Zapisana wcześniej", viewModel.note)

            viewModel.onNoteChange("a".repeat(NOTE_MAX_LENGTH + 5))
            assertEquals(NOTE_MAX_LENGTH, viewModel.note.length)
        }

    @Test
    fun unknownIdEndsInNotFound() =
        runTest {
            assertEquals(ElementUiState.NotFound, viewModelFor(ElementId("missing"), gemini).loaded())
        }
}
