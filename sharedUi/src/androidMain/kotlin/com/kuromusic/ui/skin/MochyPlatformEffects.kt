package com.kuromusic.ui.skin

import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ShaderBrush

@Composable
actual fun MochyShaderBox(
    shaderCode: String?,
    uniforms: Map<String, Float>,
    modifier: Modifier,
    fallback: @Composable () -> Unit,
) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || shaderCode.isNullOrBlank()) {
        fallback()
        return
    }
    val compiled = remember(shaderCode) {
        runCatching { RuntimeShader(shaderCode) }.getOrNull()
    }
    if (compiled == null) {
        fallback()
        return
    }
    val transition = rememberInfiniteTransition(label = "mochy_agsl_time")
    val timeSec by transition.animateFloat(
        initialValue = 0f,
        targetValue = 60f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 60_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "mochy_agsl_u_time",
    )
    Canvas(modifier = modifier) {
        val ok = runCatching {
            runCatching { compiled.setFloatUniform("resolution", size.width, size.height) }
            runCatching { compiled.setFloatUniform("iResolution", size.width, size.height) }
            runCatching { compiled.setFloatUniform("uResolution", size.width, size.height) }
            runCatching { compiled.setFloatUniform("time", timeSec) }
            runCatching { compiled.setFloatUniform("iTime", timeSec) }
            runCatching { compiled.setFloatUniform("uTime", timeSec) }
            uniforms.forEach { (k, v) ->
                runCatching { compiled.setFloatUniform(k, v) }
            }
            drawRect(brush = ShaderBrush(compiled))
        }.isSuccess
        if (!ok) {
            // If a uniform mismatch happens at draw time, avoid crashing the frame.
        }
    }
}

