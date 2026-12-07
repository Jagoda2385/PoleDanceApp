package app.poledance.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.intl.Locale
import androidx.lifecycle.viewmodel.compose.viewModel
import app.poledance.data.catalog.CatalogRepository
import app.poledance.data.catalog.loadBundledCatalog
import app.poledance.feature.catalog.CatalogRoute
import app.poledance.feature.catalog.CatalogViewModel

/** Korzeń aplikacji; repozytorium tworzy punkt startowy platformy (Android, iOS). */
@Composable
fun App(catalogRepository: CatalogRepository) {
    PoleDanceTheme {
        // Wbudowany katalog trafia do bazy przed pierwszym ekranem: przy pierwszym uruchomieniu
        // i po aktualizacji aplikacji z wyższą Rewizją katalogu; w innym razie nic nie robi.
        var catalogReady by remember { mutableStateOf(false) }
        LaunchedEffect(catalogRepository) {
            catalogRepository.loadBundledCatalog()
            catalogReady = true
        }
        if (catalogReady) {
            val language = Locale.current.language
            // Klucz z językiem: po zmianie języka w telefonie powstaje nowy ViewModel, bo stary
            // przeżyłby odtworzenie ekranu i dalej sortował według poprzedniego języka.
            CatalogRoute(viewModel(key = "catalog-$language") { CatalogViewModel(catalogRepository, language) })
        }
    }
}
