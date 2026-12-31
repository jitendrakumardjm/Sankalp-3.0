package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * GPU-friendly floating micro-scale press bounce (scales to 0.97f on press and springs back to 1.0f).
 * Uses graphicsLayer so scrolling and touch interactions stay 60fps with zero relayout cost.
 */
fun Modifier.floatingPressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.97f,
    enabled: Boolean = true,
): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (enabled && isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "floating_press_scale",
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * iOS Liquid/Crystal Glass specular top highlight + faint accent glow when pressed or active.
 * Completely disabled (zero draw overhead) when the user turns off "Frosted Glass Effect".
 */
fun Modifier.glassSpecularHighlight(
    cornerRadius: Dp = 20.dp,
    glowActive: Boolean = false,
    accentColor: Color = Color.Unspecified,
): Modifier = composed {
    val glass = LocalGlassStyle.current
    if (!glass.enabled) return@composed this

    val resolvedAccent = if (accentColor == Color.Unspecified) {
        MaterialTheme.colorScheme.primary
    } else {
        accentColor
    }

    val glowAlpha by animateFloatAsState(
        targetValue = if (glowActive) {
            if (glass.isDark) 0.22f else 0.16f
        } else {
            0f
        },
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "glass_glow_alpha",
    )

    val topSheenAlpha = when {
        glass.isDark && glass.hasPoster -> 0.18f
        glass.isDark -> 0.13f
        glass.hasPoster -> 0.30f
        else -> 0.22f
    }
    val rimAlpha = if (glass.isDark) 0.22f else 0.48f
    val rimAccentAlpha = if (glass.isDark) 0.20f else 0.12f

    this.drawWithCache {
        if (size.width <= 0f || size.height <= 0f) {
            return@drawWithCache onDrawWithContent { drawContent() }
        }
        val radiusPx = cornerRadius.toPx().coerceAtLeast(0f)
        val cr = CornerRadius(radiusPx, radiusPx)
        val sheenEndY = (size.height * 0.42f).coerceAtLeast(1f)
        val rimEndY = (size.height * 0.40f).coerceAtLeast(1f)
        val sheenBrush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = topSheenAlpha),
                resolvedAccent.copy(alpha = topSheenAlpha * 0.22f),
                Color.Transparent,
            ),
            startY = 0f,
            endY = sheenEndY,
        )
        val rimStroke = Stroke(width = 1.dp.toPx())
        val rimBrush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = rimAlpha),
                resolvedAccent.copy(alpha = rimAccentAlpha),
                Color.Transparent,
            ),
            startY = 0f,
            endY = rimEndY,
        )

        onDrawWithContent {
            drawContent()
            // Subtle top inner light reflection (always on when frosted glass is enabled)
            drawRoundRect(
                brush = sheenBrush,
                topLeft = Offset.Zero,
                size = Size(size.width, sheenEndY.coerceAtMost(size.height)),
                cornerRadius = cr,
            )
            // Delicate upper specular rim highlight
            drawRoundRect(
                brush = rimBrush,
                topLeft = Offset(0.5.dp.toPx(), 0.5.dp.toPx()),
                size = Size(
                    (size.width - 1.dp.toPx()).coerceAtLeast(0f),
                    (size.height - 1.dp.toPx()).coerceAtLeast(0f),
                ),
                cornerRadius = cr,
                style = rimStroke,
            )
            // Soft accent-colored liquid glass glow when pressed/expanded/active
            if (glowAlpha > 0.004f && size.maxDimension > 0f) {
                val glowBrush = Brush.radialGradient(
                    colors = listOf(
                        resolvedAccent.copy(alpha = glowAlpha),
                        resolvedAccent.copy(alpha = glowAlpha * 0.35f),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.12f),
                    radius = (size.maxDimension * 0.85f).coerceAtLeast(1f),
                )
                drawRoundRect(
                    brush = glowBrush,
                    topLeft = Offset.Zero,
                    size = size,
                    cornerRadius = cr,
                )
            }
        }
    }
}

/**
 * Returns a BorderStroke that softly illuminates with the accent color when pressed or active
 * while Frosted Glass is enabled. Falls back cleanly to standard glass border or outline.
 */
@Composable
fun rememberGlassGlowBorder(
    active: Boolean,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    fallback: BorderStroke? = null,
    width: Dp = 1.dp,
): BorderStroke? {
    val glass = LocalGlassStyle.current
    if (!glass.enabled) return fallback

    val idleColor = if (glass.isDark) {
        Color.White.copy(alpha = if (glass.hasPoster) 0.22f else 0.14f)
    } else {
        Color.White.copy(alpha = if (glass.hasPoster) 0.68f else 0.55f)
    }
    val activeColor = accentColor.copy(alpha = if (glass.isDark) 0.42f else 0.36f)

    val animatedColor by animateColorAsState(
        targetValue = if (active) activeColor else idleColor,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "glass_border_glow",
    )
    return BorderStroke(width, animatedColor)
}
