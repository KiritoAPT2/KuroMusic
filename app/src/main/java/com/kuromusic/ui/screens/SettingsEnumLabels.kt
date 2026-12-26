package com.kuromusic.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.kuromusic.R
import com.kuromusic.data.settings.AppBarCornerStyle
import com.kuromusic.data.settings.AppBarLabelMode
import com.kuromusic.data.settings.AppBarSize
import com.kuromusic.data.settings.AppBarStyle
import com.kuromusic.data.settings.AppFont
import com.kuromusic.data.settings.BuiltInPlayerSkin
import com.kuromusic.data.settings.HomeHeaderStyle
import com.kuromusic.data.settings.KuroTheme
import com.kuromusic.data.settings.MiniPlayerControlsMode
import com.kuromusic.data.settings.PlayerBottomBarStyle
import com.kuromusic.data.settings.PlayerControlsStyle
import com.kuromusic.data.settings.PlayerCoverStyle
import com.kuromusic.data.settings.PlayerLayoutStyle
import com.kuromusic.data.settings.PlayerSeekBarStyle
import com.kuromusic.data.settings.SongMenuStyle
import com.kuromusic.data.settings.StartTab

/*
 * Localised labels for the settings enums. The enum fields carry the English
 * base text for non-UI callers; every Composable surface goes through these
 * helpers so the UI follows the selected language rather than a hardcoded one.
 */

@Composable
internal fun KuroTheme.localizedLabel(): String = stringResource(
    when (this) {
        KuroTheme.NEON -> R.string.kuro_theme_label_neon
        KuroTheme.PASTEL_ROSE -> R.string.kuro_theme_label_pastel_rose
        KuroTheme.PASTEL_MINT -> R.string.kuro_theme_label_pastel_mint
        KuroTheme.ELECTRIC_CYAN -> R.string.kuro_theme_label_electric_cyan
        KuroTheme.ELECTRIC_CRIMSON -> R.string.kuro_theme_label_electric_crimson
        KuroTheme.GOLD -> R.string.kuro_theme_label_gold
        KuroTheme.MONO -> R.string.kuro_theme_label_mono
        KuroTheme.CUSTOM -> R.string.kuro_theme_label_custom
    },
)

@Composable
internal fun KuroTheme.localizedGroup(): String = stringResource(
    when (group) {
        "pastel" -> R.string.kuro_theme_group_pastel
        "electric" -> R.string.kuro_theme_group_electric
        "universal" -> R.string.kuro_theme_group_universal
        "custom" -> R.string.kuro_theme_group_custom
        else -> R.string.kuro_theme_group_default
    },
)

@Composable
internal fun AppBarStyle.localizedLabel(): String = stringResource(
    when (this) {
        AppBarStyle.KURO_PILL -> R.string.kuro_appbar_pill_label
        AppBarStyle.CLASSIC -> R.string.kuro_appbar_classic_label
        AppBarStyle.SPLIT_DOCK -> R.string.kuro_appbar_split_label
        AppBarStyle.FULL_BAR -> R.string.kuro_appbar_full_label
        AppBarStyle.FULL_ROUNDED -> R.string.kuro_appbar_rounded_label
        AppBarStyle.SQUARE_DOCK -> R.string.kuro_appbar_square_label
        AppBarStyle.NEON_GLOW -> R.string.kuro_appbar_pulse_label
        AppBarStyle.COMPACT -> R.string.kuro_appbar_minimal_label
        AppBarStyle.MODERN_DOCK -> R.string.kuro_appbar_eclipse_label
    },
)

@Composable
internal fun AppBarStyle.localizedDescription(): String = stringResource(
    when (this) {
        AppBarStyle.KURO_PILL -> R.string.kuro_appbar_pill_desc
        AppBarStyle.CLASSIC -> R.string.kuro_appbar_classic_desc
        AppBarStyle.SPLIT_DOCK -> R.string.kuro_appbar_split_desc
        AppBarStyle.FULL_BAR -> R.string.kuro_appbar_full_desc
        AppBarStyle.FULL_ROUNDED -> R.string.kuro_appbar_rounded_desc
        AppBarStyle.SQUARE_DOCK -> R.string.kuro_appbar_square_desc
        AppBarStyle.NEON_GLOW -> R.string.kuro_appbar_pulse_desc
        AppBarStyle.COMPACT -> R.string.kuro_appbar_minimal_desc
        AppBarStyle.MODERN_DOCK -> R.string.kuro_appbar_eclipse_desc
    },
)

@Composable
internal fun AppBarSize.localizedLabel(): String = stringResource(
    when (this) {
        AppBarSize.COMPACT -> R.string.kuro_appbar_size_compact
        AppBarSize.NORMAL -> R.string.kuro_appbar_size_normal
        AppBarSize.LARGE -> R.string.kuro_appbar_size_large
    },
)

@Composable
internal fun AppBarCornerStyle.localizedLabel(): String = stringResource(
    when (this) {
        AppBarCornerStyle.AUTO -> R.string.kuro_appbar_corner_auto
        AppBarCornerStyle.PILL -> R.string.kuro_appbar_corner_pill
        AppBarCornerStyle.SOFT -> R.string.kuro_appbar_corner_soft
        AppBarCornerStyle.DOCK -> R.string.kuro_appbar_corner_dock
    },
)

@Composable
internal fun AppBarLabelMode.localizedLabel(): String = stringResource(
    when (this) {
        AppBarLabelMode.AUTO -> R.string.kuro_appbar_labels_auto
        AppBarLabelMode.ALWAYS -> R.string.kuro_appbar_labels_always
        AppBarLabelMode.ACTIVE_ONLY -> R.string.kuro_appbar_labels_active
        AppBarLabelMode.HIDDEN -> R.string.kuro_appbar_labels_hidden
    },
)

@Composable
internal fun MiniPlayerControlsMode.localizedLabel(): String = stringResource(
    when (this) {
        MiniPlayerControlsMode.NONE -> R.string.kuro_miniplayer_controls_classic
        MiniPlayerControlsMode.REPEAT -> R.string.kuro_miniplayer_controls_repeat
        MiniPlayerControlsMode.SHUFFLE -> R.string.kuro_miniplayer_controls_shuffle
        MiniPlayerControlsMode.BOTH -> R.string.kuro_miniplayer_controls_both
    },
)

@Composable
internal fun StartTab.localizedLabel(): String = stringResource(
    when (this) {
        StartTab.HOME -> R.string.home
        StartTab.EXPLORE -> R.string.explore
        StartTab.RADIO -> R.string.radio
        StartTab.LIBRARY -> R.string.library
        StartTab.SEARCH -> R.string.search
    },
)

@Composable
internal fun AppFont.localizedLabel(): String = stringResource(
    when (this) {
        AppFont.DEFAULT -> R.string.font_default
        AppFont.LEGACY -> R.string.font_legacy
        AppFont.SYSTEM -> R.string.font_system
        AppFont.SERIF -> R.string.font_serif
        AppFont.MONO -> R.string.font_mono
        AppFont.CURSIVE -> R.string.font_cursive
        AppFont.CUSTOM -> R.string.font_custom
    },
)

@Composable
internal fun AppFont.localizedDescription(): String = stringResource(
    when (this) {
        AppFont.DEFAULT -> R.string.font_default_subtitle
        AppFont.LEGACY -> R.string.font_legacy_subtitle
        AppFont.SYSTEM -> R.string.font_system_subtitle
        AppFont.SERIF -> R.string.font_serif_subtitle
        AppFont.MONO -> R.string.font_mono_subtitle
        AppFont.CURSIVE -> R.string.font_cursive_subtitle
        AppFont.CUSTOM -> R.string.font_custom_subtitle
    },
)

@Composable
internal fun HomeHeaderStyle.localizedLabel(): String = stringResource(
    when (this) {
        HomeHeaderStyle.AURORA -> R.string.kuro_home_aurora
        HomeHeaderStyle.TOP_GLOW_CAROUSEL -> R.string.kuro_home_top_glow
        HomeHeaderStyle.HERO_AURORA -> R.string.kuro_home_hero_aurora
    },
)

@Composable
internal fun HomeHeaderStyle.localizedDescription(): String = stringResource(
    when (this) {
        HomeHeaderStyle.AURORA -> R.string.kuro_home_aurora_sub
        HomeHeaderStyle.TOP_GLOW_CAROUSEL -> R.string.kuro_home_top_glow_sub
        HomeHeaderStyle.HERO_AURORA -> R.string.kuro_home_hero_aurora_sub
    },
)

@Composable
internal fun PlayerCoverStyle.localizedLabel(): String = stringResource(
    when (this) {
        PlayerCoverStyle.CLASSIC -> R.string.kuro_cover_classic
        PlayerCoverStyle.EDGE_TO_EDGE -> R.string.kuro_cover_edge
        PlayerCoverStyle.VINYL -> R.string.kuro_cover_vinyl
    },
)

@Composable
internal fun PlayerCoverStyle.localizedDescription(): String = stringResource(
    when (this) {
        PlayerCoverStyle.CLASSIC -> R.string.kuro_cover_classic_sub
        PlayerCoverStyle.EDGE_TO_EDGE -> R.string.kuro_cover_edge_sub
        PlayerCoverStyle.VINYL -> R.string.kuro_cover_vinyl_sub
    },
)

@Composable
internal fun SongMenuStyle.localizedLabel(): String = stringResource(
    when (this) {
        SongMenuStyle.LIST -> R.string.kuro_menu_list
        SongMenuStyle.GRID -> R.string.kuro_menu_grid
    },
)

@Composable
internal fun SongMenuStyle.localizedDescription(): String = stringResource(
    when (this) {
        SongMenuStyle.LIST -> R.string.kuro_menu_list_sub
        SongMenuStyle.GRID -> R.string.kuro_menu_grid_sub
    },
)

@Composable
internal fun PlayerSeekBarStyle.localizedLabel(): String = stringResource(
    when (this) {
        PlayerSeekBarStyle.CLASSIC -> R.string.kuro_seek_classic_label
        PlayerSeekBarStyle.SPOTIFY_PILL -> R.string.kuro_seek_pill_label
        PlayerSeekBarStyle.YOUTUBE_DOT -> R.string.kuro_seek_dot_label
        PlayerSeekBarStyle.THIN -> R.string.kuro_seek_minimal_label
        PlayerSeekBarStyle.GLOW -> R.string.kuro_seek_neon_label
        PlayerSeekBarStyle.WAVE -> R.string.kuro_seek_wave_label
    },
)

@Composable
internal fun PlayerSeekBarStyle.localizedDescription(): String = stringResource(
    when (this) {
        PlayerSeekBarStyle.CLASSIC -> R.string.kuro_seek_classic_desc
        PlayerSeekBarStyle.SPOTIFY_PILL -> R.string.kuro_seek_pill_desc
        PlayerSeekBarStyle.YOUTUBE_DOT -> R.string.kuro_seek_dot_desc
        PlayerSeekBarStyle.THIN -> R.string.kuro_seek_minimal_desc
        PlayerSeekBarStyle.GLOW -> R.string.kuro_seek_neon_desc
        PlayerSeekBarStyle.WAVE -> R.string.kuro_seek_wave_desc
    },
)

@Composable
internal fun PlayerControlsStyle.localizedLabel(): String = stringResource(
    when (this) {
        PlayerControlsStyle.CLASSIC -> R.string.kuro_controls_classic_label
        PlayerControlsStyle.PILL_ACCENT -> R.string.kuro_controls_capsule_label
        PlayerControlsStyle.SPOTIFY_CIRCLE -> R.string.kuro_controls_contrast_label
        PlayerControlsStyle.CIRCLE_GLASS -> R.string.kuro_controls_glass_label
        PlayerControlsStyle.SQUIRCLE_PRO -> R.string.kuro_controls_studio_label
    },
)

@Composable
internal fun PlayerControlsStyle.localizedDescription(): String = stringResource(
    when (this) {
        PlayerControlsStyle.CLASSIC -> R.string.kuro_controls_classic_desc
        PlayerControlsStyle.PILL_ACCENT -> R.string.kuro_controls_capsule_desc
        PlayerControlsStyle.SPOTIFY_CIRCLE -> R.string.kuro_controls_contrast_desc
        PlayerControlsStyle.CIRCLE_GLASS -> R.string.kuro_controls_glass_desc
        PlayerControlsStyle.SQUIRCLE_PRO -> R.string.kuro_controls_studio_desc
    },
)

@Composable
internal fun PlayerLayoutStyle.localizedLabel(): String = stringResource(
    when (this) {
        PlayerLayoutStyle.CLASSIC -> R.string.kuro_layout_classic_label
        PlayerLayoutStyle.STUDIO -> R.string.kuro_layout_studio_label
    },
)

@Composable
internal fun PlayerLayoutStyle.localizedSubtitle(): String = stringResource(
    when (this) {
        PlayerLayoutStyle.CLASSIC -> R.string.kuro_layout_classic_sub
        PlayerLayoutStyle.STUDIO -> R.string.kuro_layout_studio_sub
    },
)

@Composable
internal fun PlayerBottomBarStyle.localizedLabel(): String = stringResource(
    when (this) {
        PlayerBottomBarStyle.VOLUME -> R.string.kuro_bottom_volume
        PlayerBottomBarStyle.UP_NEXT_STACK -> R.string.kuro_bottom_up_next
    },
)

@Composable
internal fun BuiltInPlayerSkin.localizedLabel(): String = when (id) {
    "kuro_classic" -> stringResource(R.string.kuro_skin_classic_name)
    "kuro_velvet" -> stringResource(R.string.kuro_skin_velvet_name)
    "kuro_crimson" -> stringResource(R.string.kuro_skin_crimson_name)
    "kuro_obsidian" -> stringResource(R.string.kuro_skin_obsidian_name)
    "kuro_aurora" -> stringResource(R.string.kuro_skin_aurora_name)
    "kuro_vinyl" -> stringResource(R.string.kuro_skin_vinyl_name)
    else -> name
}

@Composable
internal fun BuiltInPlayerSkin.localizedSubtitle(): String = when (id) {
    "kuro_classic" -> stringResource(R.string.kuro_skin_classic_sub)
    "kuro_velvet" -> stringResource(R.string.kuro_skin_velvet_sub)
    "kuro_crimson" -> stringResource(R.string.kuro_skin_crimson_sub)
    "kuro_obsidian" -> stringResource(R.string.kuro_skin_obsidian_sub)
    "kuro_aurora" -> stringResource(R.string.kuro_skin_aurora_sub)
    "kuro_vinyl" -> stringResource(R.string.kuro_skin_vinyl_sub)
    else -> subtitle
}
