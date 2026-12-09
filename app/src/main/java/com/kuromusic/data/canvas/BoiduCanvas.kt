package com.kuromusic.data.canvas

import com.kuromusic.data.DebugLog as Log
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.HttpUrl.Companion.toHttpUrl

/**
 * `artwork.boidu.dev` — a small public resolver that hands back the animation
 * itself, matched by track title, artist, album and duration.
 *
 * It answers two questions the services themselves make hard: Spotify's
 * Canvas (`.cnvs.mp4`), which normally needs a listener's `sp_dc` session, and
 * Apple's motion artwork (HLS plus mp4, square and 3:4), which normally needs
 * a token scraped from the web player. This host does the matching server-side
 * and asks for no credentials, so it is tried first and [SpotifyCanvas] /
 * [AppleMusicCanvas] keep their own lookups as the fallback for when it is
 * down, rate limited or genuinely has no clip.
 *
 * The host's own docs ask callers to cache answers and stay under its rate
 * limit: a 429 is treated as a plain miss, never an error.
 */
object BoiduCanvas {

    private const val TAG = "BoiduCanvas"
    private const val BASE = "https://artwork.boidu.dev/"

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    /** Spotify's Canvas for this track, or null when the track has none. */
    fun spotify(title: String, artist: String, album: String?, durationText: String?): String? {
        val url = request("canvas", title, artist, album, durationText) ?: return null
        val (code, body) = canvasGetWithStatus(url, mapOf("User-Agent" to CANVAS_UA))
        if (body == null) {
            if (code == 429) Log.w(TAG, "rate limited asking for '$title'; backing off")
            return null
        }
        val video = runCatching { json.parseToJsonElement(body).jsonObject }.getOrNull()
            ?.str("videoUrl")
            ?.takeIf { it.isNotBlank() }
        if (video == null) {
            Log.d(TAG, "no Spotify canvas for '$title' by '$artist'")
            return null
        }
        Log.d(TAG, "Spotify canvas via boidu for '$title'")
        return video
    }

    /** Apple's motion artwork for this release, or null when it has none. */
    fun apple(title: String, artist: String, album: String?, durationText: String?): CanvasArtwork? {
        // The duration is what steers the resolver to one edition of a track,
        // and a live/EP edition without motion artwork answers for it even
        // when the canonical release has a clip. Drop both the album and the
        // duration on the retry: the album led to that edition, and the
        // duration would lead straight back to it.
        val resolved = fetchApple(title, artist, album, durationText)
            ?: if (album.isNullOrBlank() && durationText == null) null
            else fetchApple(title, artist, null, null)
        val artwork = resolved ?: return null
        // The host matched by album and duration on its side; hold the answer
        // to the same strictness as every other provider, because a near miss
        // here is a different song by the same artist.
        return artwork.takeIf { it.matches(title, artist, album) }.also {
            if (it == null) Log.d(TAG, "apple hit for '$title' did not match the request")
        }
    }

    private fun fetchApple(
        title: String,
        artist: String,
        album: String?,
        durationText: String?,
    ): CanvasArtwork? {
        val url = request("", title, artist, album, durationText) ?: return null
        val body = canvasGet(url, mapOf("User-Agent" to CANVAS_UA)) ?: return null
        val root = runCatching { json.parseToJsonElement(body).jsonObject }.getOrNull() ?: return null

        val square = root.str("animated") ?: root.str("videoUrl") ?: return null
        return CanvasArtwork(
            url = square,
            fallbackUrl = root.str("videoUrl")?.takeIf { it != square },
            title = root.str("name") ?: title,
            artist = root.str("artist") ?: artist,
            album = album,
            source = CanvasSource.APPLE,
            portraitUrl = root.str("animatedVertical") ?: root.str("videoUrlVertical"),
        )
    }

    private fun request(
        path: String,
        title: String,
        artist: String,
        album: String?,
        durationText: String?,
    ): String? {
        if (title.isBlank() || artist.isBlank()) return null
        val builder = (BASE + path).toHttpUrl().newBuilder()
            .addQueryParameter("s", title)
            .addQueryParameter("a", artist)
        album?.takeIf { it.isNotBlank() }?.let { builder.addQueryParameter("al", it) }
        seconds(durationText)?.let { builder.addQueryParameter("d", it.toString()) }
        return builder.build().toString()
    }

    /** "3:45" or "1:02:03" as whole seconds; null for "LIVE" and anything else. */
    private fun seconds(durationText: String?): Int? {
        val parts = durationText?.trim()?.split(':') ?: return null
        if (parts.isEmpty() || parts.size > 3) return null
        val numbers = parts.map { it.toIntOrNull() ?: return null }
        return when (numbers.size) {
            1 -> numbers[0]
            2 -> numbers[0] * 60 + numbers[1]
            else -> numbers[0] * 3600 + numbers[1] * 60 + numbers[2]
        }
    }

    private fun JsonObject.str(key: String): String? =
        runCatching { this[key]?.jsonPrimitive?.contentOrNull }.getOrNull()
}
