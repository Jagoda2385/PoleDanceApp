package app.poledance.app

import app.poledance.data.catalog.CatalogFilter
import app.poledance.data.catalog.CatalogRepository
import app.poledance.domain.Alias
import app.poledance.domain.Combo
import app.poledance.domain.ElementId
import app.poledance.domain.LocalizedText
import app.poledance.domain.Move
import app.poledance.domain.Pole
import app.poledance.domain.Transition
import app.poledance.domain.Trick

/**
 * TYMCZASOWE: elementy z makiety, dopóki nie ma wczytywania catalog.json (kryterium 19).
 * Do usunięcia razem z wywołaniem w App.
 */
internal suspend fun CatalogRepository.loadTemporarySeedIfEmpty() {
    if (elements(CatalogFilter()).isNotEmpty()) return
    load(revision = 0, elements = temporarySeed)
}

private val static = setOf(Pole.STATIC)
private val both = setOf(Pole.STATIC, Pole.SPIN)

private val temporarySeed =
    listOf(
        Move(
            ElementId("gemini"),
            static,
            level = 3,
            name = LocalizedText("Gemini"),
            aliases = listOf(Alias("Closed Scorpio", "en"), Alias("Seahorse", "en")),
        ),
        Move(
            ElementId("fireman-spin"),
            both,
            level = 1,
            name = LocalizedText("Fireman spin"),
            aliases = listOf(Alias("Strażak", "pl")),
        ),
        Move(ElementId("front-hook-spin"), both, level = 1, name = LocalizedText("Front hook spin")),
        Move(ElementId("chair-spin"), both, level = 2, name = LocalizedText("Chair spin")),
        Move(ElementId("back-hook-spin"), both, level = 2, name = LocalizedText("Back hook spin")),
        Trick(ElementId("fonji"), static, level = 5, name = LocalizedText("Fonji")),
        Transition(
            ElementId("fireman-to-front-hook"),
            both,
            level = 1,
            name = LocalizedText("Fireman spin → Front hook spin"),
            fromId = ElementId("fireman-spin"),
            toId = ElementId("front-hook-spin"),
        ),
        Combo(
            ElementId("spin-combo"),
            static,
            level = 1,
            name = LocalizedText("Combo spinów", "Spin combo"),
            steps = listOf(ElementId("fireman-spin"), ElementId("fireman-to-front-hook"), ElementId("front-hook-spin")),
        ),
        Combo(
            ElementId("flowing-spin"),
            setOf(Pole.SPIN),
            level = 2,
            name = LocalizedText("Płynny spin", "Flowing spin"),
            steps = listOf(ElementId("chair-spin"), ElementId("back-hook-spin")),
        ),
    )
