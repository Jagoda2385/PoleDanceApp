package app.poledance.feature.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.poledance.data.catalog.CatalogRepository
import app.poledance.data.catalog.ElementSummary
import app.poledance.data.catalog.SearchHit
import app.poledance.domain.Kind
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Nagłówek grupy wyników: Rodzaj albo „Combo z <figura>”. */
sealed interface SearchGroupHeading {
    /** Zakładka, do której należy grupa. */
    val kind: Kind

    data class OfKind(
        override val kind: Kind,
    ) : SearchGroupHeading

    data class CombosWith(
        val element: ElementSummary,
    ) : SearchGroupHeading {
        override val kind: Kind get() = Kind.COMBO
    }
}

data class SearchGroup(
    val heading: SearchGroupHeading,
    val hits: List<SearchHit>,
)

data class SearchUiState(
    val query: String = "",
    /** Wybrana zakładka; null oznacza „Wszystko”. */
    val kind: Kind? = null,
    val groups: List<SearchGroup> = emptyList(),
    val isLoading: Boolean = false,
) {
    /** Grupy w wybranej zakładce; „Combo z …” należą do zakładki Combo. */
    val visibleGroups: List<SearchGroup>
        get() = if (kind == null) groups else groups.filter { it.heading.kind == kind }
}

/** [language]: język interfejsu (kod ISO), według którego remisy są alfabetyczne. */
class SearchViewModel(
    private val repository: CatalogRepository,
    private val language: String = "pl",
) : ViewModel() {
    private val mutableState = MutableStateFlow(SearchUiState())
    val state: StateFlow<SearchUiState> = mutableState.asStateFlow()

    private var query: Job? = null

    fun onQueryChange(text: String) {
        mutableState.update { it.copy(query = text, isLoading = true) }
        // Nowsze zapytanie wygrywa: wynik starszego nie nadpisze nowszego.
        query?.cancel()
        query =
            viewModelScope.launch {
                val groups = if (text.isBlank()) emptyList() else groupsFor(repository.search(text, language))
                mutableState.update { it.copy(groups = groups, isLoading = false) }
            }
    }

    fun selectKind(kind: Kind?) = mutableState.update { it.copy(kind = kind) }

    private suspend fun groupsFor(hits: List<SearchHit>): List<SearchGroup> {
        val byKind =
            kindOrder.mapNotNull { kind ->
                hits
                    .filter {
                        it.element.kind == kind
                    }.takeIf { it.isNotEmpty() }
                    ?.let { SearchGroup(SearchGroupHeading.OfKind(kind), it) }
            }
        // Kryterium 12: dla każdej znalezionej Figury grupa combo, które mają ją w Krokach.
        val combosWith =
            hits.filter { it.element.kind == Kind.MOVE }.mapNotNull { hit ->
                repository
                    .combosWith(hit.element.id, language)
                    .takeIf { it.isNotEmpty() }
                    ?.let { combos ->
                        SearchGroup(
                            SearchGroupHeading.CombosWith(hit.element),
                            combos.map { SearchHit(it, matchedAlias = null) },
                        )
                    }
            }
        return byKind + combosWith
    }

    private companion object {
        val kindOrder = listOf(Kind.MOVE, Kind.TRICK, Kind.TRANSITION, Kind.COMBO)
    }
}
