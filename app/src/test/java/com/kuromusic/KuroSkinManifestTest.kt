package com.kuromusic

import androidx.compose.ui.graphics.Color
import com.kuromusic.data.skin.KuroSkinManager
import com.kuromusic.ui.skin.MochyExpr
import com.kuromusic.ui.skin.MochyRuntimeState
import com.kuromusic.ui.skin.MochySkinSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KuroSkinManifestTest {

    @Test
    fun `parses module manifest with fonts and configurable settings`() {
        val manifest = """
            {
              "id": "rezchy_evo",
              "name": "REZCHY EVOLUTION",
              "version": "1.23.0",
              "author": "daybroken",
              "icon": "images/icon.webp",
              "font": {
                "regular": "fonts/Lora-Regular.ttf",
                "bold": "fonts/Lora-Bold.ttf"
              },
              "settings": [
                {
                  "key": "Accent",
                  "label": "Fuse color",
                  "type": "select",
                  "default": "#FF5A1F",
                  "options": [
                    { "value": "#FF5A1F", "label": "Explosion orange" },
                    { "value": "#E0243C", "label": "Detonator red" }
                  ]
                },
                {
                  "key": "Ring",
                  "label": "Beat ring",
                  "type": "toggle",
                  "default": "true"
                }
              ]
            }
        """.trimIndent()

        val result = KuroSkinManager.parseManifest(manifest)
        assertTrue(result.isSuccess)
        val pack = result.getOrThrow()
        assertEquals("rezchy_evo", pack.id)
        assertEquals("REZCHY EVOLUTION", pack.name)
        assertEquals("daybroken", pack.author)
        assertEquals("fonts/Lora-Regular.ttf", pack.fontRegularPath)
        assertEquals(2, pack.settings.size)
        assertEquals(2, pack.settings[0].options.size)
        assertEquals("#E0243C", pack.settings[0].options[1].value)
    }

    @Test
    fun `parses object player background and resolves Mochy tokens and colors`() {
        val manifest = """
            {
              "id": "stash-orbit-player",
              "name": "Stash Orbit",
              "player": {
                "designWidth": 392,
                "background": { "type": "color", "color": "${'$'}ground|#06060C" },
                "blocks": [
                  { "type": "stack", "blocks": [ { "type": "cover", "size": 0.86 } ] }
                ]
              },
              "mini": {
                "align": "start",
                "blocks": [ { "type": "title", "size": 15 } ]
              },
              "bar": {
                "height": 64,
                "color": "#BFFFE9D6",
                "active": "#1A0F2E",
                "indicator": { "type": "pill", "color": "${'$'}Accent|#FF5A1F", "corner": 40 }
              }
            }
        """.trimIndent()

        val settings = mapOf("Accent" to "#FF5A1F", "DockStyle" to "rezchy", "Ring" to "true")
        val spec = MochySkinSpec.parse(manifest, installDir = "", settings = settings)
        assertNotNull(spec)
        spec!!
        assertEquals(392f, spec.designWidth)
        assertEquals(1, spec.playerBackground.size)
        assertTrue(spec.hasPlayerBlocks)
        assertTrue(spec.hasMiniBlocks)
        assertEquals(Color(0xFFFF5A1F), spec.barStyle?.indicatorColor)

        val state = MochyRuntimeState(
            isPlaying = true,
            isLiked = false,
            codec = "OPUS",
            kbps = "160",
            nextSongTitle = "Next Track",
            coverColor = Color(0xFF112233),
        )
        assertTrue(MochyExpr.evalWhen("@playing && !@liked && DockStyle=rezchy", settings, state))
        assertFalse(MochyExpr.evalWhen("DockStyle!=rezchy", settings, state))
        assertEquals("OPUS · 160 kbps", MochyExpr.resolveTokens("{codec} · {kbps} kbps", settings, state))
        assertEquals("Up next · Next Track", MochyExpr.resolveTokens("Up next · {next}", settings, state))
        assertEquals(Color(0xFF112233), MochyExpr.parseColorOrNull("${'$'}tint|cover", settings, state))
    }

    @Test
    fun `selects player from players array and applies style look app background`() {
        val dir = java.nio.file.Files.createTempDirectory("kuro-mochy").toFile()
        try {
            listOf("petal.png", "forest.png", "app_bg.png", "dust.png").forEach {
                java.io.File(dir, it).writeText("image")
            }
            val manifest = """
                {
                  "id": "journey-like",
                  "name": "Journey Like",
                  "players": [
                    {
                      "id": "petal",
                      "designWidth": 360,
                      "background": { "image": "petal.png" },
                      "blocks": [ { "type": "stack" } ]
                    },
                    {
                      "id": "forest",
                      "designWidth": 360,
                      "background": { "image": "forest.png" },
                      "blocks": [ { "type": "row" } ],
                      "variants": [
                        {
                          "id": "forest-skin",
                          "name": "Forest pool",
                          "values": { "style": "forest" },
                          "designWidth": 412
                        }
                      ]
                    }
                  ],
                  "settings": [
                    {
                      "key": "style",
                      "type": "select",
                      "default": "petal",
                      "options": [
                        { "value": "petal", "label": "Petal" },
                        {
                          "value": "forest",
                          "label": "Forest",
                          "look": {
                            "accentColor": "#42F58D",
                            "appBackground": {
                              "image": "app_bg.png",
                              "dim": 0.2,
                              "opacity": 0.9,
                              "layers": [ { "image": "dust.png", "opacity": 0.6 } ]
                            }
                          }
                        }
                      ]
                    }
                  ],
                  "pages": [
                    {
                      "id": "home-petal",
                      "replaces": [ "home" ],
                      "when": "style=petal",
                      "designWidth": 360,
                      "background": { "image": "petal.png" },
                      "blocks": [ { "type": "space" } ]
                    },
                    {
                      "id": "home-forest",
                      "replaces": [ "home" ],
                      "when": "style=forest",
                      "designWidth": 400,
                      "background": { "image": "forest.png" },
                      "blocks": [ { "type": "image", "image": "forest.png" } ]
                    }
                  ]
                }
            """.trimIndent()

            val spec = MochySkinSpec.parse(
                manifestJson = manifest,
                installDir = dir.absolutePath,
                settings = mapOf("style" to "forest"),
            )

            assertNotNull(spec)
            spec!!
            assertEquals(412f, spec.designWidth)
            assertTrue(spec.playerBackground.toString().contains("forest.png"))
            assertEquals(java.io.File(dir, "app_bg.png").absolutePath, spec.appBackground?.imagePath)
            assertEquals(0.2f, spec.appBackground!!.dim)
            assertEquals(0.9f, spec.appBackground!!.opacity)
            assertEquals(java.io.File(dir, "dust.png").absolutePath, spec.appBackground!!.layers.single().imagePath)
            assertEquals(0.6f, spec.appBackground!!.layers.single().opacity)
            assertEquals(2, spec.pages.size)
            assertEquals(400f, spec.homeDesignWidth)
            assertEquals(java.io.File(dir, "forest.png").absolutePath, spec.homeBackgroundImagePath)
            assertEquals(
                "\"image\"",
                (spec.homePageBlocks.single() as kotlinx.serialization.json.JsonObject)["type"].toString(),
            )
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `selects the takeover page whose route and when condition match`() {
        val manifest = """
            {
              "id": "takeover-routes",
              "name": "Takeover Routes",
              "settings": [
                { "key": "style", "type": "select", "default": "dark",
                  "options": [ { "value": "dark", "label": "Dark" }, { "value": "light", "label": "Light" } ] }
              ],
              "pages": [
                { "id": "library-dark", "replaces": [ "library" ], "when": "style=dark", "blocks": [] },
                { "id": "library-light", "replaces": [ "library" ], "when": "style=light", "blocks": [] },
                { "id": "album-page", "replaces": [ "album" ], "blocks": [] }
              ]
            }
        """.trimIndent()

        val dark = MochySkinSpec.parse(manifest, installDir = "", settings = mapOf("style" to "dark"))
        val light = MochySkinSpec.parse(manifest, installDir = "", settings = mapOf("style" to "light"))

        assertNotNull(dark)
        assertNotNull(light)
        assertEquals("library-dark", dark!!.pageFor("library")?.id)
        assertEquals("album-page", dark.pageFor("album")?.id)
        assertNull(dark.pageFor("playlist"))
        assertEquals("library-light", light!!.pageFor("library")?.id)
        assertTrue(light.hasPageTakeover("album"))
        assertFalse(light.hasPageTakeover("settings"))
    }
}

