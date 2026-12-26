package com.kuromusic.ui.skin

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Forward30
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Replay30
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.Density
import com.kuromusic.sharedui.resources.Res
import com.kuromusic.sharedui.resources.lyrics_not_available
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.floatOrNull
import kotlinx.serialization.json.intOrNull
import java.io.File
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

@Immutable
data class MochyLyricLine(
    val text: String,
    val isCurrent: Boolean,
    val isPast: Boolean,
)

@Immutable
data class MochyRuntimeState(
    val isPlaying: Boolean = false,
    val isLiked: Boolean = false,
    val shuffleEnabled: Boolean = false,
    val repeatMode: Int = 0, // 0 = off, 1 = all, 2 = one
    val isLossless: Boolean = false,
    val isLandscape: Boolean = false,
    val showLyrics: Boolean = false,
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val coverUrl: String? = null,
    val formatLabel: String = "OPUS",
    val bitrateLabel: String = "160",
    val codec: String = "OPUS",
    val kbps: String = "160",
    val bits: String = "24",
    val khz: String = "48",
    val nextSongTitle: String = "",
    val currentLyricLine: String = "",
    val coverColor: Color = Color(0xFF8B5CF6),
    val playedColor: Color = Color(0xFF6366F1),
    val remainingColor: Color = Color(0xFF334155),
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val volume: Float = 1f,
    val lyricsLines: List<MochyLyricLine> = emptyList(),
)

@Immutable
data class MochyCallbacks(
    val onPlayPause: () -> Unit = {},
    val onNext: () -> Unit = {},
    val onPrevious: () -> Unit = {},
    val onSeekTo: (Long) -> Unit = {},
    val onSeekRelative: (Long) -> Unit = {},
    val onToggleLike: () -> Unit = {},
    val onToggleShuffle: () -> Unit = {},
    val onToggleRepeat: () -> Unit = {},
    val onToggleLyrics: () -> Unit = {},
    val onOpenQueue: () -> Unit = {},
    val onStartRadio: () -> Unit = {},
    val onOpenMenu: () -> Unit = {},
    val onOpenThemeMenu: () -> Unit = onOpenMenu,
    val onOpenSleepTimer: () -> Unit = {},
    val onOpenOutput: () -> Unit = {},
    val onOpenCustomise: () -> Unit = {},
    val onVolumeChange: (Float) -> Unit = {},
    val onCollapse: () -> Unit = {},
    val onShare: () -> Unit = {},
    val onDownload: () -> Unit = {},
    val onOpenEqualizer: () -> Unit = {},
    val onAddToPlaylist: () -> Unit = {},
    val onOpenStreamInfo: () -> Unit = {},
    val onOpenArtist: () -> Unit = {},
)

@Immutable
data class MochyBarStyle(
    val heightDp: Float = 64f,
    val inactiveColor: Color? = null,
    val activeColor: Color? = null,
    val indicatorColor: Color? = null,
    val indicatorCornerDp: Float = 40f,
    val hideLabels: Boolean = false,
    val iconSizeDp: Float = 24f,
    val glassTint: Color? = null,
    val glassRim: Color? = null,
    val glassCornerDp: Float = 24f,
)

@Immutable
data class MochyMenuItem(
    val title: String,
    val action: String? = null,
    val sheet: String? = null,
    val link: String? = null,
)

@Immutable
data class MochyMenuStyle(
    val fill: Color? = null,
    val ink: Color? = null,
    val cornerDp: Float = 28f,
    val strokeDp: Float = 0f,
    val strokeColor: Color? = null,
    val itemHeightDp: Float = 44f,
    val gapDp: Float = 8f,
    val dim: Float = 0.12f,
)

@Immutable
data class MochyAppBackgroundLayer(
    val imagePath: String,
    val opacity: Float = 1f,
)

@Immutable
data class MochyAppBackground(
    val imagePath: String? = null,
    val layers: List<MochyAppBackgroundLayer> = emptyList(),
    val dim: Float = 0.35f,
    val opacity: Float = 1f,
    val screens: Set<String> = emptySet(),
)

@Immutable
data class MochyPage(
    val id: String,
    val replaces: Set<String> = emptySet(),
    val whenExpr: String? = null,
    val designWidth: Float = 392f,
    val backgroundImagePath: String? = null,
    val backgroundDim: Float = 0.45f,
    val layers: JsonArray = JsonArray(emptyList()),
    val blocks: JsonArray = JsonArray(emptyList()),
)

private data class MochyPlayerSelection(
    val obj: JsonObject,
    val id: String,
    val values: Map<String, String>,
)

@Immutable
data class MochySkinSpec(
    val id: String,
    val name: String,
    val installDir: String,
    val settings: Map<String, String>,
    val designWidth: Float,
    val playerPaddingDp: Float,
    val playerBackground: JsonArray,
    val playerHeader: JsonArray = JsonArray(emptyList()),
    val playerBlocks: JsonArray,
    val miniAlign: String,
    val miniBlocks: JsonArray,
    val barStyle: MochyBarStyle?,
    val fontFamily: FontFamily?,
    val homeBackgroundImagePath: String? = null,
    val homeBackgroundDim: Float = 0.45f,
    val homePageLayers: JsonArray = JsonArray(emptyList()),
    val homePageBlocks: JsonArray = JsonArray(emptyList()),
    val homeDesignWidth: Float = 392f,
    val playerMenu: List<MochyMenuItem> = emptyList(),
    val menuButtonSide: String = "hidden",
    val menuStyle: MochyMenuStyle? = null,
    val appBackground: MochyAppBackground? = null,
    val pages: List<MochyPage> = emptyList(),
) {
    val hasPlayerBlocks: Boolean get() = playerBlocks.isNotEmpty()
    val hasMiniBlocks: Boolean get() = miniBlocks.isNotEmpty()
    val hasHomeTakeover: Boolean get() = homePageBlocks.isNotEmpty()

    fun pageFor(route: String, state: MochyRuntimeState = MochyRuntimeState()): MochyPage? =
        pages.firstOrNull { page ->
            route in page.replaces && MochyExpr.evalWhen(page.whenExpr, settings, state)
        }

    fun hasPageTakeover(route: String): Boolean = pageFor(route) != null

    fun resolveFile(relativePath: String?): File? {
        if (relativePath.isNullOrBlank() || installDir.isBlank()) return null
        val clean = relativePath.trimStart('/', '\\')
        val file = File(installDir, clean)
        return if (file.exists() && file.isFile) file else null
    }

    fun readShader(relativePath: String?): String? {
        val f = resolveFile(relativePath) ?: return null
        return runCatching { f.readText() }.getOrNull()
    }

    companion object {
        private val json = Json {
            ignoreUnknownKeys = true
            isLenient = true
        }

        private fun selectPlayer(
            root: JsonObject,
            settings: Map<String, String>,
        ): MochyPlayerSelection? {
            val single = root["player"] as? JsonObject
            val list = (root["players"] as? JsonArray).orEmpty().mapNotNull { it as? JsonObject }
            val bases = buildList {
                if (single != null) add(single to "main")
                list.forEachIndexed { index, obj ->
                    add(obj to (obj.str("id") ?: if (index == 0) "main" else "player${index + 1}"))
                }
            }
            val candidates = bases.flatMap { (base, baseId) ->
                val rawVariants = when (val raw = base["variants"] ?: base["substyles"]) {
                    is JsonArray -> raw.toList()
                    is JsonObject -> listOf(raw)
                    else -> emptyList()
                }
                val variants = rawVariants.mapNotNull { it as? JsonObject }.mapNotNull { variant ->
                    val variantId = variant.str("id") ?: return@mapNotNull null
                    MochyPlayerSelection(
                        obj = mergePlayer(base, variant),
                        id = variantId,
                        values = variant.valuesMap(),
                    )
                }
                listOf(MochyPlayerSelection(base, baseId, emptyMap())) + variants
            }
            if (candidates.isEmpty()) return null
            candidates.firstOrNull { candidate ->
                candidate.values.isNotEmpty() &&
                    candidate.values.all { (key, value) -> settings[key] == value }
            }?.let { return it }
            val selectedValues = settings.values.mapNotNull { it.trim().takeIf(String::isNotEmpty) }.toSet()
            return candidates.firstOrNull { it.id in selectedValues } ?: candidates.first()
        }

        private fun mergePlayer(base: JsonObject, variant: JsonObject): JsonObject {
            val merged = LinkedHashMap<String, JsonElement>()
            merged.putAll(base - "variants" - "substyles")
            merged.putAll(variant - "id" - "name" - "values" - "variants" - "substyles")
            for (key in listOf("styles", "keyframes")) {
                val baseObj = base[key] as? JsonObject ?: continue
                val variantObj = variant[key] as? JsonObject ?: continue
                val nested = LinkedHashMap<String, JsonElement>()
                nested.putAll(baseObj)
                nested.putAll(variantObj)
                merged[key] = JsonObject(nested)
            }
            return JsonObject(merged)
        }

        private fun JsonObject.valuesMap(): Map<String, String> =
            (this["values"] as? JsonObject)?.entries?.mapNotNull { (key, value) ->
                (value as? JsonPrimitive)?.contentOrNull?.let { key to it }
            }?.toMap().orEmpty()

        private fun lookOverrides(root: JsonObject, settings: Map<String, String>): JsonObject {
            val out = LinkedHashMap<String, JsonElement>()
            (root["settings"] as? JsonArray).orEmpty().forEach { elem ->
                val setting = elem as? JsonObject ?: return@forEach
                val key = setting.str("key") ?: return@forEach
                val selected = settings[key] ?: return@forEach
                val option = (setting["options"] as? JsonArray).orEmpty()
                    .mapNotNull { it as? JsonObject }
                    .firstOrNull { it.str("value") == selected } ?: return@forEach
                val look = option["look"] as? JsonObject ?: return@forEach
                look.forEach { (lookKey, lookValue) ->
                    if (!out.containsKey(lookKey)) out[lookKey] = lookValue
                }
            }
            return JsonObject(out)
        }

        private fun parseAppBackground(
            root: JsonObject,
            look: JsonObject,
            installDir: String,
        ): MochyAppBackground? {
            val raw = look["appBackground"] ?: root["appBackground"] ?: return null
            val obj = raw as? JsonObject ?: return null
            val background = (obj["background"] as? JsonObject) ?: obj
            val image = resolveSkinFile(installDir, background.str("image"))
            val layers = (obj["layers"] as? JsonArray).orEmpty().mapNotNull { elem ->
                val layer = elem as? JsonObject ?: return@mapNotNull null
                val path = resolveSkinFile(installDir, layer.str("image")) ?: return@mapNotNull null
                MochyAppBackgroundLayer(
                    imagePath = path,
                    opacity = (layer.flt("opacity") ?: 1f).coerceIn(0f, 1f),
                )
            }
            val screens = (obj["screens"] as? JsonArray).orEmpty()
                .mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
                .filter { it.isNotBlank() }
                .toSet()
            return MochyAppBackground(
                imagePath = image,
                layers = layers,
                dim = (background.flt("dim") ?: 0.35f).coerceIn(0f, 1f),
                opacity = (background.flt("opacity") ?: 1f).coerceIn(0f, 1f),
                screens = screens,
            )
        }

        private fun resolveSkinFile(installDir: String, relativePath: String?): String? {
            if (installDir.isBlank() || relativePath.isNullOrBlank()) return null
            val file = File(installDir, relativePath.trimStart('/', '\\'))
            return if (file.exists() && file.isFile) file.absolutePath else null
        }

        private fun parsePage(obj: JsonObject, installDir: String, fallbackWidth: Float): MochyPage {
            val background = obj["background"] as? JsonObject
            val replaces = (obj["replaces"] as? JsonArray).orEmpty()
                .mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
                .map { it.lowercase() }
                .toSet()
            return MochyPage(
                id = obj.str("id") ?: "page",
                replaces = replaces,
                whenExpr = obj.str("when"),
                designWidth = obj.flt("designWidth") ?: fallbackWidth,
                backgroundImagePath = resolveSkinFile(installDir, background?.str("image")),
                backgroundDim = (background?.flt("dim") ?: 0.45f).coerceIn(0f, 1f),
                layers = (obj["layers"] as? JsonArray) ?: JsonArray(emptyList()),
                blocks = (obj["blocks"] as? JsonArray) ?: JsonArray(emptyList()),
            )
        }

        fun parse(
            manifestJson: String?,
            installDir: String,
            settings: Map<String, String>,
            fontFamily: FontFamily? = null,
        ): MochySkinSpec? {
            if (manifestJson.isNullOrBlank()) return null
            val root = runCatching { json.parseToJsonElement(manifestJson) as? JsonObject }.getOrNull()
                ?: return null
            val id = root.str("id") ?: "skin"
            val name = root.str("name") ?: id
            val selection = selectPlayer(root, settings)
            val effectiveSettings = settings + selection?.values.orEmpty()
            val playerObj = selection?.obj
            val designWidth = playerObj?.flt("designWidth") ?: 0f
            val padding = playerObj?.flt("padding") ?: 0f
            val bgElem = playerObj?.get("background")
            val bg = when (bgElem) {
                is JsonArray -> bgElem
                is JsonObject -> JsonArray(listOf(bgElem))
                else -> JsonArray(emptyList())
            }
            val blocks = (playerObj?.get("blocks") as? JsonArray) ?: JsonArray(emptyList())
            val header = (playerObj?.get("header") as? JsonArray) ?: JsonArray(emptyList())

            val miniObj = root["mini"] as? JsonObject
            val miniAlign = miniObj?.str("align") ?: "center"
            val miniBlocks = (miniObj?.get("blocks") as? JsonArray) ?: JsonArray(emptyList())

            val barObj = root["bar"] as? JsonObject
            val glassObj = root["glass"] as? JsonObject
            val glassFallback = glassObj?.get("fallback") as? JsonObject
            val glassUniforms = glassObj?.get("uniforms") as? JsonObject
            val barStyle = if (barObj != null || glassObj != null) {
                val indicatorObj = barObj?.get("indicator") as? JsonObject
                MochyBarStyle(
                    heightDp = barObj?.flt("height") ?: 64f,
                    inactiveColor = barObj?.str("color")?.let { MochyExpr.parseColorOrNull(it, effectiveSettings) },
                    activeColor = barObj?.str("active")?.let { MochyExpr.parseColorOrNull(it, effectiveSettings) },
                    indicatorColor = indicatorObj?.str("color")?.let { MochyExpr.parseColorOrNull(it, effectiveSettings) },
                    indicatorCornerDp = indicatorObj?.flt("corner") ?: 40f,
                    hideLabels = barObj?.str("labels") == "never",
                    iconSizeDp = barObj?.flt("iconSize") ?: 24f,
                    glassTint = glassFallback?.str("tint")?.let { MochyExpr.parseColorOrNull(it, effectiveSettings) },
                    glassRim = glassFallback?.str("rim")?.let { MochyExpr.parseColorOrNull(it, effectiveSettings) },
                    glassCornerDp = glassUniforms?.flt("miniCorner") ?: 24f,
                )
            } else {
                null
            }

            val allPages = (root["pages"] as? JsonArray).orEmpty()
                .mapNotNull { it as? JsonObject }
                .map { parsePage(it, installDir, designWidth) }
            val homePage = allPages.firstOrNull { pageObj ->
                "home" in pageObj.replaces &&
                    MochyExpr.evalWhen(pageObj.whenExpr, effectiveSettings, MochyRuntimeState())
            }
            val homeBgAbs = homePage?.backgroundImagePath
            val homeBgDim = homePage?.backgroundDim ?: 0.45f
            val homeLayers = homePage?.layers ?: JsonArray(emptyList())
            val homeBlocks = homePage?.blocks ?: JsonArray(emptyList())
            val homeDw = homePage?.designWidth ?: designWidth
            val menuItems = (playerObj?.get("menu") as? JsonArray)
                ?.mapNotNull { elem ->
                    val item = elem as? JsonObject ?: return@mapNotNull null
                    val title = item.str("title") ?: item.str("label") ?: return@mapNotNull null
                    MochyMenuItem(
                        title = title,
                        action = item.str("action"),
                        sheet = item.str("sheet"),
                        link = item.str("link"),
                    )
                }
                .orEmpty()
            val menuButtonSide = when (val mb = playerObj?.get("menuButton")) {
                is JsonPrimitive -> mb.contentOrNull?.lowercase()
                    ?.takeIf { it == "start" || it == "end" } ?: "hidden"
                is JsonObject -> mb.str("side")?.lowercase()
                    ?.takeIf { it == "start" || it == "end" } ?: "hidden"
                else -> if (menuItems.isEmpty()) "hidden" else "end"
            }
            val menuStyleObj = (playerObj?.get("menuStyle")
                ?: playerObj?.get("menuLook")
                ?: playerObj?.get("bubbleMenu")) as? JsonObject
            val menuStyle = menuStyleObj?.let { style ->
                val fillRaw = when (val fill = style["fill"]) {
                    is JsonArray -> (fill.firstOrNull() as? JsonPrimitive)?.contentOrNull
                    is JsonPrimitive -> fill.contentOrNull
                    else -> null
                }
                MochyMenuStyle(
                    fill = fillRaw?.let { MochyExpr.parseColorOrNull(it, effectiveSettings) },
                    ink = (style.str("ink") ?: style.str("labelColor"))
                        ?.let { MochyExpr.parseColorOrNull(it, effectiveSettings) },
                    cornerDp = (style.flt("corner") ?: 28f).coerceIn(0f, 80f),
                    strokeDp = (style.flt("stroke") ?: 0f).coerceIn(0f, 12f),
                    strokeColor = style.str("strokeColor")
                        ?.let { MochyExpr.parseColorOrNull(it, effectiveSettings) },
                    itemHeightDp = (style.flt("size") ?: 44f).coerceIn(28f, 64f),
                    gapDp = (style.flt("gap") ?: 8f).coerceIn(0f, 24f),
                    dim = (style.flt("dim") ?: 0.12f).coerceIn(0f, 0.8f),
                )
            }

            val look = lookOverrides(root, effectiveSettings)
            val appBackground = parseAppBackground(root, look, installDir)

            return MochySkinSpec(
                id = id,
                name = name,
                installDir = installDir,
                settings = effectiveSettings,
                designWidth = designWidth.coerceAtLeast(0f),
                playerPaddingDp = padding,
                playerBackground = bg,
                playerHeader = header,
                playerBlocks = blocks,
                miniAlign = miniAlign,
                miniBlocks = miniBlocks,
                barStyle = barStyle,
                fontFamily = fontFamily,
                homeBackgroundImagePath = homeBgAbs,
                homeBackgroundDim = homeBgDim,
                homePageLayers = homeLayers,
                homePageBlocks = homeBlocks,
                homeDesignWidth = homeDw,
                playerMenu = menuItems,
                menuButtonSide = menuButtonSide,
                menuStyle = menuStyle,
                appBackground = appBackground,
                pages = allPages,
            )
        }
    }
}

object MochyExpr {
    fun evalWhen(
        expr: String?,
        settings: Map<String, String>,
        state: MochyRuntimeState,
    ): Boolean {
        if (expr.isNullOrBlank()) return true
        val trimmed = expr.trim()
        if (trimmed.contains("||")) {
            return trimmed.split("||").any { evalWhen(it, settings, state) }
        }
        if (trimmed.contains("&&")) {
            return trimmed.split("&&").all { evalWhen(it, settings, state) }
        }
        if (trimmed.startsWith("!")) {
            return !evalWhen(trimmed.substring(1), settings, state)
        }
        if (trimmed.startsWith("@")) {
            return when (trimmed) {
                "@playing" -> state.isPlaying
                "@paused" -> !state.isPlaying
                "@liked" -> state.isLiked
                "@shuffle" -> state.shuffleEnabled
                "@repeat" -> state.repeatMode != 0
                "@repeatOne" -> state.repeatMode == 2
                "@lyrics" -> state.showLyrics
                "@lossless" -> state.isLossless
                "@landscape" -> state.isLandscape
                else -> false
            }
        }
        if (trimmed.contains("!=")) {
            val idx = trimmed.indexOf("!=")
            val k = trimmed.substring(0, idx).trim()
            val v = trimmed.substring(idx + 2).trim()
            return (settings[k] ?: "") != v
        }
        if (trimmed.contains("=")) {
            val idx = trimmed.indexOf('=')
            val k = trimmed.substring(0, idx).trim()
            val v = trimmed.substring(idx + 1).trim()
            return (settings[k] ?: "") == v
        }
        val valStr = settings[trimmed] ?: return false
        return valStr.equals("true", ignoreCase = true) || valStr == "1" || valStr.equals("yes", ignoreCase = true)
    }

    fun resolveTokens(
        raw: String,
        settings: Map<String, String>,
        state: MochyRuntimeState,
    ): String {
        var out = raw
        if (out.startsWith("$")) {
            val body = out.substring(1)
            val pipe = body.indexOf('|')
            val key = if (pipe >= 0) body.substring(0, pipe) else body
            val fallback = if (pipe >= 0) body.substring(pipe + 1) else ""
            out = settings[key]?.takeIf { it.isNotBlank() } ?: fallback
        }
        if (out.contains("{")) {
            out = out
                .replace("{title}", state.title)
                .replace("{artist}", state.artist)
                .replace("{album}", state.album)
                .replace("{cover}", state.coverUrl.orEmpty())
                .replace("{format}", state.formatLabel)
                .replace("{bitrate}", state.bitrateLabel)
                .replace("{codec}", state.codec)
                .replace("{kbps}", state.kbps)
                .replace("{bits}", state.bits)
                .replace("{khz}", state.khz)
                .replace("{next}", state.nextSongTitle.ifBlank { "—" })
                .replace("{line}", state.currentLyricLine)
                .replace("{position}", formatMs(state.positionMs))
                .replace("{duration}", formatMs(state.durationMs))
                .replace("{remaining}", "-" + formatMs((state.durationMs - state.positionMs).coerceAtLeast(0L)))
        }
        return out
    }

    fun parseColorOrNull(
        raw: String?,
        settings: Map<String, String>,
        state: MochyRuntimeState? = null,
    ): Color? {
        if (raw.isNullOrBlank()) return null
        val resolved = if (raw.startsWith("$")) {
            val body = raw.substring(1)
            val pipe = body.indexOf('|')
            val key = if (pipe >= 0) body.substring(0, pipe) else body
            val fallback = if (pipe >= 0) body.substring(pipe + 1) else ""
            settings[key]?.takeIf { it.isNotBlank() } ?: fallback
        } else {
            raw
        }.trim()
        when (resolved.lowercase()) {
            "cover", "accent" -> return state?.coverColor ?: Color(0xFF8B5CF6)
            "played" -> return state?.playedColor ?: Color(0xFF6366F1)
            "remaining" -> return state?.remainingColor ?: Color(0xFF334155)
            "ground" -> return Color(0xFF06060C)
        }
        if (!resolved.startsWith("#")) return null
        val hex = resolved.removePrefix("#")
        return runCatching {
            val argb = when (hex.length) {
                6 -> 0xFF000000L or hex.toLong(16)
                8 -> hex.toLong(16)
                else -> return null
            }
            Color(argb.toInt())
        }.getOrNull()
    }

    fun parseColor(
        raw: String?,
        settings: Map<String, String>,
        fallback: Color,
    ): Color = parseColorOrNull(raw, settings) ?: fallback

    fun formatMs(ms: Long): String {
        val totalSec = (ms / 1000L).coerceAtLeast(0L)
        val m = totalSec / 60L
        val s = totalSec % 60L
        return "$m:${s.toString().padStart(2, '0')}"
    }
}

@Composable
fun MochyPlayerView(
    spec: MochySkinSpec,
    state: MochyRuntimeState,
    callbacks: MochyCallbacks,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val factor = if (spec.designWidth > 0f) {
            (min(maxWidth.value, maxHeight.value) / spec.designWidth).coerceIn(0.6f, 1.8f)
        } else {
            1f
        }
        val baseDensity = LocalDensity.current
        CompositionLocalProvider(
            LocalDensity provides Density(baseDensity.density * factor, baseDensity.fontScale),
        ) {
            val scale = 1f
            var themeMenuOpen by remember { mutableStateOf(false) }
            val themeCallbacks = remember(callbacks) {
                callbacks.copy(onOpenThemeMenu = { themeMenuOpen = true })
            }
            val statusInsets = com.kuromusic.ui.theme.stableStatusBarInsets()
            val navInsets = WindowInsets.navigationBars
            val statusTopDp = with(baseDensity) { statusInsets.getTop(this).toDp().value }
            val navBottomDp = with(baseDensity) { navInsets.getBottom(this).toDp().value }
            val topPadDp = ((statusTopDp + 64f) / factor).dp
            val bottomPadDp = ((navBottomDp + 24f) / factor).dp
            val headerTopPadDp = ((statusTopDp + 20f) / factor).dp
            // Background stack
            Box(modifier = Modifier.fillMaxSize().background(Color.Black).clipToBounds()) {
                spec.playerBackground.forEach { elem ->
                    val obj = elem as? JsonObject ?: return@forEach
                    if (MochyExpr.evalWhen(obj.str("when"), spec.settings, state)) {
                        MochyBackgroundBlock(obj, spec, state, scale)
                    }
                }
            }
            // Optional player.header overlay (e.g. Stash Orbit top bar)
            if (spec.playerHeader.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = headerTopPadDp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    spec.playerHeader.forEach { elem ->
                        val obj = elem as? JsonObject ?: return@forEach
                        if (MochyExpr.evalWhen(obj.str("when"), spec.settings, state)) {
                            MochyBlockInRow(obj, spec, state, themeCallbacks, scale)
                        }
                    }
                }
            }
            // Foreground player blocks (Mochy ModulePlayerStyle: TopRoom=64dp + insets.top, bottom=24dp + insets.bottom, Arrangement.Top)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = spec.playerPaddingDp.dp,
                        end = spec.playerPaddingDp.dp,
                        top = topPadDp,
                        bottom = bottomPadDp,
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                spec.playerBlocks.forEach { elem ->
                    val obj = elem as? JsonObject ?: return@forEach
                    if (MochyExpr.evalWhen(obj.str("when"), spec.settings, state)) {
                        val fillSingleStack = spec.playerBlocks.size == 1 &&
                            obj.str("type") == "stack" &&
                            obj.flt("height") == null
                        if (fillSingleStack) {
                            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                MochyBlock(obj, spec, state, themeCallbacks, scale, Modifier.fillMaxSize())
                            }
                        } else {
                            MochyBlockInColumn(obj, spec, state, themeCallbacks, scale)
                        }
                    }
                }
            }
            if (spec.playerMenu.isNotEmpty()) {
                val style = spec.menuStyle ?: MochyMenuStyle()
                val uriHandler = LocalUriHandler.current
                if (spec.menuButtonSide != "hidden") {
                    val atStart = spec.menuButtonSide == "start"
                    Box(
                        modifier = Modifier
                            .align(if (atStart) Alignment.TopStart else Alignment.TopEnd)
                            .padding(
                                start = if (atStart) 14.dp else 0.dp,
                                end = if (atStart) 0.dp else 14.dp,
                                top = headerTopPadDp,
                            )
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable { themeMenuOpen = !themeMenuOpen },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = null,
                            tint = style.ink ?: Color.White,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
                if (themeMenuOpen) {
                    MochyThemeMenuPopup(
                        style = style,
                        atStart = spec.menuButtonSide == "start",
                        topPadding = headerTopPadDp,
                        items = spec.playerMenu,
                        onDismiss = { themeMenuOpen = false },
                        onItem = { item ->
                            themeMenuOpen = false
                            val link = item.link
                            val action = item.action
                            val sheet = item.sheet
                            when {
                                link != null -> {
                                    val url = MochyExpr.resolveTokens(link, spec.settings, state)
                                        .replace(" ", "%20")
                                    runCatching { uriHandler.openUri(url) }
                                }
                                action != null -> dispatchMochyAction(action, themeCallbacks)
                                sheet != null -> when (sheet.lowercase()) {
                                    "sleeptimer" -> themeCallbacks.onOpenSleepTimer()
                                    "output" -> themeCallbacks.onOpenOutput()
                                    else -> themeCallbacks.onOpenMenu()
                                }
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun MochyThemeMenuPopup(
    style: MochyMenuStyle,
    atStart: Boolean,
    topPadding: Dp,
    items: List<MochyMenuItem>,
    onDismiss: () -> Unit,
    onItem: (MochyMenuItem) -> Unit,
) {
    val fill = style.fill ?: Color(0xE61C1C22)
    val ink = style.ink ?: Color.White
    val strokeColor = style.strokeColor
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = style.dim))
            .clickable { onDismiss() },
    ) {
        Column(
            modifier = Modifier
                .align(if (atStart) Alignment.TopStart else Alignment.TopEnd)
                .padding(
                    start = if (atStart) 14.dp else 0.dp,
                    end = if (atStart) 0.dp else 14.dp,
                    top = topPadding + 48.dp,
                )
                .width(260.dp)
                .clip(RoundedCornerShape(style.cornerDp.dp))
                .background(fill)
                .then(
                    if (style.strokeDp > 0f && strokeColor != null) {
                        Modifier.border(
                            style.strokeDp.dp,
                            strokeColor,
                            RoundedCornerShape(style.cornerDp.dp),
                        )
                    } else {
                        Modifier
                    },
                )
                .padding(vertical = 8.dp)
                .clickable(enabled = false) {},
            verticalArrangement = Arrangement.spacedBy(style.gapDp.dp),
        ) {
            items.forEach { item ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(style.itemHeightDp.dp)
                        .clickable { onItem(item) }
                        .padding(horizontal = 18.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = item.title,
                        color = ink,
                        fontSize = 15.sp,
                    )
                }
            }
        }
    }
}

@Composable
fun MochyMiniPlayerView(
    spec: MochySkinSpec,
    state: MochyRuntimeState,
    callbacks: MochyCallbacks,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier) {
        val factor = if (spec.designWidth > 0f) {
            (maxWidth.value / spec.designWidth).coerceIn(0.75f, 1.15f)
        } else {
            1f
        }
        val baseDensity = LocalDensity.current
        CompositionLocalProvider(
            LocalDensity provides Density(baseDensity.density * factor, baseDensity.fontScale),
        ) {
            val scale = 1f
            val vAlign = when (spec.miniAlign.lowercase()) {
                "top", "start" -> Alignment.CenterVertically
                else -> Alignment.CenterVertically
            }
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = vAlign,
            ) {
                spec.miniBlocks.forEach { elem ->
                    val obj = elem as? JsonObject ?: return@forEach
                    if (MochyExpr.evalWhen(obj.str("when"), spec.settings, state)) {
                        MochyBlockInRow(obj, spec, state, callbacks, scale)
                    }
                }
            }
        }
    }
}

@Composable
private fun MochyBackgroundBlock(
    obj: JsonObject,
    spec: MochySkinSpec,
    state: MochyRuntimeState,
    scale: Float,
) {
    when (obj.str("type")) {
        "color" -> {
            val c = MochyExpr.parseColor(obj.str("color"), spec.settings, Color.Transparent)
            Box(Modifier.fillMaxSize().background(c))
        }

        "gradient" -> {
            val colors = (obj["colors"] as? JsonArray)
                ?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
                ?.map { MochyExpr.parseColor(it, spec.settings, Color.Transparent) }
                ?: emptyList()
            if (colors.size >= 2) {
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(colors)))
            }
        }

        "coverBlur", "ambient" -> {
            val blurDp = (obj.flt("blur") ?: 32f).coerceAtLeast(0f)
            val dim = (obj.flt("dim") ?: 0.35f).coerceIn(0f, 1f)
            Box(Modifier.fillMaxSize()) {
                if (!state.coverUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = state.coverUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (blurDp > 0f) {
                                    Modifier.blur(blurDp.dp, edgeTreatment = androidx.compose.ui.draw.BlurredEdgeTreatment.Unbounded)
                                } else {
                                    Modifier
                                },
                            ),
                    )
                }
                if (dim > 0f) {
                    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = dim)))
                }
            }
        }

        "liveCover" -> {
            val fallback = obj["fallback"] as? JsonObject
            if (fallback != null) {
                MochyBackgroundBlock(fallback, spec, state, scale)
            } else if (!state.coverUrl.isNullOrBlank()) {
                AsyncImage(
                    model = state.coverUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        "image" -> {
            val imgPath = MochyExpr.resolveTokens(obj.str("image").orEmpty(), spec.settings, state)
            val file = spec.resolveFile(imgPath)
            val model: Any? = file ?: imgPath.takeIf { it.startsWith("http") }
            val alpha = obj.flt("opacity") ?: obj.flt("alpha") ?: 1f
            val blurDp = obj.flt("blur") ?: 0f
            val dim = obj.flt("dim") ?: 0f
            if (model != null) {
                Box(Modifier.fillMaxSize()) {
                    AsyncImage(
                        model = model,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(alpha)
                            .then(if (blurDp > 0f) Modifier.blur(blurDp.dp) else Modifier),
                    )
                    if (dim > 0f) {
                        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = dim)))
                    }
                }
            }
        }

        "shader" -> {
            val shaderRel = obj.str("shader")
            val code = remember(shaderRel, spec.installDir) { spec.readShader(shaderRel) }
            val uniforms = remember(obj) {
                val u = obj["uniforms"] as? JsonObject ?: return@remember emptyMap()
                u.mapNotNull { (k, v) ->
                    val fl = (v as? JsonPrimitive)?.floatOrNull ?: return@mapNotNull null
                    k to fl
                }.toMap()
            }
            val prog = if (state.durationMs > 0L) (state.positionMs.toFloat() / state.durationMs.toFloat()).coerceIn(0f, 1f) else 0f
            val fallbackObj = obj["fallback"] as? JsonObject
            MochyShaderBox(
                shaderCode = code,
                uniforms = uniforms,
                progress = prog,
                isPlaying = state.isPlaying,
                coverColorArgb = state.coverColor.toArgb(),
                playedColorArgb = state.playedColor.toArgb(),
                remainingColorArgb = state.remainingColor.toArgb(),
                accentColorArgb = (MochyExpr.parseColorOrNull("\$Accent|#FF5A1F", spec.settings, state) ?: state.coverColor).toArgb(),
                modifier = Modifier.fillMaxSize(),
                fallback = {
                    if (fallbackObj != null) {
                        MochyBackgroundBlock(fallbackObj, spec, state, scale)
                    }
                },
            )
        }

        "drift", "pulse", "float", "zoom", "fade" -> {
            val blocks = obj["blocks"] as? JsonArray
            blocks?.forEach { elem ->
                val child = elem as? JsonObject ?: return@forEach
                if (MochyExpr.evalWhen(child.str("when"), spec.settings, state)) {
                    MochyBackgroundBlock(child, spec, state, scale)
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.MochyBlockInColumn(
    obj: JsonObject,
    spec: MochySkinSpec,
    state: MochyRuntimeState,
    callbacks: MochyCallbacks,
    scale: Float,
) {
    if (obj.str("type") == "space") {
        val rawSize = obj.flt("size")
        val grow = obj.bool("grow") == true || (rawSize == null && obj.bool("grow") != false)
        val sizeDp = (rawSize ?: 0f) * scale
        if (grow) {
            Spacer(Modifier.weight(1f))
        } else if (sizeDp > 0f) {
            Spacer(Modifier.height(sizeDp.dp))
        }
        return
    }
    MochyBlock(obj, spec, state, callbacks, scale, Modifier)
}

@Composable
private fun RowScope.MochyBlockInRow(
    obj: JsonObject,
    spec: MochySkinSpec,
    state: MochyRuntimeState,
    callbacks: MochyCallbacks,
    scale: Float,
) {
    if (obj.str("type") == "space") {
        val rawSize = obj.flt("size")
        val grow = obj.bool("grow") == true || (rawSize == null && obj.bool("grow") != false)
        val sizeDp = (rawSize ?: 0f) * scale
        if (grow) {
            Spacer(Modifier.weight(1f))
        } else if (sizeDp > 0f) {
            Spacer(Modifier.width(sizeDp.dp))
        }
        return
    }
    val w = obj.flt("width")
    val mod = if (w == null && (obj.str("type") == "stack" || obj.str("type") == "column")) {
        Modifier.weight(1f).fillMaxHeight()
    } else {
        Modifier
    }
    MochyBlock(obj, spec, state, callbacks, scale, mod)
}

@Composable
private fun BoxScope.MochyBlockInBox(
    obj: JsonObject,
    spec: MochySkinSpec,
    state: MochyRuntimeState,
    callbacks: MochyCallbacks,
    scale: Float,
    defaultAlignment: Alignment,
) {
    MochyBlock(obj, spec, state, callbacks, scale, Modifier.align(defaultAlignment))
}

@Composable
private fun MochyBlock(
    obj: JsonObject,
    spec: MochySkinSpec,
    state: MochyRuntimeState,
    callbacks: MochyCallbacks,
    scale: Float,
    baseModifier: Modifier,
) {
    val type = obj.str("type") ?: return
    val xDp = ((obj.flt("x") ?: 0f).coerceIn(-400f, 400f)) * scale
    val yDp = ((obj.flt("y") ?: 0f).coerceIn(-400f, 400f)) * scale
    val sizeIsFontSize = type in setOf("title", "artist", "album", "text", "heading", "time", "lyrics")
    val isCover = type == "cover" || type == "liveCover"
    val rawSize = if (sizeIsFontSize || isCover) null else obj.flt("size")
    val widthDp = (obj.flt("width") ?: rawSize)?.let { (it * scale).coerceAtLeast(0f) }
    val heightDp = (obj.flt("height") ?: rawSize)?.let { (it * scale).coerceAtLeast(0f) }
    val alpha = (obj.flt("opacity") ?: obj.flt("alpha") ?: 1f).coerceIn(0f, 1f)
    val rotateDeg = obj.flt("rotate") ?: 0f
    val scaleFactor = obj.flt("scale") ?: 1f
    val blurDp = if (type != "blur" && type != "lyrics") (obj.flt("blur") ?: 0f).coerceAtLeast(0f) else 0f

    var mod = baseModifier
    if (!isCover) {
        if (widthDp != null && heightDp != null) {
            mod = mod.size(widthDp.dp, heightDp.dp)
        } else if (widthDp != null) {
            mod = mod.width(widthDp.dp)
        } else if (heightDp != null) {
            mod = mod.height(heightDp.dp)
        }
    }
    if (xDp != 0f || yDp != 0f || alpha < 1f || rotateDeg != 0f || scaleFactor != 1f) {
        mod = mod.graphicsLayer {
            if (xDp != 0f) translationX = xDp.dp.toPx()
            if (yDp != 0f) translationY = yDp.dp.toPx()
            this.alpha = alpha
            if (rotateDeg != 0f) rotationZ = rotateDeg
            if (scaleFactor != 1f) {
                scaleX = scaleFactor
                scaleY = scaleFactor
            }
        }
    }
    if (blurDp > 0.5f) {
        mod = mod.mochyBlurEffect(blurDp * scale)
    }

    val actionName = obj.str("action")
    if (!actionName.isNullOrBlank()) {
        mod = mod.clickable { dispatchMochyAction(actionName, callbacks) }
    }

    when (type) {
        "stack" -> {
            val alignStr = obj.str("align") ?: "center"
            val contentAlign = parseBoxAlignment(alignStr)
            val blocks = (obj["blocks"] as? JsonArray) ?: JsonArray(emptyList())
            val finalMod = if (widthDp == null) mod.fillMaxWidth() else mod
            Box(modifier = finalMod, contentAlignment = contentAlign) {
                blocks.forEach { elem ->
                    val child = elem as? JsonObject ?: return@forEach
                    if (MochyExpr.evalWhen(child.str("when"), spec.settings, state)) {
                        MochyBlockInBox(child, spec, state, callbacks, scale, contentAlign)
                    }
                }
            }
        }

        "column" -> {
            val gapDp = ((obj.flt("gap") ?: 0f) * scale).dp
            val hAlign = when (obj.str("align")?.lowercase()) {
                "start", "left" -> Alignment.Start
                "end", "right" -> Alignment.End
                else -> Alignment.CenterHorizontally
            }
            val blocks = (obj["blocks"] as? JsonArray) ?: JsonArray(emptyList())
            Column(
                modifier = mod,
                verticalArrangement = Arrangement.spacedBy(gapDp),
                horizontalAlignment = hAlign,
            ) {
                blocks.forEach { elem ->
                    val child = elem as? JsonObject ?: return@forEach
                    if (MochyExpr.evalWhen(child.str("when"), spec.settings, state)) {
                        MochyBlockInColumn(child, spec, state, callbacks, scale)
                    }
                }
            }
        }

        "row" -> {
            val gapDp = ((obj.flt("gap") ?: 0f) * scale).dp
            val blocks = (obj["blocks"] as? JsonArray) ?: JsonArray(emptyList())
            Row(
                modifier = mod,
                horizontalArrangement = Arrangement.spacedBy(gapDp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                blocks.forEach { elem ->
                    val child = elem as? JsonObject ?: return@forEach
                    if (MochyExpr.evalWhen(child.str("when"), spec.settings, state)) {
                        MochyBlockInRow(child, spec, state, callbacks, scale)
                    }
                }
            }
        }

        "box", "card" -> {
            val cornerDp = ((obj.flt("corner") ?: 22f).coerceAtLeast(0f) * scale).dp
            val shape: Shape = if (cornerDp >= 90.dp) CircleShape else RoundedCornerShape(cornerDp)
            val fill = MochyExpr.parseColorOrNull(obj.str("fill") ?: obj.str("color"), spec.settings, state)
            val gradColors = (obj["colors"] as? JsonArray)
                ?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
                ?.mapNotNull { MochyExpr.parseColorOrNull(it, spec.settings, state) }
            val strokeDp = ((obj.flt("stroke") ?: 0f).coerceAtLeast(0f) * scale).dp
            val strokeColor = MochyExpr.parseColorOrNull(obj.str("strokeColor"), spec.settings, state) ?: Color.White.copy(alpha = 0.18f)
            val padDp = ((obj.flt("padding") ?: 16f).coerceAtLeast(0f) * scale).dp
            val gapDp = ((obj.flt("gap") ?: 8f).coerceAtLeast(0f) * scale).dp
            val blocks = (obj["blocks"] as? JsonArray) ?: JsonArray(emptyList())
            val isRowDir = obj.str("direction").equals("row", ignoreCase = true)

            var boxMod = mod
                .then(if (widthDp == null) Modifier.fillMaxWidth() else Modifier)
                .clip(shape)
            if (gradColors != null && gradColors.size >= 2) {
                boxMod = boxMod.background(Brush.verticalGradient(gradColors), shape)
            } else if (fill != null && fill.alpha > 0f) {
                boxMod = boxMod.background(fill, shape)
            }
            if (strokeDp > 0.dp && strokeColor.alpha > 0f) {
                boxMod = boxMod.border(strokeDp, strokeColor, shape)
            }
            if (padDp > 0.dp) {
                boxMod = boxMod.padding(padDp)
            }
            if (isRowDir) {
                Row(
                    modifier = boxMod,
                    horizontalArrangement = Arrangement.spacedBy(gapDp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    blocks.forEach { elem ->
                        val child = elem as? JsonObject ?: return@forEach
                        if (MochyExpr.evalWhen(child.str("when"), spec.settings, state)) {
                            MochyBlockInRow(child, spec, state, callbacks, scale)
                        }
                    }
                }
            } else {
                val centerSingle = padDp == 0.dp && blocks.size == 1 && heightDp != null
                Column(
                    modifier = boxMod,
                    verticalArrangement = if (centerSingle) Arrangement.Center else Arrangement.spacedBy(gapDp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    blocks.forEach { elem ->
                        val child = elem as? JsonObject ?: return@forEach
                        if (MochyExpr.evalWhen(child.str("when"), spec.settings, state)) {
                            MochyBlockInColumn(child, spec, state, callbacks, scale)
                        }
                    }
                }
            }
        }

        "shape", "pill" -> {
            val shapeName = (obj.str("shape") ?: if (type == "pill") "pill" else "rect").lowercase()
            val cornerDp = ((obj.flt("corner") ?: 0f).coerceAtLeast(0f) * scale).dp
            val shape: Shape = when (shapeName) {
                "circle" -> CircleShape
                "pill", "line" -> RoundedCornerShape(percent = 50)
                else -> if (cornerDp > 0.dp) RoundedCornerShape(cornerDp) else RectangleShape
            }
            val color = MochyExpr.parseColorOrNull(obj.str("color") ?: obj.str("fill"), spec.settings, state) ?: Color.Transparent
            val strokeDp = ((obj.flt("stroke") ?: 0f).coerceAtLeast(0f) * scale).dp
            var sMod = mod
            if (shapeName != "circle") {
                if (widthDp == null) sMod = sMod.fillMaxWidth()
                if (heightDp == null) sMod = sMod.height((2f * scale).dp)
            } else if (widthDp == null && heightDp == null) {
                sMod = sMod.size((24f * scale).dp)
            }
            sMod = sMod.clip(shape)
            if (strokeDp > 0.dp) {
                sMod = sMod.border(strokeDp, color, shape)
            } else if (color.alpha > 0f) {
                sMod = sMod.background(color, shape)
            }
            Box(modifier = sMod)
        }

        "blur" -> {
            val tint = MochyExpr.parseColor(obj.str("tint"), spec.settings, Color.Transparent)
            if (tint.alpha > 0f) {
                Box(
                    modifier = mod.background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, tint.copy(alpha = tint.alpha * 0.6f), tint),
                        ),
                    ),
                )
            }
        }

        "cover", "liveCover" -> {
            val shapeName = (obj.str("shape") ?: "rounded").lowercase()
            val cornerDp = ((obj.flt("corner") ?: 18f).coerceAtLeast(0f) * scale).dp
            val shape: Shape = when (shapeName) {
                "circle" -> CircleShape
                "square" -> RectangleShape
                else -> RoundedCornerShape(cornerDp)
            }
            val w = obj.flt("width")?.let { (it * scale).coerceAtLeast(16f) }
            val h = obj.flt("height")?.let { (it * scale).coerceAtLeast(16f) }
            val coverFrac = (obj.flt("size") ?: 0.8f).coerceIn(0.1f, 1f)
            val aspect = run {
                val raw = obj.str("aspect")
                val ratio = if (raw != null && (raw.contains(':') || raw.contains('/'))) {
                    val sides = raw.split(':', '/')
                    val aw = sides.getOrNull(0)?.trim()?.toFloatOrNull()
                    val ah = sides.getOrNull(1)?.trim()?.toFloatOrNull()
                    if (aw != null && ah != null && ah > 0f) aw / ah else null
                } else {
                    raw?.toFloatOrNull()
                }
                (ratio ?: 1f).coerceIn(0.1f, 10f)
            }
            val sizeMod = when {
                w != null && h != null -> mod.size(w.dp, h.dp)
                w != null -> mod.width(w.dp).aspectRatio(aspect)
                h != null -> mod.height(h.dp).aspectRatio(aspect, matchHeightConstraintsFirst = true)
                else -> mod.fillMaxWidth(coverFrac).aspectRatio(aspect)
            }
            val spin = obj.bool("spin") == true
            val spinSpeedSec = (obj.flt("spinSpeed") ?: 18f).coerceAtLeast(2f)
            val spinAngle = if (spin && state.isPlaying) {
                val transition = rememberInfiniteTransition(label = "mochy_cover_spin")
                val angle by transition.animateFloat(
                    initialValue = 0f,
                    targetValue = 360f,
                    animationSpec = infiniteRepeatable(
                        animation = tween((spinSpeedSec * 1000f).toInt(), easing = LinearEasing),
                        repeatMode = RepeatMode.Restart,
                    ),
                    label = "mochy_cover_angle",
                )
                angle
            } else {
                0f
            }
            val coverFit = when (obj.str("fit")?.lowercase()) {
                "fit", "contain", "inside" -> ContentScale.Fit
                "fill" -> ContentScale.FillBounds
                else -> ContentScale.Crop
            }
            val finalMod = sizeMod
                .then(if (spinAngle != 0f) Modifier.rotate(spinAngle) else Modifier)
                .then(if (obj.bool("shadow") == true) Modifier.shadow(18.dp, shape) else Modifier)
                .clip(shape)
            if (!state.coverUrl.isNullOrBlank()) {
                AsyncImage(
                    model = state.coverUrl,
                    contentDescription = state.title,
                    contentScale = coverFit,
                    modifier = finalMod,
                )
            } else {
                Box(
                    modifier = finalMod.background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Album,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        "image" -> {
            val rawImg = MochyExpr.resolveTokens(obj.str("image").orEmpty(), spec.settings, state)
            val fallbackRel = obj.str("fallback")
            val file = spec.resolveFile(rawImg)
            val fallbackFile = spec.resolveFile(fallbackRel)
            val model: Any? = file ?: rawImg.takeIf { it.startsWith("http") } ?: fallbackFile
            val cornerDp = ((obj.flt("corner") ?: 0f).coerceAtLeast(0f) * scale).dp
            val fit = when (obj.str("fit")?.lowercase()) {
                "contain", "inside", "fit" -> ContentScale.Fit
                "fill" -> ContentScale.FillBounds
                else -> ContentScale.Crop
            }
            val tintColor = MochyExpr.parseColorOrNull(obj.str("tint"), spec.settings)
            if (model != null) {
                AsyncImage(
                    model = model,
                    contentDescription = null,
                    contentScale = fit,
                    colorFilter = tintColor?.let { ColorFilter.tint(it) },
                    modifier = mod.then(if (cornerDp > 0.dp) Modifier.clip(RoundedCornerShape(cornerDp)) else Modifier),
                )
            }
        }

        "path" -> {
            val d = obj.str("d").orEmpty()
            val strokeDp = (obj.flt("stroke") ?: 0f).coerceAtLeast(0f)
            val strokeColor = MochyExpr.parseColorOrNull(obj.str("strokeColor"), spec.settings, state)
            val rawFill = obj.str("fill")
            val fillColor = when {
                rawFill.equals("none", ignoreCase = true) -> null
                rawFill != null -> MochyExpr.parseColorOrNull(rawFill, spec.settings, state)
                strokeDp > 0f -> null
                else -> Color.White
            }
            val viewBox = obj.str("viewBox")?.trim()?.split(' ', ',')?.mapNotNull { it.trim().toFloatOrNull() }
            val vbW = viewBox?.getOrNull((viewBox.size - 2).coerceAtLeast(0))?.takeIf { it > 0f } ?: 24f
            val vbH = viewBox?.lastOrNull()?.takeIf { it > 0f && viewBox.size >= 2 } ?: vbW
            val parsedPath: Path? = remember(d) {
                if (d.isBlank()) null else runCatching { PathParser().parsePathString(d).toPath() }.getOrNull()
            }
            if (parsedPath != null) {
                val pMod = if (widthDp == null && heightDp != null) {
                    mod.width((heightDp * (vbW / vbH)).dp)
                } else if (widthDp == null && heightDp == null) {
                    mod.size((24f * scale).dp)
                } else {
                    mod
                }
                Canvas(modifier = pMod) {
                    val sx = size.width / vbW
                    val sy = size.height / vbH
                    scale(scaleX = sx, scaleY = sy, pivot = Offset.Zero) {
                        fillColor?.let { drawPath(path = parsedPath, color = it) }
                        if (strokeColor != null && strokeDp > 0f) {
                            val sw = strokeDp.dp.toPx() / min(sx, sy).coerceAtLeast(0.001f)
                            drawPath(
                                path = parsedPath,
                                color = strokeColor,
                                style = Stroke(
                                    width = sw,
                                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                                    join = androidx.compose.ui.graphics.StrokeJoin.Round,
                                ),
                            )
                        }
                    }
                }
            }
        }

        "title", "artist", "album", "text", "heading" -> {
            val rawText = when (type) {
                "title" -> state.title
                "artist" -> state.artist
                "album" -> state.album
                else -> obj.str("text") ?: obj.str("label") ?: ""
            }
            val resolved = MochyExpr.resolveTokens(rawText, spec.settings, state)
            val sizeSp = ((obj.flt("size") ?: if (type == "title") 20f else 14f) * scale).sp
            val weight = parseFontWeight(obj.str("weight"))
            val color = MochyExpr.parseColor(obj.str("color"), spec.settings, Color.White)
            val align = when (obj.str("align")?.lowercase()) {
                "center" -> TextAlign.Center
                "end", "right" -> TextAlign.End
                else -> TextAlign.Start
            }
            val maxLines = obj.int("lines") ?: if (obj.bool("wrap") == true) 3 else 1
            Text(
                text = resolved,
                color = color,
                fontSize = sizeSp,
                fontWeight = weight,
                fontFamily = spec.fontFamily,
                textAlign = align,
                maxLines = maxLines,
                overflow = TextOverflow.Ellipsis,
                modifier = mod.then(if (widthDp == null && obj.str("align") != null) Modifier.fillMaxWidth() else Modifier),
            )
        }

        "time" -> {
            val show = obj.str("show") ?: if (obj.str("align").equals("end", ignoreCase = true)) "duration" else "position"
            val text = when (show) {
                "duration", "total" -> MochyExpr.formatMs(state.durationMs)
                "remaining" -> "-" + MochyExpr.formatMs((state.durationMs - state.positionMs).coerceAtLeast(0L))
                else -> MochyExpr.formatMs(state.positionMs)
            }
            val sizeSp = ((obj.flt("size") ?: 12f) * scale).sp
            val color = MochyExpr.parseColor(obj.str("color"), spec.settings, Color.White.copy(alpha = 0.8f))
            Text(
                text = text,
                color = color,
                fontSize = sizeSp,
                fontWeight = parseFontWeight(obj.str("weight")),
                fontFamily = spec.fontFamily,
                maxLines = 1,
                modifier = mod,
            )
        }

        "progress" -> {
            val activeColor = MochyExpr.parseColor(obj.str("color"), spec.settings, MaterialTheme.colorScheme.primary)
            val trackColor = MochyExpr.parseColor(obj.str("track"), spec.settings, Color.White.copy(alpha = 0.25f))
            val canSeek = obj.bool("seek") != false
            val progress = if (state.durationMs > 0L) {
                (state.positionMs.toFloat() / state.durationMs.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }
            val barH = if (obj.str("style") == "pill") 8.dp else 4.dp
            Box(
                modifier = mod
                    .then(if (widthDp == null) Modifier.fillMaxWidth() else Modifier)
                    .height(24.dp)
                    .then(
                        if (canSeek && state.durationMs > 0L) {
                            Modifier
                                .pointerInput(state.durationMs) {
                                    detectTapGestures { offset ->
                                        val frac = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                        callbacks.onSeekTo((frac * state.durationMs).toLong())
                                    }
                                }
                                .pointerInput(state.durationMs) {
                                    detectHorizontalDragGestures { change, _ ->
                                        change.consume()
                                        val frac = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                        callbacks.onSeekTo((frac * state.durationMs).toLong())
                                    }
                                }
                        } else {
                            Modifier
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(barH)
                        .clip(CircleShape)
                        .background(trackColor),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(activeColor),
                    )
                }
            }
        }

        "volume" -> {
            val activeColor = MochyExpr.parseColor(obj.str("color"), spec.settings, MaterialTheme.colorScheme.primary)
            val trackColor = MochyExpr.parseColor(obj.str("track"), spec.settings, Color.White.copy(alpha = 0.25f))
            Box(
                modifier = mod
                    .then(if (widthDp == null) Modifier.fillMaxWidth() else Modifier)
                    .height(22.dp)
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            callbacks.onVolumeChange((offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f))
                        }
                    }
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { change, _ ->
                            change.consume()
                            callbacks.onVolumeChange((change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f))
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(trackColor),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(state.volume.coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(activeColor),
                    )
                }
            }
        }

        "lyrics" -> {
            val currentColor = MochyExpr.parseColor(obj.str("current"), spec.settings, Color.White)
            val pastColor = MochyExpr.parseColor(obj.str("past"), spec.settings, Color.White.copy(alpha = 0.45f))
            val nextColor = MochyExpr.parseColor(obj.str("next"), spec.settings, Color.White.copy(alpha = 0.55f))
            val sizeSp = ((obj.flt("size") ?: 17f) * scale).sp
            val gapDp = ((obj.flt("gap") ?: 6f) * scale).dp
            val maxLinesToShow = obj.int("lines") ?: 4
            val lines = remember(state.lyricsLines, maxLinesToShow) {
                val all = state.lyricsLines
                if (all.isEmpty()) emptyList()
                else {
                    val curIdx = all.indexOfFirst { it.isCurrent }.takeIf { it >= 0 } ?: 0
                    val start = max(0, curIdx - 1)
                    val end = min(all.size, start + maxLinesToShow)
                    all.subList(start, end)
                }
            }
            Column(
                modifier = mod
                    .then(if (widthDp == null) Modifier.fillMaxWidth() else Modifier)
                    .padding(horizontal = (16 * scale).dp, vertical = (12 * scale).dp)
                    .clickable { callbacks.onToggleLyrics() },
                verticalArrangement = Arrangement.spacedBy(gapDp),
            ) {
                if (lines.isEmpty()) {
                    Text(
                        text = stringResource(Res.string.lyrics_not_available),
                        color = nextColor,
                        fontSize = sizeSp,
                        fontFamily = spec.fontFamily,
                    )
                } else {
                    lines.forEach { line ->
                        Text(
                            text = line.text,
                            color = when {
                                line.isCurrent -> currentColor
                                line.isPast -> pastColor
                                else -> nextColor
                            },
                            fontSize = sizeSp,
                            fontWeight = if (line.isCurrent) FontWeight.Bold else FontWeight.Medium,
                            fontFamily = spec.fontFamily,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        "button" -> {
            val act = obj.str("action").orEmpty()
            val fill = MochyExpr.parseColor(obj.str("fill"), spec.settings, Color.Transparent)
            val tint = MochyExpr.parseColor(obj.str("color"), spec.settings, Color.White)
            val imgRel = if (isActionActive(act, state)) {
                obj.str("imageOn") ?: obj.str("image")
            } else {
                obj.str("image")
            }
            val imgFile = spec.resolveFile(imgRel)
            val btnSize = (widthDp ?: heightDp ?: (44f * scale)).dp
            Box(
                modifier = mod
                    .size(btnSize)
                    .clip(CircleShape)
                    .then(if (fill.alpha > 0f) Modifier.background(fill, CircleShape) else Modifier)
                    .clickable { dispatchMochyAction(act, callbacks) },
                contentAlignment = Alignment.Center,
            ) {
                if (imgFile != null) {
                    AsyncImage(
                        model = imgFile,
                        contentDescription = act,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(btnSize * 0.56f),
                    )
                } else if (tint.alpha > 0f) {
                    Icon(
                        imageVector = actionIcon(act, state),
                        contentDescription = act,
                        tint = tint,
                        modifier = Modifier.size(btnSize * 0.54f),
                    )
                }
            }
        }

        "visualizer", "beat" -> {
            val color = MochyExpr.parseColor(obj.str("color"), spec.settings, MaterialTheme.colorScheme.primary)
            val count = (obj.int("count") ?: 18).coerceIn(6, 48)
            val isRing = obj.str("style").equals("ring", ignoreCase = true)
            val transition = rememberInfiniteTransition(label = "mochy_vis")
            val phase by transition.animateFloat(
                initialValue = 0f,
                targetValue = 6.28318f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1400, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart,
                ),
                label = "mochy_vis_phase",
            )
            Canvas(modifier = mod.then(if (widthDp == null) Modifier.fillMaxWidth() else Modifier)) {
                if (isRing) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val baseR = (min(size.width, size.height) / 2f) * 0.72f
                    val strokeW = 3.dp.toPx()
                    for (i in 0 until count) {
                        val angle = (i.toFloat() / count.toFloat()) * 6.2831853f
                        val amp = if (state.isPlaying) {
                            (0.35f + 0.65f * abs(sin(phase + i * 0.55f)))
                        } else {
                            0.30f
                        }
                        val len = (10.dp.toPx() * amp).coerceAtLeast(3.dp.toPx())
                        val cosA = cos(angle)
                        val sinA = sin(angle)
                        drawLine(
                            color = color,
                            start = Offset(cx + baseR * cosA, cy + baseR * sinA),
                            end = Offset(cx + (baseR + len) * cosA, cy + (baseR + len) * sinA),
                            strokeWidth = strokeW,
                            cap = androidx.compose.ui.graphics.StrokeCap.Round,
                        )
                    }
                } else {
                    val barW = (size.width / (count * 1.6f)).coerceAtLeast(2.dp.toPx())
                    val step = size.width / count
                    for (i in 0 until count) {
                        val amp = if (state.isPlaying) {
                            (0.28f + 0.68f * abs(sin(phase + i * 0.55f)))
                        } else {
                            0.06f
                        }
                        val h = (size.height * amp).coerceAtLeast(barW)
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(i * step + (step - barW) / 2f, size.height - h),
                            size = Size(barW, h),
                            cornerRadius = CornerRadius(barW / 2f, barW / 2f),
                        )
                    }
                }
            }
        }

        "shader" -> {
            val shaderRel = obj.str("shader")
            val code = remember(shaderRel, spec.installDir) { spec.readShader(shaderRel) }
            val uniforms = remember(obj) {
                val u = obj["uniforms"] as? JsonObject ?: return@remember emptyMap()
                u.mapNotNull { (k, v) ->
                    val fl = (v as? JsonPrimitive)?.floatOrNull ?: return@mapNotNull null
                    k to fl
                }.toMap()
            }
            val prog = if (state.durationMs > 0L) (state.positionMs.toFloat() / state.durationMs.toFloat()).coerceIn(0f, 1f) else 0f
            MochyShaderBox(
                shaderCode = code,
                uniforms = uniforms,
                progress = prog,
                isPlaying = state.isPlaying,
                coverColorArgb = state.coverColor.toArgb(),
                playedColorArgb = state.playedColor.toArgb(),
                remainingColorArgb = state.remainingColor.toArgb(),
                accentColorArgb = (MochyExpr.parseColorOrNull("\$Accent|#FF5A1F", spec.settings, state) ?: state.coverColor).toArgb(),
                modifier = mod,
                fallback = {},
            )
        }

        "controls" -> {
            val iconColor = MochyExpr.parseColorOrNull(obj.str("color"), spec.settings, state) ?: Color.White
            val btnSize = ((obj.flt("size") ?: 48f) * scale).dp
            Row(
                modifier = mod.then(if (widthDp == null) Modifier.fillMaxWidth() else Modifier),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shuffle,
                    contentDescription = "Shuffle",
                    tint = if (state.shuffleEnabled) state.coverColor else iconColor.copy(alpha = 0.7f),
                    modifier = Modifier.size(btnSize * 0.55f).clickable { callbacks.onToggleShuffle() },
                )
                Icon(
                    imageVector = Icons.Rounded.SkipPrevious,
                    contentDescription = "Previous",
                    tint = iconColor,
                    modifier = Modifier.size(btnSize * 0.7f).clickable { callbacks.onPrevious() },
                )
                Box(
                    modifier = Modifier
                        .size(btnSize * 1.15f)
                        .clip(CircleShape)
                        .background(iconColor)
                        .clickable { callbacks.onPlayPause() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = Color.Black,
                        modifier = Modifier.size(btnSize * 0.65f),
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = "Next",
                    tint = iconColor,
                    modifier = Modifier.size(btnSize * 0.7f).clickable { callbacks.onNext() },
                )
                Icon(
                    imageVector = if (state.repeatMode == 2) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                    contentDescription = "Repeat",
                    tint = if (state.repeatMode != 0) state.coverColor else iconColor.copy(alpha = 0.7f),
                    modifier = Modifier.size(btnSize * 0.55f).clickable { callbacks.onToggleRepeat() },
                )
            }
        }

        "bottomBar" -> {
            val tint = MochyExpr.parseColorOrNull(obj.str("color"), spec.settings, state) ?: Color.White.copy(alpha = 0.85f)
            Row(
                modifier = mod.then(if (widthDp == null) Modifier.fillMaxWidth() else Modifier).height(48.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lyrics,
                    contentDescription = "Lyrics",
                    tint = tint,
                    modifier = Modifier.size(22.dp).clickable { callbacks.onToggleLyrics() },
                )
                Icon(
                    imageVector = Icons.Rounded.QueueMusic,
                    contentDescription = "Queue",
                    tint = tint,
                    modifier = Modifier.size(22.dp).clickable { callbacks.onOpenQueue() },
                )
                Icon(
                    imageVector = Icons.Rounded.MoreHoriz,
                    contentDescription = "Menu",
                    tint = tint,
                    modifier = Modifier.size(22.dp).clickable { callbacks.onOpenMenu() },
                )
            }
        }
    }
}

@Composable
fun rememberMochySkinSpec(visuals: com.kuromusic.ui.player.ActiveSkinVisuals?): MochySkinSpec? =
    remember(visuals?.manifestJson, visuals?.installDir, visuals?.settingsValues) {
        MochySkinSpec.parse(
            manifestJson = visuals?.manifestJson,
            installDir = visuals?.installDir.orEmpty(),
            settings = visuals?.settingsValues.orEmpty(),
        )
    }

@Composable
fun MochyAppBackgroundView(
    spec: MochySkinSpec,
    modifier: Modifier = Modifier,
) {
    val background = spec.appBackground ?: return
    Box(modifier.fillMaxSize().background(Color.Black)) {
        background.imagePath?.let { path ->
            AsyncImage(
                model = File(path),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().alpha(background.opacity),
            )
        }
        background.layers.forEach { layer ->
            AsyncImage(
                model = File(layer.imagePath),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().alpha(layer.opacity),
            )
        }
        if (background.dim > 0f) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = background.dim)))
        }
    }
}

@Composable
fun MochyHomeTakeoverView(
    spec: MochySkinSpec,
    shelves: List<com.kuromusic.data.model.HomeShelf>,
    contentPadding: PaddingValues,
    onItemClick: (com.kuromusic.data.model.ShelfItem, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val emptyState = remember { MochyRuntimeState() }
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val factor = if (spec.homeDesignWidth > 0f) {
            (min(maxWidth.value, maxHeight.value) / spec.homeDesignWidth).coerceIn(0.6f, 1.8f)
        } else {
            1f
        }
        val baseDensity = LocalDensity.current

        Box(modifier = Modifier.fillMaxSize()) {
            spec.homeBackgroundImagePath?.let { bgPath ->
                AsyncImage(
                    model = File(bgPath),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            spec.homePageLayers.forEach { elem ->
                val layer = elem as? JsonObject ?: return@forEach
                if (layer.str("type") == "image") {
                    val f = spec.resolveFile(layer.str("image"))
                    val op = (layer.flt("opacity") ?: 1f).coerceIn(0f, 1f)
                    if (f != null) {
                        AsyncImage(
                            model = f,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().alpha(op),
                        )
                    }
                }
            }
            if (spec.homeBackgroundDim > 0f) {
                Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = spec.homeBackgroundDim)))
            }
        }

        CompositionLocalProvider(
            LocalDensity provides Density(baseDensity.density * factor, baseDensity.fontScale),
        ) {
            val activeBlocks = remember(spec.homePageBlocks, spec.settings) {
                spec.homePageBlocks.mapNotNull { it as? JsonObject }
                    .filter { MochyExpr.evalWhen(it.str("when"), spec.settings, emptyState) }
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = 0.dp,
                    bottom = contentPadding.calculateBottomPadding() + 16.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(activeBlocks.size) { idx ->
                    val block = activeBlocks[idx]
                    MochyHomePageBlock(
                        obj = block,
                        spec = spec,
                        shelves = shelves,
                        shelfIndexHint = idx,
                        onItemClick = onItemClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun MochyHomePageBlock(
    obj: JsonObject,
    spec: MochySkinSpec,
    shelves: List<com.kuromusic.data.model.HomeShelf>,
    shelfIndexHint: Int,
    onItemClick: (com.kuromusic.data.model.ShelfItem, String) -> Unit,
) {
    when (obj.str("type")) {
        "space" -> Spacer(Modifier.height((obj.flt("size") ?: 10f).dp))

        "heading", "text" -> {
            val txt = obj.str("text") ?: return
            Text(
                text = txt,
                color = MochyExpr.parseColorOrNull(obj.str("color"), spec.settings) ?: Color.White,
                fontSize = (obj.flt("size") ?: 18f).sp,
                fontWeight = FontWeight.Bold,
                fontFamily = spec.fontFamily,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
        }

        "image" -> {
            val file = spec.resolveFile(obj.str("image")) ?: return
            val cornerDp = (obj.flt("corner") ?: 0f).coerceAtLeast(0f).dp
            AsyncImage(
                model = file,
                contentDescription = null,
                contentScale = ContentScale.FillWidth,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (cornerDp > 0.dp) Modifier.clip(RoundedCornerShape(cornerDp)) else Modifier),
            )
        }

        "card" -> {
            val cornerDp = (obj.flt("corner") ?: 0f).coerceAtLeast(0f).dp
            val fill = MochyExpr.parseColorOrNull(obj.str("color") ?: obj.str("fill"), spec.settings)
            val strokeColor = MochyExpr.parseColorOrNull(obj.str("strokeColor"), spec.settings)
            val children = ((obj["blocks"] as? JsonArray) ?: JsonArray(emptyList()))
                .mapNotNull { it as? JsonObject }
                .filter { MochyExpr.evalWhen(it.str("when"), spec.settings, MochyRuntimeState()) }
            val hasMediaFeed = children.any { it.str("type") in setOf("songs", "albums", "artists", "playlists") }
            val shape = RoundedCornerShape(cornerDp)
            var cMod = Modifier
                .fillMaxWidth()
                .then(if (hasMediaFeed) Modifier.padding(horizontal = 14.dp) else Modifier)
                .clip(shape)
            if (fill != null && fill.alpha > 0f) {
                cMod = cMod.background(fill, shape)
            }
            if (strokeColor != null && strokeColor.alpha > 0f && hasMediaFeed) {
                cMod = cMod.border(2.dp, strokeColor, shape)
            }
            Column(
                modifier = cMod.then(if (hasMediaFeed) Modifier.padding(12.dp) else Modifier),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                children.forEach { child ->
                    MochyHomePageBlock(
                        obj = child,
                        spec = spec,
                        shelves = shelves,
                        shelfIndexHint = shelfIndexHint,
                        onItemClick = onItemClick,
                    )
                }
            }
        }

        "songs", "albums", "artists", "playlists" -> {
            val limit = (obj.int("limit") ?: 10).coerceIn(1, 24)
            val isRow = obj.str("layout").equals("row", ignoreCase = true)
            val cornerDp = (obj.flt("corner") ?: 14f).coerceAtLeast(0f).dp
            val isCircle = obj.str("type") == "artists"
            val matchedShelf = remember(shelves, shelfIndexHint, obj) {
                val src = obj.str("source")?.lowercase().orEmpty()
                val typ = obj.str("type")?.lowercase().orEmpty()
                shelves.firstOrNull { sh ->
                    val t = sh.title.lowercase()
                    when {
                        src == "recent" -> t.contains("recient") || t.contains("recent") || t.contains("volver")
                        src == "top" -> t.contains("más") || t.contains("most") || t.contains("top")
                        src == "liked" -> t.contains("gusta") || t.contains("liked")
                        typ == "albums" -> t.contains("álbum") || t.contains("album")
                        typ == "artists" -> t.contains("artista") || t.contains("artist")
                        typ == "playlists" -> t.contains("playlist") || t.contains("lista")
                        else -> false
                    }
                } ?: shelves.getOrNull(shelfIndexHint % shelves.size.coerceAtLeast(1))
            }
            val items = matchedShelf?.items?.take(limit).orEmpty()
            val shelfTitle = matchedShelf?.title.orEmpty()
            if (items.isEmpty()) {
                Text(
                    text = "Cargando contenido...",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 13.sp,
                    fontFamily = spec.fontFamily,
                    modifier = Modifier.padding(8.dp),
                )
            } else if (isRow) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(items) { item ->
                        Column(
                            modifier = Modifier
                                .width(108.dp)
                                .clickable { onItemClick(item, shelfTitle) },
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            AsyncImage(
                                model = item.thumbnailUrl,
                                contentDescription = item.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(108.dp)
                                    .clip(if (isCircle) CircleShape else RoundedCornerShape(cornerDp)),
                            )
                            Text(
                                text = item.title,
                                color = Color(0xFFFFE9D6),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = spec.fontFamily,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            item.subtitle?.takeIf { it.isNotBlank() }?.let { sub ->
                                Text(
                                    text = sub,
                                    color = Color(0xB3FFE9D6),
                                    fontSize = 11.sp,
                                    fontFamily = spec.fontFamily,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onItemClick(item, shelfTitle) }
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AsyncImage(
                                model = item.thumbnailUrl,
                                contentDescription = item.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(cornerDp)),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    color = Color(0xFFFFE9D6),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = spec.fontFamily,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                item.subtitle?.takeIf { it.isNotBlank() }?.let { sub ->
                                    Text(
                                        text = sub,
                                        color = Color(0xB3FFE9D6),
                                        fontSize = 11.sp,
                                        fontFamily = spec.fontFamily,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun isActionActive(action: String, state: MochyRuntimeState): Boolean = when (action) {
    "playPause" -> state.isPlaying
    "like" -> state.isLiked
    "shuffle" -> state.shuffleEnabled
    "repeat" -> state.repeatMode != 0
    "lyrics" -> state.showLyrics
    else -> false
}

private fun actionIcon(action: String, state: MochyRuntimeState): ImageVector = when (action) {
    "playPause" -> if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow
    "next" -> Icons.Rounded.SkipNext
    "previous" -> Icons.Rounded.SkipPrevious
    "forward" -> Icons.Rounded.Forward10
    "forward30" -> Icons.Rounded.Forward30
    "rewind" -> Icons.Rounded.Replay10
    "rewind30" -> Icons.Rounded.Replay30
    "like" -> if (state.isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder
    "shuffle" -> Icons.Rounded.Shuffle
    "repeat" -> if (state.repeatMode == 2) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat
    "lyrics" -> Icons.Rounded.Lyrics
    "queue" -> Icons.Rounded.QueueMusic
    "menu", "otherMenu" -> Icons.Rounded.MoreHoriz
    "customise" -> Icons.Rounded.Tune
    "share" -> Icons.Rounded.Share
    "download" -> Icons.Rounded.Download
    "equalizer" -> Icons.Rounded.Equalizer
    "addToPlaylist" -> Icons.Rounded.PlaylistAdd
    "artist" -> Icons.Rounded.Person
    "radio" -> Icons.Rounded.Radio
    "streamInfo" -> Icons.Rounded.VolumeUp
    else -> Icons.Rounded.Album
}

private fun dispatchMochyAction(action: String, callbacks: MochyCallbacks) {
    when (action) {
        "playPause" -> callbacks.onPlayPause()
        "next" -> callbacks.onNext()
        "previous" -> callbacks.onPrevious()
        "forward" -> callbacks.onSeekRelative(10_000L)
        "forward30" -> callbacks.onSeekRelative(30_000L)
        "rewind" -> callbacks.onSeekRelative(-10_000L)
        "rewind30" -> callbacks.onSeekRelative(-30_000L)
        "like" -> callbacks.onToggleLike()
        "shuffle" -> callbacks.onToggleShuffle()
        "repeat" -> callbacks.onToggleRepeat()
        "lyrics" -> callbacks.onToggleLyrics()
        "queue" -> callbacks.onOpenQueue()
        "menu" -> callbacks.onOpenThemeMenu()
        "otherMenu", "songDetails" -> callbacks.onOpenMenu()
        "customise" -> callbacks.onOpenCustomise()
        "share" -> callbacks.onShare()
        "download" -> callbacks.onDownload()
        "equalizer" -> callbacks.onOpenEqualizer()
        "addToPlaylist" -> callbacks.onAddToPlaylist()
        "streamInfo" -> callbacks.onOpenStreamInfo()
        "artist" -> callbacks.onOpenArtist()
        "radio", "startRadio", "startradio" -> callbacks.onStartRadio()
        "close", "collapse", "minimize" -> callbacks.onCollapse()
        "openPlayer" -> callbacks.onCollapse()
    }
}

private fun parseBoxAlignment(align: String): Alignment = when (align.lowercase()) {
    "top" -> Alignment.TopCenter
    "bottom" -> Alignment.BottomCenter
    "start", "left" -> Alignment.CenterStart
    "end", "right" -> Alignment.CenterEnd
    "topstart", "topleft" -> Alignment.TopStart
    "topend", "topright" -> Alignment.TopEnd
    "bottomstart", "bottomleft" -> Alignment.BottomStart
    "bottomend", "bottomright" -> Alignment.BottomEnd
    else -> Alignment.Center
}

private fun parseFontWeight(weight: String?): FontWeight = when (weight?.lowercase()) {
    "black" -> FontWeight.Black
    "extrabold" -> FontWeight.ExtraBold
    "bold" -> FontWeight.Bold
    "semibold" -> FontWeight.SemiBold
    "medium" -> FontWeight.Medium
    "light" -> FontWeight.Light
    else -> FontWeight.Normal
}

private fun JsonObject.str(key: String): String? =
    (this[key] as? JsonPrimitive)?.contentOrNull

private fun JsonObject.flt(key: String): Float? =
    (this[key] as? JsonPrimitive)?.floatOrNull

private fun JsonObject.int(key: String): Int? =
    (this[key] as? JsonPrimitive)?.intOrNull

private fun JsonObject.bool(key: String): Boolean? =
    (this[key] as? JsonPrimitive)?.booleanOrNull

