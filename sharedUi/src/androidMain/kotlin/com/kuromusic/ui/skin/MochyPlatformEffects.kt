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
import androidx.compose.ui.platform.LocalDensity

private data class AgslUniformDecl(val type: String, val name: String)

private val UNIFORM_REGEX = Regex("""uniform\s+(float[234]?|int[234]?|half[234]?|shader)\s+([A-Za-z_][A-Za-z0-9_]*)\s*;""")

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
    // Shaders that sample an input `uniform shader content` cannot be drawn standalone via ShaderBrush.
    val decls = remember(shaderCode) {
        UNIFORM_REGEX.findAll(shaderCode).map { m ->
            AgslUniformDecl(m.groupValues[1], m.groupValues[2])
        }.toList()
    }
    if (decls.any { it.type == "shader" }) {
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
    val densityPx = LocalDensity.current.density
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
        if (size.width <= 1f || size.height <= 1f) return@Canvas
        val ready = runCatching {
            decls.forEach { d ->
                when (d.type) {
                    "float", "half" -> {
                        val v = uniforms[d.name] ?: when (d.name) {
                            "time", "iTime", "uTime" -> timeSec
                            "density" -> densityPx
                            "playing", "intensity", "zoom" -> 1f
                            "bass", "mid", "treble", "level" -> 0.35f
                            else -> 0f
                        }
                        compiled.setFloatUniform(d.name, v)
                    }
                    "float2", "half2" -> {
                        when (d.name) {
                            "size", "resolution", "iResolution", "uResolution" ->
                                compiled.setFloatUniform(d.name, size.width, size.height)
                            else -> compiled.setFloatUniform(d.name, 0f, 0f)
                        }
                    }
                    "float3", "half3" -> compiled.setFloatUniform(d.name, 0f, 0f, 0f)
                    "float4", "half4" -> compiled.setFloatUniform(d.name, 1f, 0.35f, 0.12f, 0.35f)
                    "int" -> compiled.setIntUniform(d.name, uniforms[d.name]?.toInt() ?: 0)
                }
            }
            ShaderBrush(compiled)
        }.getOrNull() ?: return@Canvas
        runCatching {
            drawRect(brush = ready)
        }
    }
}
