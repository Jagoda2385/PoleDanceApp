package app.poledance.feature.catalog

import app.poledance.data.catalog.CatalogFilter
import app.poledance.data.catalog.CatalogRepository
import app.poledance.domain.ElementId
import app.poledance.domain.Kind
import app.poledance.domain.LocalizedText
import app.poledance.domain.Move
import app.poledance.domain.Pole
import app.poledance.domain.Trick
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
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

    private fun freshFilterStore() = createCatalogFilterStore(createSettings(tempFilePath(SETTINGS_FILE_NAME)))

    private suspend fun CatalogViewModel.shownIds() = state.first { !it.isLoading }.elements.map { it.id.value }

    private suspend fun repositoryWith(vararg elements: app.poledance.domain.Element): CatalogRepository =
        inMemoryCatalogRepository().also { it.load(revision = 1, elements = elements.toList()) }

    @Test
    fun startsWithWholeCatalog() =
        runTest {
            val repository = inMemoryCatalogRepository()
            repository.load(revision = 1, elements = listOf(move("gemini"), move("butterfly")))

            val state = CatalogViewModel(repository, freshFilterStore()).state.first { !it.isLoading }

            assertEquals(listOf("butterfly", "gemini"), state.elements.map { it.id.value })
        }

    @Test
    fun kindAndLevelNarrowTheListAndAllKindsClearsKind() =
        runTest {
            val trick = Trick(ElementId("fonji"), setOf(Pole.STATIC), level = 3, name = LocalizedText("fonji"))
            val viewModel =
                CatalogViewModel(
                    filterStore = freshFilterStore(),
                    repository = repositoryWith(move("gemini", level = 3), move("butterfly"), trick),
                )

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
                    freshFilterStore(),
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

            assertEquals(
                listOf("flowing-spin", "spin-combo"),
                CatalogViewModel(repository, freshFilterStore(), language = "en").shownIds(),
            )
        }

    @Test
    fun filtersAreTheSameAfterReopeningTheApp() =
        runTest {
            val repository = repositoryWith(move("gemini", poles = setOf(Pole.SPIN), level = 3), move("butterfly"))
            val file = tempFilePath(SETTINGS_FILE_NAME)

            val firstRun = CoroutineScope(Dispatchers.Default + Job())
            val before = CatalogViewModel(repository, createCatalogFilterStore(createSettings(file, firstRun)))
            before.selectKind(Kind.MOVE)
            before.togglePole(Pole.SPIN)
            before.selectLevel(3)
            before.shownIds()
            firstRun.cancel()

            // Nowy DataStore na tym samym pliku: jak po zamknięciu i ponownym otwarciu aplikacji.
            val after = CatalogViewModel(repository, createCatalogFilterStore(createSettings(file)))

            assertEquals(CatalogFilter(Kind.MOVE, Pole.SPIN, level = 3), after.state.first { !it.isLoading }.filter)
            assertEquals(listOf("gemini"), after.shownIds())
        }

    @Test
    fun withoutSavedFiltersCatalogStartsUnfiltered() =
        runTest {
            val state =
                CatalogViewModel(
                    repositoryWith(move("gemini")),
                    freshFilterStore(),
                ).state.first { !it.isLoading }

            assertEquals(CatalogFilter(), state.filter)
        }
}
