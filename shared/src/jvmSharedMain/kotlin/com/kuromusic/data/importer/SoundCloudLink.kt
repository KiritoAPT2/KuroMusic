package com.kuromusic.data.importer

import com.kuromusic.data.importer.PlaylistLinkImporter.array
import com.kuromusic.data.importer.PlaylistLinkImporter.idString
import com.kuromusic.data.importer.PlaylistLinkImporter.obj
import com.kuromusic.data.importer.PlaylistLinkImporter.string
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import java.net.URLEncoder

/** Reads a public SoundCloud set through the same API its own website uses. */
internal object SoundCloudLink {

    private const val API = "https://api-v2.soundcloud.com"
    private val SET_REGEX = Regex("""soundcloud\.com/([^/?#]+)/sets/([^/?#]+)(?:/(s-[A-Za-z0-9_-]+))?""")
    private val CLIENT_ID_REGEX = Regex("""(?:client_?id["']?\s*[:=]\s*["']?)([A-Za-z0-9]{20,40})""", RegexOption.IGNORE_CASE)
    private val ASSET_SCRIPT_REGEX = Regex("""https://a-v2\.sndcdn\.com/assets/[^"'\s]+\.js""")
    private const val TRACK_BATCH = 50

    @Volatile private var clientId: String? = null

    suspend fun fetch(url: String): PlaylistLinkResult {
        val match = SET_REGEX.find(url) ?: throw PlaylistLinkException("Paste a SoundCloud playlist or album link.")
        val user = match.groupValues[1]
        val set = match.groupValues[2]
        val secret = match.groupValues[3].takeIf { it.isNotBlank() }
        val page = buildString {
            append("https://soundcloud.com/$user/sets/$set")
            if (secret != null) append("/$secret")
        }
        val playlist = api("$API/resolve?url=${URLEncoder.encode(page, "UTF-8")}") as? JsonObject
            ?: throw PlaylistLinkException("SoundCloud sent something we couldn't read.")

        val name = playlist.string("title") ?: "SoundCloud playlist"
        val entries = playlist["tracks"].array()
        val isAlbum = (playlist["is_album"] as? JsonPrimitive)?.booleanOrNull == true
        val tracks = readTracks(entries, album = if (isAlbum) name else null)
        if (tracks.isEmpty()) throw PlaylistLinkException("That SoundCloud playlist has no songs we can read.")
        val cover = (playlist.string("artwork_url") ?: entries.firstNotNullOfOrNull { it.obj()?.string("artwork_url") })
            ?.replace("-large.", "-t500x500.")
        return PlaylistLinkResult(name, tracks, cover, PlaylistLinkSource.SOUNDCLOUD)
    }

    private suspend fun readTracks(entries: List<JsonElement>, album: String?): List<PlaylistLinkTrack> {
        val full = HashMap<String, JsonObject>()
        val missing = mutableListOf<String>()
        entries.forEach { element ->
            val obj = element.obj() ?: return@forEach
            val id = obj.idString("id") ?: return@forEach
            if (obj.string("title") != null) full[id] = obj else missing += id
        }
        missing.chunked(TRACK_BATCH).forEach { ids ->
            (api("$API/tracks?ids=${ids.joinToString(",")}") as? JsonArray).orEmpty().forEach { element ->
                val obj = element.obj() ?: return@forEach
                obj.idString("id")?.let { full[it] = obj }
            }
        }
        return entries.mapNotNull { element ->
            element.obj()?.idString("id")?.let(full::get)?.toTrack(album)
        }
    }

    private fun JsonObject.toTrack(album: String?): PlaylistLinkTrack? {
        val title = string("title") ?: return null
        val artist = this["publisher_metadata"].obj()?.string("artist") ?: this["user"].obj()?.string("username")
        return PlaylistLinkTrack(title, artist.orEmpty(), album)
    }

    private suspend fun api(url: String): JsonElement {
        repeat(2) { attempt ->
            val id = clientId ?: readClientId()
            val response = PlaylistLinkImporter.get("$url&client_id=$id")
            when (response.code) {
                in 200..299 -> return PlaylistLinkImporter.json.parseToJsonElement(response.body)
                401, 403 -> if (attempt == 0) clientId = null
                404 -> throw PlaylistLinkException("That SoundCloud playlist is private or doesn't exist.")
                429 -> throw PlaylistLinkException("SoundCloud is rate-limiting us. Try again in a minute.")
                else -> throw PlaylistLinkException("SoundCloud answered with an error (${response.code}).")
            }
        }
        throw PlaylistLinkException("SoundCloud didn't let us in. Try again in a bit.")
    }

    private suspend fun readClientId(): String {
        val home = PlaylistLinkImporter.getOk("https://soundcloud.com/", "SoundCloud")
        CLIENT_ID_REGEX.find(home)?.groupValues?.get(1)?.let {
            clientId = it
            return it
        }
        val scripts = ASSET_SCRIPT_REGEX.findAll(home).map { it.value }.distinct().toList().takeLast(6)
        for (scriptUrl in scripts.asReversed()) {
            val js = runCatching { PlaylistLinkImporter.getOk(scriptUrl, "SoundCloud") }.getOrNull() ?: continue
            CLIENT_ID_REGEX.find(js)?.groupValues?.get(1)?.let {
                clientId = it
                return it
            }
        }
        throw PlaylistLinkException("SoundCloud changed its page, so we can't read links from it right now.")
    }
}
