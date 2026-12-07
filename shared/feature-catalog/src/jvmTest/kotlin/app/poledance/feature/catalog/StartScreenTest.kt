package app.poledance.feature.catalog

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertTrue

/** Ekran powitalny z makiety: nazwa aplikacji i przycisk, który prowadzi dalej. */
@OptIn(ExperimentalTestApi::class)
class StartScreenTest {
    @Test
    fun showsAppNameAndGetStartedLeadsOn() =
        runComposeUiTest {
            var started = false
            setContent { StartScreen(onStart = { started = true }) }

            onNodeWithText("Pole Dance").assertIsDisplayed()
            // Tekst przycisku zależy od języka maszyny („Zaczynamy” albo „Get started”), więc po tagu.
            onNodeWithTag(START_BUTTON_TAG).assertIsDisplayed().performClick()

            assertTrue(started)
        }
}
