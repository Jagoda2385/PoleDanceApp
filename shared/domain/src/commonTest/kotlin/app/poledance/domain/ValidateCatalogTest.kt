package app.poledance.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class ValidateCatalogTest {
    @Test
    fun duplicateIdIsReported() {
        val catalog = listOf(move("gemini"), move("gemini"))

        assertEquals(listOf(CatalogViolation.DuplicateId(ElementId("gemini"))), validate(catalog))
    }

    @Test
    fun elementWithoutPoleIsReported() {
        val catalog = listOf(move("gemini", poles = emptySet()))

        assertEquals(listOf(CatalogViolation.NoPole(ElementId("gemini"))), validate(catalog))
    }

    @Test
    fun levelOutsideOneToSixIsReported() {
        val catalog = listOf(move("too-easy", level = 0), move("ok", level = 6), move("too-hard", level = 7))

        assertEquals(
            listOf(
                CatalogViolation.LevelOutOfRange(ElementId("too-easy"), 0),
                CatalogViolation.LevelOutOfRange(ElementId("too-hard"), 7),
            ),
            validate(catalog),
        )
    }

    @Test
    fun trickWithoutExactlyThreeInstructionPointsIsReported() {
        val catalog = listOf(trick("fonji", instructionCount = 3), trick("drop", instructionCount = 2))

        assertEquals(listOf(CatalogViolation.TrickInstructionCount(ElementId("drop"), 2)), validate(catalog))
    }

    @Test
    fun transitionToMissingElementIsReported() {
        val catalog = listOf(move("gemini"), transition("gemini-to-cupid", from = "gemini", to = "cupid"))

        assertEquals(
            listOf(CatalogViolation.InvalidTransitionEnd(ElementId("gemini-to-cupid"), ElementId("cupid"))),
            validate(catalog),
        )
    }

    @Test
    fun transitionToComboIsReported() {
        val catalog =
            listOf(
                move("gemini"),
                move("cupid"),
                combo("gemini-cupid", "gemini", "cupid"),
                transition("gemini-to-combo", from = "gemini", to = "gemini-cupid"),
            )

        assertEquals(
            listOf(CatalogViolation.InvalidTransitionEnd(ElementId("gemini-to-combo"), ElementId("gemini-cupid"))),
            validate(catalog),
        )
    }

    @Test
    fun comboStepThatIsMissingOrAComboIsReported() {
        val catalog =
            listOf(
                move("gemini"),
                combo("short", "gemini"),
                combo("long", "gemini", "short", "cupid"),
            )

        assertEquals(
            listOf(
                CatalogViolation.InvalidComboStep(ElementId("long"), ElementId("short")),
                CatalogViolation.InvalidComboStep(ElementId("long"), ElementId("cupid")),
            ),
            validate(catalog),
        )
    }

    @Test
    fun transitionInComboMustConnectItsNeighbours() {
        val catalog =
            listOf(
                move("gemini"),
                move("cupid"),
                move("scorpio"),
                transition("gemini-to-cupid", from = "gemini", to = "cupid"),
                combo("fits", "gemini", "gemini-to-cupid", "cupid"),
                combo("does-not-fit", "gemini", "gemini-to-cupid", "scorpio"),
            )

        assertEquals(
            listOf(CatalogViolation.TransitionDoesNotFit(ElementId("does-not-fit"), stepIndex = 1)),
            validate(catalog),
        )
    }

    @Test
    fun comboCannotStartOrEndWithTransition() {
        val catalog =
            listOf(
                move("gemini"),
                move("cupid"),
                transition("gemini-to-cupid", from = "gemini", to = "cupid"),
                combo("starts-with-transition", "gemini-to-cupid", "cupid"),
                combo("ends-with-transition", "gemini", "gemini-to-cupid"),
            )

        assertEquals(
            listOf(
                CatalogViolation.TransitionDoesNotFit(ElementId("starts-with-transition"), stepIndex = 0),
                CatalogViolation.TransitionDoesNotFit(ElementId("ends-with-transition"), stepIndex = 1),
            ),
            validate(catalog),
        )
    }
}
