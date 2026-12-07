package app.poledance.feature.catalog

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import app.poledance.domain.Alias
import app.poledance.domain.ElementId
import app.poledance.domain.LocalizedText
import app.poledance.domain.Move
import app.poledance.domain.Pole
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

/** Ścieżka ze specyfikacji: wpisz alias, zobacz wynik z „Inna nazwa”, otwórz kartę. */
@OptIn(ExperimentalTestApi::class)
class SearchScreenTest {
    @Test
    fun typingAnAliasShowsTheElementWithItsOtherNameAndOpensItsCard() =
        runComposeUiTest {
            val repository = inMemoryCatalogRepository()
            val gemini =
                Move(
                    ElementId("gemini"),
                    setOf(Pole.STATIC),
                    3,
                    LocalizedText("Gemini"),
                    listOf(Alias("Seahorse", "en")),
                )
            runBlocking { repository.load(revision = 1, elements = listOf(gemini)) }
            var opened: ElementId? = null
            setContent { SearchRoute(SearchViewModel(repository), onBack = {}, onElementClick = { opened = it }) }

            onNodeWithTag(SEARCH_FIELD_TAG).performTextInput("seahorse")

            // „Inna nazwa: Seahorse” albo „Also called: Seahorse”, zależnie od języka maszyny.
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithText(": Seahorse", substring = true).fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithText("Gemini").assertIsDisplayed().performClick()
            assertEquals(gemini.id, opened)
        }
}
