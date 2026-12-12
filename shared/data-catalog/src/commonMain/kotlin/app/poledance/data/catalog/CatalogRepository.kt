package app.poledance.data.catalog

import app.cash.sqldelight.db.SqlDriver
import app.poledance.data.catalog.db.CatalogDatabase
import app.poledance.data.catalog.db.Search
import app.poledance.domain.Combo
import app.poledance.domain.Element
import app.poledance.domain.ElementId
import app.poledance.domain.Kind
import app.poledance.domain.LocalizedText
import app.poledance.domain.Pole
import app.poledance.domain.normalize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext

/** Plik bazy katalogu; obok niego powstanie kiedyś user.db z danymi użytkowniczki (ADR 0003). */
const val CATALOG_DATABASE_NAME = "catalog.db"

/** Opis elementu wystarczający do listy i wyników wyszukiwania; treść karty jest osobno. */
data class ElementSummary(
    val id: ElementId,
    val kind: Kind,
    val name: LocalizedText,
    val poles: Set<Pole>,
    val level: Int,
)

/** Filtry katalogu; null oznacza brak ograniczenia. Filtry łączą się (koniunkcja). */
data class CatalogFilter(
    val kind: Kind? = null,
    val pole: Pole? = null,
    val level: Int? = null,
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
            // Pusta baza liczy się jak rewizja 0; równa albo niższa rewizja niczego nie zmienia.
            val stored = database.catalogMetaQueries.selectRevision().executeAsOneOrNull() ?: 0L
            if (revision <= stored) return@transaction
            // Rewizja to cały katalog: nowa zastępuje poprzednią w całości.
            database.searchTermQueries.deleteAll()
            database.comboStepQueries.deleteAll()
            database.elementQueries.deleteAll()
            elements.forEach { element ->
                database.elementQueries.insertElement(
                    id = element.id.value,
                    kind = element.kind.name,
                    level = element.level.toLong(),
                    pole_static = if (Pole.STATIC in element.poles) 1 else 0,
                    pole_spin = if (Pole.SPIN in element.poles) 1 else 0,
                    name_pl = element.name.pl,
                    name_en = element.name.en,
                    body = encodeElement(element),
                )
                if (element is Combo) {
                    element.steps.forEachIndexed { position, step ->
                        database.comboStepQueries.insertStep(element.id.value, position.toLong(), step.value)
                    }
                }
                element.searchTerms().forEach { (source, text) ->
                    database.searchTermQueries.insertTerm(
                        element_id = element.id.value,
                        source = source.name,
                        text_normalized = normalize(text),
                        display_text = text,
                    )
                }
            }
            database.catalogMetaQueries.upsertRevision(revision.toLong())
        }
    }

    /** Lista alfabetycznie według nazwy w języku interfejsu (kod ISO, np. „en”); domyślnie polska. */
    suspend fun elements(
        filter: CatalogFilter,
        language: String = "pl",
    ): List<ElementSummary> =
        withContext(Dispatchers.IO) {
            database.elementQueries
                .filtered(kind = filter.kind?.name, pole = filter.pole?.name, level = filter.level?.toLong())
                .executeAsList()
                .map { summary(it.id, it.kind, it.level, it.pole_static, it.pole_spin, it.name_pl, it.name_en) }
                .sortedBy { normalize(it.name.inLanguage(language)) }
        }

    /** Cały element (z treścią karty) albo null, gdy nie ma go w katalogu. */
    suspend fun element(id: ElementId): Element? =
        withContext(Dispatchers.IO) {
            database.elementQueries
                .selectBody(id.value)
                .executeAsOneOrNull()
                ?.let(::decodeElement)
        }

    /**
     * Krótkie opisy elementów o podanych [ids], w tej samej kolejności. Elementy, których nie ma
     * w katalogu (np. wycofane w nowej Rewizji katalogu), są pominięte: tak ekran Moje łączy
     * statusy z user.db z katalogiem bez łączenia baz w SQL.
     */
    suspend fun summaries(ids: List<ElementId>): List<ElementSummary> =
        withContext(Dispatchers.IO) {
            // Partie, bo starsze SQLite przyjmują najwyżej 999 parametrów w jednym zapytaniu.
            val found =
                ids
                    .distinct()
                    .chunked(500)
                    .flatMap { chunk -> database.elementQueries.withIds(chunk.map { it.value }).executeAsList() }
                    .associate {
                        it.id to
                            summary(it.id, it.kind, it.level, it.pole_static, it.pole_spin, it.name_pl, it.name_en)
                    }
            ids.mapNotNull { found[it.value] }
        }

    /** Combo, które mają element w Krokach: każde raz, alfabetycznie w języku interfejsu. */
    suspend fun combosWith(
        elementId: ElementId,
        language: String = "pl",
    ): List<ElementSummary> =
        withContext(Dispatchers.IO) {
            database.comboStepQueries
                .combosWith(elementId.value)
                .executeAsList()
                .map { summary(it.id, it.kind, it.level, it.pole_static, it.pole_spin, it.name_pl, it.name_en) }
                .sortedBy { normalize(it.name.inLanguage(language)) }
        }

    /** Trafienia według kryterium 11; remisy alfabetycznie w języku interfejsu. */
    suspend fun search(
        query: String,
        language: String = "pl",
    ): List<SearchHit> =
        withContext(Dispatchers.IO) {
            val normalizedQuery = normalize(query)
            val match = normalizedQuery.split(' ').joinToString(" ") { "$it*" }
            database.searchTermQueries
                .search(match)
                .executeAsList()
                // Jeden wiersz na trafioną nazwę lub Alias; element pokazujemy raz.
                .groupBy { it.id }
                .values
                .sortedWith(
                    compareBy(
                        { it.rank(normalizedQuery) },
                        {
                            normalize(
                                it
                                    .first()
                                    .toSummary()
                                    .name
                                    .inLanguage(language),
                            )
                        },
                    ),
                ).map { it.toHit() }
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

private fun Search.toSummary() = summary(id, kind, level, pole_static, pole_spin, name_pl, name_en)

private fun summary(
    id: String,
    kind: String,
    level: Long,
    poleStatic: Long,
    poleSpin: Long,
    namePl: String,
    nameEn: String?,
) = ElementSummary(
    id = ElementId(id),
    kind = Kind.valueOf(kind),
    name = LocalizedText(namePl, nameEn),
    poles =
        buildSet {
            if (poleStatic == 1L) add(Pole.STATIC)
            if (poleSpin == 1L) add(Pole.SPIN)
        },
    level = level.toInt(),
)
