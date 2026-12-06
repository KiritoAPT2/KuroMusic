package com.kuromusic

import com.kuromusic.data.settings.AppBarCornerStyle
import com.kuromusic.data.settings.AppFont
import com.kuromusic.data.settings.CommunityThemeManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CommunityThemeTest {

    @Test
    fun `parses native KuroMusic community theme JSON`() {
        val json = """
            {
              "name": "Kuro Neon",
              "author": "KiritoAPT2",
              "primaryColorHex": "#FF3366",
              "secondaryColorHex": "#14141F",
              "dynamicAurora": true,
              "appBarCornerStyle": "PILL"
            }
        """.trimIndent()

        val result = CommunityThemeManager.parseTheme(json)
        assertTrue(result.isSuccess)
        val theme = result.getOrThrow()
        assertEquals("Kuro Neon", theme.name)
        assertEquals("#FF3366", theme.primaryColorHex)
        assertEquals("#14141F", theme.secondaryColorHex)
        assertTrue(theme.dynamicAurora)
    }

    @Test
    fun `parses Mochy skin manifest theme JSON for backward compatibility`() {
        val mochySkinJson = """
            {
              "name": "Terminal Green",
              "author": "MochyUser",
              "theme": {
                "corners": "square",
                "coverTint": false,
                "font": "mono",
                "colors": {
                  "accent": "#00FF66",
                  "background": "#050A07"
                }
              }
            }
        """.trimIndent()

        val result = CommunityThemeManager.parseTheme(mochySkinJson)
        assertTrue(result.isSuccess)
        val theme = result.getOrThrow()
        assertEquals("Terminal Green", theme.name)
        assertEquals("MochyUser", theme.author)
        assertEquals("#00FF66", theme.primaryColorHex)
        assertEquals("#050A07", theme.secondaryColorHex)
        assertEquals(AppBarCornerStyle.DOCK.name, theme.appBarCornerStyle)
        assertEquals(AppFont.MONO.name, theme.appFont)
    }

    @Test
    fun `parses Mochy module manifest zip format with settings array`() {
        val moduleManifestJson = """
            {
              "id": "rezchy_evo",
              "name": "REZCHY EVOLUTION",
              "author": "daybroken",
              "settings": [
                {
                  "key": "Accent",
                  "type": "select",
                  "default": "#FF5A1F"
                },
                {
                  "key": "seekStyle",
                  "type": "select",
                  "default": "wave"
                }
              ]
            }
        """.trimIndent()

        val result = CommunityThemeManager.parseTheme(moduleManifestJson)
        assertTrue(result.isSuccess)
        val theme = result.getOrThrow()
        assertEquals("REZCHY EVOLUTION", theme.name)
        assertEquals("daybroken", theme.author)
        assertEquals("#FF5A1F", theme.primaryColorHex)
        assertEquals("WAVE", theme.playerSeekBarStyle)
    }
}

