package com.kuromusic.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.kuromusic.R
import com.kuromusic.data.settings.AppFont
import com.kuromusic.data.settings.AppSettings
import com.kuromusic.data.settings.KuroTheme

// Apple Music's signature red. No longer the primary accent, but kept for the
// spots (Replay's rank badge) that want that specific red regardless of theme.
val AccentRed = Color(0xFFFA2D48)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9333EA),        // Morado eléctrico Aurora Kuro
    onPrimary = Color.White,
    primaryContainer = Color(0xFF4C1D95),
    onPrimaryContainer = Color(0xFFEDE9FE),
    secondary = Color(0xFF8A2BE2),      // Aurora BlueViolet
    onSecondary = Color.White,
    background = Color.Black,
    onBackground = Color.White,
    surface = Color(0xFF0D0D0F),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1C1C1E),
    onSurfaceVariant = Color(0xFF9E9EA8),
    outline = Color(0xFF2E2A3B),
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF7C3AED),        // Morado eléctrico Aurora Kuro
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE9FE),
    onPrimaryContainer = Color(0xFF2E1065),
    secondary = Color(0xFF8A2BE2),
    onSecondary = Color.White,
    background = Color.White,
    onBackground = Color.Black,
    surface = Color(0xFFF7F7F9),
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFF2F2F7),
    onSurfaceVariant = Color(0xFF6E6E73),
    outline = Color(0xFFE5E5EA),
)

/** Primary/secondary swatch pair for a [KuroTheme] in either dark or light mode. */
fun kuroThemePalette(
    theme: KuroTheme,
    darkTheme: Boolean,
    customPrimary: Color = Color(0xFF9333EA),
    customSecondary: Color = Color(0xFF8A2BE2),
): Pair<Color, Color> = when (theme) {
    KuroTheme.NEON -> if (darkTheme) Color(0xFF9333EA) to Color(0xFF8A2BE2) else Color(0xFF7C3AED) to Color(0xFF8A2BE2)
    KuroTheme.PASTEL_ROSE -> if (darkTheme) Color(0xFFF9A8D4) to Color(0xFFF472B6) else Color(0xFFDB2777) to Color(0xFFBE185D)
    KuroTheme.PASTEL_MINT -> if (darkTheme) Color(0xFF6EE7B7) to Color(0xFF34D399) else Color(0xFF059669) to Color(0xFF047857)
    KuroTheme.ELECTRIC_CYAN -> if (darkTheme) Color(0xFF22D3EE) to Color(0xFF0EA5E9) else Color(0xFF0891B2) to Color(0xFF0284C7)
    KuroTheme.ELECTRIC_CRIMSON -> if (darkTheme) Color(0xFFF43F5E) to Color(0xFFE11D48) else Color(0xFFE11D48) to Color(0xFFBE123C)
    KuroTheme.GOLD -> if (darkTheme) Color(0xFFFBBF24) to Color(0xFFD97706) else Color(0xFFD97706) to Color(0xFFB45309)
    KuroTheme.MONO -> if (darkTheme) Color(0xFFF4F4F5) to Color(0xFFA1A1AA) else Color(0xFF18181B) to Color(0xFF52525B)
    KuroTheme.CUSTOM -> customPrimary to customSecondary
}

/** Aurora glow color matching each [KuroTheme] when dynamic album Aurora is off. */
fun kuroAuroraColor(
    theme: KuroTheme,
    customPrimary: Color = Color(0xFFA78BFA),
): Color = when (theme) {
    KuroTheme.NEON -> Color(0xFF8A2BE2)
    KuroTheme.PASTEL_ROSE -> Color(0xFFF472B6)
    KuroTheme.PASTEL_MINT -> Color(0xFF34D399)
    KuroTheme.ELECTRIC_CYAN -> Color(0xFF06B6D4)
    KuroTheme.ELECTRIC_CRIMSON -> Color(0xFFF43F5E)
    KuroTheme.GOLD -> Color(0xFFD97706)
    KuroTheme.MONO -> Color(0xFF52525B)
    KuroTheme.CUSTOM -> customPrimary
}

/**
 * SF Pro Display, the face Apple Music itself is set in, drawn one weight
 * lighter than it is asked for.
 *
 * Measured against Apple Music's own screens, every weight here came out a
 * cut heavier than the same text there: its titles are Semibold where these
 * asked for Bold, its metadata Medium where these asked for Semibold. The
 * shift is made once, in the family, so it reaches the type scale and every
 * weight set in place alike and keeps the steps between them: Heavy draws
 * Bold, Bold draws Semibold, Semibold draws Medium, Medium draws Regular.
 * Regular stays Regular — no lighter cut is bundled, and Apple's body text is
 * Regular too. A FontWeight in this app therefore names the step it sits at in
 * the scale, not the cut it draws.
 *
 * Compose synthesises nothing, so a weight outside these falls back to the
 * nearest one listed.
 */
val SFProDisplay = FontFamily(
    Font(R.font.sf_pro_display_regular, FontWeight.W400),
    Font(R.font.sf_pro_display_regular, FontWeight.W500),
    Font(R.font.sf_pro_display_medium, FontWeight.W600),
    Font(R.font.sf_pro_display_semibold, FontWeight.W700),
    Font(R.font.sf_pro_display_bold, FontWeight.W800),
)

/*
 * Letter spacing measured off Apple Music's own screens: the spacing the
 * bundled Display cut needs, at the weight it draws, to set a line to the
 * width Apple sets it. Apple sets text under 20pt in SF Pro Text, which is
 * spaced looser than Display, so the small sizes open up — about +0.25 to
 * +0.4 at 12 to 14 — and the spacing closes as the size grows, to just under
 * nothing for semibold titles at 18 to 24. The large titles had nothing to
 * measure against and follow the same trend.
 */
private val BitChordTypography = Typography(
    displayLarge = TextStyle(fontWeight = FontWeight.W800, fontSize = 34.sp, letterSpacing = (-0.5).sp),
    headlineLarge = TextStyle(fontWeight = FontWeight.W800, fontSize = 30.sp, letterSpacing = (-0.4).sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.W700, fontSize = 22.sp, letterSpacing = (-0.25).sp),
    titleLarge = TextStyle(fontWeight = FontWeight.W700, fontSize = 20.sp, letterSpacing = (-0.2).sp),
    titleMedium = TextStyle(fontWeight = FontWeight.W600, fontSize = 16.sp, letterSpacing = 0.05.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.W400, fontSize = 16.sp, letterSpacing = 0.2.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.W400, fontSize = 14.sp, letterSpacing = 0.3.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.W600, fontSize = 12.sp, letterSpacing = 0.25.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.W600, fontSize = 11.sp, letterSpacing = 0.3.sp),
).withFamily(SFProDisplay)

/**
 * SF Pro Display as the app first shipped it, before [SFProDisplay] moved every
 * weight a cut lighter: each weight draws its own cut, Heavy included. Kept for
 * [AppFont.LEGACY].
 */
val SFProDisplayLegacy = FontFamily(
    Font(R.font.sf_pro_display_regular, FontWeight.W400),
    Font(R.font.sf_pro_display_medium, FontWeight.W500),
    Font(R.font.sf_pro_display_semibold, FontWeight.W600),
    Font(R.font.sf_pro_display_bold, FontWeight.W700),
    Font(R.font.sf_pro_display_heavy, FontWeight.W800),
)

// Heavy, tight typography — the original scale [AppFont.LEGACY] restores.
private val LegacyTypography = Typography(
    displayLarge = TextStyle(fontWeight = FontWeight.W800, fontSize = 34.sp, letterSpacing = (-0.8).sp),
    headlineLarge = TextStyle(fontWeight = FontWeight.W800, fontSize = 30.sp, letterSpacing = (-0.7).sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.W700, fontSize = 22.sp, letterSpacing = (-0.4).sp),
    titleLarge = TextStyle(fontWeight = FontWeight.W700, fontSize = 20.sp, letterSpacing = (-0.3).sp),
    titleMedium = TextStyle(fontWeight = FontWeight.W600, fontSize = 16.sp, letterSpacing = (-0.2).sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.W400, fontSize = 16.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.W400, fontSize = 14.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.W600, fontSize = 12.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.W600, fontSize = 11.sp),
).withFamily(SFProDisplayLegacy)

/** Applies [family] to every style in the scale, so nothing is left on Roboto. */
private fun Typography.withFamily(family: FontFamily) = Typography(
    displayLarge = displayLarge.copy(fontFamily = family),
    displayMedium = displayMedium.copy(fontFamily = family),
    displaySmall = displaySmall.copy(fontFamily = family),
    headlineLarge = headlineLarge.copy(fontFamily = family),
    headlineMedium = headlineMedium.copy(fontFamily = family),
    headlineSmall = headlineSmall.copy(fontFamily = family),
    titleLarge = titleLarge.copy(fontFamily = family),
    titleMedium = titleMedium.copy(fontFamily = family),
    titleSmall = titleSmall.copy(fontFamily = family),
    bodyLarge = bodyLarge.copy(fontFamily = family),
    bodyMedium = bodyMedium.copy(fontFamily = family),
    bodySmall = bodySmall.copy(fontFamily = family),
    labelLarge = labelLarge.copy(fontFamily = family),
    labelMedium = labelMedium.copy(fontFamily = family),
    labelSmall = labelSmall.copy(fontFamily = family),
)

@Composable
fun BitChordTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    kuroTheme: KuroTheme = KuroTheme.NEON,
    customPrimary: Color = Color(0xFFA78BFA),
    customSecondary: Color = Color(0xFFEC4899),
    font: AppFont = AppFont.DEFAULT,
    dynamicPrimary: Color? = null,
    content: @Composable () -> Unit,
) {
    val baseScheme = if (darkTheme) DarkColors else LightColors
    val (themePrimary, themeSecondary) = kuroThemePalette(
        theme = kuroTheme,
        darkTheme = darkTheme,
        customPrimary = customPrimary,
        customSecondary = customSecondary,
    )
    val baseColors = if (kuroTheme == KuroTheme.NEON) {
        baseScheme
    } else {
        baseScheme.copy(
            primary = themePrimary,
            onPrimary = if (themePrimary.luminance() > 0.5f) Color.Black else Color.White,
            primaryContainer = lerp(baseScheme.surface, themePrimary, if (darkTheme) 0.28f else 0.18f),
            onPrimaryContainer = if (darkTheme) Color.White else Color.Black,
            secondary = themeSecondary,
            onSecondary = if (themeSecondary.luminance() > 0.5f) Color.Black else Color.White,
            outline = lerp(baseScheme.outline, themePrimary, 0.22f),
        )
    }
    val colors = if (dynamicPrimary != null) {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(dynamicPrimary.toArgb(), hsv)
        // Boost muted album colors so Dynamic Aurora accents stay vivid instead of dull gray
        if (hsv[1] > 0.08f) {
            hsv[1] = hsv[1].coerceIn(0.55f, 0.92f)
        }
        hsv[2] = if (darkTheme) hsv[2].coerceIn(0.72f, 0.98f) else hsv[2].coerceIn(0.32f, 0.65f)
        val adaptedPrimary = Color(android.graphics.Color.HSVToColor(hsv))
        val secondaryHsv = floatArrayOf((hsv[0] + 38f) % 360f, hsv[1], hsv[2])
        val adaptedSecondary = Color(android.graphics.Color.HSVToColor(secondaryHsv))
        val container = lerp(baseColors.surface, adaptedPrimary, if (darkTheme) 0.28f else 0.18f)
        baseColors.copy(
            primary = adaptedPrimary,
            onPrimary = if (adaptedPrimary.luminance() > 0.5f) Color.Black else Color.White,
            primaryContainer = container,
            onPrimaryContainer = if (darkTheme) Color.White else Color.Black,
            secondary = adaptedSecondary,
            onSecondary = if (adaptedSecondary.luminance() > 0.5f) Color.Black else Color.White,
            outline = lerp(baseScheme.outline, adaptedPrimary, 0.26f),
        )
    } else {
        baseColors
    }
    val context = LocalContext.current
    val customFontVersion by AppSettings.customFontVersion.collectAsState()
    val resolvedTypography = remember(font, customFontVersion) {
        when (font) {
            AppFont.DEFAULT -> BitChordTypography
            AppFont.LEGACY -> LegacyTypography
            AppFont.SYSTEM -> BitChordTypography.withFamily(FontFamily.Default)
            AppFont.SERIF -> BitChordTypography.withFamily(FontFamily.Serif)
            AppFont.MONO -> BitChordTypography.withFamily(FontFamily.Monospace)
            AppFont.CURSIVE -> BitChordTypography.withFamily(FontFamily.Cursive)
            AppFont.CUSTOM -> {
                val fontFile = AppSettings.customFontFile(context)
                val family = if (fontFile.isFile) {
                    runCatching {
                        FontFamily(android.graphics.Typeface.createFromFile(fontFile))
                    }.getOrNull()
                } else {
                    null
                }
                if (family != null) BitChordTypography.withFamily(family) else BitChordTypography
            }
        }
    }
    MaterialTheme(
        colorScheme = colors,
        typography = resolvedTypography,
        content = content,
    )
}

/**
 * Draws the status and navigation bar glyphs dark or light.
 *
 * `enableEdgeToEdge()` decides this from the *system* dark-mode setting, which
 * is the wrong input the moment the in-app theme disagrees with it: Light theme
 * on a phone in dark mode left white icons on a white bar, invisible. The bars
 * have to follow the content the app is actually painting. The player supplies
 * its own stable light-icon value and paints contrast behind it; every other
 * surface follows the theme. Hence a parameter rather than reading it here.
 */
@Composable
fun SystemBarIcons(dark: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    val window = findWindow(view) ?: return
    SideEffect {
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = dark
            isAppearanceLightNavigationBars = dark
        }
    }
}

