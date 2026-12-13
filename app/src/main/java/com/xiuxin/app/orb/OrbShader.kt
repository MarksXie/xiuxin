package com.xiuxin.app.orb

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush

object OrbShaderFactory {

    private const val STARRY_AGSL = """
        uniform float2 uResolution;
        uniform float uTime;
        uniform float4 uCoreColor;
        uniform float4 uSecColor;
        uniform float uCondensation;
        uniform float uVoidAlpha;

        float hash(float2 p) {
            return fract(sin(dot(p, float2(127.1, 311.7))) * 43758.5453);
        }

        float noise(float2 p) {
            float2 i = floor(p);
            float2 f = fract(p);
            float2 u = f * f * (3.0 - 2.0 * f);
            return mix(
                mix(hash(i + float2(0.0, 0.0)), hash(i + float2(1.0, 0.0)), u.x),
                mix(hash(i + float2(0.0, 1.0)), hash(i + float2(1.0, 1.0)), u.x),
                u.y
            );
        }

        half4 main(float2 fragCoord) {
            float2 uv = (fragCoord - 0.5 * uResolution) / min(uResolution.x, uResolution.y);
            float dist = length(uv);
            float radius = 0.34;
            float n = noise(uv * 5.0 + float2(uTime * 0.4, -uTime * 0.3));
            float n2 = noise(uv * 9.0 - float2(uTime * 0.25, uTime * 0.35));
            float swirl = n * 0.6 + n2 * 0.4;

            float edgeSoft = mix(0.14, 0.03, uCondensation);
            float body = smoothstep(radius + edgeSoft, radius - edgeSoft * 0.8, dist + (swirl - 0.5) * 0.05);
            float glow = exp(-dist * 4.5) * 0.55;

            float4 col = mix(uSecColor, uCoreColor, clamp(swirl * 1.15, 0.0, 1.0));
            float alpha = clamp(body * uVoidAlpha + glow, 0.0, 1.0);
            return half4(col.rgb * alpha, alpha);
        }
    """

    private const val INK_AGSL = """
        uniform float2 uResolution;
        uniform float uTime;
        uniform float4 uCoreColor;
        uniform float4 uSecColor;
        uniform float uCondensation;
        uniform float uVoidAlpha;

        float hash(float2 p) {
            return fract(sin(dot(p, float2(41.3, 289.1))) * 43758.5453);
        }

        float noise(float2 p) {
            float2 i = floor(p);
            float2 f = fract(p);
            float2 u = f * f * (3.0 - 2.0 * f);
            return mix(
                mix(hash(i), hash(i + float2(1.0, 0.0)), u.x),
                mix(hash(i + float2(0.0, 1.0)), hash(i + float2(1.0, 1.0)), u.x),
                u.y
            );
        }

        half4 main(float2 fragCoord) {
            float2 uv = (fragCoord - 0.5 * uResolution) / min(uResolution.x, uResolution.y);
            float dist = length(uv);
            float radius = 0.34;
            float inkWash = noise(uv * 4.2 + float2(uTime * 0.2, uTime * 0.15));
            float paperGrain = noise(uv * 16.0) * 0.18;
            float edgeSoft = mix(0.15, 0.035, uCondensation);
            float body = smoothstep(radius + edgeSoft, radius - edgeSoft, dist + (inkWash - 0.5) * 0.07);
            float rimInk = smoothstep(0.06, 0.0, abs(dist - radius + (inkWash - 0.5) * 0.04)) * 0.35;

            float4 col = mix(uCoreColor, uSecColor, clamp(inkWash + paperGrain, 0.0, 1.0));
            float alpha = clamp((body * 0.88 + rimInk) * uVoidAlpha, 0.0, 1.0);
            return half4(col.rgb * alpha, alpha);
        }
    """

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    fun createBrush(
        isInkTheme: Boolean,
        width: Float,
        height: Float,
        timeSec: Float,
        coreColor: Color,
        secColor: Color,
        condensation: Float,
        voidAlpha: Float
    ): ShaderBrush {
        val shader = RuntimeShader(if (isInkTheme) INK_AGSL else STARRY_AGSL)
        shader.setFloatUniform("uResolution", width.coerceAtLeast(1f), height.coerceAtLeast(1f))
        shader.setFloatUniform("uTime", timeSec)
        shader.setFloatUniform(
            "uCoreColor",
            coreColor.red, coreColor.green, coreColor.blue, coreColor.alpha
        )
        shader.setFloatUniform(
            "uSecColor",
            secColor.red, secColor.green, secColor.blue, secColor.alpha
        )
        shader.setFloatUniform("uCondensation", condensation)
        shader.setFloatUniform("uVoidAlpha", voidAlpha)
        return ShaderBrush(shader)
    }
}
