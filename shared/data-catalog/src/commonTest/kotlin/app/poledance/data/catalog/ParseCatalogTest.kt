package app.poledance.data.catalog

import app.poledance.domain.Alias
import app.poledance.domain.Combo
import app.poledance.domain.ElementId
import app.poledance.domain.LocalizedText
import app.poledance.domain.Move
import app.poledance.domain.Pole
import app.poledance.domain.Transition
import app.poledance.domain.Trick
import kotlin.test.Test
import kotlin.test.assertEquals

class ParseCatalogTest {
    @Test
    fun parsesRevisionAndMoveWithAllFields() {
        val json =
            """
            {
              "revision": 3,
              "elements": [
                {
                  "id": "6f1c2b0e-3b7a-4c1e-9d55-0a1f6c2e8b11",
                  "kind": "MOVE",
                  "poles": ["STATIC", "SPIN"],
                  "level": 3,
                  "name": { "pl": "Gemini", "en": "Gemini" },
                  "aliases": [{ "text": "Seahorse", "lang": "en" }],
                  "videoUrl": "https://example.com/gemini",
                  "instructions": [{ "pl": "Chwyt", "en": "Grip" }, { "pl": "Wejście" }],
                  "cautions": { "pl": "Uwaga na kolano" },
                  "updatedAt": "2026-12-07T12:00:00Z",
                  "deletedAt": null
                }
              ]
            }
            """.trimIndent()

        assertEquals(
            CatalogSnapshot(
                revision = 3,
                elements =
                    listOf(
                        Move(
                            id = ElementId("6f1c2b0e-3b7a-4c1e-9d55-0a1f6c2e8b11"),
                            poles = setOf(Pole.STATIC, Pole.SPIN),
                            level = 3,
                            name = LocalizedText("Gemini", "Gemini"),
                            aliases = listOf(Alias("Seahorse", "en")),
                            videoUrl = "https://example.com/gemini",
                            instructions = listOf(LocalizedText("Chwyt", "Grip"), LocalizedText("Wejście")),
                            cautions = LocalizedText("Uwaga na kolano"),
                        ),
                    ),
            ),
            parseCatalog(json),
        )
    }

    @Test
    fun parsesTrickTransitionAndComboFields() {
        val json =
            """
            {
              "revision": 1,
              "elements": [
                {
                  "id": "fonji", "kind": "TRICK", "poles": ["STATIC"], "level": 5,
                  "name": { "pl": "Fonji" },
                  "instructions": [{ "pl": "Wejście" }, { "pl": "Wykonanie" }, { "pl": "Lądowanie" }],
                  "spotting": { "pl": "Asekuruj biodra" }
                },
                {
                  "id": "a-to-b", "kind": "TRANSITION", "poles": ["SPIN"], "level": 2,
                  "name": { "pl": "A → B" }, "fromId": "a", "toId": "b",
                  "cautions": { "pl": "Nie puszczaj rurki" }
                },
                {
                  "id": "combo", "kind": "COMBO", "poles": ["STATIC", "SPIN"], "level": 1,
                  "name": { "pl": "Combo", "en": "Combo" },
                  "steps": [{ "elementId": "a" }, { "elementId": "a-to-b" }, { "elementId": "b" }],
                  "tips": { "pl": "Płynnie" }
                }
              ]
            }
            """.trimIndent()

        assertEquals(
            listOf(
                Trick(
                    id = ElementId("fonji"),
                    poles = setOf(Pole.STATIC),
                    level = 5,
                    name = LocalizedText("Fonji"),
                    instructions =
                        listOf(
                            LocalizedText("Wejście"),
                            LocalizedText("Wykonanie"),
                            LocalizedText("Lądowanie"),
                        ),
                    spotting = LocalizedText("Asekuruj biodra"),
                ),
                Transition(
                    id = ElementId("a-to-b"),
                    poles = setOf(Pole.SPIN),
                    level = 2,
                    name = LocalizedText("A → B"),
                    fromId = ElementId("a"),
                    toId = ElementId("b"),
                    cautions = LocalizedText("Nie puszczaj rurki"),
                ),
                Combo(
                    id = ElementId("combo"),
                    poles = setOf(Pole.STATIC, Pole.SPIN),
                    level = 1,
                    name = LocalizedText("Combo", "Combo"),
                    steps = listOf(ElementId("a"), ElementId("a-to-b"), ElementId("b")),
                    tips = LocalizedText("Płynnie"),
                ),
            ),
            parseCatalog(json).elements,
        )
    }

    @Test
    fun skipsDeletedElements() {
        val json =
            """
            {
              "revision": 2,
              "elements": [
                { "id": "kept", "kind": "MOVE", "poles": ["STATIC"], "level": 1, "name": { "pl": "Kept" }, "deletedAt": null },
                {
                  "id": "gone", "kind": "MOVE", "poles": ["STATIC"], "level": 1, "name": { "pl": "Gone" },
                  "deletedAt": "2026-12-07T12:00:00Z"
                }
              ]
            }
            """.trimIndent()

        assertEquals(listOf("kept"), parseCatalog(json).elements.map { it.id.value })
    }
}
