package app.poledance.data.catalog

import app.cash.sqldelight.db.SqlDriver
import app.poledance.data.catalog.db.CatalogDatabase
import app.poledance.data.catalog.db.Search
import app.poledance.domain.Element
import app.poledance.domain.ElementId
import app.poledance.domain.Kind
import app.poledance.domain.LocalizedText
import app.poledance.domain.Pole
import app.poledance.domain.normalize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext

/** Opis elementu wystarczający do listy i wyników wyszukiwania; treść karty jest osobno. */
data class ElementSummary(
    val id: ElementId,
    val kind: Kind,
    val name: LocalizedText,
    val poles: Set<Pole>,
    val level: Int,
)

data class SearchHit(
    val element: ElementSummary,
    /** Alias, przez który element się znalazł, gdy nie trafiła żadna nazwa („Inna nazwa: …”). */
    val matchedAlias: String?,
)

/** Jedyne wejście ekranów do bazy katalogu. */
class CatalogRepository(
    driver: SqlDriver,
) {
    private val database = CatalogDatabase(driver)

    suspend fun load(
        revision: Int,
        elements: List<Element>,
    ) = withContext(Dispatchers.IO) {
        database.transaction {
            elements.forEach { element ->
                database.elementQueries.insertElement(
                    id = element.id.value,
                    kind = element.kind.name,
                    level = element.level.toLong(),
                    pole_static = if (Pole.STATIC in element.poles) 1 else 0,
                    pole_spin = if (Pole.SPIN in element.poles) 1 else 0,
                    name_pl = element.name.pl,
                    name_en = element.name.en,
                )
                element.searchTerms().forEach { (source, text) ->
                    database.searchTermQueries.insertTerm(
                        element_id = element.id.value,
                        source = source.name,
                        text_normalized = normalize(text),
                        display_text = text,
                    )
                }
            }
        }
    }

    suspend fun search(query: String): List<SearchHit> =
        withContext(Dispatchers.IO) {
            val normalizedQuery = normalize(query)
            val match = normalizedQuery.split(' ').joinToString(" ") { "$it*" }
            database.searchTermQueries
                .search(match)
                .executeAsList()
                // Jeden wiersz na trafioną nazwę lub Alias; element pokazujemy raz.
                .groupBy { it.id }
                .values
                .sortedWith(compareBy({ it.rank(normalizedQuery) }, { normalize(it.first().name_pl) }))
                .map { it.toHit() }
        }
}

/** Skąd pochodzi tekst w indeksie wyszukiwania. */
private enum class TermSource { NAME_PL, NAME_EN, ALIAS }

private fun Element.searchTerms(): List<Pair<TermSource, String>> =
    buildList {
        add(TermSource.NAME_PL to name.pl)
        name.en?.let { add(TermSource.NAME_EN to it) }
        aliases.forEach { add(TermSource.ALIAS to it.text) }
    }

/**
 * Kolejność według kryterium 11: 0 dokładnie nazwa, 1 początek nazwy, 2 słowo dalej w nazwie,
 * 3 tylko Alias. Nazwa to nazwa PL albo EN.
 */
private fun List<Search>.rank(normalizedQuery: String): Int {
    val names = filter { it.source != TermSource.ALIAS.name }.map { it.text_normalized }
    return when {
        names.any { it == normalizedQuery } -> 0
        names.any { it.startsWith(normalizedQuery) } -> 1
        names.isNotEmpty() -> 2
        else -> 3
    }
}

private fun List<Search>.toHit(): SearchHit {
    val nameMatched = any { it.source != TermSource.ALIAS.name }
    return SearchHit(
        element = first().toSummary(),
        matchedAlias = if (nameMatched) null else first().display_text,
    )
}

private fun Search.toSummary() =
    ElementSummary(
        id = ElementId(id),
        kind = Kind.valueOf(kind),
        name = LocalizedText(name_pl, name_en),
        poles =
            buildSet {
                if (pole_static == 1L) add(Pole.STATIC)
                if (pole_spin == 1L) add(Pole.SPIN)
            },
        level = level.toInt(),
    )
