package com.kuromusic.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kuromusic.data.settings.AppBarStyle
import com.kuromusic.data.settings.AppSettings
import com.kuromusic.data.settings.AudioQuality
import com.kuromusic.data.settings.KuroTheme
import com.kuromusic.data.settings.PlayerControlsStyle
import com.kuromusic.data.settings.ThemeMode
import com.kuromusic.ui.components.IosSwitch
import com.kuromusic.ui.theme.kuroThemePalette
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kuromusic.R
import com.kuromusic.sharedui.resources.Res
import com.kuromusic.sharedui.resources.ic_google_g
import com.kuromusic.sharedui.resources.ic_logo
import org.jetbrains.compose.resources.painterResource
import com.kuromusic.ui.icons.BitChordIcons
import com.kuromusic.ui.screens.localizedLabel
import com.kuromusic.ui.player.MeshGradientBackground
import com.kuromusic.ui.player.MESH_CYCLE_MILLIS
import com.kuromusic.ui.player.MeshPalette
import com.kuromusic.ui.player.WelcomeMeshPalettes
import com.kuromusic.ui.player.cyclingMeshPalette

/**
 * The two welcome pages: a name for Listen Together, then the YouTube sign-in.
 *
 * Shown once — to new installs and, because the flag it sets is new, to anyone
 * updating from a build without it. The second page is skipped for an account
 * that is already signed in; asking somebody to connect what is connected
 * reads as the app having forgotten them.
 *
 * Always drawn dark, whatever the theme, for the same reason Replay is: the
 * mesh is colour, and white type is what sits on colour.
 */
@Composable
fun OnboardingScreen(
    signedIn: Boolean,
    initialName: String,
    /** Saves the party name. Called on Next, before the second page. */
    onNameChosen: (String) -> Unit,
    /** Opens the Google sign-in. The caller finishes onboarding once it lands. */
    onSignIn: () -> Unit,
    /** Saves the terms version the reader accepted on the terms page. */
    onTermsAccepted: () -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var page by rememberSaveable { mutableIntStateOf(PAGE_NAME) }
    var name by rememberSaveable { mutableStateOf(initialName) }
    val focusManager = LocalFocusManager.current

    // New installs land on the recommended quality mix. It is applied once, on
    // the page that shows it, so the pills already tell the truth when the
    // reader arrives — and a choice they make there is never overwritten by
    // coming back from the terms page.
    var dataPresetDefaulted by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(page) {
        if (page == PAGE_CUSTOMIZE && !dataPresetDefaulted) {
            DataPreset.RECOMMENDED.apply()
            dataPresetDefaulted = true
        }
    }

    BackHandler(enabled = page > PAGE_NAME) {
        page = when (page) {
            PAGE_TERMS -> PAGE_NAME
            PAGE_CUSTOMIZE -> PAGE_TERMS
            PAGE_CONNECT -> PAGE_CUSTOMIZE
            else -> PAGE_NAME
        }
    }
    // "Sign in with Google" goes through the app's own sign-in WebView, raised
    // over this page; the account landing is what ends the welcome.
    LaunchedEffect(signedIn, page) {
        if (signedIn && page == PAGE_CONNECT) onFinish()
    }

    // The mesh never settles on one palette: each crossfade is as long as the
    // hold, so one runs straight into the next.
    val palette = cyclingMeshPalette(if (page == PAGE_NAME) WelcomeMeshPalettes else ConnectPalettes)

    Box(
        modifier
            .fillMaxSize()
            .background(Color.Black)
            // Swallows every touch the pages don't, so nothing reaches the app
            // laid out underneath — and a tap on the backdrop puts the keyboard
            // away, which is where a thumb goes to dismiss one.
            .pointerInput(Unit) { detectTapGestures { focusManager.clearFocus() } },
    ) {
        MeshGradientBackground(
            palette = palette,
            trackKey = page,
            continuous = true,
            driftMillis = 6_000,
            colorFadeMillis = MESH_CYCLE_MILLIS,
        )
        // The mesh carries its own light scrim for a player's controls; two
        // full-width buttons and a paragraph want the foot of it a shade deeper.
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.05f),
                        0.55f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.45f),
                    ),
                ),
        )

        AnimatedContent(
            targetState = page,
            transitionSpec = {
                val forward = targetState > initialState
                val slide = tween<IntOffset>(420)
                (slideInHorizontally(slide) { if (forward) it / 3 else -it / 3 } + fadeIn(tween(320, 100)))
                    .togetherWith(
                        slideOutHorizontally(slide) { if (forward) -it / 3 else it / 3 } + fadeOut(tween(200)),
                    )
            },
            label = "onboardingPage",
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding(),
        ) { shown ->
            if (shown == PAGE_TERMS) {
                TermsPage(
                    onAgree = {
                        onTermsAccepted()
                        page = PAGE_CUSTOMIZE
                    },
                )
            } else {
                OnboardingPage {
                    when (shown) {
                        PAGE_NAME -> NamePage(
                            name = name,
                            onNameChange = { name = it.take(NAME_LIMIT) },
                            onNext = next@{
                                val chosen = name.trim()
                                if (chosen.isEmpty()) return@next
                                focusManager.clearFocus()
                                onNameChosen(chosen)
                                page = PAGE_TERMS
                            },
                        )
                        PAGE_CUSTOMIZE -> CustomizePage(
                            onBack = { page = PAGE_TERMS },
                            onNext = {
                                if (signedIn) onFinish() else page = PAGE_CONNECT
                            },
                        )
                        else -> ConnectPage(
                            onBack = { page = PAGE_CUSTOMIZE },
                            onSignIn = onSignIn,
                            onSkip = onFinish,
                        )
                    }
                }
            }
        }
    }
}

/** The column every page is laid out in, capped so a tablet doesn't stretch it. */
@Composable
private fun OnboardingPage(content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .padding(horizontal = 28.dp),
            content = content,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColumnScope.NamePage(
    name: String,
    onNameChange: (String) -> Unit,
    onNext: () -> Unit,
) {
    // With the keyboard up there is room for the title or the logo, not both;
    // the title is the one that says where you are.
    val keyboardUp = WindowInsets.isImeVisible
    AnimatedVisibility(
        visible = !keyboardUp,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
    ) {
        Column {
            Spacer(Modifier.height(56.dp))
            Image(
                painter = painterResource(Res.drawable.ic_logo),
                contentDescription = "KuroMusic",
                colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Color.White),
                modifier = Modifier.size(38.dp),
            )
        }
    }
    Spacer(Modifier.height(24.dp))
    Title(stringResource(R.string.onboarding_title))

    Spacer(Modifier.weight(1f))

    Text(
        text = stringResource(R.string.onboarding_name_prompt),
        style = MaterialTheme.typography.titleMedium,
        fontSize = 17.sp,
        color = Color.White.copy(alpha = 0.78f),
        modifier = Modifier.padding(start = 4.dp),
    )
    Spacer(Modifier.height(12.dp))
    NameField(value = name, onValueChange = onNameChange, onDone = onNext)
    Spacer(Modifier.height(10.dp))
    Text(
        text = stringResource(R.string.onboarding_name_footer),
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White.copy(alpha = 0.55f),
        modifier = Modifier.padding(horizontal = 4.dp),
    )
    Spacer(Modifier.height(28.dp))
    PillButton(
        label = stringResource(R.string.onboarding_next),
        onClick = onNext,
        enabled = name.isNotBlank(),
        primary = true,
    )
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun ColumnScope.ConnectPage(
    onBack: () -> Unit,
    onSignIn: () -> Unit,
    onSkip: () -> Unit,
) {
    Spacer(Modifier.height(16.dp))
    BackButton(onBack)
    Spacer(Modifier.height(20.dp))
    Title(stringResource(R.string.onboarding_connect_title))
    Spacer(Modifier.height(14.dp))
    Text(
        text = stringResource(R.string.onboarding_connect_body),
        style = MaterialTheme.typography.bodyLarge,
        fontSize = 17.sp,
        lineHeight = 23.sp,
        color = Color.White.copy(alpha = 0.72f),
    )

    Spacer(Modifier.weight(1f))

    PillButton(
        label = stringResource(R.string.onboarding_sign_in_google),
        onClick = onSignIn,
        primary = true,
        leading = {
            Image(
                painter = painterResource(Res.drawable.ic_google_g),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
        },
    )
    Spacer(Modifier.height(12.dp))
    PillButton(
        label = stringResource(R.string.onboarding_skip_sign_in),
        onClick = onSkip,
        primary = false,
    )
    Spacer(Modifier.height(16.dp))
}

/** Replay's heading, scaled up: the one line each page exists to say. */
@Composable
private fun Title(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.displayLarge.copy(
            fontSize = 40.sp,
            lineHeight = 44.sp,
            letterSpacing = (-1.2).sp,
        ),
        color = Color.White,
    )
}

/**
 * The name, set in the heading's own face and weight so what you type reads
 * as part of the page rather than a form on top of it.
 */
@Composable
private fun NameField(value: String, onValueChange: (String) -> Unit, onDone: () -> Unit) {
    val style = MaterialTheme.typography.displayLarge.copy(
        fontSize = 26.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.6).sp,
        color = Color.White,
    )
    Box(
        Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.14f))
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (value.isEmpty()) {
            Text(
                text = stringResource(R.string.onboarding_name_hint),
                style = style,
                color = Color.White.copy(alpha = 0.38f),
                maxLines = 1,
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = style,
            cursorBrush = SolidColor(Color.White),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                autoCorrectEnabled = false,
                imeAction = ImeAction.Next,
            ),
            keyboardActions = KeyboardActions(onNext = { onDone() }),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/**
 * A full-width capsule. Primary is white on the mesh, the way Apple Music's
 * own welcome sheet does it; secondary is the same shape in frosted white, so
 * the pair reads as a choice rather than a button and an afterthought.
 */
@Composable
private fun PillButton(
    label: String,
    onClick: () -> Unit,
    primary: Boolean,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.97f else 1f, spring(stiffness = 900f), label = "pillScale")
    val alpha by animateFloatAsState(if (enabled) 1f else 0.4f, tween(180), label = "pillAlpha")
    Row(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            }
            .clip(CircleShape)
            .background(if (primary) Color.White else Color.White.copy(alpha = 0.16f))
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            ),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(10.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            fontSize = 17.sp,
            fontWeight = FontWeight.W700,
            color = if (primary) Color.Black else Color.White,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

@Composable
private fun BackButton(onClick: () -> Unit) {
    Box(
        Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.16f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = BitChordIcons.ChevronRight,
            contentDescription = stringResource(R.string.onboarding_back),
            tint = Color.White,
            modifier = Modifier
                .size(18.dp)
                .graphicsLayer { scaleX = -1f },
        )
    }
}

private const val PAGE_NAME = 0
private const val PAGE_TERMS = 1
private const val PAGE_CUSTOMIZE = 2
private const val PAGE_CONNECT = 3

/**
 * The quality mixes the welcome page offers, in the app's own terms.
 *
 * A preset is not a new setting: it is the three settings the reader would
 * otherwise have to find one by one, applied together. Nothing is stored — the
 * pills read their selection back from [AppSettings], so changing quality later
 * in Settings can never leave a stale favourite lit up here.
 */
private enum class DataPreset(
    @param:StringRes val labelRes: Int,
    @param:StringRes val detailRes: Int,
    private val wifi: AudioQuality,
    private val cellular: AudioQuality,
) {
    /**
     * Lossless at home, and on mobile data everything that stops short of
     * lossless. [AudioQuality.HIGH] per [AudioQuality.permits] still allows the
     * ordinary sources, so this is the one that costs data without taking
     * features away.
     */
    RECOMMENDED(
        labelRes = R.string.onboarding_preset_recommended,
        detailRes = R.string.onboarding_preset_recommended_detail,
        wifi = AudioQuality.LOSSLESS,
        cellular = AudioQuality.HIGH,
    ),

    /** What the app shipped before: lossless everywhere, mobile plan included. */
    BEST(
        labelRes = R.string.onboarding_preset_best,
        detailRes = R.string.onboarding_preset_best_detail,
        wifi = AudioQuality.LOSSLESS,
        cellular = AudioQuality.LOSSLESS,
    ),

    /** For a metered or slow connection: the smallest streams on offer. */
    SAVER(
        labelRes = R.string.onboarding_preset_saver,
        detailRes = R.string.onboarding_preset_saver_detail,
        wifi = AudioQuality.MEDIUM,
        cellular = AudioQuality.LOW,
    ),
    ;

    fun apply() {
        AppSettings.setAudioQualityWifi(wifi)
        AppSettings.setAudioQualityCellular(cellular)
        // Downloads were already Wi-Fi only by default. The preset keeps them
        // there, so "Saver" cannot be read as "spend data in the background".
        AppSettings.setWifiOnlyDownloads(true)
    }

    companion object {
        /** The preset these settings spell, or null once they are a custom mix. */
        fun matching(
            wifi: AudioQuality,
            cellular: AudioQuality,
            wifiOnlyDownloads: Boolean,
        ): DataPreset? = entries.firstOrNull {
            it.wifi == wifi && it.cellular == cellular && wifiOnlyDownloads
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColumnScope.CustomizePage(
    onBack: () -> Unit,
    onNext: () -> Unit,
) {
    val appBarStyle by AppSettings.appBarStyle.collectAsStateWithLifecycle()
    val dynamicAurora by AppSettings.dynamicAurora.collectAsStateWithLifecycle()
    val kuroTheme by AppSettings.kuroTheme.collectAsStateWithLifecycle()
    val themeMode by AppSettings.themeMode.collectAsStateWithLifecycle()
    val controlsStyle by AppSettings.playerControlsStyle.collectAsStateWithLifecycle()
    val audioQualityWifi by AppSettings.audioQualityWifi.collectAsStateWithLifecycle()
    val audioQualityCellular by AppSettings.audioQualityCellular.collectAsStateWithLifecycle()
    val wifiOnlyDownloads by AppSettings.wifiOnlyDownloads.collectAsStateWithLifecycle()
    val dataPreset = DataPreset.matching(audioQualityWifi, audioQualityCellular, wifiOnlyDownloads)

    Spacer(Modifier.height(16.dp))
    BackButton(onClick = onBack)
    Spacer(Modifier.height(18.dp))

    Text(
        text = stringResource(R.string.onboarding_customize_title),
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        color = Color.White,
    )
    Spacer(Modifier.height(6.dp))
    Text(
        text = stringResource(R.string.onboarding_customize_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White.copy(alpha = 0.78f),
    )
    Spacer(Modifier.height(14.dp))

    AppearancePreview()

    Spacer(Modifier.height(14.dp))

    Column(
        modifier = Modifier
            .weight(1f)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. Bottom bar style (AppBar)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.kuro_app_bar_style),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = Color.White.copy(alpha = 0.9f),
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AppBarStyle.entries.forEach { style ->
                    val selected = style == appBarStyle
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (selected) Color.White else Color.White.copy(alpha = 0.14f),
                            )
                            .clickable { AppSettings.setAppBarStyle(style) }
                            .padding(horizontal = 14.dp, vertical = 9.dp),
                    ) {
                        Text(
                            text = style.localizedLabel(),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) Color.Black else Color.White,
                        )
                    }
                }
            }
        }

        // 2. Aurora dinámica
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White.copy(alpha = 0.12f))
                .clickable { AppSettings.setDynamicAurora(!dynamicAurora) }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.kuro_dynamic_aurora),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                )
                Text(
                    text = stringResource(R.string.onboarding_aurora_sub),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.72f),
                )
            }
            IosSwitch(
                checked = dynamicAurora,
                onCheckedChange = AppSettings::setDynamicAurora,
            )
        }

        // 3. Tema de color (cuando Aurora dinámica está apagada)
        Column(
            modifier = Modifier.alpha(if (dynamicAurora) 0.45f else 1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(
                    if (dynamicAurora) R.string.onboarding_color_base_disabled else R.string.onboarding_color_accent,
                ),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = Color.White.copy(alpha = 0.9f),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                KuroTheme.entries.filter { it != KuroTheme.CUSTOM }.forEach { item ->
                    val (p, s) = kuroThemePalette(item, darkTheme = true)
                    val selected = item == kuroTheme
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(p, s)))
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) Color.White else Color.White.copy(alpha = 0.3f),
                                shape = CircleShape,
                            )
                            .clickable(enabled = !dynamicAurora) { AppSettings.setKuroTheme(item) },
                    )
                }
            }
        }

        // 4. Interface mode (Dark / Light / System)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.appearance),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = Color.White.copy(alpha = 0.9f),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    ThemeMode.DARK to stringResource(R.string.dark),
                    ThemeMode.LIGHT to stringResource(R.string.light),
                    ThemeMode.SYSTEM to stringResource(R.string.system),
                ).forEach { (mode, label) ->
                    val selected = mode == themeMode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) Color.White else Color.White.copy(alpha = 0.14f))
                            .clickable { AppSettings.setThemeMode(mode) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) Color.Black else Color.White,
                        )
                    }
                }
            }
        }

        // 5. Player button style
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.onboarding_controls),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = Color.White.copy(alpha = 0.9f),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PlayerControlsStyle.entries.forEach { style ->
                    val selected = style == controlsStyle
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) Color.White else Color.White.copy(alpha = 0.14f))
                            .clickable { AppSettings.setPlayerControlsStyle(style) }
                            .padding(horizontal = 6.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = style.localizedLabel(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) Color.Black else Color.White,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        // 6. Data & playback
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.onboarding_data_playback),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = Color.White.copy(alpha = 0.9f),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DataPreset.entries.forEach { preset ->
                    val selected = preset == dataPreset
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) Color.White else Color.White.copy(alpha = 0.14f))
                            .clickable { preset.apply() }
                            .padding(horizontal = 6.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(preset.labelRes),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) Color.Black else Color.White,
                            maxLines = 1,
                        )
                    }
                }
            }
            Text(
                text = dataPreset?.let { stringResource(it.detailRes) } ?: stringResource(R.string.onboarding_preset_custom_detail),
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.72f),
            )
        }
    }

    Spacer(Modifier.height(14.dp))
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(CircleShape)
            .background(Color.White)
            .clickable(onClick = onNext),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.onboarding_next),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = Color.Black,
        )
    }
    Spacer(Modifier.height(18.dp))
}

/** Long enough for a full name; the party server keeps the first 80. */
private const val NAME_LIMIT = 40

/** Dark obsidian & Kuro purple palettes for the account connect page. */
private val ConnectPalettes = listOf(
    MeshPalette(listOf(Color(0xFF09090B), Color(0xFF8B5CF6), Color(0xFF4C1D95), Color(0xFF1E1B4B))),
    MeshPalette(listOf(Color(0xFF0A0A0F), Color(0xFF7C3AED), Color(0xFF9D174D), Color(0xFF18181B))),
    MeshPalette(listOf(Color(0xFF09090B), Color(0xFFA855F7), Color(0xFF3B0764), Color(0xFF0F172A))),
    MeshPalette(listOf(Color(0xFF0A0A0F), Color(0xFF6D28D9), Color(0xFF831843), Color(0xFF1E1B4B))),
)
