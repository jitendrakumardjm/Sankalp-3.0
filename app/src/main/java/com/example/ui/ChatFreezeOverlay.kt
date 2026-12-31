package com.example.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.i18n.appStrings
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class AmbientFlake(
    val baseX: Float,
    val startY: Float,
    val speed: Float,
    val radiusDp: Float,
    val swayAmp: Float,
    val swayPhase: Float,
    val alpha: Float,
)

private val SlowFrostEase = CubicBezierEasing(0.24f, 0.58f, 0.34f, 1.0f)

private const val STORY_BEAT_DURATION_SECONDS = 10.2f

/**
 * Balanced, uncluttered full-screen translucent icy frosted-glass idle overlay for Private Partner Chat.
 * - Covers the ENTIRE vertical screen from top header to bottom input bar.
 * - Spreads slowly (~7.2s) inward from edges/corners while keeping chat text softly readable.
 * - Keeps permanent corner scenery calm and sparse (cozy bottom-left igloo, upper-right winter cottage,
 *   delicate frosted pine silhouettes, soft snowbanks, and gently drifting snow).
 * - Runs a captivating rotating one-group-at-a-time storytelling cycle (strictly 2–3 tiny characters at once):
 *   Emerge -> Play across wide spans of the screen (~7–8s) -> Return / drive off -> Calm frosted breath (~0.9s)
 *   -> Next fresh game in a different zone!
 * - Single tap immediately unlocks live chat while smoothly reversing frost, scenery & active characters
 *   back toward the edges/corners over ~1.6s.
 */
@Composable
fun ChatFreezeOverlay(
    visible: Boolean,
    onDismiss: () -> Unit,
    onSpreadChanged: (Float) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val s = appStrings()

    // 0f = completely clear, 1f = gently frosted across the full vertical screen.
    val spread = remember { Animatable(0f) }

    LaunchedEffect(visible) {
        if (visible) {
            spread.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 7200, easing = SlowFrostEase),
            )
        } else {
            spread.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            )
        }
    }

    val p = spread.value
    LaunchedEffect(p) {
        onSpreadChanged(p)
    }

    // Track rotating storytelling beat clock while overlay is shown
    var storyClockSec by remember { mutableFloatStateOf(0f) }
    var sceneOffset by remember { mutableIntStateOf(0) }

    LaunchedEffect(visible) {
        if (visible) {
            // Reset clock gently on each new freeze, starting on the next fresh scene each time!
            storyClockSec = 0f
            sceneOffset = (sceneOffset + 1) % FreezeStoryScene.entries.size
            var lastNanos = 0L
            while (true) {
                withFrameNanos { now ->
                    if (lastNanos != 0L) {
                        val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.08f)
                        storyClockSec += dt
                    }
                    lastNanos = now
                }
            }
        }
    }

    if (!visible && p <= 0.004f) {
        return
    }

    val scenes = FreezeStoryScene.entries
    val rawBeatIdx = (storyClockSec / STORY_BEAT_DURATION_SECONDS).toInt()
    val beatT = ((storyClockSec % STORY_BEAT_DURATION_SECONDS) / STORY_BEAT_DURATION_SECONDS).coerceIn(0f, 1f)
    val activeScene = scenes[(rawBeatIdx + sceneOffset) % scenes.size]
    val activeBeat = StoryBeat(scene = activeScene, t = beatT)

    // Warm doorway glow pulses gently on the house the current group emerges from / returns to
    val doorwayPulse = when {
        beatT < 0.16f -> sin((beatT / 0.16f) * PI).toFloat()
        beatT in 0.78f..0.94f -> sin(((beatT - 0.78f) / 0.16f) * PI).toFloat()
        else -> 0f
    }
    val leftDoorGlow = if (activeScene == FreezeStoryScene.KITE_FLYING || activeScene == FreezeStoryScene.SNOWMAN_BUILD) doorwayPulse else 0f
    val rightDoorGlow = if (activeScene == FreezeStoryScene.ICE_SKATING) doorwayPulse else 0f

    val flakes = remember {
        List(30) { i ->
            val seed = (i * 43 + 17) % 100
            AmbientFlake(
                baseX = ((i * 71 + 13) % 100) / 100f,
                startY = seed / 100f,
                speed = 0.14f + (i % 5) * 0.06f,
                radiusDp = 1.15f + (i % 4) * 0.70f,
                swayAmp = 0.015f + (i % 3) * 0.01f,
                swayPhase = i * 0.95f,
                alpha = 0.26f + (i % 4) * 0.12f,
            )
        }
    }

    val infinite = rememberInfiniteTransition(label = "serene_frost_loop")
    val slowLoop by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "serene_slow_loop",
    )
    val waveAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "serene_wave_angle",
    )
    val shimmer by infinite.animateFloat(
        initialValue = 0.64f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "serene_shimmer",
    )

    // Intercept taps only while actively frozen; single tap immediately unlocks live chat
    // while frost, scenery, and characters smoothly pull back toward the edges/corners (~1.6s).
    val interaction = remember { MutableInteractionSource() }
    val tapMod = if (visible) {
        Modifier
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onDismiss,
            )
            .testTag("chat_freeze_overlay")
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .zIndex(50f)
            .then(tapMod),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas
            val maxDim = size.maxDimension.coerceAtLeast(1f)
            val e = p.coerceIn(0f, 1f)

            // 1. Translucent dark-tinted frosted-glass icy tint (chat text stays softly readable)
            val centerVeilAlpha = ((e - 0.14f) / 0.86f).coerceIn(0f, 1f) * 0.30f
            if (centerVeilAlpha > 0.004f) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF061626).copy(alpha = centerVeilAlpha * 1.15f),
                            Color(0xFF0B253A).copy(alpha = centerVeilAlpha * 0.84f),
                            Color(0xFF051320).copy(alpha = centerVeilAlpha * 1.18f),
                        ),
                    ),
                )
            }

            // 2. Slow creeping radial frost mist from all 4 corners
            val cornerR = (maxDim * (0.06f + 0.82f * e)).coerceAtLeast(1f)
            val rippleShift = sin(waveAngle) * 14.dp.toPx() * e
            val coreAlpha = (0.26f + 0.25f * e) * e
            val haloAlpha = (0.10f + 0.14f * e) * e
            listOf(
                Offset(0f, 0f),
                Offset(w, 0f),
                Offset(0f, h),
                Offset(w, h),
            ).forEachIndexed { idx, c ->
                val localR = (cornerR + if (idx % 2 == 0) rippleShift else -rippleShift).coerceAtLeast(1f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0xFF071B2E).copy(alpha = coreAlpha.coerceIn(0f, 0.56f)),
                            0.45f to Color(0xFF38BDF8).copy(alpha = haloAlpha.coerceIn(0f, 0.25f)),
                            0.78f to Color(0xFFE0F2FE).copy(alpha = (haloAlpha * 0.58f * shimmer).coerceIn(0f, 0.18f)),
                            1.0f to Color.Transparent,
                        ),
                        center = c,
                        radius = localR,
                    ),
                    radius = localR,
                    center = c,
                )
            }

            // 3. Soft creeping edge frost mist bands from top, bottom, left, and right
            val vBand = (h * 0.45f * e).coerceAtLeast(1f)
            val hBand = (w * 0.38f * e).coerceAtLeast(1f)
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFBAE6FD).copy(alpha = 0.20f * e * shimmer), Color(0xFF0A2640).copy(alpha = 0.13f * e), Color.Transparent),
                    startY = 0f,
                    endY = vBand,
                ),
                size = Size(w, vBand),
            )
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color(0xFF0A2640).copy(alpha = 0.15f * e), Color(0xFFBAE6FD).copy(alpha = 0.21f * e * shimmer)),
                    startY = (h - vBand).coerceAtLeast(0f),
                    endY = h,
                ),
                topLeft = Offset(0f, (h - vBand).coerceAtLeast(0f)),
                size = Size(w, vBand),
            )
            drawRect(
                brush = Brush.horizontalGradient(listOf(Color(0xFFE0F2FE).copy(alpha = 0.15f * e * shimmer), Color.Transparent), 0f, hBand),
                size = Size(hBand, h),
            )
            drawRect(
                brush = Brush.horizontalGradient(listOf(Color.Transparent, Color(0xFFE0F2FE).copy(alpha = 0.15f * e * shimmer)), (w - hBand).coerceAtLeast(0f), w),
                topLeft = Offset((w - hBand).coerceAtLeast(0f), 0f),
                size = Size(hBand, h),
            )

            // 4. Rippling translucent water-frost frontier ring creeping inward / pulling outward
            if (e in 0.03f..0.97f) {
                val rimAlpha = sin(e * PI).toFloat() * 0.34f
                val rimPath = Path()
                val cx = w * 0.5f
                val cy = h * 0.5f
                val rx = (w * 0.78f * (1f - e)).coerceAtLeast(3f)
                val ry = (h * 0.74f * (1f - e)).coerceAtLeast(3f)
                val segments = 56
                for (i in 0..segments) {
                    val theta = (i.toFloat() / segments) * (2f * PI).toFloat()
                    val ripple = 1f + 0.045f * sin(theta * 5f + waveAngle) + 0.018f * cos(theta * 8f - waveAngle)
                    val x = cx + cos(theta) * rx * ripple
                    val y = cy + sin(theta) * ry * ripple
                    if (i == 0) rimPath.moveTo(x, y) else rimPath.lineTo(x, y)
                }
                rimPath.close()
                drawPath(rimPath, Color(0xFFE0F2FE).copy(alpha = rimAlpha), style = Stroke(2.2.dp.toPx(), join = StrokeJoin.Round))
            }

            // 5. Delicate progressive ice cracks along corners & sides
            val crackAlpha = (0.30f * shimmer * e).coerceIn(0f, 0.38f)
            if (crackAlpha > 0.01f) {
                val mainStroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
                val subStroke = Stroke(width = 0.85.dp.toPx(), cap = StrokeCap.Round)
                val measure = PathMeasure()
                fun drawCrack(pts: List<Pair<Float, Float>>, fine: Boolean) {
                    val full = Path().apply {
                        moveTo(pts.first().first * w, pts.first().second * h)
                        for (i in 1 until pts.size) lineTo(pts[i].first * w, pts[i].second * h)
                    }
                    measure.setPath(full, false)
                    val seg = Path()
                    measure.getSegment(0f, measure.length * e, seg, true)
                    drawPath(
                        path = seg,
                        color = if (fine) Color(0xFF67E8F9).copy(alpha = crackAlpha * 0.72f)
                        else Color(0xFFE0F2FE).copy(alpha = crackAlpha),
                        style = if (fine) subStroke else mainStroke,
                    )
                }
                drawCrack(listOf(0f to 0.02f, 0.11f to 0.08f, 0.22f to 0.06f, 0.31f to 0.12f), false)
                drawCrack(listOf(0.11f to 0.08f, 0.09f to 0.17f, 0.14f to 0.23f), true)
                drawCrack(listOf(1f to 0.04f, 0.88f to 0.10f, 0.79f to 0.07f, 0.70f to 0.14f), false)
                drawCrack(listOf(0.88f to 0.10f, 0.93f to 0.19f, 0.86f to 0.26f), true)
                drawCrack(listOf(0f to 0.44f, 0.08f to 0.48f, 0.13f to 0.45f), true)
                drawCrack(listOf(1f to 0.50f, 0.91f to 0.46f, 0.85f to 0.51f), true)
                drawCrack(listOf(0f to 0.94f, 0.12f to 0.87f, 0.21f to 0.91f, 0.30f to 0.84f), false)
                drawCrack(listOf(0.12f to 0.87f, 0.07f to 0.77f), true)
                drawCrack(listOf(1f to 0.92f, 0.88f to 0.85f, 0.78f to 0.89f, 0.70f to 0.81f), false)
                drawCrack(listOf(0.88f to 0.85f, 0.94f to 0.74f), true)
            }

            // 6. Gentle drifting snowflakes across the full vertical canvas
            if (e > 0.08f) {
                val flakeScale = ((e - 0.08f) / 0.92f).coerceIn(0f, 1f)
                flakes.forEach { f ->
                    val yNorm = (f.startY + slowLoop * (1f + f.speed)) % 1f
                    val sway = sin((slowLoop * 2f * PI).toFloat() + f.swayPhase) * f.swayAmp
                    val cx = ((f.baseX + sway + 1f) % 1f) * w
                    val cy = yNorm * h
                    val twinkle = 0.62f + 0.38f * sin(waveAngle * 1.4f + f.swayPhase)
                    drawCircle(
                        color = Color(0xFFE0F2FE).copy(alpha = (f.alpha * twinkle * flakeScale).coerceIn(0f, 1f)),
                        radius = f.radiusDp.dp.toPx(),
                        center = Offset(cx, cy),
                    )
                }
            }

            // 7. Serene, uncluttered permanent corner houses, soft snowbanks & sparse pine silhouettes
            drawSereneCornerScenery(
                w = w,
                h = h,
                wave = waveAngle,
                spread = e,
                leftDoorGlow = leftDoorGlow,
                rightDoorGlow = rightDoorGlow,
            )

            // 8. Rotating ONE-group-at-a-time storytelling game (strictly 2–3 characters!)
            val sceneAlpha = ((e - 0.24f) / 0.45f).coerceIn(0f, 1f)
            if (sceneAlpha > 0.01f) {
                withRecedeTransform(e, 0f, 0.35f, 52.dp.toPx()) {
                    drawActiveStoryScene(
                        w = w,
                        h = h,
                        beat = activeBeat,
                        wave = waveAngle,
                        overlayAlpha = sceneAlpha,
                    )
                }
            }
        }

        // Slim frosted "Tap to thaw" pill near the bottom edge
        val hintAlpha = ((p - 0.34f) / 0.55f).coerceIn(0f, 1f)
        if (hintAlpha > 0.01f) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0xFF071C2E).copy(alpha = 0.66f * hintAlpha),
                border = BorderStroke(1.dp, Color(0xFF7DD3FC).copy(alpha = 0.52f * hintAlpha)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp)
                    .graphicsLayer { alpha = hintAlpha },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AcUnit,
                        contentDescription = null,
                        tint = Color(0xFF7DD3FC),
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = s.chatFreezeTapToThaw,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFE0F2FE),
                    )
                }
            }
        }
    }
}
