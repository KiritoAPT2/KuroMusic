package com.kuromusic.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kuromusic.data.settings.AppBarCornerStyle
import com.kuromusic.data.settings.AppBarLabelMode
import com.kuromusic.data.settings.AppBarSize
import com.kuromusic.data.settings.AppBarStyle
import com.kuromusic.data.settings.AppSettings
import com.kuromusic.ui.haptics.Haptic
import com.kuromusic.ui.haptics.rememberHaptics
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials
import kotlin.math.abs
import kotlin.math.roundToInt

data class BottomTab(
    val label: String,
    val icon: ImageVector,
)

/**
 * The gap between the pill's glass edge and the tabs inside it.
 *
 * Apple's selection sits about 4pt in from its tab bar's edge, measured off
 * the WWDC Liquid Glass frames; it was 8 here, then 6.
 *
 * Shared with [GlassNavBar], which is meant to measure the same as this bar
 * rather than merely near it.
 */
internal val PILL_INSET = 4.dp

/**
 * The tab bar's margin at either side of the screen: Apple's is 19pt, wider
 * than the page's own [BAR_GUTTER].
 */
internal val NAV_BAR_GUTTER = 19.dp

/**
 * How far above [floatingBarInsets] the bar sits: on a gesture inset of 15dp
 * this puts its foot 21dp off the screen's edge, where Apple's is.
 */
internal val NAV_BAR_LIFT = 6.dp

/**
 * How far the floating bars stand off the bottom edge: the system navigation
 * bar's inset, but never less than a gesture bar's.
 *
 * With the gesture hint (or the navigation bar itself) switched off that inset
 * is zero, and the tab bar dropped onto the screen's very edge. It keeps the
 * height it has with the hint showing instead. Three-button navigation is
 * taller than the floor, so it still wins there.
 */
internal val floatingBarInsets: WindowInsets
    @Composable get() = WindowInsets.navigationBars.union(WindowInsets(bottom = GESTURE_BAR_FLOOR))

/** A gesture bar's inset — 45px at the test phone's 3x density. */
private val GESTURE_BAR_FLOOR = 15.dp

/**
 * Each tab's own vertical padding, and the counterweight to [PILL_INSET].
 *
 * The pill has no height of its own — it is whatever its contents come to — so
 * taking 2dp off the inset above would have shortened the whole bar by 4. The
 * same 2dp is added back here instead, which leaves the bar's outer height
 * exactly where it was and moves the boundary rather than the bar. The two
 * numbers are a pair: change one and the bar's height moves unless the other
 * moves against it.
 */
internal val TAB_VERTICAL_PADDING = 6.5.dp

/** The gap between a tab's glyph and its label, in both bars. */
internal val TAB_ICON_LABEL_GAP = 1.dp

/**
 * A tab's glyph box. Apple's glyphs stand 21 to 24pt in a bar 61pt tall, a
 * larger share of it than these had at 25dp in 70; at 28 they come out at
 * Apple's sizes, and with the padding above the bar is 62dp.
 */
internal val TAB_ICON_SIZE = 28.dp

/** A tab's label: Apple's 10pt, letter-spaced as SF Pro Text sets it. */
@Composable
internal fun tabLabelStyle(): TextStyle =
    MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 0.5.sp)

/**
 * The spring the selection indicator and the tab glyphs both travel on.
 *
 * Damping 0.72 rather than the 0.5 it was: half-damped overshoots two or three
 * times, and a run of diminishing bounces is what makes a control read as a
 * spring rather than as a material. This settles on the second approach — one
 * soft pass beyond the mark and done — which is the difference between bouncy
 * and alive.
 *
 * Stiffness 320 puts the whole movement at roughly a third of a second, quick
 * enough that the tap and the arrival feel like one event.
 */
internal val GlassSpring = spring<Float>(dampingRatio = 0.72f, stiffness = 320f)

/**
 * How far the indicator elongates along its travel, at full stride.
 *
 * This is the part that reads as liquid rather than as a sliding rectangle. A
 * shape crossing a gap under its own momentum does not stay the shape it was:
 * it draws out along the direction it is going and gathers itself back at the
 * end. Driven off how far there is still to go, so it is widest in the middle
 * of the trip and exactly itself once it arrives — no state to keep, and it
 * falls out of a drag for free, since dragging is nothing but a long way still
 * to go.
 *
 * Sixteen percent is enough to be felt and not enough to be caught at: past
 * about a fifth the pill starts reading as a stretched image of itself.
 */
internal const val STRETCH = 0.16f

/**
 * How much of the stretch is taken back out of the indicator's height.
 *
 * Half, not all. Conserving area exactly is what a drop of water does, and it
 * is too much here — the indicator sits behind a glyph that is not deforming
 * with it, and a full counter-squash reads as the pill being crushed rather
 * than drawn. Half keeps the sense of something with a volume to redistribute
 * while leaving the glyph its ground.
 */
internal const val SQUASH = 0.5f

@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
fun FloatingBottomBar(
    tabs: List<BottomTab>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    hazeState: HazeState,
    modifier: Modifier = Modifier,
    /** Called when the user taps the currently active tab (scroll-to-top). */
    onActiveTabTap: () -> Unit = {},
) {
    val barStyle by AppSettings.appBarStyle.collectAsStateWithLifecycle()
    val barSize by AppSettings.appBarSize.collectAsStateWithLifecycle()
    val barCorner by AppSettings.appBarCornerStyle.collectAsStateWithLifecycle()
    val barLabelMode by AppSettings.appBarLabelMode.collectAsStateWithLifecycle()
    val skinVisuals by com.kuromusic.data.skin.KuroSkinManager.activeSkinVisuals.collectAsStateWithLifecycle()
    val mochySpec = remember(skinVisuals?.manifestJson, skinVisuals?.installDir, skinVisuals?.settingsValues) {
        com.kuromusic.ui.skin.MochySkinSpec.parse(
            manifestJson = skinVisuals?.manifestJson,
            installDir = skinVisuals?.installDir.orEmpty(),
            settings = skinVisuals?.settingsValues.orEmpty(),
        )
    }
    val mochyBar = mochySpec?.barStyle
    val isFullWidth = barStyle == AppBarStyle.FULL_BAR || barStyle == AppBarStyle.FULL_ROUNDED
    val dockShape = when {
        mochyBar != null && !isFullWidth -> RoundedCornerShape(mochyBar.glassCornerDp.dp)
        barStyle == AppBarStyle.FULL_BAR -> RoundedCornerShape(0.dp)
        barStyle == AppBarStyle.FULL_ROUNDED -> RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 0.dp, bottomEnd = 0.dp)
        barCorner == AppBarCornerStyle.PILL -> RoundedCornerShape(50)
        barCorner == AppBarCornerStyle.SOFT -> RoundedCornerShape(22.dp)
        barCorner == AppBarCornerStyle.DOCK -> RoundedCornerShape(8.dp)
        else -> when (barStyle) {
            AppBarStyle.KURO_PILL -> RoundedCornerShape(24.dp)
            AppBarStyle.SPLIT_DOCK -> RoundedCornerShape(50)
            AppBarStyle.SQUARE_DOCK -> RoundedCornerShape(6.dp)
            AppBarStyle.NEON_GLOW -> RoundedCornerShape(24.dp)
            AppBarStyle.CLASSIC -> RoundedCornerShape(28.dp)
            AppBarStyle.COMPACT -> RoundedCornerShape(50)
            AppBarStyle.MODERN_DOCK -> RoundedCornerShape(14.dp)
            AppBarStyle.FULL_BAR, AppBarStyle.FULL_ROUNDED -> RoundedCornerShape(0.dp)
        }
    }
    val itemPillShape = when {
        mochyBar != null -> RoundedCornerShape(mochyBar.indicatorCornerDp.dp)
        barCorner == AppBarCornerStyle.PILL -> RoundedCornerShape(50)
        barCorner == AppBarCornerStyle.SOFT -> RoundedCornerShape(16.dp)
        barCorner == AppBarCornerStyle.DOCK -> RoundedCornerShape(6.dp)
        else -> when (barStyle) {
            AppBarStyle.KURO_PILL -> RoundedCornerShape(18.dp)
            AppBarStyle.SPLIT_DOCK -> RoundedCornerShape(50)
            AppBarStyle.SQUARE_DOCK, AppBarStyle.FULL_BAR -> RoundedCornerShape(8.dp)
            AppBarStyle.FULL_ROUNDED -> RoundedCornerShape(14.dp)
            AppBarStyle.NEON_GLOW -> RoundedCornerShape(16.dp)
            AppBarStyle.CLASSIC -> RoundedCornerShape(22.dp)
            AppBarStyle.COMPACT -> RoundedCornerShape(50)
            AppBarStyle.MODERN_DOCK -> RoundedCornerShape(10.dp)
        }
    }
    val barVerticalPad = when (barSize) {
        AppBarSize.COMPACT -> 4.dp
        AppBarSize.NORMAL -> 7.dp
        AppBarSize.LARGE -> 10.dp
    }
    val splitButtonSize = when (barSize) {
        AppBarSize.COMPACT -> 48.dp
        AppBarSize.NORMAL -> 56.dp
        AppBarSize.LARGE -> 62.dp
    }
    val container = mochyBar?.glassTint ?: MaterialTheme.colorScheme.surface
    val reduceDynamicBlur by AppSettings.reduceDynamicBlur.collectAsStateWithLifecycle()
    val useGlass = LocalLiquidGlassEnabled.current && isGlassSupported()
    val reduceAnimation by AppSettings.reduceAnimation.collectAsStateWithLifecycle()
    // The glass settle is exactly the motion "reduce animation" promises to
    // drop — snapping both the indicator's travel and the glyph's pop to
    // their target leaves the tap itself instant rather than eased.
    val glassSpec: AnimationSpec<Float> = if (reduceAnimation) snap() else GlassSpring

    var dragOffset by remember { mutableFloatStateOf(0f) }
    val haptics = rememberHaptics()
    val density = LocalDensity.current
    val currentSelectedIndex by rememberUpdatedState(selectedIndex)

    var rowSize by remember { mutableStateOf(IntSize.Zero) }
    val gapPx = with(density) { 6.dp.toPx() }
    val n = tabs.size

    // With weight(1f) + spacedBy(gap):
    //   tabWidth = (rowWidth - gap*(n-1)) / n
    //   tab i left edge = i * (tabWidth + gap) = i * (rowWidth + gap) / n
    val tabWidthPx = if (rowSize.width > 0 && n > 0) {
        (rowSize.width - gapPx * (n - 1)) / n
    } else 0f
    val tabStepPx = if (rowSize.width > 0 && n > 0) {
        (rowSize.width + gapPx) / n
    } else 0f

    // The drag below runs in one coroutine for the life of the bar, so it
    // reads everything that can change under it through these. Read plainly,
    // each would stay what it was on the first touch.
    val currentTabStepPx by rememberUpdatedState(tabStepPx)
    val currentLastIndex by rememberUpdatedState(tabs.lastIndex)
    val currentOnTabSelected by rememberUpdatedState(onTabSelected)

    val pillTargetPx = if (tabStepPx > 0f) {
        selectedIndex * tabStepPx + dragOffset
    } else 0f

    val animatedPillOffset by animateFloatAsState(
        targetValue = pillTargetPx,
        animationSpec = glassSpec,
        label = "pillOffset",
    )

    // How much of a tab's stride is still ahead of the indicator: 0 at rest,
    // toward 1 in the middle of a move or under a drag that has run away from
    // it. The stretch below is a function of this and nothing else, which is
    // what keeps it honest — the shape can only be deformed while it is
    // actually behind where it is going.
    val lag = if (tabStepPx > 0f) {
        (abs(pillTargetPx - animatedPillOffset) / tabStepPx).coerceIn(0f, 1f)
    } else {
        0f
    }

    var lastHapticTab by remember { mutableIntStateOf(selectedIndex) }

    LaunchedEffect(selectedIndex) {
        dragOffset = 0f
        lastHapticTab = selectedIndex
    }

    val glassTint = glassContentColor()
    val selectedThemeTint = mochyBar?.activeColor ?: MaterialTheme.colorScheme.primary
    val unselectedThemeTint = mochyBar?.inactiveColor ?: if (useGlass) glassTint.copy(alpha = 0.68f) else null

    val dockChrome: @Composable (androidx.compose.foundation.shape.CornerBasedShape) -> Modifier = { shape ->
        val mochyGlassTint = mochyBar?.glassTint
        Modifier
            .clip(shape)
            .then(
                if (mochyGlassTint != null) {
                    Modifier.background(mochyGlassTint)
                } else if (reduceDynamicBlur) {
                    Modifier.background(container)
                } else if (useGlass) {
                    Modifier.liquidGlass(shape = shape)
                } else {
                    Modifier.optimizedHazeEffect(
                        state = hazeState,
                        style = HazeMaterials.regular(container),
                    )
                },
            )
            .border(
                0.75.dp,
                mochyBar?.glassRim ?: MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                shape,
            )
    }

    if (barStyle == AppBarStyle.SPLIT_DOCK && tabs.size >= 2) {
        val mainTabs = tabs.dropLast(1)
        val searchTab = tabs.last()
        val searchIndex = tabs.lastIndex
        val searchSelected = selectedIndex == searchIndex
        Row(
            modifier = modifier
                .windowInsetsPadding(floatingBarInsets)
                .padding(horizontal = NAV_BAR_GUTTER)
                .padding(bottom = NAV_BAR_LIFT)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .then(dockChrome(dockShape))
                    .padding(horizontal = 8.dp, vertical = barVerticalPad),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    mainTabs.forEachIndexed { index, tab ->
                        BottomBarItem(
                            tab = tab,
                            selected = index == selectedIndex,
                            barStyle = barStyle,
                            pillShape = itemPillShape,
                            glassSpec = glassSpec,
                            selectedTint = selectedThemeTint,
                            unselectedTint = unselectedThemeTint,
                            mochyIndicatorColor = mochyBar?.indicatorColor,
                            onClick = { onTabSelected(index) },
                            onActiveTabTap = onActiveTabTap,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .size(splitButtonSize)
                    .then(dockChrome(CircleShape))
                    .then(
                        if (searchSelected) {
                            Modifier
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            selectedThemeTint.copy(alpha = 0.30f),
                                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f),
                                        ),
                                    ),
                                )
                                .border(1.2.dp, selectedThemeTint.copy(alpha = 0.65f), CircleShape)
                        } else Modifier,
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        if (searchSelected) onActiveTabTap() else haptics.play(Haptic.Select)
                        onTabSelected(searchIndex)
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = searchTab.icon,
                    contentDescription = searchTab.label,
                    tint = if (searchSelected) selectedThemeTint else (unselectedThemeTint ?: MaterialTheme.colorScheme.onSurfaceVariant),
                    modifier = Modifier.size(TAB_ICON_SIZE),
                )
            }
        }
    } else if (isFullWidth) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .then(dockChrome(dockShape))
                .windowInsetsPadding(floatingBarInsets)
                .padding(horizontal = 10.dp, vertical = barVerticalPad + 1.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEachIndexed { index, tab ->
                    BottomBarItem(
                        tab = tab,
                        selected = index == selectedIndex,
                        barStyle = barStyle,
                        pillShape = itemPillShape,
                        glassSpec = glassSpec,
                        selectedTint = selectedThemeTint,
                        unselectedTint = unselectedThemeTint,
                        mochyIndicatorColor = mochyBar?.indicatorColor,
                        onClick = { onTabSelected(index) },
                        onActiveTabTap = onActiveTabTap,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    } else {
        Box(
            modifier = modifier
                .windowInsetsPadding(floatingBarInsets)
                .padding(horizontal = NAV_BAR_GUTTER)
                .padding(bottom = NAV_BAR_LIFT)
                .fillMaxWidth()
                .then(dockChrome(dockShape))
                .padding(horizontal = 8.dp, vertical = barVerticalPad),
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .onSizeChanged { rowSize = it }
                    .pointerInput(Unit) {
                        var totalDrag = 0f
                        var dragStartIndex = currentSelectedIndex
                        detectHorizontalDragGestures(
                            onDragStart = {
                                totalDrag = 0f
                                dragStartIndex = currentSelectedIndex
                            },
                            onDragCancel = { dragOffset = 0f },
                            onDragEnd = {
                                val step = currentTabStepPx
                                if (step > 0f) {
                                    val absoluteIndexFloat = (dragStartIndex + totalDrag / step)
                                        .coerceIn(0f, currentLastIndex.toFloat())
                                    val newIndex = absoluteIndexFloat.roundToInt()
                                    if (newIndex != currentSelectedIndex) {
                                        currentOnTabSelected(newIndex)
                                    }
                                }
                                dragOffset = 0f
                            },
                            onHorizontalDrag = { _, delta ->
                                val step = currentTabStepPx
                                if (step <= 0f) return@detectHorizontalDragGestures
                                totalDrag += delta
                                val absoluteIndexFloat = (dragStartIndex + totalDrag / step)
                                    .coerceIn(0f, currentLastIndex.toFloat())
                                dragOffset = absoluteIndexFloat * step - currentSelectedIndex * step

                                val approxTab = absoluteIndexFloat.roundToInt()
                                if (approxTab != lastHapticTab) {
                                    haptics.play(Haptic.Tick)
                                    lastHapticTab = approxTab
                                }
                            },
                        )
                    },
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEachIndexed { index, tab ->
                    val isSelected = index == selectedIndex
                    BottomBarItem(
                        tab = tab,
                        selected = isSelected,
                        barStyle = barStyle,
                        pillShape = itemPillShape,
                        glassSpec = glassSpec,
                        selectedTint = selectedThemeTint,
                        unselectedTint = unselectedThemeTint,
                        mochyIndicatorColor = mochyBar?.indicatorColor,
                        onClick = { onTabSelected(index) },
                        onActiveTabTap = onActiveTabTap,
                        modifier = Modifier.weight(
                            if (barStyle == AppBarStyle.KURO_PILL && isSelected) 1.75f else 1f,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomBarItem(
    tab: BottomTab,
    selected: Boolean,
    barStyle: AppBarStyle,
    pillShape: RoundedCornerShape,
    glassSpec: AnimationSpec<Float>,
    onClick: () -> Unit,
    onActiveTabTap: () -> Unit,
    modifier: Modifier = Modifier,
    /** Overrides the theme's primary/onSurfaceVariant tint — see the glass branch above. */
    selectedTint: Color? = null,
    unselectedTint: Color? = null,
    mochyIndicatorColor: Color? = null,
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.05f else 1f,
        animationSpec = glassSpec,
        label = "tabScale",
    )
    val haptics = rememberHaptics()
    val tint by animateColorAsState(
        targetValue = if (selected) {
            selectedTint ?: MaterialTheme.colorScheme.primary
        } else {
            unselectedTint ?: MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(200),
        label = "tabTint",
    )
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary

    val itemBgModifier = when {
        !selected -> Modifier
        mochyIndicatorColor != null -> Modifier.background(mochyIndicatorColor, pillShape)
        barStyle == AppBarStyle.KURO_PILL -> Modifier
            .background(
                Brush.horizontalGradient(
                    listOf(
                        primary.copy(alpha = 0.24f),
                        secondary.copy(alpha = 0.14f),
                    ),
                ),
            )
            .border(1.dp, primary.copy(alpha = 0.45f), pillShape)
        barStyle == AppBarStyle.SPLIT_DOCK -> Modifier
            .background(primary.copy(alpha = 0.18f))
        barStyle == AppBarStyle.SQUARE_DOCK -> Modifier
            .background(primary.copy(alpha = 0.18f))
            .border(0.75.dp, primary.copy(alpha = 0.42f), pillShape)
        barStyle == AppBarStyle.FULL_BAR || barStyle == AppBarStyle.FULL_ROUNDED -> Modifier
            .background(primary.copy(alpha = 0.16f))
        barStyle == AppBarStyle.NEON_GLOW -> Modifier
            .background(
                Brush.verticalGradient(
                    listOf(
                        primary.copy(alpha = 0.26f),
                        secondary.copy(alpha = 0.06f),
                    ),
                ),
            )
            .border(0.75.dp, primary.copy(alpha = 0.32f), pillShape)
        barStyle == AppBarStyle.CLASSIC -> Modifier.background(primary.copy(alpha = 0.16f))
        barStyle == AppBarStyle.COMPACT -> Modifier
            .background(primary.copy(alpha = 0.20f))
        else -> Modifier
            .background(primary.copy(alpha = 0.14f))
            .border(0.75.dp, primary.copy(alpha = 0.30f), pillShape)
    }

    val clickModifier = Modifier
        .animateContentSize()
        .clip(pillShape)
        .then(itemBgModifier)
        .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
        ) {
            if (selected) {
                onActiveTabTap()
            } else {
                haptics.play(Haptic.Select)
            }
            onClick()
        }

    val barSize by AppSettings.appBarSize.collectAsStateWithLifecycle()
    val barLabelMode by AppSettings.appBarLabelMode.collectAsStateWithLifecycle()
    val iconSize = when (barSize) {
        AppBarSize.COMPACT -> 20.dp
        AppBarSize.NORMAL -> TAB_ICON_SIZE
        AppBarSize.LARGE -> 25.dp
    }
    val itemVerticalPad = when (barSize) {
        AppBarSize.COMPACT -> 5.dp
        AppBarSize.NORMAL -> if (barStyle == AppBarStyle.COMPACT) 9.dp else 6.dp
        AppBarSize.LARGE -> 10.dp
    }
    val showLabel = when (barLabelMode) {
        AppBarLabelMode.ALWAYS -> true
        AppBarLabelMode.ACTIVE_ONLY -> selected
        AppBarLabelMode.HIDDEN -> false
        AppBarLabelMode.AUTO -> barStyle != AppBarStyle.COMPACT && (barStyle != AppBarStyle.KURO_PILL || selected)
    }

    if (barStyle == AppBarStyle.KURO_PILL) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
            modifier = modifier
                .then(clickModifier)
                .padding(horizontal = if (selected) 10.dp else 4.dp, vertical = if (barSize == AppBarSize.COMPACT) 7.dp else if (barSize == AppBarSize.LARGE) 12.dp else 10.dp),
        ) {
            Icon(
                imageVector = tab.icon,
                contentDescription = tab.label,
                tint = tint,
                modifier = Modifier
                    .size(iconSize)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    },
            )
            AnimatedVisibility(visible = showLabel) {
                Text(
                    text = tab.label,
                    style = tabLabelStyle(),
                    color = tint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    } else {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = modifier
                .then(clickModifier)
                .padding(
                    horizontal = 4.dp,
                    vertical = itemVerticalPad,
                ),
        ) {
            if (barStyle == AppBarStyle.MODERN_DOCK) {
                Box(
                    modifier = Modifier
                        .width(22.dp)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(if (selected) primary else Color.Transparent),
                )
                Spacer(Modifier.height(3.dp))
            }
            Icon(
                imageVector = tab.icon,
                contentDescription = tab.label,
                tint = tint,
                modifier = Modifier
                    .size(iconSize)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    },
            )
            if (barStyle == AppBarStyle.COMPACT && barLabelMode == AppBarLabelMode.AUTO) {
                Spacer(Modifier.height(3.dp))
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(if (selected) primary else Color.Transparent),
                )
            } else if (barStyle == AppBarStyle.NEON_GLOW) {
                if (showLabel) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = tab.label,
                        style = tabLabelStyle(),
                        color = tint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .height(2.5.dp)
                        .clip(CircleShape)
                        .background(if (selected) primary else Color.Transparent),
                )
            } else if (showLabel) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = tab.label,
                    style = tabLabelStyle(),
                    color = tint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
