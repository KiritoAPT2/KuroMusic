package com.kuromusic.ui.player

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * The cover behind the player, blurred and slowly warped: Mochy's
 * cover-gradient backdrop. Android draws the warp as a bitmap mesh; other
 * hosts zoom the blurred cover in place.
 */
@Composable
expect fun CoverWarpBackdrop(
    imageUrl: String?,
    animate: Boolean,
    modifier: Modifier = Modifier,
)
