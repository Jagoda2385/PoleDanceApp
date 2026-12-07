package app.poledance.feature.catalog

import app.poledance.data.catalog.CatalogFilter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Ekran Start pokazuje się tylko do pierwszego „Zaczynamy” (specyfikacja: Zakres). */
class StartStoreTest {
    @Test
    fun onFirstRunStartWasNotSeen() =
        runTest {
            val start = createStartStore(createSettings(tempFilePath(SETTINGS_FILE_NAME)))

            assertFalse(start.wasSeen())
        }

    @Test
    fun afterGetStartedStartStaysSeenWhenTheAppIsReopened() =
        runTest {
            val file = tempFilePath(SETTINGS_FILE_NAME)
            val firstRun = CoroutineScope(Dispatchers.Default + SupervisorJob())
            createStartStore(createSettings(file, firstRun)).markSeen()
            firstRun.cancel()

            // Nowy plik ustawień na tej samej ścieżce: jak po zamknięciu i ponownym otwarciu aplikacji.
            val afterRestart = createStartStore(createSettings(file))

            assertTrue(afterRestart.wasSeen())
        }

    @Test
    fun markingStartSeenKeepsSavedCatalogFilters() =
        runTest {
            val settings = createSettings(tempFilePath(SETTINGS_FILE_NAME))
            val filters = createCatalogFilterStore(settings)
            val saved = CatalogFilter(level = 2)
            filters.save(saved)

            createStartStore(settings).markSeen()

            assertEquals(saved, filters.read())
        }
}
