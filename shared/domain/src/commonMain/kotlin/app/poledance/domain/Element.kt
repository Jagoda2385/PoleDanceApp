package app.poledance.domain

import kotlin.jvm.JvmInline

/** Stały identyfikator elementu (UUID), wspólny dla katalogu, list, konspektów i synchronizacji. */
@JvmInline
value class ElementId(
    val value: String,
)

/** Tekst w dwóch językach; polski jest zawsze, angielski może jeszcze nie istnieć. */
data class LocalizedText(
    val pl: String,
    val en: String? = null,
) {
    /**
     * Tekst dla języka interfejsu (kod ISO, np. „pl”): polski interfejs dostaje polski, każdy inny
     * angielski (domyślny język aplikacji), a gdy angielskiego jeszcze nie ma, polski.
     */
    fun inLanguage(language: String): String = if (language == "pl") pl else en ?: pl
}

/** Inna nazwa elementu w danym języku (np. Seahorse dla Gemini). */
data class Alias(
    val text: String,
    val lang: String,
)

/**
 * Element: wszystko, co da się wykonać na rurce (ADR 0001). Podtypy odpowiadają Rodzajom, które
 * występują w katalogu; Ćwiczenie istnieje tylko jako własny element i dojdzie razem z nimi.
 */
sealed interface Element {
    val id: ElementId
    val kind: Kind
    val poles: Set<Pole>

    /** Poziom w skali 1–6; zakres sprawdza walidacja, bo dane przychodzą z pliku lub serwera. */
    val level: Int
    val name: LocalizedText
    val aliases: List<Alias>
    val videoUrl: String?
}

data class Move(
    override val id: ElementId,
    override val poles: Set<Pole>,
    override val level: Int,
    override val name: LocalizedText,
    override val aliases: List<Alias> = emptyList(),
    override val videoUrl: String? = null,
    val instructions: List<LocalizedText> = emptyList(),
    val cautions: LocalizedText? = null,
) : Element {
    override val kind: Kind get() = Kind.MOVE
}

data class Trick(
    override val id: ElementId,
    override val poles: Set<Pole>,
    override val level: Int,
    override val name: LocalizedText,
    override val aliases: List<Alias> = emptyList(),
    override val videoUrl: String? = null,
    /** Dokładnie trzy punkty: Wejście, Wykonanie, Lądowanie. */
    val instructions: List<LocalizedText> = emptyList(),
    val spotting: LocalizedText? = null,
) : Element {
    override val kind: Kind get() = Kind.TRICK
}

data class Transition(
    override val id: ElementId,
    override val poles: Set<Pole>,
    override val level: Int,
    override val name: LocalizedText,
    val fromId: ElementId,
    val toId: ElementId,
    override val aliases: List<Alias> = emptyList(),
    override val videoUrl: String? = null,
    val instructions: List<LocalizedText> = emptyList(),
    val cautions: LocalizedText? = null,
) : Element {
    override val kind: Kind get() = Kind.TRANSITION
}

data class Combo(
    override val id: ElementId,
    override val poles: Set<Pole>,
    override val level: Int,
    override val name: LocalizedText,
    /** Kroki po kolei; ten sam element może wystąpić wiele razy. */
    val steps: List<ElementId>,
    override val aliases: List<Alias> = emptyList(),
    override val videoUrl: String? = null,
    val tips: LocalizedText? = null,
) : Element {
    override val kind: Kind get() = Kind.COMBO
}
