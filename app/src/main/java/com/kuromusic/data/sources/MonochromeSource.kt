package com.kuromusic.data.sources

import com.kuromusic.data.Http
import com.kuromusic.data.TrackLog
import com.kuromusic.data.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.longOrNull
import okhttp3.Request
import java.net.URI
import java.net.URLEncoder
import java.util.Collections
import java.util.Locale

private val monochromeJson = Json { ignoreUnknownKeys = true }

@Serializable
enum class MonochromeServerKind {
    STREAMER,
    RELAY,
}

@Serializable
data class MonochromeServer(
    val url: String,
    val kind: MonochromeServerKind = MonochromeServerKind.STREAMER,
    val name: String = "",
) {
    val displayName: String
        get() = name.ifBlank {
            url.removePrefix("https://").removePrefix("http://").trimEnd('/')
        }
}

internal val DEFAULT_MONOCHROME_SERVER = MonochromeServer(
    url = "https://tracks.monochrome.st",
    kind = MonochromeServerKind.STREAMER,
    name = "tracks.monochrome.st",
)

class MonochromeSource(
    override val config: SourceConfig,
) : MusicSource, SourceRegistry.ConfigBacked {

    override val configId: String get() = config.id
    override val kind: SourceKind get() = SourceKind.MONOCHROME
    override val displayName: String get() = config.label.ifBlank { SourceKind.MONOCHROME.label }


    private val durations = Collections.synchronizedMap(
        object : LinkedHashMap<String, Int>(64, 0.75f, true) {
            override fun removeEldestEntry(eldest: Map.Entry<String, Int>): Boolean =
                size > MAX_CACHED_DURATIONS
        },
    )

    private fun servers(): List<MonochromeServer> =
        config.monochromeServers
            .mapNotNull(::normalized)
            .distinctBy { it.url }
            .filterNot { it.url == DEFAULT_MONOCHROME_SERVER.url } + DEFAULT_MONOCHROME_SERVER

    override suspend fun health(): SourceHealth = withContext(Dispatchers.IO) {
        val all = servers()
        var reachable = 0
        var problem: String? = null
        for (server in all) {
            val result = runCatching {
                search(server, "test", 1) != null
            }.getOrElse {
                problem = it.message ?: "${server.displayName} didn't answer"
                false
            }
            if (result) reachable++
        }
        when {
            reachable == 0 -> SourceHealth.Unreachable(problem ?: "Monochrome didn't answer")
            all.size == 1 -> SourceHealth.Ok("Server reachable")
            else -> SourceHealth.Ok("$reachable of ${all.size} servers reachable")
        }
    }

    override suspend fun search(
        query: String,
        limit: Int,
        waitForAll: Boolean,
        request: StreamRequest?,
        target: TrackMatcher.Target?,
    ): List<Song> = withContext(Dispatchers.IO) {
        val wanted = limit.coerceIn(1, MAX_SEARCH_LIMIT)
        val found = LinkedHashMap<String, MonoTrack>()
        for (server in servers()) {
            val text = try {
                search(server, query, wanted)
            } catch (e: Exception) {
                TrackLog.w(TAG, "Monochrome search failed for '$query' on ${server.displayName}: ${e.message}")
                null
            }
            val parsed = text.orEmpty().let {
                when (server.kind) {
                    MonochromeServerKind.STREAMER -> tracksFrom(it)
                    MonochromeServerKind.RELAY -> relayTracksFrom(it)
                }
            }.orEmpty()
            parsed.forEach { found.putIfAbsent(it.id, it) }
            if (found.size >= wanted) break
        }

        found.values.take(wanted).map { track ->
            val durationSec = track.durationMs
                ?.let { if (it > 10_000) (it / 1000).toInt() else it.toInt() }
                ?.takeIf { it > 0 }
            if (durationSec != null) durations[track.id] = durationSec
            Song(
                videoId = SourceRegistry.trackKey(config.id, track.id),
                title = track.title,
                artist = track.artist.ifBlank { "Unknown Artist" },
                albumName = track.album?.takeIf { it.isNotBlank() },
                thumbnailUrl = track.artwork,
                durationText = durationSec?.let(::durationText),
                sourceQuality = "LOSSLESS",
                isExplicit = track.explicit,
            )
        }
    }

    override suspend fun stream(trackId: String, request: StreamRequest): SourceStream? =
        withContext(Dispatchers.IO) {
            for (server in servers()) {
                val opened = open(server, trackId) ?: continue
                val info = flacInfo(opened.head)
                if (info == null) {
                    TrackLog.w(TAG, "Monochrome did not return FLAC for $trackId from ${server.displayName}")
                    continue
                }
                return@withContext SourceStream(
                    url = opened.url,
                    format = StreamFormat(
                        codec = "flac",
                        sampleRateHz = info.sampleRateHz,
                        bitDepth = info.bitsPerSample,
                    ),
                    headers = STREAM_HEADERS,
                    durationSec = durations[trackId],
                )
            }
            TrackLog.w(TAG, "Monochrome gave no FLAC stream for $trackId")
            null
        }

    private fun search(server: MonochromeServer, query: String, limit: Int): String? {
        val request = Request.Builder()
            .url(searchUrl(server, query, limit))
            .withHeaders(searchHeaders(server.kind))
            .get()
            .build()
        return Http.client.newCall(request).execute().use { response ->
            if (response.isSuccessful) response.body.string() else null
        }
    }

    private fun open(server: MonochromeServer, trackId: String): Opened? = try {
        val request = Request.Builder()
            .url(streamUrl(server, trackId))
            .withHeaders(searchHeaders(server.kind) + RANGE_HEADER)
            .get()
            .build()
        Http.client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            val head = response.body.source().readByteArray(FLAC_HEAD_BYTES)
            when (server.kind) {
                MonochromeServerKind.STREAMER -> Opened(
                    url = streamUrl(server, trackId),
                    head = head,
                )
                MonochromeServerKind.RELAY -> {
                    val link = response.header("X-Relay-Stream")
                        ?.takeIf { it.startsWith("${originOf(server.url)}/") }
                    link?.let { Opened(url = it, head = head) }
                }
            }
        }
    } catch (e: Exception) {
        TrackLog.w(TAG, "Monochrome stream failed for $trackId on ${server.displayName}: ${e.message}")
        null
    }

    private fun searchUrl(server: MonochromeServer, query: String, limit: Int): String {
        val base = server.url.trimEnd('/')
        return when (server.kind) {
            MonochromeServerKind.STREAMER ->
                "$base/search/tracks?q=${enc(query)}&limit=$limit"
            MonochromeServerKind.RELAY ->
                "$base/search?q=${enc(query)}&n=$limit"
        }
    }

    private fun streamUrl(server: MonochromeServer, trackId: String): String {
        val base = server.url.trimEnd('/')
        return when (server.kind) {
            MonochromeServerKind.STREAMER -> "$base/track/${enc(trackId)}"
            MonochromeServerKind.RELAY -> "$base/s/${enc(trackId)}?q=flac"
        }
    }

    private fun searchHeaders(serverKind: MonochromeServerKind): Map<String, String> =
        when (serverKind) {
            MonochromeServerKind.STREAMER -> STREAMER_HEADERS
            MonochromeServerKind.RELAY -> RELAY_HEADERS
        }

    internal fun tracksFrom(text: String): List<MonoTrack>? {
        val rows = tracksArray(text) ?: return null
        return rows.mapNotNull { element ->
            val row = element as? JsonObject ?: return@mapNotNull null
            if ((row["playable"] as? JsonPrimitive)?.booleanOrNull == false) {
                return@mapNotNull null
            }
            val id = row.string("trackId") ?: row.string("id") ?: return@mapNotNull null
            val title = row.string("title") ?: return@mapNotNull null
            val artists = (row["artistNames"] as? JsonArray)
                ?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
                .orEmpty()
            MonoTrack(
                id = id,
                title = title,
                artist = artists.joinToString(", "),
                album = row.string("albumTitle") ?: row.string("releaseTitle"),
                durationMs = (row["duration"] as? JsonPrimitive)?.longOrNull,
                artwork = row.string("artwork"),
                explicit = (row["explicit"] as? JsonPrimitive)?.booleanOrNull,
            )
        }
    }

    internal fun relayTracksFrom(text: String): List<MonoTrack>? {
        val root = rootObject(text) ?: return null
        val rows = root["data"] as? JsonArray ?: return null
        return rows.mapNotNull { element ->
            val row = element as? JsonObject ?: return@mapNotNull null
            val id = row.string("id")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val title = row.string("title")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            MonoTrack(
                id = id,
                title = title,
                artist = row.string("artist")
                    .orEmpty()
                    .split(RELAY_ARTIST_JOIN)
                    .joinToString(", ") { it.trim() },
                album = row.string("album")?.takeIf { it.isNotBlank() },
                durationMs = (row["duration"] as? JsonPrimitive)?.longOrNull,
                artwork = null,
                explicit = null,
            )
        }
    }

    internal fun flacInfo(bytes: ByteArray?): FlacInfo? {
        if (bytes == null || bytes.size < 4) return null
        if (bytes.copyOfRange(0, 4).decodeToString() != "fLaC") return null
        if (bytes.size < 26) return FlacInfo(16, 44_100)
        val b = IntArray(18) { bytes[8 + it].toInt() and 0xFF }
        val sampleRate = (b[10] shl 12) or (b[11] shl 4) or (b[12] shr 4)
        val bits = (((b[12] and 0x01) shl 4) or (b[13] shr 4)) + 1
        return if (sampleRate in 8_000..768_000 && bits in 8..32) {
            FlacInfo(bits, sampleRate)
        } else {
            FlacInfo(16, 44_100)
        }
    }

    private fun durationText(seconds: Int): String =
        String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60)

    private fun JsonObject.string(name: String): String? =
        (this[name] as? JsonPrimitive)?.contentOrNull

    private fun tracksArray(text: String): JsonArray? =
        rootObject(text)?.get("tracks") as? JsonArray

    private fun rootObject(text: String): JsonObject? =
        runCatching { monochromeJson.parseToJsonElement(text) as? JsonObject }.getOrNull()

    private fun normalized(server: MonochromeServer): MonochromeServer? {
        val url = server.url.trim().trimEnd('/')
        if (url.isBlank()) return null
        return server.copy(url = url)
    }

    private companion object {
        const val TAG = "BitChord"
        const val USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/128.0.0.0 Safari/537.36"
        const val FLAC_HEAD_BYTES = 42L
        const val MAX_SEARCH_LIMIT = 50
        const val MAX_CACHED_DURATIONS = 256

        val STREAMER_HEADERS = mapOf(
            "Accept" to "application/json",
            "User-Agent" to USER_AGENT,
        )
        val RELAY_HEADERS = STREAMER_HEADERS + mapOf("X-Relay-Client" to "relay/2")
        val STREAM_HEADERS = mapOf("User-Agent" to USER_AGENT)
        val RANGE_HEADER = mapOf("Range" to "bytes=0-41")
        val RELAY_ARTIST_JOIN = Regex("""(?<! )&(?! )""")
    }
}

internal suspend fun probeMonochromeServer(link: String): MonochromeServer? =
    withContext(Dispatchers.IO) {
        val (base, origin) = monochromeLinkParts(link) ?: return@withContext null
        for (candidate in listOf(base, origin).distinct()) {
            for (kind in MonochromeServerKind.entries) {
                val server = MonochromeServer(candidate, kind, hostOf(candidate))
                if (monochromeAnswersSearch(server)) return@withContext server
            }
        }
        null
    }

private suspend fun monochromeAnswersSearch(server: MonochromeServer): Boolean {
    val url = when (server.kind) {
        MonochromeServerKind.STREAMER -> "${server.url}/search/tracks?q=test&limit=1"
        MonochromeServerKind.RELAY -> "${server.url}/search?q=test&n=1"
    }
    val headers = when (server.kind) {
        MonochromeServerKind.STREAMER -> mapOf(
            "Accept" to "application/json",
            "User-Agent" to MONOCHROME_USER_AGENT,
        )
        MonochromeServerKind.RELAY -> mapOf(
            "Accept" to "application/json",
            "User-Agent" to MONOCHROME_USER_AGENT,
            "X-Relay-Client" to "relay/2",
        )
    }
    return runCatching {
        val request = Request.Builder().url(url).withHeaders(headers).get().build()
        Http.client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return@use false
            val text = response.body.string()
            val root = runCatching {
                monochromeJson.parseToJsonElement(text) as? JsonObject
            }.getOrNull() ?: return@use false
            val key = if (server.kind == MonochromeServerKind.STREAMER) "tracks" else "data"
            root[key] is JsonArray
        }
    }.getOrDefault(false)
}

private fun monochromeLinkParts(link: String): Pair<String, String>? {
    val text = link.trim().let { if ("://" in it) it else "https://$it" }
    val uri = runCatching { URI(text) }.getOrNull() ?: return null
    if (uri.scheme !in setOf("https", "http") || uri.host.isNullOrBlank()) return null
    val origin = "${uri.scheme}://${uri.rawAuthority}"
    val base = (origin + uri.rawPath.orEmpty()).trimEnd('/')
    return base to origin
}

private fun hostOf(url: String): String =
    runCatching { URI(url).host }.getOrNull().orEmpty()

private fun originOf(url: String): String =
    runCatching {
        val uri = URI(url)
        "${uri.scheme}://${uri.rawAuthority}"
    }.getOrDefault(url)

private fun enc(text: String): String =
    URLEncoder.encode(text, "UTF-8").replace("+", "%20")

private const val MONOCHROME_USER_AGENT =
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
        "(KHTML, like Gecko) Chrome/128.0.0.0 Safari/537.36"

private fun Request.Builder.withHeaders(headers: Map<String, String>): Request.Builder = apply {
    headers.forEach { (name, value) -> header(name, value) }
}

private class Opened(val url: String, val head: ByteArray)

internal data class MonoTrack(
    val id: String,
    val title: String,
    val artist: String,
    val album: String?,
    val durationMs: Long?,
    val artwork: String?,
    val explicit: Boolean?,
)

internal data class FlacInfo(
    val bitsPerSample: Int,
    val sampleRateHz: Int,
)
