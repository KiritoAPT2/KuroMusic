package com.kuromusic.data.importer

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PlaylistLinkImporterTest {

    @Test
    fun detectsEverySupportedService() {
        assertEquals(PlaylistLinkSource.SPOTIFY, PlaylistLinkImporter.detect("https://open.spotify.com/playlist/abc"))
        assertEquals(PlaylistLinkSource.APPLE_MUSIC, PlaylistLinkImporter.detect("https://music.apple.com/us/album/a/1"))
        assertEquals(PlaylistLinkSource.TIDAL, PlaylistLinkImporter.detect("https://tidal.com/album/492813496"))
        assertEquals(PlaylistLinkSource.DEEZER, PlaylistLinkImporter.detect("https://www.deezer.com/album/904925"))
        assertEquals(PlaylistLinkSource.YOUTUBE, PlaylistLinkImporter.detect("https://music.youtube.com/playlist?list=PL1"))
        assertEquals(PlaylistLinkSource.SOUNDCLOUD, PlaylistLinkImporter.detect("https://soundcloud.com/a/sets/b"))
        assertNull(PlaylistLinkImporter.detect("https://example.com/playlist/1"))
    }

    @Test
    fun readsTidalJsonLd() {
        val html = """
            <script type="application/ld+json">
              {"name":"Album","image":"https://img/cover.jpg","track":{"itemListElement":[
                {"item":{"name":"One","byArtist":{"name":"Artist"}}}
              ]}}
            </script>
        """.trimIndent()
        val result = assertNotNull(PlaylistLinkImporter.parseTidalHtml(html, "album"))
        assertEquals("Album", result.title)
        assertEquals("https://img/cover.jpg", result.thumbnailUrl)
        assertEquals(PlaylistLinkTrack("One", "Artist", "Album"), result.tracks.single())
    }

    @Test
    fun readsAppleServerData() {
        val html = """
            <script id="serialized-server-data" type="application/json">
              {"data":[{"data":{"sections":[
                {"itemKind":"containerDetailHeaderLockup","items":[{
                  "title":"Album","trackCount":3,
                  "artwork":{"dictionary":{"url":"https://img/{w}x{h}bb.{f}"}}
                }]},
                {"itemKind":"trackLockup","items":[
                  {"title":"One","artistName":"Artist"},
                  {"title":"Two","subtitleLinks":[{"title":"Other"}]}
                ]}
              ]}}]}
            </script>
        """.trimIndent()
        val result = PlaylistLinkImporter.parseApplePage(html, "album")
        assertEquals("Album", result.title)
        assertEquals("https://img/600x600bb.jpg", result.thumbnailUrl)
        assertEquals(2, result.tracks.size)
        assertEquals("Artist", result.tracks[0].artist)
        assertEquals("Other", result.tracks[1].artist)
        assertTrue(result.warnings.single().contains("2 of 3"))
    }
}
