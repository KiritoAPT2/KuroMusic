package com.kuromusic.data.settings

/**
 * Stream bitrate ceiling on the YouTube fallback path — MEDIUM, HIGH and
 * LOSSLESS all mean "whatever the best available Opus format is" there; what
 * actually tells them apart is which other sources are allowed to answer
 * *before* YouTube gets asked. That part is [permits], and the rungs read:
 *
 * - [LOSSLESS] — the user's own addons, Monochrome and JioSaavn all asked.
 * - [HIGH] — the lossless sources skipped, JioSaavn asked.
 * - [MEDIUM] and [LOW] — everything else skipped; YouTube's own Opus ladder
 *   is all there is, capped at [maxKbps].
 *
 * [hourly] is what the ceiling costs in data over an hour of listening, which
 * is the only part of this a user actually cares about on a metered plan.
 */
enum class AudioQuality(
    val maxKbps: Int,
    val label: String,
    val detail: String,
    val hourly: String,
) {
    LOW(64, "Low", "~64 kbps · smallest download", "29 MB/hr"),
    MEDIUM(Int.MAX_VALUE, "Medium", "Best available · ~171 kbps Opus", "77 MB/hr"),
    HIGH(Int.MAX_VALUE, "High", "JioSaavn up to 320kbps, YouTube fallback", "144 MB/hr"),
    LOSSLESS(Int.MAX_VALUE, "Lossless", "Addons, Monochrome + JioSaavn, bit-exact where available", "300+ MB/hr"),
    ;
}

/** What the phone's main player stands on, below the artwork. */
enum class PlayerTheme {
    /** The artwork's own colours hung off its bottom edge, as a mesh. */
    DEFAULT,

    /** v1.5's four quantised blobs, drifting behind the whole screen. */
    LEGACY,

    /** The cover blurred across the whole screen, as the lyrics and queue are. */
    SIMPLE,

    /** Pure black OLED background for maximum contrast and battery savings. */
    OLED,

    /** Subtle dark vertical gradient backdrop. */
    DARK_GRADIENT,

    /** The cover blurred across the screen, its edges breathing in a slow liquid warp. */
    COVER_GRADIENT,
}

/** Visual style of the artwork in the expanded player. */
enum class PlayerCoverStyle(val label: String, val description: String) {
    CLASSIC("Classic", "Centered cover with soft corners"),
    EDGE_TO_EDGE("Edge to edge", "Large cover, nearly edge to edge"),
    VINYL("Spinning vinyl", "Circular spinning disc with a center label"),
}

/** Visual layout of the song / player actions menu. */
enum class SongMenuStyle(val label: String, val description: String) {
    LIST("Classic (List)", "Traditional vertical list"),
    GRID("Grid", "Quick buttons in a 3-column grid"),
}

/** The surface that was last open inside the expanded player. */
enum class LastPlayerScreen {
    MAIN,
    LYRICS,
    QUEUE,
}

/** Visual style of the progress scrubber in the expanded player. */
enum class PlayerSeekBarStyle(val label: String, val description: String) {
    CLASSIC("Kuro Classic", "Original soft capsule bar"),
    SPOTIFY_PILL("Kuro Capsule", "Thick bar with gradient and defined border"),
    YOUTUBE_DOT("Kuro Dot", "Stylized line with a visible indicator dot"),
    THIN("Kuro Minimal", "Ultra-thin, elegant line"),
    GLOW("Kuro Neon", "Glowing gradient with an aura on the thumb"),
    WAVE("Kuro Wave", "Dynamic equalizer-style bars"),
}

/** Visual style of the Play/Pause and Skip buttons in the expanded player. */
enum class PlayerControlsStyle(val label: String, val description: String) {
    CLASSIC("Kuro Classic", "Clean icons with no background (original)"),
    PILL_ACCENT("Kuro Capsule", "Capsule Play button with theme gradient"),
    SPOTIFY_CIRCLE("Kuro Contrast", "Solid white high-contrast circular Play button"),
    CIRCLE_GLASS("Kuro Glass", "Translucent circular buttons with border"),
    SQUIRCLE_PRO("Kuro Studio", "Rounded square buttons with a studio look"),
}

/** Visual style of the Home screen header and background. */
enum class HomeHeaderStyle {
    AURORA,
    TOP_GLOW_CAROUSEL,
    HERO_AURORA,
}

/** Action assigned to the customizable quick glass button in the expanded player. */
enum class PlayerQuickAction {
    DOWNLOAD,
    ADD_TO_PLAYLIST,
    SHARE,
    LYRICS,
    SLEEP_TIMER,
    NONE,
}

/** Active focus region when editing the player via long-press studio mode. */
enum class PlayerEditSection {
    NONE,
    SKINS,
    BACKGROUND,
    COVER,
    SEEKBAR,
    CONTROLS,
    BOTTOM_BAR,
    QUICK_ACTION,
}

/** Bottom area layout in the expanded player: Volume + Actions or Up Next card stack. */
enum class PlayerBottomBarStyle {
    VOLUME,
    UP_NEXT_STACK,
}

/** Overall expanded player layout skin: Classic (original) or Studio (compact pills). */
enum class PlayerLayoutStyle(val label: String, val subtitle: String) {
    CLASSIC("Kuro Classic", "The original KuroMusic player"),
    STUDIO("Kuro Studio", "Large cover, compact bar and bottom pills"),
}
