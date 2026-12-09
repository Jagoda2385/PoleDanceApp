package app.poledance.data.user

import app.poledance.domain.ElementId
import app.poledance.domain.LearningStatus.KNOW
import app.poledance.domain.LearningStatus.LEARNING
import app.poledance.domain.LearningStatus.WANT
import app.poledance.domain.NOTE_MAX_LENGTH
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

private val gemini = ElementId("gemini")
private val fonji = ElementId("fonji")
private val climb = ElementId("climb")

/** Zegar ustawiany w teście: kolejność na ekranie Moje zależy od czasu zmiany. */
private class TestClock(
    var now: Instant = Instant.parse("2026-12-09T10:00:00Z"),
) : Clock {
    override fun now() = now
}

@OptIn(ExperimentalCoroutinesApi::class)
class LearningRepositoryTest {
    private val clock = TestClock()

    private fun TestScope.repository() =
        LearningRepository(inMemoryUserDriver(), clock, UnconfinedTestDispatcher(testScheduler))

    @Test
    fun unmarkedElementHasNoStatus() =
        runTest {
            assertNull(repository().status(gemini).first())
        }

    @Test
    fun settingAStatusReplacesThePreviousOne() =
        runTest {
            val repository = repository()

            repository.setStatus(gemini, LEARNING)
            assertEquals(LEARNING, repository.status(gemini).first())

            repository.setStatus(gemini, KNOW)
            assertEquals(KNOW, repository.status(gemini).first())
        }

    @Test
    fun clearedStatusIsGoneAndCanBeSetAgain() =
        runTest {
            val repository = repository()
            repository.setStatus(gemini, WANT)

            repository.clearStatus(gemini)
            assertNull(repository.status(gemini).first())
            assertEquals(emptyList(), repository.statuses().first())

            repository.setStatus(gemini, LEARNING)
            assertEquals(LEARNING, repository.status(gemini).first())
        }

    @Test
    fun statusesAreOrderedFromTheLastChange() =
        runTest {
            val repository = repository()
            repository.setStatus(gemini, LEARNING)
            clock.now += 1.minutes
            repository.setStatus(fonji, WANT)
            clock.now += 1.minutes
            repository.setStatus(climb, KNOW)
            clock.now += 1.minutes
            // Zmiana statusu przenosi element na górę.
            repository.setStatus(gemini, KNOW)

            val entries = repository.statuses().first()

            assertEquals(listOf(gemini, climb, fonji), entries.map { it.elementId })
            assertEquals(listOf(KNOW, KNOW, WANT), entries.map { it.status })
            assertEquals(clock.now, entries.first().updatedAt)
        }

    @Test
    fun statusesUpdateLiveAfterEachChange() =
        runTest {
            val repository = repository()
            val emitted = mutableListOf<List<StatusEntry>>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { repository.statuses().toList(emitted) }

            repository.setStatus(gemini, LEARNING)
            repository.clearStatus(gemini)

            assertEquals(listOf(0, 1, 0), emitted.map { it.size })
        }

    @Test
    fun unknownStoredStatusCountsAsUnmarked() =
        runTest {
            val driver = inMemoryUserDriver()
            driver.execute(
                null,
                "INSERT INTO learning_status VALUES ('gemini', 'MASTERED', 0, 0, NULL)",
                0,
            )
            val repository = LearningRepository(driver, clock, UnconfinedTestDispatcher(testScheduler))

            assertNull(repository.status(gemini).first())
            assertEquals(emptyList(), repository.statuses().first())
        }

    @Test
    fun noteIsSavedAndReplaced() =
        runTest {
            val repository = repository()

            repository.setNote(gemini, "Na lewą stronę wychodzi mi lepiej")
            assertEquals("Na lewą stronę wychodzi mi lepiej", repository.note(gemini).first())

            repository.setNote(gemini, "Już obie strony")
            assertEquals("Już obie strony", repository.note(gemini).first())
        }

    @Test
    fun blankNoteDeletesItAndANewOneCanFollow() =
        runTest {
            val repository = repository()
            repository.setNote(gemini, "Notatka")

            repository.setNote(gemini, "   ")
            assertNull(repository.note(gemini).first())

            repository.setNote(gemini, "Nowa")
            assertEquals("Nowa", repository.note(gemini).first())
        }

    @Test
    fun noteIsIndependentOfStatus() =
        runTest {
            val repository = repository()
            repository.setNote(fonji, "Bez statusu")
            repository.setStatus(fonji, LEARNING)

            repository.clearStatus(fonji)

            assertEquals("Bez statusu", repository.note(fonji).first())
            // Element z samą notatką nie ma statusu, więc nie trafia na ekran Moje.
            assertEquals(emptyList(), repository.statuses().first())
        }

    @Test
    fun noteLongerThanTheLimitIsRejected() =
        runTest {
            val repository = repository()

            repository.setNote(gemini, "a".repeat(NOTE_MAX_LENGTH))
            assertFailsWith<IllegalArgumentException> { repository.setNote(gemini, "a".repeat(NOTE_MAX_LENGTH + 1)) }
        }
}
