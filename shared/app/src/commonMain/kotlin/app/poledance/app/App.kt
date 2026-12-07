package app.poledance.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLocale
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import app.poledance.data.catalog.CatalogRepository
import app.poledance.data.catalog.loadBundledCatalog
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
import kotlinx.coroutines.launch

/** Korzeń aplikacji; zależności tworzy punkt startowy platformy (Android, iOS), raz na proces. */
@Composable
fun App(
    catalogRepository: CatalogRepository,
    catalogFilterStore: CatalogFilterStore,
    startStore: StartStore,
) {
    PoleDanceTheme {
        // Przed pierwszym ekranem: wbudowany katalog trafia do bazy (przy pierwszym uruchomieniu
        // i po aktualizacji z wyższą Rewizją katalogu) i wiadomo, czy pokazać Start, więc nic nie mignie.
        var firstScreen by remember { mutableStateOf<Screen?>(null) }
        LaunchedEffect(catalogRepository) {
            catalogRepository.loadBundledCatalog()
            firstScreen = if (startStore.wasSeen()) Screen.Catalog else Screen.Start
        }
        firstScreen?.let { Navigation(it, catalogRepository, catalogFilterStore, startStore) }
    }
}

@Composable
private fun Navigation(
    firstScreen: Screen,
    catalogRepository: CatalogRepository,
    catalogFilterStore: CatalogFilterStore,
    startStore: StartStore,
) {
    val backStack = rememberNavBackStack(screenSaveConfiguration, firstScreen)
    val scope = rememberCoroutineScope()
    val language = LocalLocale.current.language
    val openElement: (ElementId) -> Unit = { backStack.add(Screen.Element(it.value)) }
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
                entry<Screen.Element> { screen ->
                    val id = ElementId(screen.id)
                    ElementRoute(
                        viewModel =
                            viewModel(
                                key = "element-$language",
                            ) { ElementViewModel(catalogRepository, id, language) },
                        onBack = { backStack.removeLastOrNull() },
                        onElementClick = openElement,
                    )
                }
            },
    )
}
