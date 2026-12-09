package app.poledance.app

import androidx.navigation3.runtime.NavKey

/** Zakładki dolnego menu; każda ma swój ekran główny. */
internal enum class Tab(
    val screen: Screen,
) {
    Catalog(Screen.Catalog),
    LessonPlans(Screen.LessonPlans),
    Mine(Screen.Mine),
}

/** Zakładka, której ekran główny jest na wierzchu stosu; na innych ekranach (karta, Szukaj) menu nie ma. */
internal fun tabOnTop(backStack: List<NavKey>): Tab? = Tab.entries.firstOrNull { it.screen == backStack.lastOrNull() }

/**
 * Jeden stos z Katalogiem na dnie: wybór zakładki zostawia tylko dno i dokłada ekran zakładki,
 * więc „wstecz” z Konspektów albo Moich wraca do Katalogu, a stamtąd zamyka aplikację.
 * Katalog zostaje na stosie, więc przy powrocie ma ten sam ViewModel i tę samą pozycję listy.
 */
internal fun MutableList<NavKey>.selectTab(tab: Tab) {
    check(firstOrNull() == Screen.Catalog) { "Dnem stosu musi być Katalog, a jest ${firstOrNull()}" }
    while (size > 1) removeAt(lastIndex)
    if (tab != Tab.Catalog) add(tab.screen)
}
