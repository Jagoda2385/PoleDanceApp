package app.poledance.feature.mine

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import app.poledance.designsystem.PoleDanceTheme
import app.poledance.domain.ElementId
import app.poledance.domain.LearningStatus
import app.poledance.domain.LocalizedText
import app.poledance.domain.Move
import app.poledance.domain.Pole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.time.Clock

@OptIn(ExperimentalTestApi::class)
class MineScreenTest {
    private val gemini = Move(ElementId("gemini"), setOf(Pole.STATIC), 3, LocalizedText("Gemini"))

    @Test
    fun counterFollowsAStatusSetElsewhereAndEmptyTileLeadsToTheCatalog() =
        runComposeUiTest {
            val catalog =
                inMemoryCatalogRepository().also {
                    runBlocking {
                        it.load(
                            revision = 1,
                            elements = listOf(gemini),
                        )
                    }
                }
            val learning = inMemoryLearningRepository(Dispatchers.IO, Clock.System)
            var wentToCatalog = false
            setContent {
                PoleDanceTheme {
                    MineRoute(MineViewModel(catalog, learning), onElementClick = {}, onGoToCatalog = {
                        wentToCatalog =
                            true
                    })
                }
            }

            // Pusty kafelek „Uczę się” prowadzi do katalogu.
            waitUntil(timeoutMillis = 5_000) { onAllNodesWithTag(GO_TO_CATALOG_TAG).fetchSemanticsNodes().isNotEmpty() }
            onNodeWithTag(GO_TO_CATALOG_TAG).performClick()
            assertTrue(wentToCatalog)

            // Status ustawiony gdzie indziej (na karcie) od razu zmienia licznik i listę.
            runBlocking { learning.setStatus(gemini.id, LearningStatus.LEARNING) }
            waitUntil(timeoutMillis = 5_000) { tileDescription(LearningStatus.LEARNING).endsWith(": 1") }
            waitUntil(timeoutMillis = 5_000) { onAllNodesWithTag(GO_TO_CATALOG_TAG).fetchSemanticsNodes().isEmpty() }
        }

    private fun androidx.compose.ui.test.ComposeUiTest.tileDescription(status: LearningStatus): String =
        onAllNodesWithTag(tileTag(status))
            .fetchSemanticsNodes()
            .firstOrNull()
            ?.config
            ?.getOrNull(SemanticsProperties.ContentDescription)
            ?.joinToString()
            .orEmpty()
}
