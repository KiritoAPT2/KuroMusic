package com.kuromusic

import androidx.compose.ui.graphics.Color
import com.kuromusic.data.skin.KuroSkinManager
import com.kuromusic.ui.skin.MochyExpr
import com.kuromusic.ui.skin.MochyRuntimeState
import com.kuromusic.ui.skin.MochySkinSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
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
}

