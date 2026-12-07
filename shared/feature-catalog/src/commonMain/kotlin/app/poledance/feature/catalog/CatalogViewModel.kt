package app.poledance.feature.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.poledance.data.catalog.CatalogFilter
import app.poledance.data.catalog.CatalogRepository
import app.poledance.data.catalog.ElementSummary
import app.poledance.domain.Kind
import app.poledance.domain.Pole
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Stan ekranu katalogu; podczas wczytywania widać poprzednie wiersze, więc lista nie mruga. */
data class CatalogUiState(
    val filter: CatalogFilter = CatalogFilter(),
    val elements: List<ElementSummary> = emptyList(),
    val isLoading: Boolean = true,
)

/** [language]: język interfejsu (kod ISO, np. „en”), według którego lista jest alfabetyczna. */
class CatalogViewModel(
    private val repository: CatalogRepository,
    private val filterStore: CatalogFilterStore,
    private val language: String = "pl",
) : ViewModel() {
    private val mutableState = MutableStateFlow(CatalogUiState())
    val state: StateFlow<CatalogUiState> = mutableState.asStateFlow()

    private var query: Job? = null

    /** Czy użytkowniczka sama zmieniła filtr; jeśli tak, spóźniony odczyt zapisanych filtrów go nie nadpisze. */
    private var userChangedFilter = false

    init {
        // Najpierw ostatnie filtry, potem lista: dzięki temu lista nie mruga pełnym katalogiem.
        viewModelScope.launch {
            val saved = filterStore.read()
            if (!userChangedFilter) applyFilter(saved, save = false)
        }
    }

    /** null oznacza „Wszystko”. */
    fun selectKind(kind: Kind?) = applyFilter(mutableState.value.filter.copy(kind = kind))

    /** Kliknięcie wybranej rurki ją odznacza; kliknięcie drugiej przełącza na nią. */
    fun togglePole(pole: Pole) {
        val current = mutableState.value.filter
        applyFilter(current.copy(pole = if (current.pole == pole) null else pole))
    }

    /** null oznacza wszystkie poziomy. */
    fun selectLevel(level: Int?) = applyFilter(mutableState.value.filter.copy(level = level))

    private fun applyFilter(
        filter: CatalogFilter,
        save: Boolean = true,
    ) {
        if (save) userChangedFilter = true
        mutableState.update { it.copy(filter = filter, isLoading = true) }
        // Nowszy filtr wygrywa: wynik starszego zapytania nie nadpisze nowszego.
        query?.cancel()
        query =
            viewModelScope.launch {
                // Zapis przed zapytaniem: gdy lista jest gotowa, filtr jest już w pliku.
                if (save) filterStore.save(filter)
                val elements = repository.elements(filter, language)
                mutableState.update { it.copy(elements = elements, isLoading = false) }
            }
    }
}
