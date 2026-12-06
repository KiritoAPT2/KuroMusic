package com.kuromusic.data.settings

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import java.io.ByteArrayInputStream
import java.util.zip.ZipInputStream

/**
 * Portable JSON theme pack that anyone in the community can create, export,
 * share, and import into KuroMusic without modifying the APK.
 *
 * Also supports importing Mochy Music theme/skin JSON manifests for seamless
 * backward compatibility.
 */
@Serializable
data class KuroCommunityTheme(
    val name: String,
    val author: String = "",
    val version: Int = 1,
    val primaryColorHex: String,
    val secondaryColorHex: String,
    val dynamicAurora: Boolean = false,
    val appBarStyle: String = AppBarStyle.KURO_PILL.name,
    val appBarSize: String = AppBarSize.NORMAL.name,
    val appBarCornerStyle: String = AppBarCornerStyle.AUTO.name,
    val playerSeekBarStyle: String = PlayerSeekBarStyle.CLASSIC.name,
    val playerControlsStyle: String = PlayerControlsStyle.CLASSIC.name,
    val appFont: String = AppFont.DEFAULT.name,
)

object CommunityThemeManager {
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
        isLenient = true
    }

    fun exportCurrentTheme(name: String, author: String): String {
        val theme = KuroCommunityTheme(
            name = name.trim().ifBlank { "Mi Tema Kuro" },
            author = author.trim(),
            primaryColorHex = formatHex(AppSettings.customPrimaryColor.value),
            secondaryColorHex = formatHex(AppSettings.customSecondaryColor.value),
            dynamicAurora = AppSettings.dynamicAurora.value,
            appBarStyle = AppSettings.appBarStyle.value.name,
            appBarSize = AppSettings.appBarSize.value.name,
            appBarCornerStyle = AppSettings.appBarCornerStyle.value.name,
            playerSeekBarStyle = AppSettings.playerSeekBarStyle.value.name,
            playerControlsStyle = AppSettings.playerControlsStyle.value.name,
            appFont = AppSettings.appFont.value.name,
        )
        return json.encodeToString(KuroCommunityTheme.serializer(), theme)
    }

    fun parseThemeFromBytes(bytes: ByteArray): Result<KuroCommunityTheme> = runCatching {
        val isZip = bytes.size >= 2 && bytes[0] == 0x50.toByte() && bytes[1] == 0x4B.toByte()
        val jsonText = if (isZip) {
            extractManifestJsonFromZip(bytes)
                ?: error("El archivo .zip no contiene manifest.json ni un tema JSON válido")
        } else {
            bytes.toString(Charsets.UTF_8)
        }
        parseTheme(jsonText).getOrThrow()
    }

    private fun extractManifestJsonFromZip(bytes: ByteArray): String? {
        var fallbackJson: String? = null
        ZipInputStream(ByteArrayInputStream(bytes)).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (!entry.isDirectory) {
                    val lower = entry.name.lowercase()
                    if (lower == "manifest.json" || lower.endsWith("/manifest.json")) {
                        return zis.readBytes().toString(Charsets.UTF_8)
                    }
                    if (fallbackJson == null && (lower.endsWith("theme.json") || lower.endsWith(".json"))) {
                        fallbackJson = zis.readBytes().toString(Charsets.UTF_8)
                    }
                }
                entry = zis.nextEntry
            }
        }
        return fallbackJson
    }

    fun parseTheme(rawJson: String): Result<KuroCommunityTheme> = runCatching {
        val trimmed = rawJson.trim()
        val element = json.parseToJsonElement(trimmed)
        val obj = element.jsonObject

        // 1. Native KuroMusic format
        if ("primaryColorHex" in obj && "secondaryColorHex" in obj) {
            val parsed = json.decodeFromString(KuroCommunityTheme.serializer(), trimmed)
            require(parsed.name.isNotBlank()) { "El tema debe tener un nombre" }
            parseHexArgb(parsed.primaryColorHex) ?: error("Color primario inválido: ${parsed.primaryColorHex}")
            parseHexArgb(parsed.secondaryColorHex) ?: error("Color secundario inválido: ${parsed.secondaryColorHex}")
            return@runCatching parsed
        }

        // 2. Mochy theme / skin JSON compatibility
        parseMochyTheme(obj) ?: error("Formato JSON de tema no reconocido")
    }

    private fun parseMochyTheme(root: JsonObject): KuroCommunityTheme? {
        val themeObj = (root["theme"] as? JsonObject) ?: root
        val colorsObj = (themeObj["colors"] as? JsonObject) ?: (root["colors"] as? JsonObject)
        val settingsArray = root["settings"] as? JsonArray
        val isModuleManifest = "player" in root || settingsArray != null || "id" in root

        var moduleAccentHex: String? = null
        var moduleSecondaryHex: String? = null
        var moduleSeekBar: PlayerSeekBarStyle? = null

        settingsArray?.forEach { elem ->
            val obj = elem as? JsonObject ?: return@forEach
            val key = obj.firstString("key").orEmpty().lowercase()
            val defVal = obj.firstString("default").orEmpty()
            if (defVal.startsWith("#") && parseHexArgb(defVal) != null) {
                when {
                    key.contains("accent") || key.contains("primary") || key.contains("tint") || key.contains("fuse") ->
                        if (moduleAccentHex == null) moduleAccentHex = defVal
                    key.contains("ground") || key.contains("bg") || key.contains("background") || key.contains("surface") ->
                        if (moduleSecondaryHex == null) moduleSecondaryHex = defVal
                    else -> if (moduleAccentHex == null) moduleAccentHex = defVal
                }
            }
            if (key.contains("seek")) {
                moduleSeekBar = when (defVal.lowercase()) {
                    "wave", "wavy" -> PlayerSeekBarStyle.WAVE
                    "thin", "minimal" -> PlayerSeekBarStyle.THIN
                    "glow", "neon" -> PlayerSeekBarStyle.GLOW
                    "pill", "capsule" -> PlayerSeekBarStyle.SPOTIFY_PILL
                    "dot" -> PlayerSeekBarStyle.YOUTUBE_DOT
                    else -> PlayerSeekBarStyle.CLASSIC
                }
            }
        }

        val primaryRaw = colorsObj?.firstString("accent", "primary", "seekbar", "highlight", "tint")
            ?: themeObj.firstString("accentColor", "primaryColor", "accent", "primary")
            ?: root.firstString("accentColor", "primaryColor", "accent", "primary")
            ?: moduleAccentHex
            ?: if (isModuleManifest && root.firstString("name", "title") != null) "#FF2D55" else return null

        val primaryArgb = parseHexArgb(primaryRaw) ?: return null
        val secondaryRaw = colorsObj?.firstString("secondary", "surface", "background", "card", "outline")
            ?: themeObj.firstString("secondaryColor", "backgroundColor", "secondary")
            ?: root.firstString("secondaryColor", "backgroundColor", "secondary")
            ?: moduleSecondaryHex
        val secondaryArgb = secondaryRaw?.let(::parseHexArgb) ?: darkenArgb(primaryArgb, 0.45f)

        val name = root.firstString("name", "title")
            ?: themeObj.firstString("name", "title")
            ?: "Tema externo"
        val author = root.firstString("author", "creator")
            ?: themeObj.firstString("author", "creator")
            ?: ""

        val corners = themeObj.firstString("corners")?.lowercase()
        val barCorner = when (corners) {
            "square", "dock" -> AppBarCornerStyle.DOCK.name
            "soft" -> AppBarCornerStyle.SOFT.name
            "pill", "round", "rounded" -> AppBarCornerStyle.PILL.name
            else -> AppBarCornerStyle.AUTO.name
        }

        val dynamicAurora = themeObj.firstBool("coverTint", "tint", "dynamicColor", "dynamicAurora")
            ?: root.firstBool("dynamicColor", "dynamicAurora")
            ?: (isModuleManifest && moduleAccentHex == null)

        val fontName = when ((themeObj.firstString("font") ?: root.firstString("font"))?.lowercase()) {
            "serif" -> AppFont.SERIF.name
            "mono", "monospace", "terminal" -> AppFont.MONO.name
            "cursive", "handwriting" -> AppFont.CURSIVE.name
            "system" -> AppFont.SYSTEM.name
            else -> AppFont.DEFAULT.name
        }

        return KuroCommunityTheme(
            name = name.ifBlank { "Tema externo" },
            author = author,
            primaryColorHex = formatHex(primaryArgb),
            secondaryColorHex = formatHex(secondaryArgb),
            dynamicAurora = dynamicAurora,
            appBarCornerStyle = barCorner,
            playerSeekBarStyle = (moduleSeekBar ?: PlayerSeekBarStyle.CLASSIC).name,
            appFont = fontName,
        )
    }

    fun applyTheme(theme: KuroCommunityTheme): Boolean {
        val primary = parseHexArgb(theme.primaryColorHex) ?: return false
        val secondary = parseHexArgb(theme.secondaryColorHex) ?: return false
        AppSettings.setKuroTheme(KuroTheme.CUSTOM)
        AppSettings.setCustomPrimaryColor(primary)
        AppSettings.setCustomSecondaryColor(secondary)
        AppSettings.setDynamicAurora(theme.dynamicAurora)
        enumValueOrNull<AppBarStyle>(theme.appBarStyle)?.let(AppSettings::setAppBarStyle)
        enumValueOrNull<AppBarSize>(theme.appBarSize)?.let(AppSettings::setAppBarSize)
        enumValueOrNull<AppBarCornerStyle>(theme.appBarCornerStyle)?.let(AppSettings::setAppBarCornerStyle)
        enumValueOrNull<PlayerSeekBarStyle>(theme.playerSeekBarStyle)?.let(AppSettings::setPlayerSeekBarStyle)
        enumValueOrNull<PlayerControlsStyle>(theme.playerControlsStyle)?.let(AppSettings::setPlayerControlsStyle)
        enumValueOrNull<AppFont>(theme.appFont)?.let(AppSettings::setAppFont)
        when (theme.secondaryColorHex.uppercase()) {
            "#000000" -> AppSettings.setPlayerTheme(PlayerTheme.OLED)
            "#06060C", "#070B18" -> AppSettings.setPlayerTheme(PlayerTheme.DARK_GRADIENT)
        }
        return true
    }

    fun parseHexArgb(hex: String): Long? {
        val clean = hex.trim().removePrefix("#").removePrefix("0x").removePrefix("0X")
        return when (clean.length) {
            6 -> clean.toLongOrNull(16)?.let { 0xFF000000L or it }
            8 -> clean.toLongOrNull(16)
            else -> null
        }
    }

    private fun darkenArgb(argb: Long, factor: Float): Long {
        val r = (((argb shr 16) and 0xFF) * factor).toLong().coerceIn(0L, 255L)
        val g = (((argb shr 8) and 0xFF) * factor).toLong().coerceIn(0L, 255L)
        val b = ((argb and 0xFF) * factor).toLong().coerceIn(0L, 255L)
        return 0xFF000000L or (r shl 16) or (g shl 8) or b
    }

    private fun JsonObject.firstString(vararg keys: String): String? =
        keys.firstNotNullOfOrNull { k -> (this[k] as? JsonPrimitive)?.contentOrNull?.trim()?.takeIf { it.isNotEmpty() } }

    private fun JsonObject.firstBool(vararg keys: String): Boolean? =
        keys.firstNotNullOfOrNull { k -> (this[k] as? JsonPrimitive)?.booleanOrNull }

    private fun formatHex(argb: Long): String = String.format("#%06X", argb and 0xFFFFFFL)

    private inline fun <reified T : Enum<T>> enumValueOrNull(name: String): T? =
        runCatching { enumValueOf<T>(name) }.getOrNull()
}

data class BuiltInPlayerSkin(
    val id: String,
    val name: String,
    val subtitle: String,
    val accentHex: Long,
    val playerTheme: PlayerTheme,
    val coverStyle: PlayerCoverStyle,
    val seekBarStyle: PlayerSeekBarStyle,
    val controlsStyle: PlayerControlsStyle,
    val fullBleedArtwork: Boolean,
)

object PlayerSkinPresets {
    val builtIn: List<BuiltInPlayerSkin> = listOf(
        BuiltInPlayerSkin(
            id = "kuro_classic",
            name = "Kuro Clásico",
            subtitle = "Fondo dinámico, carátula completa, barra clásica y controles limpios",
            accentHex = 0xFFFF2D55L,
            playerTheme = PlayerTheme.DEFAULT,
            coverStyle = PlayerCoverStyle.CLASSIC,
            seekBarStyle = PlayerSeekBarStyle.CLASSIC,
            controlsStyle = PlayerControlsStyle.CLASSIC,
            fullBleedArtwork = true,
        ),
        BuiltInPlayerSkin(
            id = "kuro_velvet",
            name = "Kuro Terciopelo",
            subtitle = "Degradado oscuro, carátula en caja, barra cápsula y Play blanco",
            accentHex = 0xFF1DB954L,
            playerTheme = PlayerTheme.DARK_GRADIENT,
            coverStyle = PlayerCoverStyle.CLASSIC,
            seekBarStyle = PlayerSeekBarStyle.SPOTIFY_PILL,
            controlsStyle = PlayerControlsStyle.SPOTIFY_CIRCLE,
            fullBleedArtwork = false,
        ),
        BuiltInPlayerSkin(
            id = "kuro_crimson",
            name = "Kuro Carmesí",
            subtitle = "Fondo difuminado, borde a borde, barra con punto y botones cristal",
            accentHex = 0xFFFF0033L,
            playerTheme = PlayerTheme.SIMPLE,
            coverStyle = PlayerCoverStyle.EDGE_TO_EDGE,
            seekBarStyle = PlayerSeekBarStyle.YOUTUBE_DOT,
            controlsStyle = PlayerControlsStyle.CIRCLE_GLASS,
            fullBleedArtwork = true,
        ),
        BuiltInPlayerSkin(
            id = "kuro_obsidian",
            name = "Kuro Obsidiana",
            subtitle = "Negro OLED puro, carátula en caja, barra neón y botones estudio",
            accentHex = 0xFF00E5FFL,
            playerTheme = PlayerTheme.OLED,
            coverStyle = PlayerCoverStyle.CLASSIC,
            seekBarStyle = PlayerSeekBarStyle.GLOW,
            controlsStyle = PlayerControlsStyle.SQUIRCLE_PRO,
            fullBleedArtwork = false,
        ),
        BuiltInPlayerSkin(
            id = "kuro_aurora",
            name = "Kuro Aurora",
            subtitle = "Malla animada, carátula completa, barra de onda y Play cápsula",
            accentHex = 0xFF8B5CF6L,
            playerTheme = PlayerTheme.LEGACY,
            coverStyle = PlayerCoverStyle.CLASSIC,
            seekBarStyle = PlayerSeekBarStyle.WAVE,
            controlsStyle = PlayerControlsStyle.PILL_ACCENT,
            fullBleedArtwork = true,
        ),
        BuiltInPlayerSkin(
            id = "kuro_vinyl",
            name = "Kuro Vinilo",
            subtitle = "Degradado oscuro, disco giratorio, barra fina y botones cristal",
            accentHex = 0xFFF59E0BL,
            playerTheme = PlayerTheme.DARK_GRADIENT,
            coverStyle = PlayerCoverStyle.VINYL,
            seekBarStyle = PlayerSeekBarStyle.THIN,
            controlsStyle = PlayerControlsStyle.CIRCLE_GLASS,
            fullBleedArtwork = false,
        ),
    )

    fun apply(skin: BuiltInPlayerSkin) {
        AppSettings.setPlayerTheme(skin.playerTheme)
        AppSettings.setPlayerCoverStyle(skin.coverStyle)
        AppSettings.setPlayerSeekBarStyle(skin.seekBarStyle)
        AppSettings.setPlayerControlsStyle(skin.controlsStyle)
        AppSettings.setFullBleedArtwork(skin.fullBleedArtwork)
        AppSettings.setCustomPrimaryColor(skin.accentHex)
    }
}
