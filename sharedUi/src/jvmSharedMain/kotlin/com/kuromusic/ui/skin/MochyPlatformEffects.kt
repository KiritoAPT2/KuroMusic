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
    modifier: Modifier,
    fallback: @Composable () -> Unit,
)

