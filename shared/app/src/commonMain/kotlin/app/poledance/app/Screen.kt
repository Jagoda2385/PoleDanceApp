package app.poledance.app

import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

/** Ekrany aplikacji jako wpisy na stosie nawigacji (Navigation 3). */
@Serializable
sealed interface Screen : NavKey {
    /** Ekran powitalny, tylko przy pierwszym uruchomieniu. */
    @Serializable
    data object Start : Screen

    @Serializable
    data object Catalog : Screen

    @Serializable
    data object Search : Screen

    /** Zakładka Konspekty; do kawałka 4 ekran „Wkrótce”. */
    @Serializable
    data object LessonPlans : Screen

    /** Zakładka Moje: Statusy nauki (kawałek 3), później listy i własne elementy. */
    @Serializable
    data object Mine : Screen

    /** Karta elementu; id jako tekst, bo wpis na stosie musi dać się zapisać. */
    @Serializable
    data class Element(
        val id: String,
    ) : Screen
}

/**
 * Stos jest zapisywany (np. gdy system zamknie aplikację w tle), więc każdy ekran musi być
 * zarejestrowany do serializacji; na iOS nie ma refleksji, która znalazłaby je sama.
 */
internal val screenSaveConfiguration =
    SavedStateConfiguration {
        serializersModule =
            SerializersModule {
                polymorphic(NavKey::class) {
                    subclass(Screen.Start::class, Screen.Start.serializer())
                    subclass(Screen.Catalog::class, Screen.Catalog.serializer())
                    subclass(Screen.Search::class, Screen.Search.serializer())
                    subclass(Screen.LessonPlans::class, Screen.LessonPlans.serializer())
                    subclass(Screen.Mine::class, Screen.Mine.serializer())
                    subclass(Screen.Element::class, Screen.Element.serializer())
                }
            }
    }
