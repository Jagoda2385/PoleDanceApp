package app.poledance.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import app.poledance.app.resources.Res
import app.poledance.app.resources.lesson_plans_soon
import app.poledance.app.resources.tab_lesson_plans
import app.poledance.data.catalog.CatalogRepository
import app.poledance.data.catalog.loadBundledCatalog
import app.poledance.data.user.LearningRepository
import app.poledance.designsystem.PoleDanceTheme
import app.poledance.domain.ElementId
import app.poledance.feature.catalog.CatalogFilterStore
import app.poledance.feature.catalog.CatalogRoute
import app.poledance.feature.catalog.CatalogViewModel
import app.poledance.feature.catalog.ElementRoute
import app.poledance.feature.catalog.ElementViewModel
import app.poledance.feature.catalog.SearchRoute
import app.poledance.feature.catalog.SearchViewModel
import app.poledance.feature.catalog.StartScreen
import app.poledance.feature.catalog.StartStore
import app.poledance.feature.mine.MineRoute
import app.poledance.feature.mine.MineViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Korzeń aplikacji; zależności tworzy punkt startowy platformy (Android, iOS), raz na proces.
 * [appScope] żyje tyle co proces: kończą się w nim zapisy, których nie wolno przerwać zamknięciem ekranu.
 */
@Composable
fun App(
    catalogRepository: CatalogRepository,
    learningRepository: LearningRepository,
    catalogFilterStore: CatalogFilterStore,
    startStore: StartStore,
    appScope: CoroutineScope,
) {
    PoleDanceTheme {
        // Przed pierwszym ekranem: wbudowany katalog trafia do bazy (przy pierwszym uruchomieniu
        // i po aktualizacji z wyższą Rewizją katalogu) i wiadomo, czy pokazać Start, więc nic nie mignie.
        var firstScreen by remember { mutableStateOf<Screen?>(null) }
        LaunchedEffect(catalogRepository) {
            catalogRepository.loadBundledCatalog()
            firstScreen = if (startStore.wasSeen()) Screen.Catalog else Screen.Start
        }
        firstScreen?.let {
            Navigation(
                it,
                catalogRepository,
                learningRepository,
                catalogFilterStore,
                startStore,
                appScope,
            )
        }
    }
}

@Composable
private fun Navigation(
    firstScreen: Screen,
    catalogRepository: CatalogRepository,
    learningRepository: LearningRepository,
    catalogFilterStore: CatalogFilterStore,
    startStore: StartStore,
    appScope: CoroutineScope,
) {
    val backStack = rememberNavBackStack(screenSaveConfiguration, firstScreen)
    val scope = rememberCoroutineScope()
    val language = LocalLocale.current.language
    val openElement: (ElementId) -> Unit = { backStack.add(Screen.Element(it.value)) }
    Box(Modifier.fillMaxSize()) {
        Screens(
            backStack,
            scope,
            language,
            openElement,
            catalogRepository,
            learningRepository,
            catalogFilterStore,
            startStore,
            appScope,
        )
        // Menu leży nad ekranem tylko na ekranach głównych zakładek; karty i Szukaj go nie mają.
        tabOnTop(backStack)?.let { tab ->
            val bottomInset = WindowInsets.safeDrawing.asPaddingValues().calculateBottomPadding()
            MainMenu(
                selected = tab,
                onSelect = { backStack.selectTab(it) },
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(start = 22.dp, end = 22.dp, bottom = bottomInset.coerceAtLeast(22.dp)),
            )
        }
    }
}

@Composable
private fun Screens(
    backStack: NavBackStack<NavKey>,
    scope: CoroutineScope,
    language: String,
    openElement: (ElementId) -> Unit,
    catalogRepository: CatalogRepository,
    learningRepository: LearningRepository,
    catalogFilterStore: CatalogFilterStore,
    startStore: StartStore,
    appScope: CoroutineScope,
) {
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators =
            listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                // Każdy ekran na stosie ma własne ViewModele, usuwane razem z nim.
                rememberViewModelStoreNavEntryDecorator(),
            ),
        entryProvider =
            entryProvider {
                entry<Screen.Start> {
                    StartScreen(
                        onStart = {
                            scope.launch { startStore.markSeen() }
                            // Start znika ze stosu, więc „wstecz” z katalogu zamyka aplikację.
                            backStack.add(Screen.Catalog)
                            backStack.remove(Screen.Start)
                        },
                    )
                }
                // Klucz z językiem: po zmianie języka w telefonie powstaje nowy ViewModel, bo stary
                // przeżyłby odtworzenie ekranu i dalej sortował według poprzedniego języka.
                entry<Screen.Catalog> {
                    CatalogRoute(
                        viewModel =
                            viewModel(
                                key = "catalog-$language",
                            ) { CatalogViewModel(catalogRepository, catalogFilterStore, language) },
                        onSearchClick = { backStack.add(Screen.Search) },
                        onElementClick = openElement,
                        bottomOverlay = MainMenuSpace,
                    )
                }
                entry<Screen.Search> {
                    SearchRoute(
                        viewModel =
                            viewModel(
                                key = "search-$language",
                            ) { SearchViewModel(catalogRepository, language) },
                        onBack = { backStack.removeLastOrNull() },
                        onElementClick = openElement,
                    )
                }
                entry<Screen.LessonPlans> {
                    ComingSoonScreen(Res.string.tab_lesson_plans, Res.string.lesson_plans_soon)
                }
                entry<Screen.Mine> {
                    MineRoute(
                        viewModel = viewModel { MineViewModel(catalogRepository, learningRepository) },
                        onElementClick = openElement,
                        onGoToCatalog = { backStack.selectTab(Tab.Catalog) },
                        bottomOverlay = MainMenuSpace,
                    )
                }
                entry<Screen.Element> { screen ->
                    val id = ElementId(screen.id)
                    ElementRoute(
                        viewModel =
                            viewModel(
                                key = "element-$language",
                            ) { ElementViewModel(catalogRepository, learningRepository, id, appScope, language) },
                        onBack = { backStack.removeLastOrNull() },
                        onElementClick = openElement,
                    )
                }
            },
    )
}
