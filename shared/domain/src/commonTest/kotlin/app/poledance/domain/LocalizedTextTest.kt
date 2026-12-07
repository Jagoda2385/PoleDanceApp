package app.poledance.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class LocalizedTextTest {
    @Test
    fun polishInterfaceShowsPolish() {
        assertEquals("Pająk", LocalizedText("Pająk", "Spider").inLanguage("pl"))
    }

    @Test
    fun anyOtherInterfaceLanguageShowsEnglishOrFallsBackToPolish() {
        assertEquals("Spider", LocalizedText("Pająk", "Spider").inLanguage("en"))
        assertEquals("Spider", LocalizedText("Pająk", "Spider").inLanguage("de"))
        assertEquals("Pająk", LocalizedText("Pająk").inLanguage("de"))
    }
}
