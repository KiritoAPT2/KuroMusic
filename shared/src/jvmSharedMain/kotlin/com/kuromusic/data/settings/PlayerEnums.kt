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
    CLASSIC("Clásica", "Carátula centrada con esquinas suaves"),
    EDGE_TO_EDGE("Amplia", "Carátula grande casi de borde a borde"),
    VINYL("Vinilo giratorio", "Disco circular giratorio con etiqueta central"),
}

/** Visual layout of the song / player actions menu. */
enum class SongMenuStyle(val label: String, val description: String) {
    LIST("Clásico (Lista)", "Lista vertical tradicional"),
    GRID("Cuadrícula (Grid)", "Botones rápidos en cuadrícula de 3 columnas"),
}

/** The surface that was last open inside the expanded player. */
enum class LastPlayerScreen {
    MAIN,
    LYRICS,
    QUEUE,
}

/** Visual style of the progress scrubber in the expanded player. */
enum class PlayerSeekBarStyle(val label: String, val description: String) {
    CLASSIC("Kuro Clásica", "Barra cápsula suave original"),
    SPOTIFY_PILL("Kuro Cápsula", "Barra gruesa con degradado y borde definido"),
    YOUTUBE_DOT("Kuro Punto", "Línea estilizada con punto indicador visible"),
    THIN("Kuro Minimal", "Línea ultrafina y elegante"),
    GLOW("Kuro Neón", "Degradado luminoso con aura en el cabezal"),
    WAVE("Kuro Onda", "Barras dinámicas estilo ecualizador"),
}

/** Visual style of the Play/Pause and Skip buttons in the expanded player. */
enum class PlayerControlsStyle(val label: String, val description: String) {
    CLASSIC("Kuro Clásico", "Iconos limpios sin fondo (original)"),
    PILL_ACCENT("Kuro Cápsula", "Botón Play en cápsula con degradado del tema"),
    SPOTIFY_CIRCLE("Kuro Contraste", "Play circular sólido blanco de alto contraste"),
    CIRCLE_GLASS("Kuro Cristal", "Botones en círculos translúcidos con borde"),
    SQUIRCLE_PRO("Kuro Estudio", "Botones cuadrados redondeados estilo estudio"),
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
    CLASSIC("Kuro Clásico", "El reproductor original de KuroMusic"),
    STUDIO("Kuro Estudio", "Carátula amplia, barra compacta y píldoras inferiores"),
}
