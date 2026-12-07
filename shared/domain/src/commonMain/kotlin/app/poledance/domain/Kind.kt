package app.poledance.domain

/** Rodzaj elementu. Ćwiczenie istnieje tylko jako własny element, nigdy w katalogu. */
enum class Kind {
    MOVE,
    TRICK,
    TRANSITION,
    COMBO,
    EXERCISE,
}
