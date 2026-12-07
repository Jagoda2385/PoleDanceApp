package app.poledance.domain

/** Naruszenie reguły katalogu; walidacja zwraca wszystkie naraz, żeby autorka widziała pełną listę. */
sealed interface CatalogViolation {
    data class DuplicateId(
        val id: ElementId,
    ) : CatalogViolation

    data class NoPole(
        val id: ElementId,
    ) : CatalogViolation

    data class LevelOutOfRange(
        val id: ElementId,
        val level: Int,
    ) : CatalogViolation

    data class TrickInstructionCount(
        val id: ElementId,
        val count: Int,
    ) : CatalogViolation

    /** „Z” albo „do” przejścia nie wskazuje figury ani tricku z katalogu. */
    data class InvalidTransitionEnd(
        val transitionId: ElementId,
        val endId: ElementId,
    ) : CatalogViolation

    /** Krok combo nie wskazuje figury, tricku ani przejścia z katalogu (np. jest innym combo). */
    data class InvalidComboStep(
        val comboId: ElementId,
        val stepId: ElementId,
    ) : CatalogViolation

    /** Przejście na pozycji [stepIndex] combo nie prowadzi z poprzedniego kroku do następnego. */
    data class TransitionDoesNotFit(
        val comboId: ElementId,
        val stepIndex: Int,
    ) : CatalogViolation
}

/** Skala poziomów: od początkującego (1) do master (6). */
val LEVELS: IntRange = 1..6

/** Instrukcja tricku ma stałe punkty: Wejście, Wykonanie, Lądowanie. */
const val TRICK_INSTRUCTION_POINTS = 3

/** Sprawdza reguły katalogu ze specyfikacji kawałka 1. Pusta lista oznacza poprawny katalog. */
fun validate(catalog: List<Element>): List<CatalogViolation> {
    val byId = catalog.associateBy { it.id }
    return duplicateIds(catalog) +
        catalog.flatMap(::elementRules) +
        catalog.filterIsInstance<Transition>().flatMap { transitionEnds(it, byId) } +
        catalog.filterIsInstance<Combo>().flatMap { comboSteps(it, byId) + comboTransitions(it, byId) }
}

private fun duplicateIds(catalog: List<Element>): List<CatalogViolation> =
    catalog
        .groupBy { it.id }
        .filterValues { it.size > 1 }
        .keys
        .map { CatalogViolation.DuplicateId(it) }

/** Reguły, które da się sprawdzić na jednym elemencie, bez reszty katalogu. */
private fun elementRules(element: Element): List<CatalogViolation> =
    buildList {
        if (element.poles.isEmpty()) add(CatalogViolation.NoPole(element.id))
        if (element.level !in LEVELS) add(CatalogViolation.LevelOutOfRange(element.id, element.level))
        if (element is Trick && element.instructions.size != TRICK_INSTRUCTION_POINTS) {
            add(CatalogViolation.TrickInstructionCount(element.id, element.instructions.size))
        }
    }

private fun transitionEnds(
    transition: Transition,
    byId: Map<ElementId, Element>,
): List<CatalogViolation> =
    listOf(transition.fromId, transition.toId)
        .filter { byId[it] !is Move && byId[it] !is Trick }
        .map { CatalogViolation.InvalidTransitionEnd(transition.id, it) }

private fun comboSteps(
    combo: Combo,
    byId: Map<ElementId, Element>,
): List<CatalogViolation> =
    combo.steps
        .filter { byId[it] !is Move && byId[it] !is Trick && byId[it] !is Transition }
        .map { CatalogViolation.InvalidComboStep(combo.id, it) }

private fun comboTransitions(
    combo: Combo,
    byId: Map<ElementId, Element>,
): List<CatalogViolation> =
    combo.steps.indices
        .filter { index ->
            val transition = byId[combo.steps[index]] as? Transition ?: return@filter false
            combo.steps.getOrNull(index - 1) != transition.fromId || combo.steps.getOrNull(index + 1) != transition.toId
        }.map { CatalogViolation.TransitionDoesNotFit(combo.id, it) }
