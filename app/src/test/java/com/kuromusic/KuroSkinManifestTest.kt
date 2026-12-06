package com.kuromusic

import com.kuromusic.data.skin.KuroSkinManager
import org.junit.Assert.assertEquals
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
}

