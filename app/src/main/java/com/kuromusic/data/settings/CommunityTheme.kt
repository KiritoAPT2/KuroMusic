package com.kuromusic.data.settings

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Portable JSON theme pack that anyone in the community can create, export,
 * share, and import into KuroMusic without modifying the APK.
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

    fun parseTheme(rawJson: String): Result<KuroCommunityTheme> = runCatching {
        val parsed = json.decodeFromString(KuroCommunityTheme.serializer(), rawJson.trim())
        require(parsed.name.isNotBlank()) { "El tema debe tener un nombre" }
        parseHexArgb(parsed.primaryColorHex) ?: error("Color primario inválido: ${parsed.primaryColorHex}")
        parseHexArgb(parsed.secondaryColorHex) ?: error("Color secundario inválido: ${parsed.secondaryColorHex}")
        parsed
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
        return true
    }

    fun parseHexArgb(hex: String): Long? {
        val clean = hex.trim().removePrefix("#")
        return when (clean.length) {
            6 -> clean.toLongOrNull(16)?.let { 0xFF000000L or it }
            8 -> clean.toLongOrNull(16)
            else -> null
        }
    }

    private fun formatHex(argb: Long): String = String.format("#%06X", argb and 0xFFFFFFL)

    private inline fun <reified T : Enum<T>> enumValueOrNull(name: String): T? =
        runCatching { enumValueOf<T>(name) }.getOrNull()
}
