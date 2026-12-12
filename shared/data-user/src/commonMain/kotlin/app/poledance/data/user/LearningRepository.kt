package app.poledance.data.user

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import app.cash.sqldelight.db.SqlDriver
import app.poledance.data.user.db.UserDatabase
import app.poledance.domain.ElementId
import app.poledance.domain.LearningStatus
import app.poledance.domain.NOTE_MAX_LENGTH
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.time.Clock
import kotlin.time.Instant

/** Plik bazy danych użytkowniczki, obok catalog.db (ADR 0003). */
const val USER_DATABASE_NAME = "user.db"

/** Status elementu na ekranie Moje; [updatedAt] ustala kolejność (od ostatniej zmiany). */
data class StatusEntry(
    val elementId: ElementId,
    val status: LearningStatus,
    val updatedAt: Instant,
)

/**
 * Jedyne wejście ekranów do Statusu nauki i notatek w user.db. Odczyty są strumieniami, więc
 * ekran Moje zmienia się od razu, gdy status zmieni się na karcie. Czas bierze z [clock],
 * żeby testy mogły go ustawić.
 */
class LearningRepository(
    driver: SqlDriver,
    private val clock: Clock = Clock.System,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val database = UserDatabase(driver)
    private val statuses = database.learningStatusQueries
    private val notes = database.elementNoteQueries

    fun status(id: ElementId): Flow<LearningStatus?> =
        statuses
            .statusOf(id.value)
            .asFlow()
            .mapToOneOrNull(dispatcher)
            .map { it?.let(::statusOrNull) }

    /** Wszystkie ustawione statusy, od ostatnio zmienionego. */
    fun statuses(): Flow<List<StatusEntry>> =
        statuses
            .active()
            .asFlow()
            .mapToList(dispatcher)
            .map { rows ->
                rows.mapNotNull { row ->
                    statusOrNull(row.status)?.let {
                        StatusEntry(ElementId(row.element_id), it, Instant.fromEpochMilliseconds(row.updated_at))
                    }
                }
            }

    suspend fun setStatus(
        id: ElementId,
        status: LearningStatus,
    ) = withContext(dispatcher) {
        val now = now()
        statuses.transaction {
            statuses.insertIfMissing(elementId = id.value, status = status.name, now = now)
            statuses.setStatus(status = status.name, now = now, elementId = id.value)
        }
    }

    /** Element wraca do stanu nieoznaczonego; rekord zostaje z `deleted_at` na potrzeby synchronizacji. */
    suspend fun clearStatus(id: ElementId) =
        withContext(dispatcher) {
            statuses.clearStatus(now = now(), elementId = id.value)
        }

    fun note(id: ElementId): Flow<String?> =
        notes
            .noteOf(id.value)
            .asFlow()
            .mapToOneOrNull(dispatcher)

    /** Zapisuje notatkę; pusty (albo z samych spacji) tekst ją usuwa. */
    suspend fun setNote(
        id: ElementId,
        text: String,
    ) = withContext(dispatcher) {
        require(text.length <= NOTE_MAX_LENGTH) { "Notatka ma ${text.length} znaków, a limit to $NOTE_MAX_LENGTH" }
        val now = now()
        if (text.isBlank()) {
            notes.deleteNote(now = now, elementId = id.value)
        } else {
            notes.transaction {
                notes.insertIfMissing(elementId = id.value, text = text, now = now)
                notes.setNote(text = text, now = now, elementId = id.value)
            }
        }
    }

    private fun now() = clock.now().toEpochMilliseconds()
}

/** Nieznana wartość (np. z nowszej wersji aplikacji po przywróceniu kopii) liczy się jak brak statusu. */
private fun statusOrNull(name: String): LearningStatus? = LearningStatus.entries.firstOrNull { it.name == name }
