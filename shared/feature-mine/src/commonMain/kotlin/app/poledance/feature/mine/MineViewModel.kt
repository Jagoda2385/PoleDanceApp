package app.poledance.feature.mine

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.poledance.data.catalog.CatalogRepository
import app.poledance.data.catalog.ElementSummary
import app.poledance.data.user.LearningRepository
import app.poledance.domain.LearningStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn

/** Kafelki w kolejności z makiety `Listy`: najpierw to, nad czym pracujesz teraz. */
val mineTiles = listOf(LearningStatus.LEARNING, LearningStatus.WANT, LearningStatus.KNOW)

data class MineUiState(
    val selected: LearningStatus = LearningStatus.LEARNING,
    /** Liczba elementów z każdym statusem; liczy tylko elementy obecne w katalogu. */
    val counts: Map<LearningStatus, Int> = emptyMap(),
    /** Elementy wybranego kafelka, od ostatnio zmienionego statusu. */
    val elements: List<ElementSummary> = emptyList(),
    val isLoading: Boolean = true,
)

/**
 * Zakładka Moje. Statusy z user.db są łączone z katalogiem w Kotlinie (bez łączenia baz w SQL);
 * element wycofany z katalogu odpada z listy i liczników, ale jego status zostaje w user.db.
 */
@OptIn(ExperimentalCoroutinesApi::class) // mapLatest
class MineViewModel(
    catalog: CatalogRepository,
    learning: LearningRepository,
) : ViewModel() {
    private val selected = MutableStateFlow(LearningStatus.LEARNING)

    private val present =
        learning.statuses().mapLatest { entries ->
            val inCatalog = catalog.summaries(entries.map { it.elementId }).associateBy { it.id }
            entries.mapNotNull { entry -> inCatalog[entry.elementId]?.let { entry.status to it } }
        }

    val state: StateFlow<MineUiState> =
        combine(present, selected) { elements, tile ->
            MineUiState(
                selected = tile,
                counts = mineTiles.associateWith { status -> elements.count { it.first == status } },
                elements = elements.filter { it.first == tile }.map { it.second },
                isLoading = false,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MineUiState())

    fun selectTile(status: LearningStatus) {
        selected.value = status
    }
}
