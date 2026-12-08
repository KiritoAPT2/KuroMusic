package com.kuromusic

import com.kuromusic.data.lyrics.LyricsSource
import com.kuromusic.ui.lyricsLookupKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/** The player's lyrics are looked up again when a setting that picks the answer changes. */
class LyricsLookupKeyTest {
    private val sources = setOf(LyricsSource.LRCLIB, LyricsSource.GENIUS)
    private val order = listOf(LyricsSource.LRCLIB, LyricsSource.GENIUS)

    private fun key(
        order: List<LyricsSource> = this.order,
        prioritize: Boolean = false,
        durationMs: Long = 200_000L,
    ) = lyricsLookupKey("abcdefghijk", sources, order, prioritize, durationMs)

    @Test
    fun `the same track under the same settings is not looked up twice`() {
        assertEquals(key(), key())
    }

    @Test
    fun `reordering sources or switching syllable sync is a new lookup`() {
        assertNotEquals(key(), key(order = order.reversed()))
        assertNotEquals(key(), key(prioritize = true))
    }

    @Test
    fun `the length arriving after the track is a new lookup`() {
        assertNotEquals(key(durationMs = 0L), key(durationMs = 200_000L))
        assertEquals(key(durationMs = 200_000L), key(durationMs = 200_900L))
    }
}
