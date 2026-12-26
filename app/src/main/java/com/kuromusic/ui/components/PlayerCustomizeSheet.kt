package com.kuromusic.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kuromusic.R
import com.kuromusic.data.settings.AppSettings
import com.kuromusic.data.settings.BuiltInPlayerSkin
import com.kuromusic.data.settings.PlayerBottomBarStyle
import com.kuromusic.data.settings.PlayerControlsStyle
import com.kuromusic.data.settings.PlayerCoverStyle
import com.kuromusic.data.settings.PlayerEditSection
import com.kuromusic.data.settings.PlayerLayoutStyle
import com.kuromusic.data.settings.PlayerQuickAction
import com.kuromusic.data.settings.PlayerSeekBarStyle
import com.kuromusic.data.settings.PlayerSkinPresets
import com.kuromusic.data.settings.PlayerTheme
import com.kuromusic.ui.screens.localizedLabel
import kotlin.math.roundToInt

/**
 * Mochy-style Studio overlay opened by long-pressing the expanded player:
 * starts in the "Estilos" style picker (with Editar / Establecer) and
 * transitions into the zoomed zone-by-zone "Editar Reproductor" editor.
 */
@Composable
fun PlayerCustomizeOverlay(
    selectedSection: PlayerEditSection,
    onSelectSection: (PlayerEditSection) -> Unit,
    onDismiss: () -> Unit,
) {
    val visible = selectedSection != PlayerEditSection.NONE
    var editingDetails by remember(visible) { mutableStateOf(false) }

    BackHandler(enabled = visible) {
        if (editingDetails) {
            editingDetails = false
            onSelectSection(PlayerEditSection.SKINS)
        } else {
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Swipe horizontally anywhere above the dock when in Estilos carousel
            if (!editingDetails) {
                var dragSum = 0f
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 72.dp, bottom = 128.dp)
                        .pointerInput(Unit) {
                            detectHorizontalDragGestures(
                                onDragStart = { dragSum = 0f },
                                onHorizontalDrag = { _, dragAmount -> dragSum += dragAmount },
                                onDragEnd = {
                                    val entries = PlayerLayoutStyle.entries
                                    val curIdx = entries.indexOf(AppSettings.playerLayoutStyle.value)
                                    if (dragSum < -70f && curIdx < entries.lastIndex) {
                                        AppSettings.setPlayerLayoutStyle(entries[curIdx + 1])
                                    } else if (dragSum > 70f && curIdx > 0) {
                                        AppSettings.setPlayerLayoutStyle(entries[curIdx - 1])
                                    }
                                    dragSum = 0f
                                },
                            )
                        },
                )
            }

            // Top bar ("Estilos" or "Editar Reproductor")
            StudioTopHeader(
                editingDetails = editingDetails,
                onBack = {
                    if (editingDetails) {
                        editingDetails = false
                        onSelectSection(PlayerEditSection.SKINS)
                    } else {
                        onDismiss()
                    }
                },
            )

            // Interactive outline hotspots when in "Editar Reproductor" overview
            if (editingDetails && selectedSection == PlayerEditSection.SKINS) {
                StudioZoneOutlines(
                    onSelectZone = onSelectSection,
                )
            }

            // Bottom dock (Estilos picker OR section editor)
            AnimatedVisibility(
                visible = visible,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter),
            ) {
                if (!editingDetails) {
                    StylesCarouselDock(
                        onEdit = {
                            editingDetails = true
                            onSelectSection(PlayerEditSection.SKINS)
                        },
                        onApply = onDismiss,
                    )
                } else {
                    PlayerCustomizePanel(
                        selectedSection = selectedSection,
                        onSelectSection = onSelectSection,
                        onDismiss = onDismiss,
                    )
                }
            }
        }
    }
}

@Composable
private fun StudioTopHeader(
    editingDetails: Boolean,
    onBack: () -> Unit,
) {
    val layoutStyle by AppSettings.playerLayoutStyle.collectAsStateWithLifecycle()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .displayCutoutPadding()
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.14f))
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = stringResource(R.string.back),
                tint = Color.White,
                modifier = Modifier.size(22.dp),
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(
                    if (editingDetails) R.string.player_studio_title_edit else R.string.player_studio_title_styles,
                ),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
            )
            Text(
                text = if (editingDetails) {
                    stringResource(R.string.player_studio_hint_edit)
                } else {
                    layoutStyle.localizedLabel()
                },
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.70f),
            )
        }
        Spacer(Modifier.size(36.dp))
    }
}

@Composable
private fun StudioZoneOutlines(
    onSelectZone: (PlayerEditSection) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(top = 104.dp, bottom = 186.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ZoneFrame(
            label = stringResource(R.string.player_studio_zone_cover),
            modifier = Modifier
                .fillMaxWidth(0.58f)
                .weight(0.46f),
            onClick = { onSelectZone(PlayerEditSection.COVER) },
        )
        ZoneFrame(
            label = stringResource(R.string.player_studio_zone_bar),
            modifier = Modifier
                .fillMaxWidth(0.58f)
                .weight(0.20f),
            onClick = { onSelectZone(PlayerEditSection.SEEKBAR) },
        )
        ZoneFrame(
            label = stringResource(R.string.player_studio_zone_controls),
            modifier = Modifier
                .fillMaxWidth(0.58f)
                .weight(0.18f),
            onClick = { onSelectZone(PlayerEditSection.CONTROLS) },
        )
        ZoneFrame(
            label = stringResource(R.string.player_studio_zone_bottom),
            modifier = Modifier
                .fillMaxWidth(0.58f)
                .weight(0.16f),
            onClick = { onSelectZone(PlayerEditSection.BOTTOM_BAR) },
        )
    }
}

@Composable
private fun ZoneFrame(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .border(1.5.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
            .background(Color.White.copy(alpha = 0.04f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.BottomEnd,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = Color.White.copy(alpha = 0.88f),
            modifier = Modifier
                .padding(8.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.55f))
                .padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun StylesCarouselDock(
    onEdit: () -> Unit,
    onApply: () -> Unit,
) {
    val layoutStyle by AppSettings.playerLayoutStyle.collectAsStateWithLifecycle()
    val styles = PlayerLayoutStyle.entries

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(top = 8.dp, bottom = 18.dp, start = 20.dp, end = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Pager dots (tap any dot or swipe the card above to switch styles)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            styles.forEach { style ->
                Box(
                    modifier = Modifier
                        .size(if (style == layoutStyle) 8.dp else 6.dp)
                        .clip(CircleShape)
                        .background(
                            if (style == layoutStyle) Color.White else Color.White.copy(alpha = 0.30f),
                        )
                        .clickable { AppSettings.setPlayerLayoutStyle(style) },
                )
            }
        }

        // Mochy-style Editar / Establecer buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f))
                    .clickable(onClick = onEdit),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.player_studio_edit),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.24f))
                    .clickable(onClick = onApply),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.player_studio_set),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                )
            }
        }
    }
}

@Composable
private fun PlayerCustomizePanel(
    selectedSection: PlayerEditSection,
    onSelectSection: (PlayerEditSection) -> Unit,
    onDismiss: () -> Unit,
) {
    val playerTheme by AppSettings.playerTheme.collectAsStateWithLifecycle()
    val coverStyle by AppSettings.playerCoverStyle.collectAsStateWithLifecycle()
    val fullBleedArtwork by AppSettings.fullBleedArtwork.collectAsStateWithLifecycle()
    val bottomBarStyle by AppSettings.playerBottomBarStyle.collectAsStateWithLifecycle()
    val hideVolumeBar by AppSettings.hideVolumeBar.collectAsStateWithLifecycle()
    val coverRadiusDp by AppSettings.coverCornerRadiusDp.collectAsStateWithLifecycle()
    val seekBarStyle by AppSettings.playerSeekBarStyle.collectAsStateWithLifecycle()
    val controlsStyle by AppSettings.playerControlsStyle.collectAsStateWithLifecycle()
    val quickAction by AppSettings.playerQuickAction.collectAsStateWithLifecycle()
    val primary = MaterialTheme.colorScheme.primary

    val sections = listOf(
        PlayerEditSection.SKINS to stringResource(R.string.player_studio_section_presets),
        PlayerEditSection.BACKGROUND to stringResource(R.string.player_studio_section_background),
        PlayerEditSection.COVER to stringResource(R.string.player_studio_section_cover),
        PlayerEditSection.SEEKBAR to stringResource(R.string.player_studio_section_bar),
        PlayerEditSection.CONTROLS to stringResource(R.string.player_studio_section_controls),
        PlayerEditSection.BOTTOM_BAR to stringResource(R.string.player_studio_section_bottom),
        PlayerEditSection.QUICK_ACTION to stringResource(R.string.player_studio_section_button),
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            )
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .background(Color(0xEB121218))
            .border(
                width = 0.75.dp,
                color = Color.White.copy(alpha = 0.14f),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            )
            .navigationBarsPadding()
            .padding(top = 10.dp, bottom = 16.dp),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .width(36.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.28f)),
        )
        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                sections.forEach { (section, label) ->
                    val active = section == selectedSection
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (active) Color.White else Color.White.copy(alpha = 0.10f))
                            .clickable { onSelectSection(section) }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) Color.Black else Color.White.copy(alpha = 0.85f),
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(primary)
                    .clickable(onClick = onDismiss)
                    .padding(horizontal = 14.dp, vertical = 7.dp),
            ) {
                Text(
                    text = stringResource(R.string.done),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        AnimatedContent(
            targetState = selectedSection,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "studioSection",
        ) { section ->
            when (section) {
                PlayerEditSection.SKINS -> {
                    val accentColor by AppSettings.customPrimaryColor.collectAsStateWithLifecycle()
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.player_studio_presets_header),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.72f),
                            modifier = Modifier.padding(horizontal = 20.dp),
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            PlayerSkinPresets.builtIn.forEach { skin: BuiltInPlayerSkin ->
                                val isActive = playerTheme == skin.playerTheme &&
                                    coverStyle == skin.coverStyle &&
                                    seekBarStyle == skin.seekBarStyle &&
                                    controlsStyle == skin.controlsStyle &&
                                    accentColor == skin.accentHex
                                Row(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(
                                            if (isActive) Color(skin.accentHex).copy(alpha = 0.28f)
                                            else Color.White.copy(alpha = 0.10f),
                                        )
                                        .border(
                                            width = if (isActive) 1.25.dp else 0.75.dp,
                                            color = if (isActive) Color(skin.accentHex) else Color.White.copy(alpha = 0.16f),
                                            shape = CircleShape,
                                        )
                                        .clickable { PlayerSkinPresets.apply(skin) }
                                        .padding(horizontal = 14.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(Color(skin.accentHex)),
                                    )
                                    Text(
                                        text = skin.localizedLabel(),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                    }
                }

                PlayerEditSection.BACKGROUND -> {
                    CustomizeChipRow(
                        title = stringResource(R.string.player_studio_background_title),
                        options = PlayerTheme.entries,
                        selected = playerTheme,
                        label = { theme ->
                            when (theme) {
                                PlayerTheme.DEFAULT -> stringResource(R.string.player_theme_default)
                                PlayerTheme.SIMPLE -> stringResource(R.string.player_theme_simple)
                                PlayerTheme.DARK_GRADIENT -> stringResource(R.string.kuro_player_theme_dark_gradient)
                                PlayerTheme.OLED -> stringResource(R.string.kuro_player_theme_oled)
                                PlayerTheme.LEGACY -> stringResource(R.string.player_theme_legacy)
                                PlayerTheme.COVER_GRADIENT -> stringResource(R.string.player_theme_cover_gradient)
                            }
                        },
                        onSelect = AppSettings::setPlayerTheme,
                    )
                }

                PlayerEditSection.COVER -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        CustomizeChipRow(
                            title = stringResource(R.string.player_studio_cover_title),
                            options = PlayerCoverStyle.entries,
                            selected = coverStyle,
                            label = { style ->
                                when (style) {
                                    PlayerCoverStyle.CLASSIC -> stringResource(R.string.kuro_cover_classic)
                                    PlayerCoverStyle.EDGE_TO_EDGE -> stringResource(R.string.kuro_cover_edge)
                                    PlayerCoverStyle.VINYL -> stringResource(R.string.kuro_cover_vinyl)
                                }
                            },
                            onSelect = AppSettings::setPlayerCoverStyle,
                        )
                        if (coverStyle == PlayerCoverStyle.CLASSIC) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = stringResource(R.string.player_studio_full_bleed),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                )
                                Switch(
                                    checked = fullBleedArtwork,
                                    onCheckedChange = AppSettings::setFullBleedArtwork,
                                )
                            }
                            if (!fullBleedArtwork) {
                                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = stringResource(R.string.kuro_cover_corner_radius),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White.copy(alpha = 0.72f),
                                        )
                                        Text(
                                            text = "${coverRadiusDp}dp",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = primary,
                                        )
                                    }
                                    Slider(
                                        value = coverRadiusDp.toFloat(),
                                        onValueChange = { AppSettings.setCoverCornerRadiusDp(it.roundToInt()) },
                                        valueRange = 0f..32f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = primary,
                                            activeTrackColor = primary,
                                            inactiveTrackColor = Color.White.copy(alpha = 0.2f),
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }

                PlayerEditSection.SEEKBAR -> {
                    CustomizeChipRow(
                        title = stringResource(R.string.player_studio_seek_title),
                        options = PlayerSeekBarStyle.entries,
                        selected = seekBarStyle,
                        label = { it.localizedLabel() },
                        onSelect = AppSettings::setPlayerSeekBarStyle,
                    )
                }

                PlayerEditSection.CONTROLS -> {
                    CustomizeChipRow(
                        title = stringResource(R.string.player_studio_controls_title),
                        options = PlayerControlsStyle.entries,
                        selected = controlsStyle,
                        label = { it.localizedLabel() },
                        onSelect = AppSettings::setPlayerControlsStyle,
                    )
                }

                PlayerEditSection.BOTTOM_BAR -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        CustomizeChipRow(
                            title = stringResource(R.string.kuro_app_bar_style),
                            options = PlayerBottomBarStyle.entries,
                            selected = bottomBarStyle,
                            label = { style -> style.localizedLabel() },
                            onSelect = AppSettings::setPlayerBottomBarStyle,
                        )
                        if (bottomBarStyle == PlayerBottomBarStyle.VOLUME) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = stringResource(R.string.player_studio_show_volume_bar),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.9f),
                                )
                                Switch(
                                    checked = !hideVolumeBar,
                                    onCheckedChange = { AppSettings.setHideVolumeBar(!it) },
                                )
                            }
                        }
                    }
                }

                PlayerEditSection.QUICK_ACTION -> {
                    CustomizeChipRow(
                        title = stringResource(R.string.player_studio_quick_action_title),
                        options = PlayerQuickAction.entries,
                        selected = quickAction,
                        label = { action ->
                            when (action) {
                                PlayerQuickAction.DOWNLOAD -> stringResource(R.string.kuro_qa_download)
                                PlayerQuickAction.ADD_TO_PLAYLIST -> stringResource(R.string.kuro_qa_playlist)
                                PlayerQuickAction.SHARE -> stringResource(R.string.kuro_qa_share)
                                PlayerQuickAction.LYRICS -> stringResource(R.string.kuro_qa_lyrics)
                                PlayerQuickAction.SLEEP_TIMER -> stringResource(R.string.kuro_qa_sleep_timer)
                                PlayerQuickAction.NONE -> stringResource(R.string.kuro_qa_none)
                            }
                        },
                        onSelect = AppSettings::setPlayerQuickAction,
                    )
                }

                PlayerEditSection.NONE -> Unit
            }
        }
    }
}

@Composable
private fun <T> CustomizeChipRow(
    title: String,
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
) {
    val primary = MaterialTheme.colorScheme.primary
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.72f),
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            options.forEach { option ->
                val isSelected = option == selected
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (isSelected) primary else Color.White.copy(alpha = 0.10f),
                        )
                        .border(
                            width = 0.75.dp,
                            color = if (isSelected) primary else Color.White.copy(alpha = 0.16f),
                            shape = CircleShape,
                        )
                        .clickable { onSelect(option) }
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                ) {
                    Text(
                        text = label(option),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (isSelected) Color.Black else Color.White,
                    )
                }
            }
        }
    }
}
