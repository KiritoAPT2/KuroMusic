package com.kuromusic.ui.skin

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
actual fun MochyShaderBox(
    shaderCode: String?,
    uniforms: Map<String, Float>,
    modifier: Modifier,
    fallback: @Composable () -> Unit,
) {
    fallback()
}

