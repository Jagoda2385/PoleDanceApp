package app.poledance.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class NormalizeTest {
    @Test
    fun polishLettersAndCaseAreIgnored() {
        assertEquals("pajak", normalize("Pająk"))
    }

    @Test
    fun punctuationSeparatesWords() {
        assertEquals("closed scorpio", normalize("Closed-Scorpio"))
    }

    @Test
    fun repeatedAndOuterSpacesCollapse() {
        assertEquals("gemini cupid", normalize("  Gemini – Cupid "))
    }

    @Test
    fun otherLatinAccentsAreIgnored() {
        assertEquals("fouette", normalize("Fouetté"))
    }
}
