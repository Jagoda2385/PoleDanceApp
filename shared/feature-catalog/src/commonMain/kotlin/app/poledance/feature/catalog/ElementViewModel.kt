package app.poledance.feature.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.poledance.data.catalog.CatalogRepository
import app.poledance.data.catalog.ElementSummary
import app.poledance.domain.Combo
import app.poledance.domain.Element
import app.poledance.domain.ElementId
import app.poledance.domain.Transition
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface ElementUiState {
    data object Loading : ElementUiState

    /** Elementu nie ma w katalogu, np. zniknął w nowej rewizji, gdy karta była otwarta. */
    data object NotFound : ElementUiState

    data class Loaded(
        val element: Element,
        /** Elementy, do których karta linkuje: „Z/Do” Przejścia albo Kroki combo. */
        val related: Map<ElementId, Element>,
        /** Combo, które mają ten element w Krokach („Combo z tą figurą”, „Występuje w combo”). */
        val combos: List<ElementSummary>,
    ) : ElementUiState
}

/** Karta elementu; [language]: język interfejsu (kod ISO) dla kolejności list. */
class ElementViewModel(
    private val repository: CatalogRepository,
    private val id: ElementId,
    private val language: String = "pl",
) : ViewModel() {
    private val mutableState = MutableStateFlow<ElementUiState>(ElementUiState.Loading)
    val state: StateFlow<ElementUiState> = mutableState.asStateFlow()

    private suspend fun relatedOf(element: Element): Map<ElementId, Element> {
        val ids =
            when (element) {
                is Transition -> listOf(element.fromId, element.toId)
                is Combo -> element.steps.distinct()
                else -> emptyList()
            }
        return ids.mapNotNull { relatedId -> repository.element(relatedId)?.let { relatedId to it } }.toMap()
    }

    init {
        viewModelScope.launch {
            val element = repository.element(id)
            if (element == null) {
                mutableState.value = ElementUiState.NotFound
                return@launch
            }
            val combos = if (element is Combo) emptyList() else repository.combosWith(id, language)
            mutableState.value = ElementUiState.Loaded(element, relatedOf(element), combos)
        }
    }
}
