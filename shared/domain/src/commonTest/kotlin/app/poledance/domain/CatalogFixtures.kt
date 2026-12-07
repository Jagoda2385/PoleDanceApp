package app.poledance.domain

/** Short builders so each test shows only the fields it is about. */
fun move(
    id: String,
    poles: Set<Pole> = setOf(Pole.STATIC),
    level: Int = 1,
) = Move(id = ElementId(id), poles = poles, level = level, name = LocalizedText(pl = id))

fun trick(
    id: String,
    instructionCount: Int = 3,
) = Trick(
    id = ElementId(id),
    poles = setOf(Pole.STATIC),
    level = 5,
    name = LocalizedText(pl = id),
    instructions = List(instructionCount) { LocalizedText(pl = "punkt ${it + 1}") },
)

fun transition(
    id: String,
    from: String,
    to: String,
) = Transition(
    id = ElementId(id),
    poles = setOf(Pole.STATIC),
    level = 1,
    name = LocalizedText(pl = id),
    fromId = ElementId(from),
    toId = ElementId(to),
)

fun combo(
    id: String,
    vararg steps: String,
) = Combo(
    id = ElementId(id),
    poles = setOf(Pole.STATIC),
    level = 2,
    name = LocalizedText(pl = id),
    steps = steps.map(::ElementId),
)
