package com.kuromusic.ui.skin

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Renders an AGSL shader block when supported by the host platform (Android 13+),
 * falling back to [fallback] on unsupported platforms or shader compilation errors.
 */
@Composable
expect fun MochyShaderBox(
    shaderCode: String?,
    uniforms: Map<String, Float>,
    progress: Float = 0f,
    isPlaying: Boolean = false,
    coverColorArgb: Int = 0xFF8B5CF6.toInt(),
    playedColorArgb: Int = 0xFF6366F1.toInt(),
    remainingColorArgb: Int = 0xFF334155.toInt(),
    accentColorArgb: Int = 0xFFFF5A1F.toInt(),
    modifier: Modifier,
    fallback: @Composable () -> Unit,
)

/**
 * Applies a RenderEffect blur on platforms that support it (Android 12+), no-op otherwise.
 */
expect fun Modifier.mochyBlurEffect(blurDp: Float): Modifier
