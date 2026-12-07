package app.poledance.domain

/**
 * Letters with diacritics mapped to their base letter. Common Kotlin has no Unicode decomposition, and a table
 * behaves the same on every platform. Covers Polish and the accents found in move names (e.g. Fouetté).
 */
private val baseLetters: Map<Char, Char> =
    buildMap {
        fun map(
            letters: String,
            base: Char,
        ) = letters.forEach { put(it, base) }
        map("ąàáâãäå", 'a')
        map("ćç", 'c')
        map("ęèéêë", 'e')
        map("ìíîï", 'i')
        map("ł", 'l')
        map("ńñ", 'n')
        map("óòôõöø", 'o')
        map("ś", 's')
        map("ùúûü", 'u')
        map("ýÿ", 'y')
        map("źż", 'z')
    }

/** Tekst do wyszukiwania: małe litery, bez znaków diakrytycznych, słowa rozdzielone jedną spacją. */
fun normalize(text: String): String =
    text
        .lowercase()
        .map { baseLetters[it] ?: it }
        .map { if (it.isLetterOrDigit()) it else ' ' }
        .joinToString("")
        .split(' ')
        .filter { it.isNotEmpty() }
        .joinToString(" ")
