package com.kuromusic.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kuromusic.data.settings.AppSettings
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Overlay de barra de desplazamiento rápida y arrastrable para listas largas.
 * Se activa/desactiva desde Ajustes → Apariencia → Barra de desplazamiento rápida.
 */
@Composable
fun DraggableScrollbarOverlay(
    listState: LazyListState,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    thumbColor: Color = MaterialTheme.colorScheme.primary,
    minItems: Int = 15,
) {
    val enabled by AppSettings.fastScrollbarEnabled.collectAsStateWithLifecycle()
    if (!enabled) return

    val totalItems by remember { derivedStateOf { listState.layoutInfo.totalItemsCount } }
    if (totalItems < minItems) return

    val visibleCount by remember { derivedStateOf { listState.layoutInfo.visibleItemsInfo.size } }
    if (visibleCount <= 0 || visibleCount >= totalItems) return

    val firstVisible by remember { derivedStateOf { listState.firstVisibleItemIndex } }
    val scrollFraction = (firstVisible.toFloat() / (totalItems - visibleCount).coerceAtLeast(1)).coerceIn(0f, 1f)

    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(scrollFraction) }
    var visible by remember { mutableStateOf(false) }

    val active = listState.isScrollInProgress || isDragging
    LaunchedEffect(active) {
        if (active) {
            visible = true
        } else {
            delay(1400L)
            visible = false
        }
    }

    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = if (visible) 150 else 380),
        label = "scrollbarAlpha",
    )
    val thumbWidth by animateDpAsState(
        targetValue = if (isDragging) 9.dp else 5.dp,
        animationSpec = tween(durationMillis = 150),
        label = "scrollbarWidth",
    )

    if (alpha <= 0.01f && !active) return

    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val thumbHeightDp = 46.dp
    val topPad = contentPadding.calculateTopPadding() + 8.dp
    val bottomPad = contentPadding.calculateBottomPadding() + 8.dp

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(top = topPad, bottom = bottomPad),
    ) {
        val trackHeightPx = with(density) { (maxHeight - thumbHeightDp).coerceAtLeast(1.dp).toPx() }
        val currentFraction = if (isDragging) dragFraction else scrollFraction
        val offsetY = (currentFraction * trackHeightPx).roundToInt()

        // Zona táctil generosa en el borde derecho para agarrar cómodamente con el pulgar
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .width(28.dp)
                .alpha(alpha)
                .pointerInput(totalItems, visibleCount, trackHeightPx) {
                    detectVerticalDragGestures(
                        onDragStart = { offset ->
                            isDragging = true
                            val f = ((offset.y - with(density) { thumbHeightDp.toPx() } / 2f) / trackHeightPx).coerceIn(0f, 1f)
                            dragFraction = f
                            val target = (f * (totalItems - visibleCount).coerceAtLeast(1)).roundToInt().coerceIn(0, totalItems - 1)
                            scope.launch { listState.scrollToItem(target) }
                        },
                        onVerticalDrag = { change, _ ->
                            change.consume()
                            val f = ((change.position.y - with(density) { thumbHeightDp.toPx() } / 2f) / trackHeightPx).coerceIn(0f, 1f)
                            dragFraction = f
                            val target = (f * (totalItems - visibleCount).coerceAtLeast(1)).roundToInt().coerceIn(0, totalItems - 1)
                            scope.launch { listState.scrollToItem(target) }
                        },
                        onDragEnd = { isDragging = false },
                        onDragCancel = { isDragging = false },
                    )
                },
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 3.dp)
                    .offset { IntOffset(0, offsetY) }
                    .width(thumbWidth)
                    .height(thumbHeightDp)
                    .clip(CircleShape)
                    .background(thumbColor.copy(alpha = if (isDragging) 0.95f else 0.72f)),
            )
        }
    }
}

