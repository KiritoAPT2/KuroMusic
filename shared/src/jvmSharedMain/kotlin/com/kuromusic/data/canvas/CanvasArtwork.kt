package com.kuromusic.data.canvas

import java.text.Normalizer
import java.util.Locale

/**
 * Which provider a clip came from — read in one place, by
 * [CanvasArtworkPlayer][com.kuromusic.ui.player.CanvasArtworkPlayer]'s
 * caller, to decide whether the backdrop should keep re-tinting itself off
 * the clip as it loops rather than settling on its first frame. See that
 * call site for why Spotify's Canvas gets the periodic re-tint and the other
 * three don't.
 */
enum class CanvasSource { SPOTIFY, APPLE, OTHER }

/**
 * A looping video that stands in for a track's cover art — what Spotify calls
 * a Canvas and Apple calls motion artwork.
 *
 * [url] is what the player mounts; [fallbackUrl] is tried once if that errors,
 * which is how the Apple provider hands over a second rendition of the same
 * clip when the preferred one won't decode. The three metadata fields are not
 * decoration: providers search by free text and will happily return the wrong
 * album's clip, so [matches] re-checks the answer against what's playing.
 */
data class CanvasArtwork(
    val url: String,
    val fallbackUrl: String? = null,
    val title: String? = null,
    val artist: String? = null,
    val album: String? = null,
    val source: CanvasSource = CanvasSource.OTHER,
    /**
     * The same clip framed 3:4, when the provider has one. Only the phone
     * player takes it (it runs the clip under the whole screen); everywhere
     * else keeps the square [url].
     */
    val portraitUrl: String? = null,
) {
    /**
     * Whether this clip really belongs to the track we asked about.
     *
     * Providers search by free text, so their answers carry the same release
     * under a different name far more often than a different song: YouTube's
     * "Song (From \"Film\")" against Apple's "Song", or a remaster tag on one
     * side only. Titles and albums are therefore compared on whole words, one
     * containing the other, with a length guard so a one-word title can't
     * swallow an unrelated one. At least one credited artist must be shared.
     * The album is only held to that standard when both sides know it:
     * BitChord resolves a track's album asynchronously after the player opens,
     * and a track queued from search may never get one, so requiring it
     * outright would mean no canvas at all for most of a session.
     */
    fun matches(wantTitle: String, wantArtist: String, wantAlbum: String?): Boolean {
        val titleOk = title == null || wantTitle.isBlank() ||
            isTitleCompatible(title.normalizeForMatch(), wantTitle.normalizeForMatch())

        val titleArtists = splitArtists(wantArtist)
        val ourArtists = splitArtists(artist.orEmpty())
        val artistOk = artist == null || wantArtist.isBlank() ||
            (titleArtists.isNotEmpty() && ourArtists.isNotEmpty() &&
                titleArtists.any { want -> ourArtists.any { it == want } })

        val albumOk = album.isNullOrBlank() || wantAlbum.isNullOrBlank() ||
            isAlbumCompatible(album.normalizeForMatch(), wantAlbum.normalizeForMatch())

        return titleOk && artistOk && albumOk
    }

    /**
     * Same title, or one contained in the other on a word boundary. The
     * shorter side has to be at least four characters and no less than half
     * the longer, which keeps "Love" from matching "Love Story" while still
     * accepting "crazy in love" against "crazy in love feat jay z".
     */
    private fun isTitleCompatible(have: String, want: String): Boolean =
        have == want || shortContainedInLong(have, want, minLength = 4, halfLength = true)

    /** Albums get the same rule but may shorten more freely: a deluxe tag adds words, not letters. */
    private fun isAlbumCompatible(have: String, want: String): Boolean =
        have == want || shortContainedInLong(have, want, minLength = 3, halfLength = false)

    private fun shortContainedInLong(
        have: String,
        want: String,
        minLength: Int,
        halfLength: Boolean,
    ): Boolean {
        val short = if (have.length <= want.length) have else want
        val long = if (have.length <= want.length) want else have
        if (short.length < minLength) return false
        if (halfLength && short.length * 2 < long.length) return false
        return Regex("(^| )${Regex.escape(short)}( |$)").containsMatchIn(long)
    }
}

/**
 * Case, accents and punctuation all differ between YouTube Music, Apple and
 * Tidal for the same release — "Beyoncé - CRAZY IN LOVE (feat. JAY-Z)" against
 * "Beyonce Crazy in Love feat Jay Z". Fold all three away before comparing.
 */
fun String.normalizeForMatch(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD)
        .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
        .lowercase(Locale.ROOT)
        .replace(Regex("[^a-z0-9\\s]"), " ")
        .replace(Regex("\\s+"), " ")
        .trim()

/**
 * One credit string into its individual artists. Every service picks its own
 * separator — commas, ampersands, "feat.", a bare "x" between collaborators —
 * so comparing the joined strings would fail on formatting alone.
 */
fun splitArtists(raw: String): List<String> =
    raw.split(ARTIST_SEPARATORS)
        .map { it.normalizeForMatch() }
        .filter { it.isNotBlank() }

private val ARTIST_SEPARATORS = Regex(
    "(?:\\s*,\\s*|\\s*&\\s*|\\s+×\\s+|\\s+x\\s+|\\bfeat\\.?\\b|\\bft\\.?\\b|\\bfeaturing\\b|\\bwith\\b)",
    RegexOption.IGNORE_CASE,
)
