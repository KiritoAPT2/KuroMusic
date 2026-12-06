package com.kuromusic.ui.skin

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
actual fun MochyShaderBox(
    shaderCode: String?,
    uniforms: Map<String, Float>,
    progress: Float,
    isPlaying: Boolean,
    coverColorArgb: Int,
    playedColorArgb: Int,
    remainingColorArgb: Int,
    accentColorArgb: Int,
    modifier: Modifier,
    fallback: @Composable () -> Unit,
) {
    fallback()
}

actual fun Modifier.mochyBlurEffect(blurDp: Float): Modifier = this
