package app.poledance.feature.catalog

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.poledance.data.catalog.CatalogRepository
import app.poledance.data.catalog.ElementSummary
import app.poledance.data.user.LearningRepository
import app.poledance.domain.Combo
import app.poledance.domain.Element
import app.poledance.domain.ElementId
import app.poledance.domain.LearningStatus
import app.poledance.domain.NOTE_MAX_LENGTH
import app.poledance.domain.Transition
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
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
        /** Status nauki; null: element nieoznaczony. */
        val status: LearningStatus? = null,
    ) : ElementUiState
}

/** Po tylu milisekundach przerwy w pisaniu notatka się zapisuje. */
internal const val NOTE_SAVE_DELAY_MS = 500L

/**
 * Karta elementu; [language]: język interfejsu (kod ISO) dla kolejności list.
 * [appScope] żyje tyle co aplikacja: w nim kończy się zapis notatki, gdy karta właśnie się zamyka.
 */
class ElementViewModel(
    private val repository: CatalogRepository,
    private val learning: LearningRepository,
    private val id: ElementId,
    private val appScope: CoroutineScope,
    private val language: String = "pl",
    private val noteSaveDelayMs: Long = NOTE_SAVE_DELAY_MS,
) : ViewModel() {
    private val mutableState = MutableStateFlow<ElementUiState>(ElementUiState.Loading)
    val state: StateFlow<ElementUiState> = mutableState.asStateFlow()

    /**
     * Tekst pola „Twoja notatka”. Należy do ViewModelu, a nie do bazy: zapis idzie po przerwie
     * w pisaniu, więc odczyt z bazy nie może nadpisywać tego, co właśnie się pisze.
     */
    var note by mutableStateOf("")
        private set

    /** Tekst wpisany, ale jeszcze nie przekazany do zapisu. */
    private var unsavedNote: String? = null
    private var scheduledSave: Job? = null
    private var lastWrite: Job? = null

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
            // Status na żywo: tak samo zmieniony tutaj, jak i (później) w innym miejscu aplikacji.
            learning.status(id).collect { status ->
                mutableState.update { if (it is ElementUiState.Loaded) it.copy(status = status) else it }
            }
        }
        viewModelScope.launch {
            val saved = learning.note(id).first()
            // Jeśli ktoś zaczął pisać, zanim notatka się wczytała, wygrywa to, co pisze.
            if (unsavedNote == null && saved != null) note = saved
        }
    }

    /** Dotknięcie wybranego statusu go zdejmuje (element wraca do nieoznaczonych), innego: ustawia. */
    fun onStatusClick(status: LearningStatus) {
        val current = (state.value as? ElementUiState.Loaded)?.status
        viewModelScope.launch {
            if (status == current) learning.clearStatus(id) else learning.setStatus(id, status)
        }
    }

    /** Tekst ponad limit jest ucinany; zapis po [NOTE_SAVE_DELAY_MS] ms przerwy w pisaniu. */
    fun onNoteChange(text: String) {
        val limited = text.take(NOTE_MAX_LENGTH)
        note = limited
        unsavedNote = limited
        scheduledSave?.cancel()
        scheduledSave =
            viewModelScope.launch {
                delay(noteSaveDelayMs)
                saveNote()
            }
    }

    /**
     * Zapisuje od razu to, co czeka na przerwę w pisaniu. Ekran woła to, gdy aplikacja idzie
     * w tło: system może ją potem zamknąć bez [onCleared], a wtedy końcówka notatki by przepadła.
     */
    fun saveNoteNow() {
        scheduledSave?.cancel()
        saveNote()
    }

    /**
     * Sam zapis idzie w [appScope], żeby nie przerwało go zamknięcie karty, a zapisy idą po kolei,
     * więc starszy tekst nigdy nie nadpisze nowszego.
     */
    private fun saveNote() {
        val text = unsavedNote ?: return
        unsavedNote = null
        val previous = lastWrite
        lastWrite =
            appScope.launch {
                previous?.join()
                learning.setNote(id, text)
            }
    }

    /** Wyjście z karty zapisuje od razu to, co jeszcze czekało na przerwę w pisaniu. */
    override fun onCleared() {
        saveNoteNow()
    }
}
