package com.kuromusic.data.skin

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Typeface
import com.kuromusic.data.settings.AppFont
import com.kuromusic.data.settings.AppSettings
import com.kuromusic.data.settings.CommunityThemeManager
import com.kuromusic.data.settings.KuroTheme
import com.kuromusic.data.settings.PlayerSeekBarStyle
import com.kuromusic.data.settings.PlayerTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import java.io.ByteArrayInputStream
import java.io.File
import java.util.zip.ZipInputStream

@Serializable
data class SkinSettingOption(
    val value: String,
    val label: String,
    val description: String = "",
)

@Serializable
data class SkinSettingSpec(
    val key: String,
    val label: String,
    val type: String,
    val defaultValue: String,
    val description: String = "",
    val options: List<SkinSettingOption> = emptyList(),
)

@Serializable
data class InstalledSkinPack(
    val id: String,
    val name: String,
    val version: String = "1.0",
    val author: String = "",
    val description: String = "",
    val iconPath: String? = null,
    val bannerPath: String? = null,
    val fontRegularPath: String? = null,
    val fontBoldPath: String? = null,
    val settings: List<SkinSettingSpec> = emptyList(),
    val installDir: String = "",
)

/**
 * Installs, persists, configures, and applies zipped community skin/module
 * packages (manifest.json + fonts + icons + assets) in `filesDir/skins/<id>/`.
 */
object KuroSkinManager {
    private const val PREFS_NAME = "kuro_skins_prefs"
    private const val KEY_INSTALLED_SKINS = "installed_skins_json"
    private const val KEY_ACTIVE_SKIN_ID = "active_skin_id"
    private const val KEY_SKIN_SETTINGS_PREFIX = "skin_settings_"

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    private var prefs: SharedPreferences? = null

    private val _installedSkins = MutableStateFlow<List<InstalledSkinPack>>(emptyList())
    val installedSkins: StateFlow<List<InstalledSkinPack>> = _installedSkins.asStateFlow()

    private val _activeSkinId = MutableStateFlow<String?>(null)
    val activeSkinId: StateFlow<String?> = _activeSkinId.asStateFlow()

    fun init(context: Context) {
        if (prefs != null) return
        val appContext = context.applicationContext
        val p = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = p
        val savedJson = p.getString(KEY_INSTALLED_SKINS, null)
        if (!savedJson.isNullOrBlank()) {
            _installedSkins.value = runCatching {
                json.decodeFromString(ListSerializer(InstalledSkinPack.serializer()), savedJson)
            }.getOrDefault(emptyList())
        }
        _activeSkinId.value = p.getString(KEY_ACTIVE_SKIN_ID, null)
    }

    fun installZip(context: Context, bytes: ByteArray): Result<InstalledSkinPack> = runCatching {
        init(context)
        val appContext = context.applicationContext
        val tempDir = File(appContext.cacheDir, "skin_unpack_${System.currentTimeMillis()}")
        if (tempDir.exists()) tempDir.deleteRecursively()
        tempDir.mkdirs()

        try {
            val tempCanonical = tempDir.canonicalPath
            ZipInputStream(ByteArrayInputStream(bytes)).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    val outFile = File(tempDir, entry.name)
                    if (!outFile.canonicalPath.startsWith(tempCanonical + File.separator)) {
                        error("Entrada zip inválida: ${entry.name}")
                    }
                    if (entry.isDirectory) {
                        outFile.mkdirs()
                    } else {
                        outFile.parentFile?.mkdirs()
                        outFile.outputStream().use { out -> zis.copyTo(out) }
                    }
                    entry = zis.nextEntry
                }
            }

            val manifestFile = File(tempDir, "manifest.json").takeIf { it.exists() }
                ?: tempDir.walkTopDown().firstOrNull { it.isFile && it.name.equals("manifest.json", ignoreCase = true) }
                ?: error("El paquete .zip no contiene manifest.json")

            val rootDir = manifestFile.parentFile ?: tempDir
            val parsed = parseManifest(manifestFile.readText(Charsets.UTF_8)).getOrThrow()

            val targetDir = File(File(appContext.filesDir, "skins"), sanitizeId(parsed.id))
            if (targetDir.exists()) targetDir.deleteRecursively()
            targetDir.parentFile?.mkdirs()
            rootDir.copyRecursively(targetDir, overwrite = true)

            val installed = parsed.copy(installDir = targetDir.absolutePath)
            val updated = _installedSkins.value.filterNot { it.id == installed.id } + installed
            saveInstalledSkins(updated)
            activateSkin(appContext, installed.id)
            installed
        } finally {
            tempDir.deleteRecursively()
        }
    }

    fun parseManifest(rawJson: String): Result<InstalledSkinPack> = runCatching {
        val obj = json.parseToJsonElement(rawJson.trim()).jsonObject
        val name = obj.str("name", "title") ?: error("El manifest.json no tiene nombre")
        val rawId = obj.str("id") ?: name.lowercase().replace(Regex("[^a-z0-9_-]+"), "_")
        val version = obj.str("version") ?: "1.0"
        val author = obj.str("author", "creator") ?: ""
        val description = obj.str("description") ?: ""
        val iconPath = obj.str("icon")
        val bannerPath = obj.str("banner")

        val fontObj = obj["font"] as? JsonObject
        val fontRegular = fontObj?.str("regular")
        val fontBold = fontObj?.str("bold")

        val settings = (obj["settings"] as? JsonArray)?.mapNotNull { elem ->
            val sObj = elem as? JsonObject ?: return@mapNotNull null
            val key = sObj.str("key") ?: return@mapNotNull null
            val label = sObj.str("label") ?: key
            val type = sObj.str("type") ?: "select"
            val defaultVal = sObj.str("default") ?: ""
            val desc = sObj.str("description") ?: ""
            val options = (sObj["options"] as? JsonArray)?.mapNotNull { optElem ->
                val oObj = optElem as? JsonObject ?: return@mapNotNull null
                val valStr = oObj.str("value") ?: return@mapNotNull null
                val lblStr = oObj.str("label") ?: valStr
                val oDesc = oObj.str("description") ?: ""
                SkinSettingOption(valStr, lblStr, oDesc)
            }.orEmpty()
            SkinSettingSpec(key, label, type, defaultVal, desc, options)
        }.orEmpty()

        InstalledSkinPack(
            id = rawId,
            name = name,
            version = version,
            author = author,
            description = description,
            iconPath = iconPath,
            bannerPath = bannerPath,
            fontRegularPath = fontRegular,
            fontBoldPath = fontBold,
            settings = settings,
        )
    }

    fun getSettingsValues(skin: InstalledSkinPack): Map<String, String> {
        val defaults = skin.settings.associate { it.key to it.defaultValue }
        val savedRaw = prefs?.getString(KEY_SKIN_SETTINGS_PREFIX + skin.id, null)
        if (savedRaw.isNullOrBlank()) return defaults
        val saved = runCatching {
            json.decodeFromString(MapSerializer(String.serializer(), String.serializer()), savedRaw)
        }.getOrDefault(emptyMap())
        return defaults + saved
    }

    fun updateSetting(context: Context, skinId: String, key: String, value: String) {
        init(context)
        val skin = _installedSkins.value.firstOrNull { it.id == skinId } ?: return
        val current = getSettingsValues(skin).toMutableMap()
        current[key] = value
        prefs?.edit()?.putString(
            KEY_SKIN_SETTINGS_PREFIX + skinId,
            json.encodeToString(MapSerializer(String.serializer(), String.serializer()), current),
        )?.apply()
        if (_activeSkinId.value == skinId) {
            applySkinEffects(context.applicationContext, skin, current)
        }
    }

    fun activateSkin(context: Context, skinId: String) {
        init(context)
        val skin = _installedSkins.value.firstOrNull { it.id == skinId } ?: return
        _activeSkinId.value = skinId
        prefs?.edit()?.putString(KEY_ACTIVE_SKIN_ID, skinId)?.apply()
        applySkinEffects(context.applicationContext, skin, getSettingsValues(skin))
    }

    fun deactivateSkin() {
        _activeSkinId.value = null
        prefs?.edit()?.remove(KEY_ACTIVE_SKIN_ID)?.apply()
        AppSettings.setAppFont(AppFont.DEFAULT)
    }

    fun deleteSkin(context: Context, skinId: String) {
        init(context)
        val skin = _installedSkins.value.firstOrNull { it.id == skinId } ?: return
        if (_activeSkinId.value == skinId) {
            deactivateSkin()
        }
        if (skin.installDir.isNotBlank()) {
            runCatching { File(skin.installDir).deleteRecursively() }
        }
        prefs?.edit()?.remove(KEY_SKIN_SETTINGS_PREFIX + skinId)?.apply()
        saveInstalledSkins(_installedSkins.value.filterNot { it.id == skinId })
    }

    private fun applySkinEffects(
        context: Context,
        skin: InstalledSkinPack,
        values: Map<String, String>,
    ) {
        // 1. Apply accent & ground colors from module settings
        var accentArgb: Long? = null
        var groundArgb: Long? = null
        values.forEach { (k, v) ->
            val kl = k.lowercase()
            if (v.startsWith("#")) {
                val parsed = CommunityThemeManager.parseHexArgb(v)
                if (parsed != null) {
                    when {
                        kl.contains("accent") || kl.contains("primary") || kl.contains("fuse") || kl.contains("tint") ->
                            if (accentArgb == null) accentArgb = parsed
                        kl.contains("ground") || kl.contains("bg") || kl.contains("background") ->
                            if (groundArgb == null) groundArgb = parsed
                        else -> if (accentArgb == null) accentArgb = parsed
                    }
                }
            }
            if (kl.contains("seek")) {
                val bar = when (v.lowercase()) {
                    "wave", "wavy" -> PlayerSeekBarStyle.WAVE
                    "thin", "minimal" -> PlayerSeekBarStyle.THIN
                    "glow", "neon" -> PlayerSeekBarStyle.GLOW
                    "pill", "capsule" -> PlayerSeekBarStyle.SPOTIFY_PILL
                    "dot" -> PlayerSeekBarStyle.YOUTUBE_DOT
                    else -> PlayerSeekBarStyle.CLASSIC
                }
                AppSettings.setPlayerSeekBarStyle(bar)
            }
        }

        if (accentArgb != null) {
            AppSettings.setKuroTheme(KuroTheme.CUSTOM)
            AppSettings.setCustomPrimaryColor(accentArgb!!)
            if (groundArgb != null) {
                AppSettings.setCustomSecondaryColor(groundArgb!!)
            }
        }

        when (groundArgb) {
            0xFF000000L -> AppSettings.setPlayerTheme(PlayerTheme.OLED)
            0xFF06060CL, 0xFF070B18L -> AppSettings.setPlayerTheme(PlayerTheme.DARK_GRADIENT)
        }

        // 2. Apply bundled .ttf font if present in the skin directory
        val fontRel = skin.fontRegularPath ?: skin.fontBoldPath
        if (!fontRel.isNullOrBlank() && skin.installDir.isNotBlank()) {
            val fontFile = File(skin.installDir, fontRel)
            if (fontFile.exists() && fontFile.isFile) {
                runCatching {
                    Typeface.createFromFile(fontFile)
                    val target = AppSettings.customFontFile(context)
                    fontFile.copyTo(target, overwrite = true)
                    AppSettings.customFontVersion.value += 1
                    AppSettings.setAppFont(AppFont.CUSTOM)
                }
            }
        }
    }

    private fun saveInstalledSkins(list: List<InstalledSkinPack>) {
        _installedSkins.value = list
        prefs?.edit()?.putString(
            KEY_INSTALLED_SKINS,
            json.encodeToString(ListSerializer(InstalledSkinPack.serializer()), list),
        )?.apply()
    }

    private fun sanitizeId(raw: String): String =
        raw.lowercase().replace(Regex("[^a-z0-9._-]+"), "_").ifBlank { "skin" }

    private fun JsonObject.str(vararg keys: String): String? =
        keys.firstNotNullOfOrNull { k -> (this[k] as? JsonPrimitive)?.contentOrNull?.trim()?.takeIf { it.isNotEmpty() } }
}

