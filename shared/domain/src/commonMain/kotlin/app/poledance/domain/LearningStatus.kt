package app.poledance.domain

/**
 * Status nauki elementu przez użytkowniczkę: Chcę umieć, Uczę się, Umiem; brak statusu oznacza
 * element nieoznaczony. Jeden na element, niezależnie od Rurki. Kolejność jest kolejnością przycisków
 * na karcie.
 */
enum class LearningStatus {
    WANT,
    LEARNING,
    KNOW,
}

/** Najdłuższa notatka do elementu: chroni bazę i eksport przed przypadkowym wklejeniem całego tekstu. */
const val NOTE_MAX_LENGTH = 2000
