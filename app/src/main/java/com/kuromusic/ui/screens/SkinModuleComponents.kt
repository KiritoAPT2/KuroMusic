package com.kuromusic.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.kuromusic.R
import com.kuromusic.data.settings.AppSettings
import com.kuromusic.data.settings.CommunityThemeManager
import com.kuromusic.data.skin.InstalledSkinPack
import com.kuromusic.data.skin.KuroSkinManager
import java.io.File
import java.text.DateFormat
import java.util.Date

@Composable
internal fun rememberSkinOrThemeFilePicker(
    onThemeApplied: () -> Unit = {},
): ManagedActivityResultLauncher<Array<String>, Uri?> {
    val context = LocalContext.current
    val readErrorText = context.getString(R.string.kuro_file_read_error)
    val invalidJsonText = context.getString(R.string.kuro_invalid_json)
    return rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val bytes = runCatching {
            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        }.getOrNull()
        if (bytes == null) {
            Toast.makeText(context, readErrorText, Toast.LENGTH_SHORT).show()
            return@rememberLauncherForActivityResult
        }
        val isZip = bytes.size >= 2 && bytes[0] == 0x50.toByte() && bytes[1] == 0x4B.toByte()
        if (isZip) {
            val fileName = uri.lastPathSegment?.substringAfterLast('/')?.substringAfterLast(':') ?: "skin.zip"
            KuroSkinManager.installZip(context, bytes, sourceFileName = fileName).onSuccess { installed ->
                Toast.makeText(
                    context,
                    context.getString(R.string.kuro_theme_applied, installed.name),
                    Toast.LENGTH_SHORT,
                ).show()
            }.onFailure { err ->
                Toast.makeText(context, err.message ?: invalidJsonText, Toast.LENGTH_SHORT).show()
            }
        } else {
            CommunityThemeManager.parseThemeFromBytes(bytes).onSuccess { parsed ->
                CommunityThemeManager.applyTheme(parsed)
                Toast.makeText(
                    context,
                    context.getString(R.string.kuro_theme_applied, parsed.name),
                    Toast.LENGTH_SHORT,
                ).show()
                onThemeApplied()
            }.onFailure { err ->
                Toast.makeText(context, err.message ?: invalidJsonText, Toast.LENGTH_SHORT).show()
            }
        }
    }
}

@Composable
internal fun AppearanceModulesHub(
    onOpenSkin: (InstalledSkinPack) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) { KuroSkinManager.init(context) }
    val installedSkins by KuroSkinManager.installedSkins.collectAsStateWithLifecycle()
    val activeSkinId by KuroSkinManager.activeSkinId.collectAsStateWithLifecycle()

    val filePicker = rememberSkinOrThemeFilePicker()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.skin_modules_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )

        installedSkins.forEach { skin ->
            val isActive = activeSkinId == skin.id
            val iconFile = remember(skin.installDir, skin.iconPath) {
                skin.iconPath?.takeIf { it.isNotBlank() }?.let { File(skin.installDir, it) }?.takeIf { it.exists() }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .clickable { onOpenSkin(skin) }
                    .padding(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (iconFile != null) {
                            AsyncImage(
                                model = iconFile,
                                contentDescription = skin.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = skin.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (isActive) Color(0xFF22C55E) else MaterialTheme.colorScheme.outline),
                            )
                            Text(
                                text = stringResource(
                                    if (isActive) R.string.skin_modules_status_on else R.string.skin_modules_status_off,
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            Text(
                                text = stringResource(R.string.skin_modules_version_line, skin.version),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                            )
                        }
                    }
                }
            }
        }

        val strokeColor = MaterialTheme.colorScheme.outlineVariant
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .clip(RoundedCornerShape(20.dp))
                .clickable { filePicker.launch(arrayOf("*/*")) },
            contentAlignment = Alignment.CenterStart,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRoundRect(
                    color = strokeColor,
                    cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx()),
                    style = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f), 0f),
                    ),
                )
            }
            Row(
                modifier = Modifier.padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Text(
                    text = stringResource(R.string.skin_modules_add),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
internal fun SkinModuleDetailView(
    skin: InstalledSkinPack,
    activeSkinId: String?,
    onBack: () -> Unit,
    backTitle: String = stringResource(R.string.skin_modules_back),
) {
    val context = LocalContext.current
    var values by remember(skin.id) { mutableStateOf(KuroSkinManager.getSettingsValues(skin)) }
    val isEnabled = activeSkinId == skin.id
    var confirmingDelete by remember(skin.id) { mutableStateOf(false) }
    val bannerFile = remember(skin.installDir, skin.bannerPath) {
        skin.bannerPath?.takeIf { it.isNotBlank() }?.let { File(skin.installDir, it) }?.takeIf { it.exists() }
    }
    val iconFile = remember(skin.installDir, skin.iconPath) {
        skin.iconPath?.takeIf { it.isNotBlank() }?.let { File(skin.installDir, it) }?.takeIf { it.exists() }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (bannerFile != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(168.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            ) {
                AsyncImage(
                    model = bannerFile,
                    contentDescription = skin.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, MaterialTheme.colorScheme.background.copy(alpha = 0.85f)),
                            ),
                        ),
                )
                if (iconFile != null) {
                    AsyncImage(
                        model = iconFile,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(14.dp)
                            .size(60.dp)
                            .clip(RoundedCornerShape(14.dp)),
                    )
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = skin.name,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(if (isEnabled) Color(0xFF22C55E) else MaterialTheme.colorScheme.outlineVariant),
            )
        }
        if (skin.description.isNotBlank()) {
            Text(
                text = skin.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
        SettingsGroup {
            SettingsRow(
                icon = Icons.Rounded.Check,
                title = stringResource(R.string.skin_modules_enable),
                subtitle = stringResource(R.string.skin_modules_enable_sub),
                trailing = {
                    Switch(
                        checked = isEnabled,
                        onCheckedChange = { next ->
                            if (next) KuroSkinManager.activateSkin(context, skin.id)
                            else KuroSkinManager.deactivateSkin()
                        },
                    )
                },
                onClick = {
                    if (isEnabled) KuroSkinManager.deactivateSkin()
                    else KuroSkinManager.activateSkin(context, skin.id)
                },
            )
            RowDivider()
            SettingsRow(
                icon = Icons.Rounded.Palette,
                title = backTitle,
                subtitle = stringResource(R.string.skin_modules_save_back),
                value = stringResource(R.string.back),
                onClick = onBack,
            )
        }
        SettingsGroup(header = stringResource(R.string.skin_modules_info_header)) {
            if (skin.installedAtMs > 0L) {
                val dateStr = remember(skin.installedAtMs) {
                    DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(skin.installedAtMs))
                }
                SettingsRow(
                    icon = Icons.Rounded.Palette,
                    title = stringResource(R.string.skin_modules_added),
                    value = dateStr,
                    onClick = {},
                )
                RowDivider()
            }
            if (skin.sourceFile.isNotBlank()) {
                SettingsRow(
                    icon = Icons.Rounded.Tune,
                    title = stringResource(R.string.skin_modules_source),
                    value = skin.sourceFile,
                    onClick = {},
                )
                RowDivider()
            }
            SettingsRow(
                icon = Icons.Rounded.Tune,
                title = stringResource(R.string.skin_modules_version),
                value = skin.version,
                onClick = {},
            )
            if (skin.author.isNotBlank()) {
                RowDivider()
                SettingsRow(
                    icon = Icons.Rounded.Person,
                    title = stringResource(R.string.skin_modules_author),
                    value = skin.author,
                    onClick = {},
                )
            }
        }
        if (skin.settings.isNotEmpty()) {
            SettingsGroup(header = stringResource(R.string.skin_modules_options_header)) {
                skin.settings.forEachIndexed { idx, spec ->
                    if (idx > 0) RowDivider()
                    val curVal = values[spec.key] ?: spec.defaultValue
                    if (spec.type.equals("toggle", ignoreCase = true)) {
                        val checked = curVal.equals("true", ignoreCase = true)
                        SettingsRow(
                            icon = Icons.Rounded.Tune,
                            title = spec.label,
                            subtitle = spec.description.ifBlank { null },
                            trailing = {
                                Switch(
                                    checked = checked,
                                    onCheckedChange = { next: Boolean ->
                                        val s = next.toString()
                                        values = values + (spec.key to s)
                                        KuroSkinManager.updateSetting(context, skin.id, spec.key, s)
                                    },
                                )
                            },
                            onClick = {
                                val s = (!checked).toString()
                                values = values + (spec.key to s)
                                KuroSkinManager.updateSetting(context, skin.id, spec.key, s)
                            },
                        )
                    } else if (spec.options.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = spec.label,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            if (spec.description.isNotBlank()) {
                                Text(
                                    text = spec.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                spec.options.forEach { opt ->
                                    val selected = opt.value == curVal
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            values = values + (spec.key to opt.value)
                                            KuroSkinManager.updateSetting(context, skin.id, spec.key, opt.value)
                                        },
                                        label = { Text(opt.label) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        SettingsGroup(header = stringResource(R.string.skin_modules_section)) {
            SettingsRow(
                icon = Icons.Rounded.Delete,
                title = stringResource(R.string.skin_modules_delete),
                subtitle = stringResource(
                    if (isEnabled) R.string.skin_modules_delete_sub_enabled else R.string.skin_modules_delete_sub_disabled,
                ),
                onClick = { confirmingDelete = true },
            )
        }
    }
    if (confirmingDelete) {
        AlertDialog(
            onDismissRequest = { confirmingDelete = false },
            title = { Text(stringResource(R.string.skin_modules_delete_title, skin.name)) },
            text = {
                Text(stringResource(R.string.skin_modules_delete_body))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmingDelete = false
                        KuroSkinManager.deleteSkin(context, skin.id)
                        onBack()
                    },
                ) {
                    Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmingDelete = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
}

