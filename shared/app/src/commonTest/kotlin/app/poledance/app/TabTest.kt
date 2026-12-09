package app.poledance.app

import androidx.navigation3.runtime.NavKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class TabTest {
    @Test
    fun choosingATabKeepsTheCatalogUnderneath() {
        val stack = mutableListOf<NavKey>(Screen.Catalog)

        stack.selectTab(Tab.LessonPlans)

        assertEquals<List<NavKey>>(listOf(Screen.Catalog, Screen.LessonPlans), stack)
    }

    @Test
    fun switchingTabsReplacesThePreviousTabInsteadOfStackingIt() {
        val stack = mutableListOf<NavKey>(Screen.Catalog, Screen.LessonPlans)

        stack.selectTab(Tab.Mine)

        assertEquals<List<NavKey>>(listOf(Screen.Catalog, Screen.Mine), stack)
    }

    @Test
    fun catalogTabReturnsToTheCatalogFromAnOpenCard() {
        val stack = mutableListOf<NavKey>(Screen.Catalog, Screen.Search, Screen.Element("gemini"))

        stack.selectTab(Tab.Catalog)

        assertEquals<List<NavKey>>(listOf(Screen.Catalog), stack)
    }

    @Test
    fun menuShowsOnlyOnTabScreens() {
        assertEquals(Tab.Catalog, tabOnTop(listOf(Screen.Catalog)))
        assertEquals(Tab.Mine, tabOnTop(listOf(Screen.Catalog, Screen.Mine)))
        assertNull(tabOnTop(listOf(Screen.Catalog, Screen.Search)))
        assertNull(tabOnTop(listOf(Screen.Catalog, Screen.Element("gemini"))))
        assertNull(tabOnTop(listOf(Screen.Start)))
    }

    @Test
    fun stackWithoutCatalogAtTheBottomIsABug() {
        assertFailsWith<IllegalStateException> { mutableListOf<NavKey>(Screen.Start).selectTab(Tab.Mine) }
    }
}
