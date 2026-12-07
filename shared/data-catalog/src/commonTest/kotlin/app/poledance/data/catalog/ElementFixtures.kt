package app.poledance.data.catalog

import app.poledance.domain.Alias
import app.poledance.domain.Combo
import app.poledance.domain.ElementId
import app.poledance.domain.LocalizedText
import app.poledance.domain.Move
import app.poledance.domain.Pole
import app.poledance.domain.Trick

fun move(
    id: String,
    pl: String = id,
    en: String? = null,
    aliases: List<String> = emptyList(),
    poles: Set<Pole> = setOf(Pole.STATIC),
    level: Int = 1,
) = Move(
    id = ElementId(id),
    poles = poles,
    level = level,
    name = LocalizedText(pl, en),
    aliases = aliases.map { Alias(it, lang = "en") },
)

fun trick(
    id: String,
    poles: Set<Pole> = setOf(Pole.STATIC),
    level: Int = 1,
) = Trick(id = ElementId(id), poles = poles, level = level, name = LocalizedText(id))

fun combo(
    id: String,
    vararg steps: String,
    poles: Set<Pole> = setOf(Pole.STATIC),
    level: Int = 1,
) = Combo(id = ElementId(id), poles = poles, level = level, name = LocalizedText(id), steps = steps.map(::ElementId))
