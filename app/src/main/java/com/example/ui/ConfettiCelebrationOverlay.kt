package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class CelebrationEvent(
    val id: Long,
    val isAllComplete: Boolean,
    val message: String,
)

private enum class ConfettiShape {
    RIBBON,
    CIRCLE,
    DIAMOND,
}

private data class ConfettiParticle(
    val originX: Float,       // normalized 0..1
    val originY: Float,       // normalized 0..1
    val vx: Float,            // normalized width per second-ish factor
    val vy: Float,            // initial upward impulse
    val gravity: Float,
    val swayAmp: Float,
    val swayFreq: Float,
    val phase: Float,
    val sizeDp: Float,
    val aspect: Float,
    val rotationStart: Float,
    val rotationSpeed: Float,
    val color: Color,
    val shape: ConfettiShape,
)

private val CelebrationColors = listOf(
    Color(0xFFFFC107), // Gold
    Color(0xFF10B981), // Emerald
    Color(0xFF3B82F6), // Sky Blue
    Color(0xFFF43F5E), // Rose Pink
    Color(0xFFA855F7), // Lavender Purple
    Color(0xFFFF7043), // Warm Coral
    Color(0xFF06B6D4), // Cyan Aqua
    Color(0xFF84CC16), // Fresh Lime
)

private fun buildParticles(seed: Long, isGrand: Boolean): List<ConfettiParticle> {
    val rng = Random(seed)
    val count = if (isGrand) 90 else 50
    val shapes = ConfettiShape.entries
    return List(count) { idx ->
        val originMode = if (isGrand) idx % 3 else idx % 2
        val originX = when {
            isGrand && originMode == 0 -> 0.12f + rng.nextFloat() * 0.12f
            isGrand && originMode == 1 -> 0.76f + rng.nextFloat() * 0.12f
            else -> 0.30f + rng.nextFloat() * 0.40f
        }
        val originY = if (isGrand && originMode != 2) {
            0.52f + rng.nextFloat() * 0.14f
        } else {
            0.08f + rng.nextFloat() * 0.10f
        }
        val spreadX = when {
            isGrand && originMode == 0 -> 0.18f + rng.nextFloat() * 0.58f
            isGrand && originMode == 1 -> -(0.18f + rng.nextFloat() * 0.58f)
            else -> (rng.nextFloat() - 0.5f) * 1.15f
        }
        val upward = if (isGrand) {
            -(0.58f + rng.nextFloat() * 0.58f)
        } else {
            -(0.28f + rng.nextFloat() * 0.42f)
        }
        ConfettiParticle(
            originX = originX,
            originY = originY,
            vx = spreadX,
            vy = upward,
            gravity = if (isGrand) 1.65f + rng.nextFloat() * 0.55f else 1.45f + rng.nextFloat() * 0.45f,
            swayAmp = 0.015f + rng.nextFloat() * 0.032f,
            swayFreq = 2.0f + rng.nextFloat() * 2.5f,
            phase = rng.nextFloat() * (2f * PI.toFloat()),
            sizeDp = if (isGrand) 7f + rng.nextFloat() * 6f else 6f + rng.nextFloat() * 4.5f,
            aspect = 0.42f + rng.nextFloat() * 0.30f,
            rotationStart = rng.nextFloat() * 360f,
            rotationSpeed = (rng.nextFloat() - 0.5f) * 720f,
            color = CelebrationColors[rng.nextInt(CelebrationColors.size)],
            shape = shapes[rng.nextInt(shapes.size)],
        )
    }
}

/**
 * Lightweight, non-blocking Jetpack Compose Canvas confetti burst + encouraging top banner.
 * Uses zero per-frame allocations and never intercepts touch events.
 */
@Composable
fun ConfettiCelebrationOverlay(
    event: CelebrationEvent?,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (event == null) return

    val particles = remember(event.id) {
        try {
            buildParticles(event.id, event.isAllComplete)
        } catch (_: Throwable) {
            emptyList()
        }
    }
    val progress = remember(event.id) { Animatable(0f) }
    var showBanner by remember(event.id) { mutableStateOf(false) }

    LaunchedEffect(event.id) {
        try {
            showBanner = true
            val burstDuration = if (event.isAllComplete) 1850 else 1500
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = burstDuration, easing = LinearEasing),
            )
            // Allow banner to linger briefly on grand completion before fading cleanly.
            if (event.isAllComplete) {
                delay(450)
            }
            showBanner = false
            delay(260)
            onFinished()
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Throwable) {
            showBanner = false
            onFinished()
        }
    }

    val bannerBg = if (event.isAllComplete) {
        Color(0xFFFFF8E1)
    } else {
        MaterialTheme.colorScheme.surfaceContainerLowest
    }
    val bannerBorder = if (event.isAllComplete) {
        Color(0xFFFFB300)
    } else {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
    }
    val bannerText = if (event.isAllComplete) {
        Color(0xFF3E2700)
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val bannerIconTint = if (event.isAllComplete) {
        Color(0xFFE69500)
    } else {
        MaterialTheme.colorScheme.primary
    }

    val diamondPath = remember { Path() }

    Box(modifier = modifier.fillMaxSize()) {
        // Confetti Canvas layer — strictly pass-through (no pointer modifiers)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas
            val t = progress.value
            if (t < 1f && particles.isNotEmpty()) {
                try {
                    val globalAlpha = if (t > 0.68f) {
                        ((1f - t) / 0.32f).coerceIn(0f, 1f)
                    } else {
                        1f
                    }
                    val easedT = FastOutSlowInEasing.transform((t * 1.15f).coerceAtMost(1f))
                    for (i in particles.indices) {
                        val p = particles[i]
                        val sway = sin((t * p.swayFreq * 2f * PI.toFloat()) + p.phase) * p.swayAmp
                        val px = (p.originX + p.vx * easedT * 0.62f + sway) * w
                        val py = (p.originY + p.vy * t + 0.5f * p.gravity * t * t) * h
                        if (py < -40f || py > h + 40f || px < -40f || px > w + 40f) continue

                        val sizePx = (p.sizeDp * density).coerceAtLeast(1f)
                        val angle = p.rotationStart + p.rotationSpeed * t
                        val color = p.color.copy(alpha = globalAlpha)

                        when (p.shape) {
                            ConfettiShape.CIRCLE -> {
                                drawCircle(
                                    color = color,
                                    radius = (sizePx * 0.45f).coerceAtLeast(0.5f),
                                    center = Offset(px, py),
                                )
                            }
                            ConfettiShape.RIBBON -> {
                                val rw = (sizePx * 1.3f).coerceAtLeast(1f)
                                val rh = (sizePx * p.aspect).coerceAtLeast(1f)
                                rotate(degrees = angle, pivot = Offset(px, py)) {
                                    drawRoundRect(
                                        color = color,
                                        topLeft = Offset(px - rw / 2f, py - rh / 2f),
                                        size = Size(rw, rh),
                                        cornerRadius = CornerRadius(rh * 0.4f, rh * 0.4f),
                                    )
                                }
                            }
                            ConfettiShape.DIAMOND -> {
                                val half = (sizePx * 0.55f).coerceAtLeast(0.5f)
                                rotate(degrees = angle, pivot = Offset(px, py)) {
                                    diamondPath.reset()
                                    diamondPath.moveTo(px, py - half)
                                    diamondPath.lineTo(px + half * 0.72f, py)
                                    diamondPath.lineTo(px, py + half)
                                    diamondPath.lineTo(px - half * 0.72f, py)
                                    diamondPath.close()
                                    drawPath(path = diamondPath, color = color)
                                }
                            }
                        }
                    }
                } catch (_: Throwable) {
                    // Never crash UI on confetti draw error.
                }
            }
        }

        // Crisp floating celebratory banner at top-center (non-blocking)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(top = 68.dp, start = 20.dp, end = 20.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            AnimatedVisibility(
                visible = showBanner,
                enter = fadeIn(tween(180)) + slideInVertically(
                    initialOffsetY = { -it },
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                ),
                exit = fadeOut(tween(240)) + slideOutVertically(
                    targetOffsetY = { -it / 2 },
                    animationSpec = tween(240),
                ),
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = bannerBg.copy(alpha = 0.96f),
                    border = BorderStroke(
                        width = if (event.isAllComplete) 2.dp else 1.dp,
                        color = bannerBorder,
                    ),
                    shadowElevation = if (event.isAllComplete) 10.dp else 6.dp,
                    modifier = Modifier.testTag("celebration_banner"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = if (event.isAllComplete) {
                                Icons.Rounded.EmojiEvents
                            } else {
                                Icons.Rounded.AutoAwesome
                            },
                            contentDescription = null,
                            tint = bannerIconTint,
                            modifier = Modifier.size(if (event.isAllComplete) 22.dp else 18.dp),
                        )
                        Text(
                            text = event.message,
                            style = if (event.isAllComplete) {
                                MaterialTheme.typography.titleSmall
                            } else {
                                MaterialTheme.typography.labelLarge
                            },
                            fontWeight = FontWeight.Bold,
                            color = bannerText,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}
