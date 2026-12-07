package app.poledance.data.catalog

import app.poledance.domain.Alias
import app.poledance.domain.Combo
import app.poledance.domain.Element
import app.poledance.domain.ElementId
import app.poledance.domain.LocalizedText
import app.poledance.domain.Move
import app.poledance.domain.Pole
import app.poledance.domain.Transition
import app.poledance.domain.Trick
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Katalog w jednej rewizji: wbudowany plik, a później odpowiedź serwera. */
data class CatalogSnapshot(
    val revision: Int,
    val elements: List<Element>,
)

/**
 * Czyta catalog.json (format w specyfikacji 01). Nieznane pola są pomijane, żeby starsza
 * aplikacja umiała przeczytać nowszy format z serwera; sens danych sprawdza walidacja domeny.
 */
fun parseCatalog(json: String): CatalogSnapshot {
    val file = catalogJson.decodeFromString<CatalogFileJson>(json)
    return CatalogSnapshot(
        revision = file.revision,
        // Usunięty element znika z katalogu; nowa rewizja i tak zastępuje go w całości.
        elements = file.elements.filter { it.deletedAt == null }.map { it.toDomain() },
    )
}

/** Element w formacie catalog.json: tak trafia do kolumny body w bazie. */
internal fun encodeElement(element: Element): String =
    catalogJson.encodeToString(ElementJson.serializer(), element.toJson())

internal fun decodeElement(json: String): Element =
    catalogJson.decodeFromString(ElementJson.serializer(), json).toDomain()

private val catalogJson = Json { ignoreUnknownKeys = true }

// Klasy formatu pliku: oddzielone od domeny, żeby domena nie zależała od JSON-a.

@Serializable
private class CatalogFileJson(
    val revision: Int,
    val elements: List<ElementJson>,
)

@Serializable
private class TextJson(
    val pl: String,
    val en: String? = null,
)

@Serializable
private class AliasJson(
    val text: String,
    val lang: String,
)

@Serializable
private class StepJson(
    val elementId: String,
)

/** Wspólny kształt wszystkich Rodzajów; pola zależne od Rodzaju są opcjonalne. */
@Serializable
private class ElementJson(
    val id: String,
    val kind: String,
    val poles: List<Pole>,
    val level: Int,
    val name: TextJson,
    val aliases: List<AliasJson> = emptyList(),
    val videoUrl: String? = null,
    val instructions: List<TextJson> = emptyList(),
    val cautions: TextJson? = null,
    val spotting: TextJson? = null,
    val fromId: String? = null,
    val toId: String? = null,
    val steps: List<StepJson> = emptyList(),
    val tips: TextJson? = null,
    /** Czas zmiany (ISO 8601); posłuży do scalania zmian z serwera w kawałku 2. */
    val updatedAt: String? = null,
    val deletedAt: String? = null,
)

private fun TextJson.toDomain() = LocalizedText(pl, en)

private fun LocalizedText.toJson() = TextJson(pl, en)

private fun Element.toJson(): ElementJson {
    val instructions =
        when (this) {
            is Move -> instructions
            is Trick -> instructions
            is Transition -> instructions
            is Combo -> emptyList()
        }
    return ElementJson(
        id = id.value,
        kind = kind.name,
        poles = poles.sortedBy { it.ordinal },
        level = level,
        name = name.toJson(),
        aliases = aliases.map { AliasJson(it.text, it.lang) },
        videoUrl = videoUrl,
        instructions = instructions.map { it.toJson() },
        cautions = ((this as? Move)?.cautions ?: (this as? Transition)?.cautions)?.toJson(),
        spotting = (this as? Trick)?.spotting?.toJson(),
        fromId = (this as? Transition)?.fromId?.value,
        toId = (this as? Transition)?.toId?.value,
        steps = (this as? Combo)?.steps?.map { StepJson(it.value) } ?: emptyList(),
        tips = (this as? Combo)?.tips?.toJson(),
    )
}

private fun ElementJson.toDomain(): Element {
    val id = ElementId(id)
    val poles = poles.toSet()
    val name = name.toDomain()
    val aliases = aliases.map { Alias(it.text, it.lang) }
    val instructions = instructions.map { it.toDomain() }
    return when (kind) {
        "MOVE" -> {
            Move(id, poles, level, name, aliases, videoUrl, instructions, cautions?.toDomain())
        }

        "TRICK" -> {
            Trick(id, poles, level, name, aliases, videoUrl, instructions, spotting?.toDomain())
        }

        "TRANSITION" -> {
            Transition(
                id = id,
                poles = poles,
                level = level,
                name = name,
                fromId = ElementId(requireNotNull(fromId) { "Przejście ${id.value} nie ma fromId" }),
                toId = ElementId(requireNotNull(toId) { "Przejście ${id.value} nie ma toId" }),
                aliases = aliases,
                videoUrl = videoUrl,
                instructions = instructions,
                cautions = cautions?.toDomain(),
            )
        }

        "COMBO" -> {
            Combo(id, poles, level, name, steps.map { ElementId(it.elementId) }, aliases, videoUrl, tips?.toDomain())
        }

        // Ćwiczenie istnieje tylko jako własny element, nigdy w katalogu.
        else -> {
            error("Nieobsługiwany rodzaj elementu w katalogu: $kind")
        }
    }
}
