package app.poledance.feature.catalog

import app.poledance.data.catalog.CatalogRepository
import app.poledance.domain.ElementId
import app.poledance.domain.Kind
import app.poledance.domain.LocalizedText
import app.poledance.domain.Move
import app.poledance.domain.Pole
import app.poledance.domain.Trick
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
class CatalogViewModelTest {
    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun move(
        id: String,
        poles: Set<Pole> = setOf(Pole.STATIC),
        level: Int = 1,
    ) = Move(ElementId(id), poles, level, LocalizedText(id))

    private suspend fun CatalogViewModel.shownIds() = state.first { !it.isLoading }.elements.map { it.id.value }

    private suspend fun repositoryWith(vararg elements: app.poledance.domain.Element): CatalogRepository =
        inMemoryCatalogRepository().also { it.load(revision = 1, elements = elements.toList()) }

    @Test
    fun startsWithWholeCatalog() =
        runTest {
            val repository = inMemoryCatalogRepository()
            repository.load(revision = 1, elements = listOf(move("gemini"), move("butterfly")))

            val state = CatalogViewModel(repository).state.first { !it.isLoading }

            assertEquals(listOf("butterfly", "gemini"), state.elements.map { it.id.value })
        }

    @Test
    fun kindAndLevelNarrowTheListAndAllKindsClearsKind() =
        runTest {
            val trick = Trick(ElementId("fonji"), setOf(Pole.STATIC), level = 3, name = LocalizedText("fonji"))
            val viewModel = CatalogViewModel(repositoryWith(move("gemini", level = 3), move("butterfly"), trick))

            viewModel.selectKind(Kind.MOVE)
            assertEquals(listOf("butterfly", "gemini"), viewModel.shownIds())

            viewModel.selectLevel(3)
            assertEquals(listOf("gemini"), viewModel.shownIds())

            viewModel.selectKind(null)
            assertEquals(listOf("fonji", "gemini"), viewModel.shownIds())
        }

    @Test
    fun tappingSelectedPoleClearsItAndTappingOtherSwitches() =
        runTest {
            val viewModel =
                CatalogViewModel(
                    repositoryWith(
                        move("static-only", poles = setOf(Pole.STATIC)),
                        move("spin-only", poles = setOf(Pole.SPIN)),
                    ),
                )

            viewModel.togglePole(Pole.STATIC)
            assertEquals(listOf("static-only"), viewModel.shownIds())

            viewModel.togglePole(Pole.SPIN)
            assertEquals(listOf("spin-only"), viewModel.shownIds())

            viewModel.togglePole(Pole.SPIN)
            assertEquals(listOf("spin-only", "static-only"), viewModel.shownIds())
        }

    @Test
    fun englishInterfaceListsByEnglishName() =
        runTest {
            val repository =
                repositoryWith(
                    Move(ElementId("spin-combo"), setOf(Pole.STATIC), 1, LocalizedText("Combo spinów", "Spin combo")),
                    Move(
                        ElementId("flowing-spin"),
                        setOf(Pole.STATIC),
                        1,
                        LocalizedText("Płynny spin", "Flowing spin"),
                    ),
                )

            assertEquals(listOf("flowing-spin", "spin-combo"), CatalogViewModel(repository, language = "en").shownIds())
        }
}
