package com.kuromusic.data.importer

import com.kuromusic.data.Http
import com.kuromusic.data.YtMusicRepository
import com.kuromusic.data.spotify.SpotifyImporter
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import okhttp3.Request
import java.util.Base64

/** A share link we can read. Artist and profile pages are deliberately absent, as in Mochy. */
enum class PlaylistLinkSource(val label: String) {
    SPOTIFY("Spotify"),
    APPLE_MUSIC("Apple Music"),
    TIDAL("Tidal"),
    DEEZER("Deezer"),
    YOUTUBE("YouTube Music"),
    SOUNDCLOUD("SoundCloud"),
}

class PlaylistLinkException(message: String) : Exception(message)

data class PlaylistLinkTrack(
    val title: String,
    val artist: String,
    val album: String? = null,
)

data class PlaylistLinkResult(
    val title: String,
    val tracks: List<PlaylistLinkTrack>,
    val thumbnailUrl: String? = null,
    val source: PlaylistLinkSource,
    val warnings: List<String> = emptyList(),
)

/**
 * Reads public playlists, albums and single tracks from the services Mochy's
 * LinkImporter reads. It only resolves source metadata; matching to YouTube
 * Music stays in [com.kuromusic.data.spotify.SpotifyImporter].
 */
object PlaylistLinkImporter {

    internal val json = Json { ignoreUnknownKeys = true; isLenient = true }

    private const val USER_AGENT =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/136.0.0.0 Safari/537.36"

    private val SPOTIFY_REGEX = Regex(
        """(?:open\.spotify\.com/(?:intl-[a-zA-Z-]+/)?(?:embed/)?(?:user/[^/?#]+/)?|spotify:(?:user:[^:]+:)?)(playlist|album|track)[/:]([A-Za-z0-9]{22})""",
        RegexOption.IGNORE_CASE,
    )
    private val APPLE_REGEX = Regex(
        """(?:music|geo\.music|beta\.music|classical\.music|itunes)\.apple\.com/(?:([a-zA-Z]{2})/)?(playlist|album|song)/(?:[^/?#]+/)?(pl\.[A-Za-z0-9._-]+|\d+)""",
        RegexOption.IGNORE_CASE,
    )
    private val APPLE_SONG_QUERY = Regex("""[?&]i=(\d+)""")
    private val TIDAL_REGEX = Regex(
        """(?:(?:listen|www)\.)?tidal\.com/(?:browse/)?(playlist|album|track)/([0-9a-fA-F-]{36}|\d+)""",
        RegexOption.IGNORE_CASE,
    )
    private val DEEZER_REGEX = Regex("""deezer\.com/(?:[a-zA-Z]{2}/)?(playlist|album|track)/(\d+)""", RegexOption.IGNORE_CASE)
    private val YT_LIST_REGEX = Regex("""[?&]list=([A-Za-z0-9_-]+)""")
    private val YT_BROWSE_REGEX = Regex("""music\.youtube\.com/(?:browse|playlist)/((?:VL|MPREb_)?[A-Za-z0-9_-]+)""")
    private val YT_VIDEO_REGEX = Regex("""(?:youtu\.be/|[?&]v=|music\.youtube\.com/watch\?v=)([A-Za-z0-9_-]{11})""")
    private val SHORT_LINK_HOSTS = listOf(
        "spotify.link", "spotify.app.link", "spoti.fi",
        "apple.co",
        "link.tidal.com",
        "deezer.page.link", "link.deezer.com", "dzr.page.link",
        "on.soundcloud.com",
    )

    private val TIDAL_PUBLIC_TOKENS = listOf("CzET4vdadNUFQ5JU", "49YxHP3bDTGTjJA5")
    private val FALLBACK_COUNTRIES = listOf("US", "GB", "DE", "NO", "JP")

    fun detect(link: String): PlaylistLinkSource? {
        val text = link.trim().lowercase()
        return when {
            "spotify" in text || "spoti.fi" in text -> PlaylistLinkSource.SPOTIFY
            "music.apple.com" in text || "itunes.apple.com" in text || "apple.co/" in text -> PlaylistLinkSource.APPLE_MUSIC
            "tidal.com" in text -> PlaylistLinkSource.TIDAL
            "deezer" in text || "dzr.page.link" in text -> PlaylistLinkSource.DEEZER
            "soundcloud.com" in text -> PlaylistLinkSource.SOUNDCLOUD
            "youtube.com" in text || "youtu.be" in text -> PlaylistLinkSource.YOUTUBE
            else -> null
        }
    }

    suspend fun fetch(link: String): PlaylistLinkResult = withContext(Dispatchers.IO) {
        val text = extractUrl(link.trim()) ?: throw PlaylistLinkException("That doesn't look like a link.")
        val resolved = if (SHORT_LINK_HOSTS.any { text.contains(it, ignoreCase = true) }) resolveShortLink(text) else text
        when (detect(resolved) ?: detect(text)) {
            PlaylistLinkSource.SPOTIFY -> fetchSpotify(resolved)
            PlaylistLinkSource.APPLE_MUSIC -> fetchApple(resolved)
            PlaylistLinkSource.TIDAL -> fetchTidal(resolved)
            PlaylistLinkSource.DEEZER -> fetchDeezer(resolved)
            PlaylistLinkSource.YOUTUBE -> fetchYouTube(resolved)
            PlaylistLinkSource.SOUNDCLOUD -> SoundCloudLink.fetch(resolved)
            null -> throw PlaylistLinkException("Paste a Spotify, Apple Music, Tidal, Deezer, YouTube Music or SoundCloud link.")
        }
    }

    private fun extractUrl(text: String): String? {
        if (text.startsWith("spotify:", ignoreCase = true)) return text
        return Regex("""https?://\S+""").find(text)?.value?.trimEnd('.', ',', ')', '"', '\'', '>', ']')
    }

    private suspend fun resolveShortLink(url: String): String {
        val response = get(url)
        val finalUrl = response.finalUrl
        val matchers = listOf(SPOTIFY_REGEX, APPLE_REGEX, TIDAL_REGEX, DEEZER_REGEX, YT_LIST_REGEX)
        if (matchers.any { it.containsMatchIn(finalUrl) }) return finalUrl
        val body = response.body
        SPOTIFY_REGEX.find(body)?.let { return "https://open.spotify.com/${it.groupValues[1].lowercase()}/${it.groupValues[2]}" }
        APPLE_REGEX.find(body)?.let {
            val sf = it.groupValues[1].ifBlank { "us" }.lowercase()
            return "https://music.apple.com/$sf/${it.groupValues[2].lowercase()}/${it.groupValues[3]}"
        }
        TIDAL_REGEX.find(body)?.let { return "https://tidal.com/browse/${it.groupValues[1].lowercase()}/${it.groupValues[2]}" }
        DEEZER_REGEX.find(body)?.let { return "https://www.deezer.com/${it.groupValues[1].lowercase()}/${it.groupValues[2]}" }
        metaContent(body, "og:url")?.let { return it }
        return finalUrl
    }

    internal data class Response(val finalUrl: String, val code: Int, val body: String)

    internal fun get(url: String, extraHeaders: Map<String, String> = emptyMap()): Response {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .header("Accept-Language", "en-US,en;q=0.9")
            .apply { extraHeaders.forEach { (key, value) -> header(key, value) } }
            .build()
        return try {
            Http.client.newCall(request).execute().use { response ->
                Response(
                    finalUrl = response.request.url.toString(),
                    code = response.code,
                    body = response.body.string(),
                )
            }
        } catch (e: Exception) {
            throw PlaylistLinkException("Couldn't reach the server - check your connection.")
        }
    }

    internal suspend fun getOk(url: String, what: String, extraHeaders: Map<String, String> = emptyMap()): String {
        var lastStatus = 0
        repeat(3) { attempt ->
            val response = get(url, extraHeaders)
            lastStatus = response.code
            when (lastStatus) {
                in 200..299 -> return response.body
                404 -> throw PlaylistLinkException("$what wasn't found. Is it public?")
                429, 502, 503, 504 -> if (attempt < 2) delay((1L shl attempt) * 1000L)
                else -> throw PlaylistLinkException("$what answered with an error ($lastStatus).")
            }
        }
        if (lastStatus == 429) throw PlaylistLinkException("$what is rate-limiting us. Try again in a minute.")
        throw PlaylistLinkException("$what answered with an error ($lastStatus).")
    }

    // ---- Tidal: public API across storefronts, then the page's JSON-LD ----

    private suspend fun fetchTidal(url: String): PlaylistLinkResult {
        val match = TIDAL_REGEX.find(url)
            ?: throw PlaylistLinkException("Paste a Tidal playlist, album, or track link.")
        val type = match.groupValues[1].lowercase()
        val id = match.groupValues[2]

        for (token in TIDAL_PUBLIC_TOKENS) {
            val headers = mapOf("x-tidal-token" to token, "Accept" to "application/json")
            for (country in FALLBACK_COUNTRIES) {
                val parsed = when (type) {
                    "playlist" -> fetchTidalPlaylistApi(id, country, headers)
                    "album" -> fetchTidalAlbumApi(id, country, headers)
                    "track" -> fetchTidalTrackApi(id, country, headers)
                    else -> null
                }
                if (parsed != null) return parsed
            }
        }

        val pageUrl = "https://tidal.com/browse/$type/$id"
        val html = getOk(pageUrl, "Tidal")
        parseTidalHtml(html, type)?.let { return it }
        throw PlaylistLinkException("Couldn't read that Tidal $type. Make sure it's public.")
    }

    private fun fetchTidalPlaylistApi(id: String, country: String, headers: Map<String, String>): PlaylistLinkResult? {
        val meta = tidalJson("playlists/$id?countryCode=$country", headers) ?: return null
        val name = meta.string("title") ?: "Tidal playlist"
        val cover = (meta.string("squareImage") ?: meta.string("image"))?.let(::tidalImageUrl)
        val tracks = mutableListOf<PlaylistLinkTrack>()
        var offset = 0
        var pages = 0
        while (pages++ < 100) {
            val page = tidalJson("playlists/$id/items?countryCode=$country&limit=100&offset=$offset", headers) ?: break
            val items = page["items"].array()
            items.forEach { element ->
                val entry = element.obj() ?: return@forEach
                if (entry.string("type") != null && entry.string("type") != "track") return@forEach
                val track = (entry["item"].obj() ?: entry).toTidalTrack()
                if (track != null) tracks += track
            }
            offset += items.size
            val total = page.long("totalNumberOfItems")
            if (items.isEmpty() || (total != null && offset >= total)) break
        }
        if (tracks.isEmpty()) return null
        return PlaylistLinkResult(name, tracks, cover, PlaylistLinkSource.TIDAL)
    }

    private fun fetchTidalAlbumApi(id: String, country: String, headers: Map<String, String>): PlaylistLinkResult? {
        val meta = tidalJson("albums/$id?countryCode=$country", headers) ?: return null
        val name = meta.string("title") ?: "Tidal album"
        val cover = meta.string("cover")?.let(::tidalImageUrl)
        val tracks = mutableListOf<PlaylistLinkTrack>()
        var offset = 0
        var pages = 0
        while (pages++ < 30) {
            val page = tidalJson("albums/$id/tracks?countryCode=$country&limit=100&offset=$offset", headers) ?: break
            val items = page["items"].array()
            items.forEach { element ->
                element.obj()?.toTidalTrack(fallbackAlbum = name)?.let { tracks += it }
            }
            offset += items.size
            val total = page.long("totalNumberOfItems")
            if (items.isEmpty() || (total != null && offset >= total)) break
        }
        if (tracks.isEmpty()) return null
        return PlaylistLinkResult(name, tracks, cover, PlaylistLinkSource.TIDAL)
    }

    private fun fetchTidalTrackApi(id: String, country: String, headers: Map<String, String>): PlaylistLinkResult? {
        val obj = tidalJson("tracks/$id?countryCode=$country", headers) ?: return null
        val track = obj.toTidalTrack() ?: return null
        val cover = obj["album"].obj()?.string("cover")?.let(::tidalImageUrl)
        return PlaylistLinkResult(track.title, listOf(track), cover, PlaylistLinkSource.TIDAL)
    }

    private fun tidalJson(path: String, headers: Map<String, String>): JsonObject? {
        val response = get("https://api.tidal.com/v1/$path", headers)
        if (response.code !in 200..299) return null
        return runCatching { json.parseToJsonElement(response.body) as? JsonObject }.getOrNull()
    }

    private fun JsonObject.toTidalTrack(fallbackAlbum: String? = null): PlaylistLinkTrack? {
        val rawTitle = string("title") ?: return null
        val version = string("version")?.takeIf { it.isNotBlank() }
        val title = if (version != null && !rawTitle.contains(version, ignoreCase = true)) "$rawTitle ($version)" else rawTitle
        val artist = this["artists"].array().mapNotNull { it.obj()?.string("name") }.joinToString(", ")
            .ifBlank { this["artist"].obj()?.string("name").orEmpty() }
        val album = this["album"].obj()?.string("title") ?: fallbackAlbum
        return PlaylistLinkTrack(title, artist, album)
    }

    internal fun parseTidalHtml(html: String, type: String): PlaylistLinkResult? {
        val blocks = Regex("""<script[^>]*type="application/ld\+json"[^>]*>(.*?)</script>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
            .findAll(html).map { it.groupValues[1] }.toList()
        for (block in blocks) {
            val obj = runCatching { json.parseToJsonElement(block) as? JsonObject }.getOrNull() ?: continue
            val name = obj.string("name") ?: continue
            val cover = obj.string("image") ?: metaContent(html, "og:image")
            val rawTracks = (obj["track"] as? JsonArray)?.mapNotNull { it.obj() }
                ?: (obj.path("track", "itemListElement") as? JsonArray)?.mapNotNull { it.obj()?.get("item").obj() ?: it.obj() }
                ?: if (type == "track") listOf(obj) else emptyList()
            val tracks = rawTracks.mapNotNull { track ->
                val title = track.string("name") ?: return@mapNotNull null
                val artist = track["byArtist"].obj()?.string("name")
                    ?: (track["byArtist"] as? JsonArray).orEmpty().mapNotNull { it.obj()?.string("name") }.joinToString(", ")
                PlaylistLinkTrack(
                    title = title,
                    artist = artist,
                    album = if (type == "album") name else track["inAlbum"].obj()?.string("name"),
                )
            }
            if (tracks.isNotEmpty()) return PlaylistLinkResult(name, tracks, cover, PlaylistLinkSource.TIDAL)
        }
        return null
    }

    private fun tidalImageUrl(uuid: String): String =
        "https://resources.tidal.com/images/${uuid.replace('-', '/')}/640x640.jpg"

    // ---- Spotify: reuse the full playlist reader, extend the embed to albums/tracks ----

    private suspend fun fetchSpotify(url: String): PlaylistLinkResult {
        val match = SPOTIFY_REGEX.find(url)
            ?: throw PlaylistLinkException("Paste a Spotify playlist, album, or track link.")
        val type = match.groupValues[1].lowercase()
        val id = match.groupValues[2]
        if (type == "playlist") {
            val (title, tracks) = SpotifyImporter.fetchPlaylistTracks(id)
            return PlaylistLinkResult(
                title = title,
                tracks = tracks.map { PlaylistLinkTrack(it.title, it.artist) },
                thumbnailUrl = null,
                source = PlaylistLinkSource.SPOTIFY,
            )
        }

        val html = getOk("https://open.spotify.com/embed/$type/$id", "Spotify")
        val entity = spotifyEntity(html)
            ?: throw PlaylistLinkException("Spotify album or track entity missing or private.")
        val title = entity.string("name") ?: entity.string("title")
            ?: if (type == "album") "Spotify album" else "Spotify track"
        val cover = entity["coverArt"].obj()?.get("sources").array()
            .mapNotNull { it.obj()?.string("url") }
            .firstOrNull()
        val rows = (entity["trackList"] as? JsonArray) ?: if (type == "track") JsonArray(listOf(entity)) else JsonArray(emptyList())
        val tracks = rows.mapNotNull { row ->
            val obj = row.obj() ?: return@mapNotNull null
            val trackTitle = obj.string("title") ?: obj.string("name") ?: return@mapNotNull null
            val artist = obj.string("subtitle")
                ?: obj["artists"].array().mapNotNull { it.obj()?.string("name") }.joinToString(", ")
            PlaylistLinkTrack(
                title = trackTitle.trim(),
                artist = artist.trim(),
                album = if (type == "album") title else obj["album"].obj()?.string("name"),
            )
        }
        if (tracks.isEmpty()) throw PlaylistLinkException("That Spotify $type has no songs we can read.")
        return PlaylistLinkResult(title, tracks, cover, PlaylistLinkSource.SPOTIFY)
    }

    private fun spotifyEntity(html: String): JsonObject? {
        val nextData = Regex(
            """<script[^>]*\bid=["']__NEXT_DATA__["'][^>]*>(.*?)</script>""",
            setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE),
        ).find(html)?.groupValues?.get(1)
        if (nextData != null) {
            val root = runCatching { json.parseToJsonElement(nextData) as? JsonObject }.getOrNull()
            val props = root?.path("props", "pageProps")?.obj()
            val entity = props?.path("state", "data", "entity")?.obj()
                ?: props?.get("entity").obj()
            if (entity != null) return entity
        }

        val initialState = Regex(
            """<script[^>]*\bid=["']initial-state["'][^>]*>(.*?)</script>""",
            setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE),
        ).find(html)?.groupValues?.get(1)?.trim() ?: return null
        if (initialState.startsWith("{")) {
            return runCatching {
                val root = json.parseToJsonElement(initialState) as? JsonObject
                root?.path("data", "entity")?.obj() ?: root?.get("entity").obj()
            }.getOrNull()
        }
        return runCatching {
            val decoded = String(Base64.getDecoder().decode(initialState))
            val root = json.parseToJsonElement(decoded) as? JsonObject
            root?.path("data", "entity")?.obj() ?: root?.get("entity").obj()
        }.getOrNull()
    }

    private suspend fun fetchApple(url: String): PlaylistLinkResult {
        val match = APPLE_REGEX.find(url)
            ?: throw PlaylistLinkException("Paste an Apple Music playlist, album, or song link.")
        val urlStorefront = match.groupValues[1].takeIf { it.length == 2 }?.lowercase()
        val rawType = match.groupValues[2].lowercase()
        val rawId = match.groupValues[3]
        val songParam = APPLE_SONG_QUERY.find(url)?.groupValues?.get(1)
        val type = if (rawType == "album" && songParam != null) "song" else rawType
        val id = if (type == "song" && songParam != null) songParam else rawId

        val storefronts = listOfNotNull(urlStorefront, "us", "gb").distinct()
        var lastError: Exception? = null
        for (storefront in storefronts) {
            val candidateUrl = if (storefront == urlStorefront && rawType == type) {
                url.substringBefore('#')
            } else {
                "https://music.apple.com/$storefront/$type/$id"
            }
            try {
                return parseApplePage(getOk(candidateUrl, "Apple Music"), type)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                lastError = e
            }
        }
        throw (lastError as? PlaylistLinkException)
            ?: PlaylistLinkException("Couldn't open that Apple Music $type. Is it public?")
    }

    internal fun parseApplePage(html: String, type: String): PlaylistLinkResult {
        val data = Regex(
            """<script[^>]*\bid=["']serialized-server-data["'][^>]*>(.*?)</script>""",
            setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE),
        ).find(html)?.groupValues?.get(1)
            ?: throw PlaylistLinkException("Apple Music didn't include track data on that page.")
        val root = json.parseToJsonElement(data)
        val page = when (root) {
            is JsonObject -> (root["data"] as? JsonArray)?.firstOrNull()?.obj()?.get("data")?.obj()
            is JsonArray -> root.firstOrNull()?.obj()?.get("data")?.obj()
            else -> null
        } ?: throw PlaylistLinkException("That Apple Music $type is private or doesn't exist.")

        val sections = (page["sections"] as? JsonArray).orEmpty().mapNotNull { it.obj() }
        val header = sections.firstOrNull {
            it.string("itemKind") in setOf("containerDetailHeaderLockup", "songDetailHeaderLockup")
        }?.let { (it["items"] as? JsonArray)?.firstOrNull()?.obj() }
        val name = header?.string("title") ?: "Apple Music $type"
        val albumArtist = (header?.get("subtitleLinks") as? JsonArray)
            ?.firstOrNull()?.obj()?.string("title")
        val declaredCount = header?.long("trackCount")?.toInt()
        val tracks = sections
            .filter { it.string("itemKind") in setOf("trackLockup", "songLockup", "musicTrackLockup") }
            .flatMap { (it["items"] as? JsonArray).orEmpty() }
            .mapNotNull { element ->
                val obj = element.obj() ?: return@mapNotNull null
                val title = obj.string("title") ?: return@mapNotNull null
                val artists = (obj["subtitleLinks"] as? JsonArray).orEmpty()
                    .mapNotNull { it.obj()?.string("title") }
                PlaylistLinkTrack(
                    title = title,
                    artist = obj.string("artistName") ?: artists.joinToString(", ").ifEmpty { albumArtist.orEmpty() },
                    album = if (type == "album") name
                    else (obj["tertiaryLinks"] as? JsonArray)?.firstOrNull()?.obj()?.string("title"),
                )
            }
        if (tracks.isEmpty()) throw PlaylistLinkException("That Apple Music $type has no songs we can read.")

        val warnings = buildList {
            if (declaredCount != null && declaredCount > tracks.size) {
                add("Apple Music's web page only listed ${tracks.size} of $declaredCount songs.")
            }
        }
        val cover = (header?.path("artwork", "dictionary", "url") as? JsonPrimitive)?.contentOrNull
            ?.replace("{w}", "600")?.replace("{h}", "600")?.replace("{c}", "bb")?.replace("{f}", "jpg")
        return PlaylistLinkResult(name, tracks, cover, PlaylistLinkSource.APPLE_MUSIC, warnings)
    }

    private suspend fun fetchDeezer(url: String): PlaylistLinkResult {
        val match = DEEZER_REGEX.find(url)
            ?: throw PlaylistLinkException("Paste a Deezer playlist, album, or track link.")
        val type = match.groupValues[1].lowercase()
        val id = match.groupValues[2]

        if (type == "track") {
            val info = deezerJson("https://api.deezer.com/track/$id")
            val title = info.string("title") ?: throw PlaylistLinkException("That Deezer track wasn't found.")
            val artist = info["artist"].obj()?.string("name").orEmpty()
            val album = info["album"].obj()?.string("title")
            val cover = info["album"].obj()?.string("cover_xl")
            val track = PlaylistLinkTrack(title, artist, album)
            return PlaylistLinkResult(title, listOf(track), cover, PlaylistLinkSource.DEEZER)
        }

        val info = deezerJson("https://api.deezer.com/$type/$id")
        val name = info.string("title") ?: "Deezer $type"
        val albumName = if (type == "album") name else null
        val apiId = info.idString("id") ?: id
        val tracks = mutableListOf<PlaylistLinkTrack>()
        var next: String? = "https://api.deezer.com/$type/$apiId/tracks?limit=100"
        var pages = 0
        while (next != null && pages < 100) {
            val page = deezerJson(next)
            (page["data"] as? JsonArray).orEmpty().forEach { element ->
                val obj = element.obj() ?: return@forEach
                val title = obj.string("title") ?: return@forEach
                tracks += PlaylistLinkTrack(
                    title = title,
                    artist = obj["artist"].obj()?.string("name").orEmpty(),
                    album = albumName ?: obj["album"].obj()?.string("title"),
                )
            }
            next = page.string("next")?.takeIf { it.startsWith("https://api.deezer.com/") }
            pages++
        }
        if (tracks.isEmpty()) throw PlaylistLinkException("That Deezer $type has no songs we can read.")
        val cover = info.string("picture_xl") ?: info.string("cover_xl")
        return PlaylistLinkResult(name, tracks, cover, PlaylistLinkSource.DEEZER)
    }

    private suspend fun deezerJson(url: String): JsonObject {
        repeat(4) { attempt ->
            val response = get(url)
            if (response.code !in 200..299) {
                if (response.code in setOf(429, 502, 503, 504) && attempt < 3) {
                    delay((attempt + 1) * 1500L)
                    return@repeat
                }
                throw PlaylistLinkException("Deezer answered with an error (${response.code}).")
            }
            val obj = json.parseToJsonElement(response.body) as? JsonObject
                ?: throw PlaylistLinkException("Deezer sent something we couldn't read.")
            val error = obj["error"].obj()
            if (error == null) return obj
            val code = error.long("code")?.toInt()
            val message = error.string("message")
            if (code == 4 && attempt < 3) {
                delay((attempt + 1) * 1500L)
                return@repeat
            }
            throw PlaylistLinkException(
                if (message?.contains("no data", true) == true) "That Deezer playlist is private or doesn't exist."
                else "Deezer: ${message ?: "unknown error"}",
            )
        }
        throw PlaylistLinkException("Deezer is rate-limiting right now. Try again in a moment.")
    }

    private suspend fun fetchYouTube(url: String): PlaylistLinkResult {
        val browseId = YT_BROWSE_REGEX.find(url)?.groupValues?.get(1)
        val listId = YT_LIST_REGEX.find(url)?.groupValues?.get(1)
        val videoId = YT_VIDEO_REGEX.find(url)?.groupValues?.get(1)
        return when {
            browseId != null && browseId.startsWith("MPREb_") -> fetchYouTubeAlbum(browseId)
            listId != null -> fetchYouTubePlaylist(listId)
            browseId != null -> fetchYouTubePlaylist(browseId.removePrefix("VL"))
            videoId != null -> fetchYouTubeSingleTrack(videoId)
            else -> throw PlaylistLinkException("Paste a YouTube or YouTube Music playlist, album, or track link.")
        }
    }

    private suspend fun fetchYouTubePlaylist(playlistId: String): PlaylistLinkResult {
        val normalized = playlistId.removePrefix("VL")
        if (normalized.startsWith("RD") && !normalized.startsWith("RDCLAK")) {
            throw PlaylistLinkException("That's a dynamic YouTube mix that changes every time - save it as a playlist first.")
        }
        val browseId = "VL$normalized"
        val page = YtMusicRepository.browseSongs(browseId).getOrElse {
            throw PlaylistLinkException("Couldn't open that YouTube playlist. Is it public or unlisted?")
        }
        val full = YtMusicRepository.allSongs(browseId).getOrNull()
        val songs = full ?: page.songs
        if (songs.isEmpty()) throw PlaylistLinkException("That YouTube playlist is empty.")
        val title = page.header?.title ?: "YouTube Music playlist"
        val warnings = buildList {
            if (full == null && page.continuation != null) {
                add("YouTube only returned the first ${songs.size} songs of this playlist right now.")
            }
        }
        return PlaylistLinkResult(
            title = title,
            tracks = songs.map { PlaylistLinkTrack(it.title, it.artist, it.albumName) },
            thumbnailUrl = page.header?.thumbnailUrl,
            source = PlaylistLinkSource.YOUTUBE,
            warnings = warnings,
        )
    }

    private suspend fun fetchYouTubeAlbum(browseId: String): PlaylistLinkResult {
        val page = YtMusicRepository.browseSongs(browseId).getOrElse {
            throw PlaylistLinkException("Couldn't open that YouTube Music album.")
        }
        val songs = YtMusicRepository.allSongs(browseId).getOrNull() ?: page.songs
        if (songs.isEmpty()) throw PlaylistLinkException("That album has no songs.")
        return PlaylistLinkResult(
            title = page.header?.title ?: "YouTube Music album",
            tracks = songs.map { PlaylistLinkTrack(it.title, it.artist, it.albumName) },
            thumbnailUrl = page.header?.thumbnailUrl,
            source = PlaylistLinkSource.YOUTUBE,
        )
    }

    private suspend fun fetchYouTubeSingleTrack(videoId: String): PlaylistLinkResult {
        val song = YtMusicRepository.trackLinks(videoId).getOrElse {
            throw PlaylistLinkException("Couldn't open that YouTube track.")
        }
        return PlaylistLinkResult(
            title = song.title,
            tracks = listOf(PlaylistLinkTrack(song.title, song.artist, song.albumName)),
            thumbnailUrl = song.thumbnailUrl ?: "https://i.ytimg.com/vi/$videoId/hqdefault.jpg",
            source = PlaylistLinkSource.YOUTUBE,
        )
    }

    // ---- shared JSON / HTML helpers ----

    internal fun metaContent(html: String, key: String): String? {
        val escaped = Regex.escape(key)
        val first = Regex("""<meta[^>]+(?:name|property)="$escaped"[^>]+content="([^"]+)"""", RegexOption.IGNORE_CASE)
            .find(html)?.groupValues?.get(1)
        val second = if (first == null) {
            Regex("""<meta[^>]+content="([^"]+)"[^>]+(?:name|property)="$escaped"""", RegexOption.IGNORE_CASE)
                .find(html)?.groupValues?.get(1)
        } else null
        return (first ?: second)?.let(::decodeEntities)?.takeIf { it.isNotBlank() }
    }

    private fun decodeEntities(text: String): String = text
        .replace("&quot;", "\"").replace("&#39;", "'").replace("&#x27;", "'")
        .replace("&lt;", "<").replace("&gt;", ">").replace("&amp;", "&")

    internal fun JsonObject.string(key: String): String? =
        (this[key] as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() }

    internal fun JsonObject.long(key: String): Long? =
        (this[key] as? JsonPrimitive)?.contentOrNull?.toLongOrNull()

    internal fun JsonObject.idString(key: String): String? =
        (this[key] as? JsonPrimitive)?.contentOrNull

    internal fun JsonElement?.obj(): JsonObject? = this as? JsonObject

    internal fun JsonElement?.array(): List<JsonElement> = (this as? JsonArray).orEmpty()

    internal fun JsonObject.path(vararg keys: String): JsonElement? {
        var current: JsonElement? = this
        for (key in keys) current = current?.obj()?.get(key)
        return current
    }
}
