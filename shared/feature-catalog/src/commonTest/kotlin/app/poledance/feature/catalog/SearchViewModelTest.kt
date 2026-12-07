package app.poledance.feature.catalog

import app.poledance.domain.Combo
import app.poledance.domain.Element
import app.poledance.domain.ElementId
import app.poledance.domain.Kind
import app.poledance.domain.LocalizedText
import app.poledance.domain.Move
import app.poledance.domain.Pole
import app.poledance.domain.Transition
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
class SearchViewModelTest {
    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private val static = setOf(Pole.STATIC)

    private fun move(name: String) = Move(ElementId(name), static, 1, LocalizedText(name))

    private fun trick(name: String) = Trick(ElementId(name), static, 1, LocalizedText(name))

    private fun transition(
        name: String,
        from: String,
        to: String,
    ) = Transition(ElementId(name), static, 1, LocalizedText(name), ElementId(from), ElementId(to))

    private fun combo(
        name: String,
        vararg steps: String,
    ) = Combo(ElementId(name), static, 1, LocalizedText(name), steps.map(::ElementId))

    private suspend fun searchViewModelWith(vararg elements: Element) =
        SearchViewModel(inMemoryCatalogRepository().also { it.load(revision = 1, elements = elements.toList()) })

    /** Widoczne grupy jako „tytuł: id, id”, żeby porównywać je jednym napisem. */
    private suspend fun SearchViewModel.shownGroups(): List<String> =
        state.first { !it.isLoading }.visibleGroups.map { group ->
            val title =
                when (val heading = group.heading) {
                    is SearchGroupHeading.OfKind -> heading.kind.name
                    is SearchGroupHeading.CombosWith -> "COMBOS WITH ${heading.element.id.value}"
                }
            "$title: " + group.hits.joinToString { it.element.id.value }
        }

    @Test
    fun groupsHitsByKindInFixedOrderAndEmptyQueryShowsNothing() =
        runTest {
            val viewModel =
                searchViewModelWith(
                    combo("spin combo", "spin trick"),
                    transition("spin a to b", from = "spin a", to = "spin b"),
                    trick("spin trick"),
                    move("spin a"),
                    move("spin b"),
                )

            viewModel.onQueryChange("spin")
            assertEquals(
                listOf(
                    "MOVE: spin a, spin b",
                    "TRICK: spin trick",
                    "TRANSITION: spin a to b",
                    "COMBO: spin combo",
                ),
                viewModel.shownGroups(),
            )

            viewModel.onQueryChange("  ")
            assertEquals(emptyList(), viewModel.shownGroups())
        }

    @Test
    fun everyFoundMoveInSomeComboGetsCombosWithGroup() =
        runTest {
            val viewModel =
                searchViewModelWith(
                    move("gemini"),
                    move("gemini split"),
                    move("cupid"),
                    trick("gemini trick"),
                    combo("love story", "gemini", "cupid"),
                    combo("arrow", "cupid", "gemini"),
                    combo("trick combo", "gemini trick"),
                )

            viewModel.onQueryChange("gemini")

            assertEquals(
                listOf(
                    "MOVE: gemini, gemini split",
                    "TRICK: gemini trick",
                    "COMBOS WITH gemini: arrow, love story",
                ),
                viewModel.shownGroups(),
            )
        }

    @Test
    fun tabShowsOnlyItsGroupsAndComboTabIncludesCombosWith() =
        runTest {
            val viewModel =
                searchViewModelWith(
                    move("gemini"),
                    combo("gemini combo", "gemini"),
                    trick("fonji"),
                )
            viewModel.onQueryChange("gemini")

            viewModel.selectKind(Kind.COMBO)
            assertEquals(listOf("COMBO: gemini combo", "COMBOS WITH gemini: gemini combo"), viewModel.shownGroups())

            viewModel.selectKind(Kind.TRICK)
            assertEquals(emptyList(), viewModel.shownGroups())

            viewModel.selectKind(null)
            assertEquals(3, viewModel.shownGroups().size)
        }
}
