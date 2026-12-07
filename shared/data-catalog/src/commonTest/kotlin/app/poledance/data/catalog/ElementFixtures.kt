package app.poledance.data.catalog

import app.poledance.domain.Alias
import app.poledance.domain.ElementId
import app.poledance.domain.LocalizedText
import app.poledance.domain.Move
import app.poledance.domain.Pole

fun move(
    id: String,
    pl: String,
    en: String? = null,
    aliases: List<String> = emptyList(),
) = Move(
    id = ElementId(id),
    poles = setOf(Pole.STATIC),
    level = 1,
    name = LocalizedText(pl, en),
    aliases = aliases.map { Alias(it, lang = "en") },
)
