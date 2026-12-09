package com.kuromusic

import com.kuromusic.data.sources.MonochromeSource
import com.kuromusic.data.sources.SourceConfig
import com.kuromusic.data.sources.SourceKind
import com.kuromusic.data.sources.SourceRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MonochromeSourceTest {

    private val source = MonochromeSource(SourceConfig(kind = SourceKind.MONOCHROME))

    @Test
    fun `parses the tracks array and skips unplayable rows`() {
        val tracks = source.tracksFrom(
            """
            {
              "tracks": [
                {
                  "trackId": "157948484734181376",
                  "title": "Eastside (with Halsey & Khalid)",
                  "artistNames": ["benny blanco", "Halsey", "Khalid"],
                  "releaseTitle": "Eastside",
                  "artwork": "https://tracks.monochrome.st/proxy/mi/cover.jpg",
                  "explicit": false,
                  "playable": true,
                  "duration": 173799
                },
                {
                  "trackId": "2",
                  "title": "Unplayable",
                  "artistNames": ["Nobody"],
                  "playable": false,
                  "duration": 1000
                },
                {
                  "id": "3",
                  "title": "Seconds",
                  "artistNames": ["A"],
                  "playable": true,
                  "duration": 95
                }
              ]
            }
            """.trimIndent(),
        )!!

        assertEquals(2, tracks.size)
        assertEquals("157948484734181376", tracks[0].id)
        assertEquals("benny blanco, Halsey, Khalid", tracks[0].artist)
        assertEquals("Eastside", tracks[0].album)
        assertEquals(173799L, tracks[0].durationMs!!)
        assertEquals(false, tracks[0].explicit)
        assertEquals("3", tracks[1].id)
        assertNull(tracks[1].album)
    }

    @Test
    fun `rejects an answer without a tracks array`() {
        assertNull(source.tracksFrom("""{"artists":[]}"""))
        assertNull(source.tracksFrom("not json"))
        assertTrue(source.tracksFrom("""{"tracks":[]}""")?.isEmpty() == true)
    }

    @Test
    fun `reads FLAC streaminfo from the first bytes`() {
        val info = source.flacInfo(
            byteArrayOf(
                0x66, 0x4C, 0x61, 0x43, 0x00, 0x00, 0x00, 0x22,
                0x04, 0x80.toByte(), 0x04, 0x80.toByte(), 0x00, 0x00, 0x0E, 0x00,
                0x11, 0x2D, 0x0A, 0xC4.toByte(), 0x42, 0xF0.toByte(), 0x00, 0x74,
                0xF3.toByte(), 0xBF.toByte(),
            ),
        )!!

        assertEquals(16, info.bitsPerSample)
        assertEquals(44_100, info.sampleRateHz)
    }

    @Test
    fun `rejects a response that is not FLAC`() {
        assertNull(source.flacInfo("ID3".toByteArray()))
    }

    @Test
    fun `parses relay rows and keeps spaced ampersands in names`() {
        val tracks = source.relayTracksFrom(
            """
            {
              "data": [
                {
                  "id": "relay-1",
                  "title": "Song",
                  "artist": "A&B & Simon & Garfunkel",
                  "album": "Record",
                  "duration": 183000
                },
                {
                  "id": "",
                  "title": "Missing id",
                  "artist": "Nobody"
                }
              ]
            }
            """.trimIndent(),
        )!!

        assertEquals(1, tracks.size)
        assertEquals("relay-1", tracks[0].id)
        assertEquals("A, B & Simon & Garfunkel", tracks[0].artist)
        assertEquals("Record", tracks[0].album)
        assertEquals(183000L, tracks[0].durationMs)
    }

    @Test
    fun `is off by default and ranked ahead of JioSaavn`() {
        assertFalse(SourceConfig(kind = SourceKind.MONOCHROME).enabled)
        val sources = SourceRegistry.sourcesForInit(emptyList(), forceJioSaavnOff = true)

        assertFalse(sources.single { it.kind == SourceKind.MONOCHROME }.enabled)
        assertTrue(SourceKind.MONOCHROME.rank < SourceKind.JIOSAAVN.rank)
    }

    @Test
    fun `the opt-in migration disables Monochrome once but keeps a later opt-in`() {
        val previouslyEnabled = SourceConfig(kind = SourceKind.MONOCHROME, enabled = true)

        val migrated = SourceRegistry.sourcesForInit(
            listOf(previouslyEnabled),
            forceJioSaavnOff = true,
            forceMonochromeOff = true,
        )
        assertFalse(migrated.single { it.kind == SourceKind.MONOCHROME }.enabled)

        val userEnabledAgain = migrated.map {
            if (it.kind == SourceKind.MONOCHROME) it.copy(enabled = true) else it
        }
        val nextLaunch = SourceRegistry.sourcesForInit(
            userEnabledAgain,
            forceJioSaavnOff = true,
            forceMonochromeOff = false,
        )
        assertTrue(nextLaunch.single { it.kind == SourceKind.MONOCHROME }.enabled)
    }
}
