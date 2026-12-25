package com.example.ui.theme

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.layer.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

/**
 * Native Jetpack Compose Liquid Glass engine inspired by optical SDF lens refraction
 * and spring-driven fluid morphing:
 * - API 33+: Real-time AGSL RuntimeShader backdrop refraction + chromatic rim dispersion + blur
 * - API 31-32: Hardware RenderEffect backdrop blur + specular Fresnel edge
 * - API 24-30: Zero-jank translucent gradient glass + crisp specular highlight border
 */
@Stable
class LiquidBackdropState(
    val graphicsLayer: GraphicsLayer,
    val enabled: Boolean
) {
    var sourceOriginInWindow by mutableStateOf(Offset.Zero)
}

val LocalLiquidBackdrop = staticCompositionLocalOf<LiquidBackdropState?> { null }

@Composable
fun rememberLiquidBackdropState(enabled: Boolean): LiquidBackdropState? {
    if (!enabled || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
    val layer = rememberGraphicsLayer()
    return remember(layer, enabled) {
        LiquidBackdropState(graphicsLayer = layer, enabled = true)
    }
}

fun Modifier.liquidBackdropSource(state: LiquidBackdropState?): Modifier {
    if (state == null || !state.enabled || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        return this
    }
    return this
        .onGloballyPositioned { coords ->
            if (coords.isAttached) {
                val pos = coords.positionInWindow()
                if (pos.x.isFinite() && pos.y.isFinite()) {
                    state.sourceOriginInWindow = pos
                }
            }
        }
        .drawWithContent {
            if (size.width > 0f && size.height > 0f) {
                state.graphicsLayer.record {
                    this@drawWithContent.drawContent()
                }
                drawLayer(state.graphicsLayer)
            } else {
                drawContent()
            }
        }
}

/**
 * Spring compression modifier operating strictly in the graphicsLayer phase (zero recomposition).
 */
fun Modifier.springPressScale(
    pressed: Boolean,
    pressedScale: Float = 0.965f
): Modifier = composed {
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = 0.56f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "liquid_spring_press"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Draws a soft, cached ambient Persian gradient behind screens when Liquid Glass is active,
 * giving refractive glass surfaces rich light and color to bend without per-frame allocations.
 */
@Composable
fun LiquidAmbientBackground(
    modifier: Modifier = Modifier
) {
    val colors = LocalEditorialColors.current
    if (!colors.isLiquidGlass) {
        Box(modifier = modifier.background(colors.paperBackground))
        return
    }
    val base = colors.paperBackground
    val turq = colors.accentTurquoise.copy(alpha = if (colors.isDark) 0.18f else 0.13f)
    val gold = colors.accentGold.copy(alpha = if (colors.isDark) 0.14f else 0.11f)

    Box(
        modifier = modifier.drawWithCache {
            val topGlow = Brush.radialGradient(
                colors = listOf(turq, Color.Transparent),
                center = Offset(size.width * 0.82f, size.height * 0.12f),
                radius = size.maxDimension * 0.58f
            )
            val bottomGlow = Brush.radialGradient(
                colors = listOf(gold, Color.Transparent),
                center = Offset(size.width * 0.18f, size.height * 0.82f),
                radius = size.maxDimension * 0.54f
            )
            onDrawBehind {
                drawRect(color = base)
                drawRect(brush = topGlow)
                drawRect(brush = bottomGlow)
            }
        }
    )
}

/**
 * Renders a Liquid Glass container with real-time backdrop refraction on API 33+,
 * blurred glass on API 31-32, and translucent specular glass on API 24-30.
 */
@Composable
fun LiquidGlassContainer(
    shape: Shape,
    cornerRadiusDp: Dp,
    modifier: Modifier = Modifier,
    refractionStrengthPx: Float = 20f,
    blurRadiusDp: Dp = 14.dp,
    tintOverride: Color? = null,
    borderWidth: Dp = 1.dp,
    useBackdropCapture: Boolean = true,
    contentAlignment: androidx.compose.ui.Alignment = androidx.compose.ui.Alignment.Center,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = LocalEditorialColors.current
    val backdrop = LocalLiquidBackdrop.current
    val view = LocalView.current
    val density = LocalDensity.current

    if (!colors.isLiquidGlass) {
        Box(
            modifier = modifier
                .clip(shape)
                .background(tintOverride ?: colors.cardSurface, shape)
                .border(borderWidth, colors.hairlineBorder, shape),
            contentAlignment = contentAlignment,
            content = content
        )
        return
    }

    val canCaptureBackdrop = useBackdropCapture &&
        backdrop != null &&
        backdrop.enabled &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        !view.isInEditMode

    val baseTint = tintOverride ?: colors.glassDockSurface
    val effectiveTint = if (canCaptureBackdrop) {
        baseTint
    } else {
        baseTint.copy(alpha = baseTint.alpha.coerceAtLeast(0.88f))
    }
    val cornerPx = remember(density, cornerRadiusDp) { with(density) { cornerRadiusDp.toPx() } }
    val blurPx = remember(density, blurRadiusDp) { with(density) { blurRadiusDp.toPx() } }

    var glassOriginInWindow by remember { mutableStateOf(Offset.Zero) }
    var glassSize by remember { mutableStateOf(IntSize.Zero) }

    val borderBrush = remember(colors.glassHighlightBorder, colors.glassEdgeRim) {
        Brush.linearGradient(
            colors = listOf(
                colors.glassHighlightBorder,
                colors.glassEdgeRim,
                colors.glassHighlightBorder.copy(alpha = 0.45f)
            )
        )
    }

    val shaderEffect = if (
        canCaptureBackdrop &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        glassSize.width > 4 &&
        glassSize.height > 4
    ) {
        rememberLiquidGlassRenderEffect(
            widthPx = glassSize.width.toFloat(),
            heightPx = glassSize.height.toFloat(),
            cornerRadiusPx = cornerPx,
            refractionStrengthPx = refractionStrengthPx,
            blurRadiusPx = blurPx,
            tintColor = effectiveTint,
            isDark = colors.isDark
        )
    } else if (canCaptureBackdrop && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        rememberBlurRenderEffect(blurPx)
    } else {
        null
    }

    Box(
        modifier = modifier
            .clip(shape)
            .then(
                if (canCaptureBackdrop) {
                    Modifier.onGloballyPositioned { coords ->
                        if (coords.isAttached) {
                            val pos = coords.positionInWindow()
                            if (pos.x.isFinite() && pos.y.isFinite()) {
                                glassOriginInWindow = pos
                            }
                            if (coords.size != glassSize) {
                                glassSize = coords.size
                            }
                        }
                    }
                } else {
                    Modifier
                }
            )
    ) {
        if (canCaptureBackdrop && backdrop != null) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        clip = true
                        this.shape = shape
                        if (shaderEffect != null) {
                            renderEffect = shaderEffect
                        }
                    }
                    .drawBehind {
                        val layer = backdrop.graphicsLayer
                        if (layer.size.width > 0 && layer.size.height > 0 && size.width > 0f && size.height > 0f) {
                            val relX = glassOriginInWindow.x - backdrop.sourceOriginInWindow.x
                            val relY = glassOriginInWindow.y - backdrop.sourceOriginInWindow.y
                            if (relX.isFinite() && relY.isFinite()) {
                                translate(left = -relX, top = -relY) {
                                    drawLayer(layer)
                                }
                            }
                        }
                    }
            )
        }

        // Specular sheen + subtle translucent tint overlay + edge highlight border
        // (Must NOT use matchParentSize so outer Box measures to content dimensions)
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            effectiveTint.copy(alpha = (effectiveTint.alpha + 0.08f).coerceAtMost(0.94f)),
                            effectiveTint
                        )
                    ),
                    shape = shape
                )
                .border(borderWidth, borderBrush, shape),
            contentAlignment = contentAlignment,
            content = content
        )
    }
}

@RequiresApi(Build.VERSION_CODES.S)
@Composable
private fun rememberBlurRenderEffect(blurRadiusPx: Float): androidx.compose.ui.graphics.RenderEffect? {
    return remember(blurRadiusPx) {
        runCatching {
            RenderEffect.createBlurEffect(
                blurRadiusPx.coerceAtLeast(1f),
                blurRadiusPx.coerceAtLeast(1f),
                Shader.TileMode.CLAMP
            ).asComposeRenderEffect()
        }.getOrNull()
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
private fun rememberLiquidGlassRenderEffect(
    widthPx: Float,
    heightPx: Float,
    cornerRadiusPx: Float,
    refractionStrengthPx: Float,
    blurRadiusPx: Float,
    tintColor: Color,
    isDark: Boolean
): androidx.compose.ui.graphics.RenderEffect? {
    val runtimeShader = remember {
        runCatching { RuntimeShader(LIQUID_GLASS_AGSL) }.getOrNull()
    } ?: return rememberBlurRenderEffect(blurRadiusPx)

    return remember(
        widthPx,
        heightPx,
        cornerRadiusPx,
        refractionStrengthPx,
        blurRadiusPx,
        tintColor,
        isDark
    ) {
        runCatching {
            runtimeShader.setFloatUniform("uSize", widthPx, heightPx)
            runtimeShader.setFloatUniform("uCornerRadius", cornerRadiusPx)
            runtimeShader.setFloatUniform("uRefraction", refractionStrengthPx)
            runtimeShader.setFloatUniform("uDispersion", (refractionStrengthPx * 0.16f).coerceIn(0f, 4.5f))
            runtimeShader.setFloatUniform(
                "uTint",
                tintColor.red,
                tintColor.green,
                tintColor.blue,
                if (isDark) 0.30f else 0.38f
            )
            runtimeShader.setFloatUniform("uIsDark", if (isDark) 1f else 0f)

            val blur = RenderEffect.createBlurEffect(
                blurRadiusPx.coerceAtLeast(1f),
                blurRadiusPx.coerceAtLeast(1f),
                Shader.TileMode.CLAMP
            )
            val refract = RenderEffect.createRuntimeShaderEffect(runtimeShader, "backdrop")
            RenderEffect.createChainEffect(refract, blur).asComposeRenderEffect()
        }.getOrElse {
            runCatching {
                RenderEffect.createBlurEffect(
                    blurRadiusPx.coerceAtLeast(1f),
                    blurRadiusPx.coerceAtLeast(1f),
                    Shader.TileMode.CLAMP
                ).asComposeRenderEffect()
            }.getOrNull()
        }
    }
}

private const val LIQUID_GLASS_AGSL = """
uniform shader backdrop;
uniform float2 uSize;
uniform float uCornerRadius;
uniform float uRefraction;
uniform float uDispersion;
uniform float4 uTint;
uniform float uIsDark;

float sdRoundRect(float2 p, float2 b, float r) {
    float2 q = abs(p) - b + r;
    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r;
}

half4 main(float2 fragCoord) {
    float2 safeSize = max(uSize, float2(2.0, 2.0));
    float2 halfSize = safeSize * 0.5;
    float r = clamp(uCornerRadius, 1.0, min(halfSize.x, halfSize.y));
    float2 p = fragCoord - halfSize;

    float d = sdRoundRect(p, halfSize, r);
    float bezel = clamp(min(halfSize.x, halfSize.y) * 0.45, 10.0, 34.0);
    float rimFactor = smoothstep(-bezel, 0.0, d);

    float eps = 1.5;
    float2 grad = float2(
        sdRoundRect(p + float2(eps, 0.0), halfSize, r) - sdRoundRect(p - float2(eps, 0.0), halfSize, r),
        sdRoundRect(p + float2(0.0, eps), halfSize, r) - sdRoundRect(p - float2(0.0, eps), halfSize, r)
    );
    float gradLen = max(length(grad), 0.0001);
    float2 normal = grad / gradLen;

    float bend = rimFactor * rimFactor * uRefraction;
    float2 refractedCoord = fragCoord - normal * bend;

    float2 maxBound = safeSize - float2(0.5, 0.5);
    float2 coordR = clamp(refractedCoord + normal * (rimFactor * uDispersion), float2(0.5), maxBound);
    float2 coordG = clamp(refractedCoord, float2(0.5), maxBound);
    float2 coordB = clamp(refractedCoord - normal * (rimFactor * uDispersion), float2(0.5), maxBound);

    half rCol = backdrop.eval(coordR).r;
    half gCol = backdrop.eval(coordG).g;
    half bCol = backdrop.eval(coordB).b;
    half aCol = backdrop.eval(coordG).a;
    half4 glass = half4(rCol, gCol, bCol, max(aCol, half(1.0)));

    glass.rgb = mix(glass.rgb, half3(uTint.rgb), half(uTint.a));

    float lightAlign = max(dot(-normal, normalize(float2(-0.55, -0.83))), 0.0);
    float bottomBounce = max(dot(-normal, normalize(float2(0.45, 0.89))), 0.0);
    float edgeBand = smoothstep(-4.5, -0.5, d) * (1.0 - smoothstep(-0.5, 1.0, d));
    float specStrength = (uIsDark > 0.5) ? 0.30 : 0.56;
    float highlight = (lightAlign * 0.85 + bottomBounce * 0.25) * edgeBand * specStrength;
    float innerGlow = rimFactor * (uIsDark > 0.5 ? 0.05 : 0.12);

    glass.rgb = clamp(glass.rgb + half3(highlight + innerGlow), half3(0.0), half3(1.0));
    return glass;
}
"""
