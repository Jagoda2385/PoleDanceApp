package app.poledance.feature.mine

import androidx.lifecycle.ViewModelStore
import app.poledance.data.user.LearningRepository
import app.poledance.domain.ElementId
import app.poledance.domain.LearningStatus.KNOW
import app.poledance.domain.LearningStatus.LEARNING
import app.poledance.domain.LearningStatus.WANT
import app.poledance.domain.LocalizedText
import app.poledance.domain.Move
import app.poledance.domain.Pole
import app.poledance.domain.Trick
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class MineViewModelTest {
    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    /** ViewModele testu; zamykane po każdym teście, żeby ich praca w tle nie przeszła do następnego. */
    private val viewModels = ViewModelStore()

    @AfterTest
    fun tearDown() {
        viewModels.clear()
        Dispatchers.resetMain()
    }

    private val static = setOf(Pole.STATIC)
    private val gemini = Move(ElementId("gemini"), static, 3, LocalizedText("Gemini"))
    private val cupid = Move(ElementId("cupid"), static, 3, LocalizedText("Cupid"))
    private val climb = Move(ElementId("climb"), static, 1, LocalizedText("Wspinaczka", "Climb"))
    private val fonji = Trick(ElementId("fonji"), static, 5, LocalizedText("Fonji"))

    private val clock =
        object : Clock {
            var now = Instant.parse("2026-12-11T10:00:00Z")

            override fun now() = now
        }

    /** Katalog bez [withdrawn] — jak po nowej Rewizji katalogu, która je wycofała. */
    private suspend fun TestScope.setUp(
        withdrawn: Set<ElementId> = emptySet(),
    ): Pair<MineViewModel, LearningRepository> {
        val catalog = inMemoryCatalogRepository()
        catalog.load(revision = 1, elements = listOf(gemini, cupid, climb, fonji).filter { it.id !in withdrawn })
        val learning = inMemoryLearningRepository(UnconfinedTestDispatcher(testScheduler), clock)
        val viewModel = MineViewModel(catalog, learning).also { viewModels.put("mine", it) }
        // stateIn(WhileSubscribed) liczy stan tylko, gdy ktoś go obserwuje — jak ekran.
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
        return viewModel to learning
    }

    @Test
    fun startsOnLearningAndListsFromTheLastChange() =
        runTest {
            val (viewModel, learning) = setUp()
            learning.setStatus(gemini.id, LEARNING)
            clock.now += 1.minutes
            learning.setStatus(climb.id, LEARNING)
            clock.now += 1.minutes
            learning.setStatus(cupid.id, WANT)

            // Czekamy na stan po ostatniej zmianie: wcześniejsze stany pośrednie też bywają emitowane.
            val state = viewModel.state.first { it.counts[LEARNING] == 2 && it.counts[WANT] == 1 }

            assertEquals(LEARNING, state.selected)
            assertEquals(listOf("climb", "gemini"), state.elements.map { it.id.value })
            assertEquals(mapOf(LEARNING to 2, WANT to 1, KNOW to 0), state.counts)
        }

    @Test
    fun otherTileShowsItsElements() =
        runTest {
            val (viewModel, learning) = setUp()
            learning.setStatus(cupid.id, WANT)
            learning.setStatus(fonji.id, KNOW)

            viewModel.selectTile(KNOW)

            val state = viewModel.state.first { it.selected == KNOW && it.elements.isNotEmpty() }
            assertEquals(listOf("fonji"), state.elements.map { it.id.value })
        }

    @Test
    fun countsAndListFollowStatusChangesLive() =
        runTest {
            val (viewModel, learning) = setUp()
            viewModel.state.first { !it.isLoading }

            // Katalog czyta na wątku w tle, więc czekamy na nowy stan zamiast sprawdzać od razu.
            learning.setStatus(gemini.id, LEARNING)
            viewModel.state.first { it.counts[LEARNING] == 1 && it.elements.size == 1 }

            learning.clearStatus(gemini.id)
            viewModel.state.first { it.counts[LEARNING] == 0 && it.elements.isEmpty() }
        }

    @Test
    fun elementWithdrawnFromTheCatalogIsLeftOutButKeepsItsStatus() =
        runTest {
            val (viewModel, learning) = setUp(withdrawn = setOf(cupid.id))
            learning.setStatus(cupid.id, LEARNING)
            learning.setStatus(gemini.id, LEARNING)

            val state = viewModel.state.first { it.elements.isNotEmpty() }

            assertEquals(listOf("gemini"), state.elements.map { it.id.value })
            assertEquals(1, state.counts[LEARNING])
            assertEquals(LEARNING, learning.status(cupid.id).first())
        }

    @Test
    fun elementWithOnlyANoteIsNotOnAnyTile() =
        runTest {
            val (viewModel, learning) = setUp()
            learning.setNote(gemini.id, "Sama notatka")

            val state = viewModel.state.first { !it.isLoading }

            assertEquals(mapOf(LEARNING to 0, WANT to 0, KNOW to 0), state.counts)
        }
}
