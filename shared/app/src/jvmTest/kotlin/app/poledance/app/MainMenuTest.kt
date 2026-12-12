package app.poledance.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import app.poledance.designsystem.PoleDanceTheme
import kotlin.test.Test

/** Dolne menu: zaznaczona jest bieżąca zakładka, a dotknięcie innej ją wybiera. */
@OptIn(ExperimentalTestApi::class)
class MainMenuTest {
    @Test
    fun tappingATabSelectsIt() =
        runComposeUiTest {
            var selected by mutableStateOf(Tab.Catalog)
            setContent { PoleDanceTheme { MainMenu(selected = selected, onSelect = { selected = it }) } }

            // Po tagach, bo nazwy zakładek zależą od języka maszyny.
            onNodeWithTag(tabTag(Tab.Catalog)).assertIsSelected()
            onNodeWithTag(tabTag(Tab.LessonPlans)).assertIsNotSelected().performClick()

            onNodeWithTag(tabTag(Tab.LessonPlans)).assertIsSelected()
            onNodeWithTag(tabTag(Tab.Catalog)).assertIsNotSelected()
        }
}
