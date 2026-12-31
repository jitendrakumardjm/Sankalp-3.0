package com.example.ui

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal enum class FreezeStoryScene {
    ICE_SKATING,
    ROAD_CAR,
    KITE_FLYING,
    ICE_FISHING,
    VOLLEYBALL,
    SNOWMAN_BUILD,
    FOOTBALL,
    ROAD_TRACTOR,
    ROAD_SNOWMOBILE,
}

/** Smoothly maps a scene beat t in [0f, 1f]: Emerge (0..0.14) -> Play (0.14..0.80) -> Return (0.80..0.91) -> Breath (0.91..1.0) */
internal data class StoryBeat(
    val scene: FreezeStoryScene,
    val t: Float,
) {
    /** 0 -> 1 during emerge, 1 during play, 1 -> 0 during return, 0 during breath. */
    val presence: Float
        get() = when {
            t < 0.14f -> smoothStep(t / 0.14f)
            t <= 0.80f -> 1f
            t < 0.91f -> smoothStep(1f - (t - 0.80f) / 0.11f)
            else -> 0f
        }

    /** Normalized play clock 0 -> 1 strictly within the active play stretch. */
    val playProgress: Float
        get() = ((t - 0.14f) / (0.80f - 0.14f)).coerceIn(0f, 1f)

    /** 0 -> 1 while emerging, 1 during play, 1 -> 0 while returning. */
    val isReturning: Boolean
        get() = t > 0.80f && t < 0.91f
}

private fun smoothStep(x: Float): Float {
    val c = x.coerceIn(0f, 1f)
    return c * c * (3f - 2f * c)
}

/** Gentle pull-in / pull-out transform so edges, houses, props & characters recede smoothly on thaw. */
internal inline fun DrawScope.withRecedeTransform(
    spread: Float,
    dirX: Float,
    dirY: Float,
    distancePx: Float,
    block: DrawScope.() -> Unit,
) {
    val inv = (1f - spread).coerceIn(0f, 1f)
    val shift = inv * inv * distancePx
    withTransform({
        translate(left = dirX * shift, top = dirY * shift)
    }) {
        block()
    }
}

private fun DrawScope.charScale(): Float {
    val base = min(size.width, size.height) / (390f * density)
    return base.coerceIn(0.88f, 1.32f)
}

/**
 * Shared cute mini-character renderer with cozy winter coat, beanie + pom-pom, rosy cheeks,
 * animated legs & arms, and optional fluttering scarf.
 */
private fun DrawScope.drawTinyKid(
    footX: Float,
    footY: Float,
    scale: Float,
    coatColor: Color,
    hatColor: Color,
    scarfColor: Color? = null,
    alpha: Float,
    facing: Float = 1f,
    legSwing: Float = 0f,
    armLiftLeft: Float = 0f,
    armLiftRight: Float = 0f,
    leanDeg: Float = 0f,
    seated: Boolean = false,
    wave: Float = 0f,
) {
    if (alpha <= 0.01f) return
    val u = scale * density
    withTransform({
        rotate(degrees = leanDeg, pivot = Offset(footX, footY))
    }) {
        // Soft shadow
        drawOval(
            color = Color(0xFF02101D).copy(alpha = 0.28f * alpha),
            topLeft = Offset(footX - 8f * u, footY - 2f * u),
            size = Size(16f * u, 4.2f * u),
        )
        val legColor = Color(0xFF0F172A).copy(alpha = 0.92f * alpha)
        val hipY = if (seated) footY - 5f * u else footY - 7.8f * u
        if (seated) {
            drawLine(legColor, Offset(footX + facing * 1f * u, hipY), Offset(footX + facing * 8f * u, hipY + 1.5f * u), 2.7f * u, StrokeCap.Round)
            drawLine(legColor, Offset(footX + facing * 8f * u, hipY + 1.5f * u), Offset(footX + facing * 9f * u, footY), 2.5f * u, StrokeCap.Round)
        } else {
            drawLine(legColor, Offset(footX - 2.3f * u, hipY), Offset(footX - 2.7f * u + legSwing * u, footY), 2.7f * u, StrokeCap.Round)
            drawLine(legColor, Offset(footX + 2.3f * u, hipY), Offset(footX + 2.7f * u - legSwing * u, footY), 2.7f * u, StrokeCap.Round)
        }

        val torsoTop = hipY - 12.8f * u
        val torsoCenterY = hipY - 6.5f * u

        if (scarfColor != null) {
            val flutter = sin(wave * 2.2f) * 3.2f * u
            val scarfPath = Path().apply {
                moveTo(footX - facing * 1.5f * u, torsoTop + 1.5f * u)
                quadraticTo(
                    footX - facing * 10.5f * u,
                    torsoTop - 1f * u + flutter,
                    footX - facing * 16.5f * u,
                    torsoTop + 4f * u - flutter * 0.6f,
                )
            }
            drawPath(scarfPath, scarfColor.copy(alpha = 0.90f * alpha), style = Stroke(width = 2.6f * u, cap = StrokeCap.Round))
        }

        // Arms
        drawLine(coatColor.copy(alpha = 0.86f * alpha), Offset(footX - 4.6f * u, torsoCenterY - 2.5f * u), Offset(footX - 10.2f * u, torsoCenterY + 2f * u - armLiftLeft * u), 2.6f * u, StrokeCap.Round)
        drawLine(coatColor.copy(alpha = 0.94f * alpha), Offset(footX + 4.6f * u, torsoCenterY - 2.5f * u), Offset(footX + 10.2f * u, torsoCenterY + 2f * u - armLiftRight * u), 2.6f * u, StrokeCap.Round)

        // Coat
        drawRoundRect(coatColor.copy(alpha = 0.95f * alpha), Offset(footX - 6.2f * u, torsoTop), Size(12.4f * u, 13.8f * u), CornerRadius(5.2f * u, 5.2f * u))
        if (scarfColor != null) {
            drawRoundRect(scarfColor.copy(alpha = 0.96f * alpha), Offset(footX - 6.4f * u, torsoTop - 0.6f * u), Size(12.8f * u, 3.2f * u), CornerRadius(2f * u, 2f * u))
        }

        // Head & cozy beanie
        val headY = torsoTop - 5.4f * u
        val headR = 5.8f * u
        drawCircle(Color(0xFFFDE68A).copy(alpha = 0.96f * alpha), headR, Offset(footX, headY))
        drawCircle(Color(0xFFFB7185).copy(alpha = 0.55f * alpha), 1.4f * u, Offset(footX + facing * 3.1f * u, headY + 1.5f * u))
        drawCircle(Color(0xFF0F172A).copy(alpha = 0.9f * alpha), 0.95f * u, Offset(footX + facing * 2.4f * u, headY - 0.5f * u))
        drawArc(hatColor.copy(alpha = 0.96f * alpha), 180f, 180f, true, Offset(footX - headR - 0.4f * u, headY - headR - 1.6f * u), Size((headR + 0.4f * u) * 2f, headR * 1.65f))
        drawCircle(Color.White.copy(alpha = 0.94f * alpha), 1.9f * u, Offset(footX, headY - headR - 1.5f * u))
    }
}

/**
 * Calm, permanent full-screen winter backdrop props:
 * - Soft translucent snowbanks hugging corners
 * - Cozy frosted igloo (bottom-left) & tiny winter cottage (upper-right) with warm doorway glow
 * - 4 delicate frosted pine tree silhouettes sparsely spaced along the outer borders
 */
internal fun DrawScope.drawSereneCornerScenery(
    w: Float,
    h: Float,
    wave: Float,
    spread: Float,
    leftDoorGlow: Float,
    rightDoorGlow: Float,
) {
    val s = charScale()
    val u = s * density
    val alpha = ((spread - 0.08f) / 0.45f).coerceIn(0f, 1f)
    if (alpha <= 0.01f) return

    fun drawPine(cx: Float, baseY: Float, sc: Float) {
        val ts = sc * u
        drawRoundRect(Color(0xFF334155).copy(alpha = 0.55f * alpha), Offset(cx - 1.8f * ts, baseY - 5f * ts), Size(3.6f * ts, 5.5f * ts))
        for (tier in 0..2) {
            val yTop = baseY - (25f - tier * 6.5f) * ts
            val halfW = (6f + tier * 3.6f) * ts
            val tri = Path().apply {
                moveTo(cx, yTop)
                lineTo(cx - halfW, yTop + 11f * ts)
                lineTo(cx + halfW, yTop + 11f * ts)
                close()
            }
            drawPath(tri, Color(0xFF134E4A).copy(alpha = (0.40f + tier * 0.08f) * alpha))
            val snowCap = Path().apply {
                moveTo(cx, yTop)
                lineTo(cx - halfW * 0.55f, yTop + 4.8f * ts)
                lineTo(cx + halfW * 0.55f, yTop + 4.8f * ts)
                close()
            }
            drawPath(snowCap, Color(0xFFE0F2FE).copy(alpha = 0.52f * alpha))
        }
    }

    // Subtle soft snowbanks tucked along bottom & upper-right corners
    val pull = 44f.dpToPx(density)
    withRecedeTransform(spread, -0.7f, 0.9f, pull) {
        val blY = h * 0.855f
        val leftBank = Path().apply {
            moveTo(-10f, h * 0.92f)
            quadraticTo(w * 0.14f, blY - 12f * u, w * 0.34f, h * 0.90f)
            lineTo(w * 0.34f, h * 0.92f)
            close()
        }
        drawPath(leftBank, Color(0xFFBAE6FD).copy(alpha = 0.16f * alpha))

        // Cozy frosted Igloo tucked at bottom-left corner (x = 14%, y = 86%)
        val igX = w * 0.145f
        val igY = h * 0.86f
        val r = 24f * u
        // Warm doorway halo intensifies softly when kids emerge/return
        val doorPulse = 0.45f + 0.45f * leftDoorGlow
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFFDE047).copy(alpha = 0.32f * doorPulse * alpha), Color.Transparent),
                center = Offset(igX + 10f * u, igY - 5f * u),
                radius = 28f * u,
            ),
            radius = 28f * u,
            center = Offset(igX + 10f * u, igY - 5f * u),
        )
        drawArc(Color(0xFFBAE6FD).copy(alpha = 0.52f * alpha), 180f, 180f, true, Offset(igX - r, igY - r), Size(r * 2f, r * 2f))
        drawArc(Color.White.copy(alpha = 0.65f * alpha), 180f, 180f, false, Offset(igX - r, igY - r), Size(r * 2f, r * 2f), style = Stroke(1.3f * u))
        drawLine(Color.White.copy(alpha = 0.38f * alpha), Offset(igX - r * 0.84f, igY - r * 0.46f), Offset(igX + r * 0.84f, igY - r * 0.46f), 0.9f * u)
        drawLine(Color.White.copy(alpha = 0.38f * alpha), Offset(igX - r * 0.54f, igY - r * 0.80f), Offset(igX + r * 0.54f, igY - r * 0.80f), 0.9f * u)
        drawArc(Color(0xFFFDE047).copy(alpha = (0.58f + 0.34f * leftDoorGlow) * alpha), 180f, 180f, true, Offset(igX + 4f * u, igY - 12f * u), Size(13f * u, 24f * u))

        drawPine(w * 0.05f, h * 0.855f, 0.86f)
        drawPine(w * 0.05f, h * 0.41f, 0.68f)
    }

    withRecedeTransform(spread, 0.7f, -0.8f, pull) {
        // Tiny frosted winter cottage perched on an upper-right ledge (x = 85.5%, y = 19.5%)
        val hx = w * 0.855f
        val hy = h * 0.195f
        drawOval(Color(0xFFBAE6FD).copy(alpha = 0.17f * alpha), Offset(hx - 34f * u, hy - 3f * u), Size(68f * u, 9f * u))

        // Gentle chimney smoke puff
        val puffT = (wave / (2f * PI.toFloat())) % 1f
        drawCircle(Color(0xFFE0F2FE).copy(alpha = (1f - puffT) * 0.34f * alpha), (2.5f + puffT * 4.5f) * u, Offset(hx + 10f * u - puffT * 10f * u, hy - 34f * u - puffT * 16f * u))

        // Cottage body
        drawRoundRect(Color(0xFF1E3A5F).copy(alpha = 0.68f * alpha), Offset(hx - 15f * u, hy - 18f * u), Size(30f * u, 18f * u), CornerRadius(3f * u, 3f * u))
        // Glowing cottage window & warm door
        val winGlow = 0.50f + 0.40f * rightDoorGlow
        drawRoundRect(Color(0xFFFDE047).copy(alpha = winGlow * alpha), Offset(hx + 3f * u, hy - 13f * u), Size(7f * u, 6.5f * u), CornerRadius(1.5f * u, 1.5f * u))
        drawRoundRect(Color(0xFFFBBF24).copy(alpha = (0.62f + 0.32f * rightDoorGlow) * alpha), Offset(hx - 10f * u, hy - 12f * u), Size(8f * u, 12f * u), CornerRadius(2f * u, 2f * u))
        // Snowy pitched roof
        drawRoundRect(Color(0xFF64748B).copy(alpha = 0.72f * alpha), Offset(hx + 7f * u, hy - 32f * u), Size(5f * u, 11f * u), CornerRadius(1f * u, 1f * u))
        val roof = Path().apply {
            moveTo(hx - 19f * u, hy - 17f * u)
            lineTo(hx, hy - 32f * u)
            lineTo(hx + 19f * u, hy - 17f * u)
            close()
        }
        drawPath(roof, Color(0xFF334155).copy(alpha = 0.85f * alpha))
        drawLine(Color(0xFFE0F2FE).copy(alpha = 0.78f * alpha), Offset(hx - 19f * u, hy - 17f * u), Offset(hx, hy - 32f * u), 2.4f * u, StrokeCap.Round)
        drawLine(Color(0xFFE0F2FE).copy(alpha = 0.78f * alpha), Offset(hx, hy - 32f * u), Offset(hx + 19f * u, hy - 17f * u), 2.4f * u, StrokeCap.Round)

        drawPine(w * 0.945f, h * 0.21f, 0.72f)
    }

    withRecedeTransform(spread, 0.7f, 0.8f, pull) {
        drawOval(Color(0xFFBAE6FD).copy(alpha = 0.14f * alpha), Offset(w * 0.72f, h * 0.86f), Size(w * 0.30f, 16f * u))
        drawPine(w * 0.945f, h * 0.87f, 0.88f)
    }
}

private fun Float.dpToPx(density: Float): Float = this * density

/** Faint dashed snowy road that fades in softly whenever a driving scene runs. */
private fun DrawScope.drawFaintSnowRoad(w: Float, roadY: Float, alpha: Float, u: Float) {
    if (alpha <= 0.01f) return
    drawRect(
        color = Color(0xFF0A2238).copy(alpha = 0.26f * alpha),
        topLeft = Offset(0f, roadY - 7f * u),
        size = Size(w, 16f * u),
    )
    drawLine(
        color = Color(0xFFBAE6FD).copy(alpha = 0.26f * alpha),
        start = Offset(0f, roadY - 7f * u),
        end = Offset(w, roadY - 7f * u),
        strokeWidth = 1f * u,
    )
    drawLine(
        color = Color(0xFFBAE6FD).copy(alpha = 0.28f * alpha),
        start = Offset(0f, roadY + 9f * u),
        end = Offset(w, roadY + 9f * u),
        strokeWidth = 1f * u,
    )
    drawLine(
        color = Color(0xFFE0F2FE).copy(alpha = 0.42f * alpha),
        start = Offset(0f, roadY + 1f * u),
        end = Offset(w, roadY + 1f * u),
        strokeWidth = 1.4f * u,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f * u, 12f * u), 0f),
    )
}

/**
 * Dispatcher for the active ONE-group-at-a-time story scene (strictly 2–3 characters!).
 */
internal fun DrawScope.drawActiveStoryScene(
    w: Float,
    h: Float,
    beat: StoryBeat,
    wave: Float,
    overlayAlpha: Float,
) {
    val alpha = beat.presence * overlayAlpha
    if (alpha <= 0.01f) return

    when (beat.scene) {
        FreezeStoryScene.ICE_SKATING -> drawStoryIceSkating(w, h, beat, wave, alpha)
        FreezeStoryScene.ROAD_CAR -> drawStoryRoadCar(w, h, beat, alpha)
        FreezeStoryScene.KITE_FLYING -> drawStoryKiteFlying(w, h, beat, wave, alpha)
        FreezeStoryScene.ICE_FISHING -> drawStoryIceFishing(w, h, beat, wave, alpha)
        FreezeStoryScene.VOLLEYBALL -> drawStoryVolleyball(w, h, beat, wave, alpha)
        FreezeStoryScene.SNOWMAN_BUILD -> drawStorySnowmanBuild(w, h, beat, wave, alpha)
        FreezeStoryScene.FOOTBALL -> drawStoryFootball(w, h, beat, wave, alpha)
        FreezeStoryScene.ROAD_TRACTOR -> drawStoryRoadTractor(w, h, beat, alpha)
        FreezeStoryScene.ROAD_SNOWMOBILE -> drawStoryRoadSnowmobile(w, h, beat, alpha)
    }
}

/** Scene 1: 3 skaters sweeping in wide graceful figure-8 ribbons across the upper & middle screen */
private fun DrawScope.drawStoryIceSkating(w: Float, h: Float, beat: StoryBeat, wave: Float, alpha: Float) {
    val s = charScale()
    val u = s * density
    val p = beat.playProgress
    val t = p * 2.3f * PI.toFloat()

    // Soft shimmering upper-mid frozen expanse
    drawOval(
        brush = Brush.radialGradient(
            listOf(Color(0xFFBAE6FD).copy(alpha = 0.14f * alpha), Color.Transparent),
            center = Offset(w * 0.5f, h * 0.36f),
            radius = w * 0.48f,
        ),
        topLeft = Offset(w * 0.04f, h * 0.18f),
        size = Size(w * 0.92f, h * 0.36f),
    )

    val homeX = w * 0.855f
    val homeY = h * 0.195f

    fun skater(phase: Float, coat: Color, hat: Color, scarf: Color) {
        val playX = w * (0.5f + 0.38f * sin(t + phase))
        val playY = h * (0.36f + 0.13f * sin((t + phase) * 2f))
        val k = beat.presence
        val cx = homeX + (playX - homeX) * k
        val cy = homeY + (playY - homeY) * k
        val dir = if (cos(t + phase) >= 0f) 1f else -1f

        // Graceful curved trail
        val trail = Path().apply {
            moveTo(cx - dir * 56f * u, cy + sin(t + phase - 0.6f) * 8f * u)
            quadraticTo(cx - dir * 28f * u, cy - sin(t + phase) * 8f * u, cx, cy)
        }
        drawPath(trail, Color(0xFFE0F2FE).copy(alpha = 0.44f * alpha), style = Stroke(1.5f * u, cap = StrokeCap.Round))
        drawLine(Color.White.copy(alpha = 0.9f * alpha), Offset(cx - 5f * u, cy + 0.5f * u), Offset(cx + 6f * u, cy + 0.5f * u), 1.4f * u, StrokeCap.Round)

        drawTinyKid(cx, cy, s * 1.0f, coat, hat, scarf, alpha, facing = dir, legSwing = sin(wave * 2f + phase) * 3.5f, armLiftLeft = 2.5f, armLiftRight = 2.5f, leanDeg = dir * 10f, wave = wave + phase)
    }

    skater(0f, Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFFFDA4AF))
    skater(2.1f, Color(0xFFA78BFA), Color(0xFF7C3AED), Color(0xFF6EE7B7))
    skater(4.2f, Color(0xFFF472B6), Color(0xFFDB2777), Color(0xFFFDE047))
}

/** Scene 2: 2 kids stepping out from bottom-left house to fly a vibrant kite high across opposite top-right sky */
private fun DrawScope.drawStoryKiteFlying(w: Float, h: Float, beat: StoryBeat, wave: Float, alpha: Float) {
    val s = charScale()
    val u = s * density
    val k = beat.presence
    val homeX = w * 0.145f
    val homeY = h * 0.855f
    val spot1X = homeX + (w * 0.22f - homeX) * k
    val spot1Y = homeY + (h * 0.77f - homeY) * k
    val spot2X = homeX + (w * 0.34f - homeX) * k
    val spot2Y = homeY + (h * 0.79f - homeY) * k

    drawTinyKid(spot1X, spot1Y, s * 1.0f, Color(0xFF38BDF8), Color(0xFFFB7185), Color(0xFFFDE047), alpha, facing = 1f, armLiftRight = 7f + sin(wave) * 1.5f, wave = wave)
    drawTinyKid(spot2X, spot2Y, s * 0.90f, Color(0xFF34D399), Color(0xFFF59E0B), Color(0xFFE0F2FE), alpha, facing = 1f, armLiftLeft = 4f + cos(wave) * 2f, wave = wave + 1f)

    // Colorful kite soaring high across the opposite top-right half!
    val hand = Offset(spot1X + 9f * u, spot1Y - 19f * u)
    val kiteX = hand.x + (w * 0.74f + sin(wave * 1.1f) * 28f * u - hand.x) * k
    val kiteY = hand.y + (h * 0.16f + cos(wave * 1.35f) * 16f * u - hand.y) * k
    val ks = 18f * u * (0.4f + 0.6f * k)

    val string = Path().apply {
        moveTo(hand.x, hand.y)
        quadraticTo(w * 0.44f, h * 0.50f + sin(wave) * 16f * u, kiteX, kiteY + 3f * u)
    }
    drawPath(string, Color(0xFFE0F2FE).copy(alpha = 0.62f * alpha), style = Stroke(1.2f * u))

    val tail = Path().apply {
        moveTo(kiteX, kiteY + ks)
        quadraticTo(kiteX - 18f * u + sin(wave * 2.2f) * 12f * u, kiteY + ks * 1.8f, kiteX - 8f * u + cos(wave * 2.1f) * 14f * u, kiteY + ks * 2.8f)
    }
    drawPath(tail, Color(0xFFFDA4AF).copy(alpha = 0.88f * alpha), style = Stroke(2.2f * u, cap = StrokeCap.Round))

    val left = Path().apply { moveTo(kiteX, kiteY - ks); lineTo(kiteX - ks * 0.82f, kiteY); lineTo(kiteX, kiteY + ks); close() }
    val right = Path().apply { moveTo(kiteX, kiteY - ks); lineTo(kiteX + ks * 0.82f, kiteY); lineTo(kiteX, kiteY + ks); close() }
    drawPath(left, Color(0xFFFB7185).copy(alpha = 0.94f * alpha))
    drawPath(right, Color(0xFFFBBF24).copy(alpha = 0.94f * alpha))
    drawLine(Color.White.copy(alpha = 0.8f * alpha), Offset(kiteX, kiteY - ks), Offset(kiteX, kiteY + ks), 1.2f * u)
    drawLine(Color.White.copy(alpha = 0.8f * alpha), Offset(kiteX - ks * 0.82f, kiteY), Offset(kiteX + ks * 0.82f, kiteY), 1.2f * u)
}

/** Scene 3: 3 players passing a football back and forth across the wide middle zone */
private fun DrawScope.drawStoryFootball(w: Float, h: Float, beat: StoryBeat, wave: Float, alpha: Float) {
    val s = charScale()
    val u = s * density
    val fieldY = h * 0.50f
    val leftGoalX = w * 0.11f
    val rightGoalX = w * 0.89f
    val k = beat.presence

    // Faint pitch line & goals
    drawLine(Color(0xFFBAE6FD).copy(alpha = 0.28f * alpha), Offset(leftGoalX, fieldY), Offset(rightGoalX, fieldY), 1.3f * u, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f * u, 8f * u), 0f))
    listOf(leftGoalX to -1f, rightGoalX to 1f).forEach { (gx, dir) ->
        val gh = 26f * u
        val gw = 12f * u * dir
        val pc = Color(0xFFE0F2FE).copy(alpha = 0.72f * alpha)
        drawLine(pc, Offset(gx, fieldY), Offset(gx, fieldY - gh), 2f * u, StrokeCap.Round)
        drawLine(pc, Offset(gx, fieldY - gh), Offset(gx + gw, fieldY - gh), 2f * u, StrokeCap.Round)
        drawLine(pc, Offset(gx + gw, fieldY - gh), Offset(gx + gw, fieldY), 1.3f * u, StrokeCap.Round)
    }

    val p1x = w * 0.24f + sin(wave * 1.4f) * 18f * u
    val p2x = w * 0.76f - cos(wave * 1.4f) * 18f * u
    val gkX = leftGoalX + 10f * u

    val phase = (beat.playProgress * 4f) % 2f
    val uBall = if (phase <= 1f) phase else 2f - phase
    val ballX = p1x + (p2x - p1x) * uBall
    val ballY = fieldY - 5f * u - sin(uBall * PI).toFloat() * 34f * u

    drawTinyKid(gkX, fieldY - abs(sin(wave * 2f)) * 4f * u, s * 0.90f, Color(0xFFFBBF24), Color(0xFF0F172A), alpha = alpha * k, facing = 1f, armLiftLeft = 5f, armLiftRight = 5f, wave = wave)
    drawTinyKid(p1x, fieldY, s * 1.0f, Color(0xFF34D399), Color(0xFF047857), alpha = alpha * k, facing = 1f, legSwing = sin(wave * 3.2f) * 5f, leanDeg = if (uBall < 0.22f) 11f else 0f, wave = wave)
    drawTinyKid(p2x, fieldY, s * 1.0f, Color(0xFFFB7185), Color(0xFFBE123C), alpha = alpha * k, facing = -1f, legSwing = -sin(wave * 3.2f) * 5f, leanDeg = if (uBall > 0.78f) -11f else 0f, wave = wave)

    drawCircle(Color.White.copy(alpha = 0.96f * alpha), 5.2f * u, Offset(ballX, ballY))
    drawCircle(Color(0xFF0F172A).copy(alpha = 0.9f * alpha), 2.3f * u, Offset(ballX + sin(wave * 4f) * 1.6f * u, ballY + cos(wave * 4f) * 1.6f * u))
}

/** Scene 4: 2 cozy anglers peacefully ice fishing by a glowing cyan carved ice hole */
private fun DrawScope.drawStoryIceFishing(w: Float, h: Float, beat: StoryBeat, wave: Float, alpha: Float) {
    val s = charScale()
    val u = s * density
    val holeX = w * 0.5f
    val baseY = h * 0.62f

    // Glowing carved ice hole & icy ripple rings
    drawOval(
        brush = Brush.radialGradient(
            listOf(Color(0xFF38BDF8).copy(alpha = 0.55f * alpha), Color(0xFF0369A1).copy(alpha = 0.72f * alpha)),
            center = Offset(holeX, baseY),
            radius = 24f * u,
        ),
        topLeft = Offset(holeX - 24f * u, baseY - 7f * u),
        size = Size(48f * u, 14f * u),
    )
    drawOval(Color(0xFFBAE6FD).copy(alpha = 0.78f * alpha), Offset(holeX - 24f * u, baseY - 7f * u), Size(48f * u, 14f * u), style = Stroke(1.6f * u))

    fun angler(anchorX: Float, facing: Float, coat: Color, hat: Color, phase: Float) {
        drawRoundRect(Color(0xFF92400E).copy(alpha = 0.88f * alpha), Offset(anchorX - 7f * u, baseY - 8f * u), Size(14f * u, 3.2f * u), CornerRadius(1.5f * u, 1.5f * u))
        drawLine(Color(0xFF78350F).copy(alpha = 0.85f * alpha), Offset(anchorX - 5f * u, baseY - 5f * u), Offset(anchorX - 6f * u, baseY + 1f * u), 1.8f * u)
        drawLine(Color(0xFF78350F).copy(alpha = 0.85f * alpha), Offset(anchorX + 5f * u, baseY - 5f * u), Offset(anchorX + 6f * u, baseY + 1f * u), 1.8f * u)
        drawTinyKid(anchorX, baseY - 1f * u, s * 1.0f, coat, hat, Color(0xFFE0F2FE), alpha, facing = facing, seated = true, wave = wave + phase)

        val bob = sin(wave * 1.8f + phase) * 2.6f * u
        val rodStart = Offset(anchorX + facing * 7f * u, baseY - 15f * u)
        val rodTip = Offset(holeX - facing * 8f * u, baseY - 30f * u + bob)
        drawLine(Color(0xFFD97706).copy(alpha = 0.94f * alpha), rodStart, rodTip, 2f * u, StrokeCap.Round)
        drawLine(Color(0xFFE0F2FE).copy(alpha = 0.70f * alpha), rodTip, Offset(holeX - facing * 8f * u, baseY + bob * 0.45f), 1f * u)
        drawCircle(Color(0xFFEF4444).copy(alpha = 0.95f * alpha), 2.5f * u, Offset(holeX - facing * 8f * u, baseY + bob * 0.45f))
    }

    angler(holeX - 48f * u, 1f, Color(0xFF10B981), Color(0xFF047857), 0f)
    angler(holeX + 48f * u, -1f, Color(0xFFF59E0B), Color(0xFFB45309), 1.1f)

    // Sparkling silver fish leaping playfully out of the hole
    val jumpT = (beat.playProgress * 2.8f) % 1f
    if (jumpT < 0.34f) {
        val jt = jumpT / 0.34f
        val fy = baseY - sin(jt * PI).toFloat() * 26f * u
        drawOval(Color(0xFF67E8F9).copy(alpha = 0.95f * alpha), Offset(holeX - 6f * u, fy - 3f * u), Size(12f * u, 6f * u))
        drawCircle(Color(0xFFE0F2FE).copy(alpha = 0.8f * alpha), 2.2f * u, Offset(holeX - 8f * u, baseY - 4f * u))
    }
}

/** Scene 5: 2 joyful players rallying a glowing volleyball across a wide high arc over a delicate center net */
private fun DrawScope.drawStoryVolleyball(w: Float, h: Float, beat: StoryBeat, wave: Float, alpha: Float) {
    val s = charScale()
    val u = s * density
    val groundY = h * 0.50f
    val netX = w * 0.5f
    val netH = 34f * u

    drawLine(Color(0xFF7DD3FC).copy(alpha = 0.24f * alpha), Offset(w * 0.12f, groundY), Offset(w * 0.88f, groundY), 1.2f * u)
    drawLine(Color(0xFFE0F2FE).copy(alpha = 0.88f * alpha), Offset(netX, groundY), Offset(netX, groundY - netH), 2.4f * u, StrokeCap.Round)
    drawRoundRect(Color(0xFFBAE6FD).copy(alpha = 0.34f * alpha), Offset(netX - 2.8f * u, groundY - netH + 2f * u), Size(5.6f * u, 18f * u), CornerRadius(1.5f * u, 1.5f * u))

    val lx = w * 0.20f
    val rx = w * 0.80f
    val phase = (beat.playProgress * 4.2f) % 2f
    val uVolley = if (phase <= 1f) phase else 2f - phase
    val bx = lx + (rx - lx) * uVolley
    val by = groundY - 26f * u - sin(uVolley * PI).toFloat() * 68f * u

    val leftJump = if (uVolley < 0.2f) sin((uVolley / 0.2f) * PI).toFloat() * 14f * u else 0f
    val rightJump = if (uVolley > 0.8f) sin(((1f - uVolley) / 0.2f) * PI).toFloat() * 14f * u else 0f

    drawTinyKid(lx, groundY - leftJump, s * 1.0f, Color(0xFF38BDF8), Color(0xFF0369A1), Color(0xFFFDE047), alpha, facing = 1f, armLiftRight = 9f, armLiftLeft = 6f, wave = wave)
    drawTinyKid(rx, groundY - rightJump, s * 1.0f, Color(0xFFA78BFA), Color(0xFF7E22CE), Color(0xFFFDA4AF), alpha, facing = -1f, armLiftLeft = 9f, armLiftRight = 6f, wave = wave + 1f)

    drawCircle(Color(0xFF7DD3FC).copy(alpha = 0.32f * alpha), 9f * u, Offset(bx, by))
    drawCircle(Color(0xFFFEF9C3).copy(alpha = 0.96f * alpha), 5.4f * u, Offset(bx, by))
}

/** Scene 6: 2 kids step out beside the bottom-left igloo to roll & stack a cheerful snowman */
private fun DrawScope.drawStorySnowmanBuild(w: Float, h: Float, beat: StoryBeat, wave: Float, alpha: Float) {
    val s = charScale()
    val u = s * density
    val groundY = h * 0.82f
    val smX = w * 0.48f
    val p = beat.playProgress

    // Snowman builds gradually across the play stretch!
    val baseBuilt = (p / 0.28f).coerceIn(0f, 1f)
    val midBuilt = ((p - 0.28f) / 0.26f).coerceIn(0f, 1f)
    val headBuilt = ((p - 0.54f) / 0.24f).coerceIn(0f, 1f)

    if (baseBuilt > 0f) {
        drawCircle(Color(0xFFE0F2FE).copy(alpha = 0.88f * alpha), 14f * u * baseBuilt, Offset(smX, groundY - 12f * u * baseBuilt))
    }
    if (midBuilt > 0f) {
        drawCircle(Color(0xFFF1F5F9).copy(alpha = 0.92f * alpha), 10.5f * u * midBuilt, Offset(smX, groundY - 31f * u * midBuilt))
    }
    if (headBuilt > 0f) {
        drawCircle(Color.White.copy(alpha = 0.96f * alpha), 7.8f * u * headBuilt, Offset(smX, groundY - 46f * u * headBuilt))
        if (headBuilt > 0.7f) {
            drawCircle(Color(0xFFFB7185).copy(alpha = 0.95f * alpha), 2f * u, Offset(smX - 5f * u, groundY - 46f * u))
            drawRoundRect(Color(0xFF0F172A).copy(alpha = 0.92f * alpha), Offset(smX - 8f * u, groundY - 54f * u), Size(16f * u, 2.5f * u))
            drawRoundRect(Color(0xFF0F172A).copy(alpha = 0.92f * alpha), Offset(smX - 5.5f * u, groundY - 62f * u), Size(11f * u, 8f * u), CornerRadius(1f * u, 1f * u))
            drawRoundRect(Color(0xFFFB7185).copy(alpha = 0.95f * alpha), Offset(smX - 7f * u, groundY - 40f * u), Size(14f * u, 3.2f * u), CornerRadius(1.5f * u, 1.5f * u))
        }
    }

    val k = beat.presence
    val homeX = w * 0.145f
    val k1X = homeX + (smX - 30f * u - homeX) * k
    val k2X = homeX + (smX + 30f * u - homeX) * k
    val jump = if (headBuilt > 0.85f) abs(sin(wave * 3f)) * 7f * u else 0f

    drawTinyKid(k1X, groundY - jump, s * 1.0f, Color(0xFF34D399), Color(0xFFFB7185), Color(0xFFFDE047), alpha, facing = 1f, armLiftRight = 6f, wave = wave)
    drawTinyKid(k2X, groundY - jump, s * 0.96f, Color(0xFF38BDF8), Color(0xFFFBBF24), Color(0xFFA78BFA), alpha, facing = -1f, armLiftLeft = 6f, wave = wave + 1f)
}

/** Scene 7: Cute sky-blue mini car cruising full-width along a faint dashed road */
private fun DrawScope.drawStoryRoadCar(w: Float, h: Float, beat: StoryBeat, alpha: Float) {
    val s = charScale()
    val u = s * density
    val roadY = h * 0.69f
    drawFaintSnowRoad(w, roadY, alpha, u)

    val cx = (-0.16f + beat.t * 1.32f) * w
    val cy = roadY - 12f * u + sin(beat.t * 28f * PI.toFloat()) * 1f * u
    val beam = Path().apply {
        moveTo(cx + 24f * u, cy + 2f * u)
        lineTo(cx + 76f * u, cy - 11f * u)
        lineTo(cx + 76f * u, cy + 15f * u)
        close()
    }
    drawPath(beam, Brush.horizontalGradient(listOf(Color(0xFFFDE047).copy(alpha = 0.34f * alpha), Color.Transparent), cx + 24f * u, cx + 76f * u))
    drawRoundRect(Color(0xFF38BDF8).copy(alpha = 0.95f * alpha), Offset(cx - 16f * u, cy - 14f * u), Size(32f * u, 15f * u), CornerRadius(8f * u, 8f * u))
    drawRoundRect(Color(0xFFE0F2FE).copy(alpha = 0.78f * alpha), Offset(cx - 10f * u, cy - 10f * u), Size(20f * u, 8f * u), CornerRadius(4f * u, 4f * u))
    drawRoundRect(Color(0xFF0EA5E9).copy(alpha = 0.96f * alpha), Offset(cx - 26f * u, cy - 2f * u), Size(52f * u, 13f * u), CornerRadius(6f * u, 6f * u))
    drawCircle(Color(0xFFFDE047).copy(alpha = 0.96f * alpha), 2.5f * u, Offset(cx + 24f * u, cy + 4f * u))
    drawCircle(Color(0xFFFB7185).copy(alpha = 0.9f * alpha), 2.2f * u, Offset(cx - 24f * u, cy + 4f * u))
    listOf(cx - 14f * u, cx + 14f * u).forEach { wx ->
        drawCircle(Color(0xFF0F172A).copy(alpha = 0.95f * alpha), 6.5f * u, Offset(wx, roadY - 2f * u))
        drawCircle(Color(0xFFE0F2FE).copy(alpha = 0.85f * alpha), 6.5f * u, Offset(wx, roadY - 2f * u), style = Stroke(1.5f * u))
    }
}

/** Scene 8: Cute red tractor chugging full-width right->left along a faint dashed snowy road */
private fun DrawScope.drawStoryRoadTractor(w: Float, h: Float, beat: StoryBeat, alpha: Float) {
    val s = charScale()
    val u = s * density
    val roadY = h * 0.42f
    drawFaintSnowRoad(w, roadY, alpha, u)

    val tx = (1.16f - beat.t * 1.32f) * w
    val ty = roadY - 14f * u + sin(beat.t * 36f * PI.toFloat()) * 1.2f * u
    val pt = (beat.t * 12f) % 1f
    drawCircle(Color(0xFFE0F2FE).copy(alpha = (1f - pt) * 0.5f * alpha), (3.5f + pt * 6f) * u, Offset(tx - 16f * u + pt * 18f * u, ty - 18f * u - pt * 20f * u))
    drawRoundRect(Color(0xFF7DD3FC).copy(alpha = 0.35f * alpha), Offset(tx + 2f * u, ty - 18f * u), Size(17f * u, 14f * u), CornerRadius(3f * u, 3f * u))
    drawLine(Color(0xFFEF4444).copy(alpha = 0.95f * alpha), Offset(tx, ty - 18f * u), Offset(tx + 21f * u, ty - 18f * u), 3f * u, StrokeCap.Round)
    drawRoundRect(Color(0xFFEF4444).copy(alpha = 0.95f * alpha), Offset(tx - 23f * u, ty - 5f * u), Size(44f * u, 14f * u), CornerRadius(4f * u, 4f * u))
    drawLine(Color(0xFFCBD5E1).copy(alpha = 0.92f * alpha), Offset(tx - 15f * u, ty - 5f * u), Offset(tx - 15f * u, ty - 16f * u), 2.5f * u, StrokeCap.Round)
    val ang = -beat.t * 28f * PI.toFloat()
    fun wheel(cx: Float, cy: Float, r: Float) {
        drawCircle(Color(0xFF0F172A).copy(alpha = 0.95f * alpha), r, Offset(cx, cy))
        drawCircle(Color(0xFF94A3B8).copy(alpha = 0.86f * alpha), r, Offset(cx, cy), style = Stroke(1.6f * u))
        drawCircle(Color(0xFFFBBF24).copy(alpha = 0.92f * alpha), r * 0.42f, Offset(cx, cy))
        drawLine(Color.White.copy(alpha = 0.7f * alpha), Offset(cx - cos(ang) * r * 0.7f, cy - sin(ang) * r * 0.7f), Offset(cx + cos(ang) * r * 0.7f, cy + sin(ang) * r * 0.7f), 1.1f * u)
    }
    wheel(tx + 12f * u, roadY - 5f * u, 10.5f * u)
    wheel(tx - 14f * u, roadY - 1f * u, 6.8f * u)
}

/** Scene 9: Sleek snowmobile zooming across the lower dashed snowy track */
private fun DrawScope.drawStoryRoadSnowmobile(w: Float, h: Float, beat: StoryBeat, alpha: Float) {
    val s = charScale()
    val u = s * density
    val roadY = h * 0.74f
    drawFaintSnowRoad(w, roadY, alpha, u)

    val sx = (-0.16f + beat.t * 1.32f) * w
    val sy = roadY - 12f * u + sin(beat.t * 32f * PI.toFloat()) * 1.1f * u
    for (p in 0 until 3) {
        val pt = (beat.t * 10f + p * 0.33f) % 1f
        drawCircle(Color(0xFFE0F2FE).copy(alpha = (1f - pt) * 0.48f * alpha), (3f + pt * 5.5f) * u, Offset(sx - 24f * u - pt * 26f * u, roadY - 1f * u - pt * 12f * u))
    }
    val beam = Path().apply {
        moveTo(sx + 25f * u, sy + 1f * u)
        lineTo(sx + 74f * u, sy - 9f * u)
        lineTo(sx + 74f * u, sy + 13f * u)
        close()
    }
    drawPath(beam, Brush.horizontalGradient(listOf(Color(0xFFFDE047).copy(alpha = 0.34f * alpha), Color.Transparent), sx + 25f * u, sx + 74f * u))
    drawRoundRect(Color(0xFF0F172A).copy(alpha = 0.94f * alpha), Offset(sx - 22f * u, roadY - 4f * u), Size(26f * u, 7f * u), CornerRadius(3f * u, 3f * u))
    drawLine(Color(0xFFCBD5E1).copy(alpha = 0.94f * alpha), Offset(sx + 8f * u, roadY + 1f * u), Offset(sx + 27f * u, roadY + 1f * u), 3f * u, StrokeCap.Round)
    drawLine(Color(0xFFCBD5E1).copy(alpha = 0.94f * alpha), Offset(sx + 27f * u, roadY + 1f * u), Offset(sx + 31f * u, roadY - 3.5f * u), 2.4f * u, StrokeCap.Round)
    drawRoundRect(Color(0xFFEF4444).copy(alpha = 0.95f * alpha), Offset(sx - 20f * u, sy - 1f * u), Size(41f * u, 11f * u), CornerRadius(5f * u, 5f * u))
    val ws = Path().apply {
        moveTo(sx + 10f * u, sy - 1f * u)
        lineTo(sx + 18f * u, sy - 12f * u)
        lineTo(sx + 22f * u, sy - 1f * u)
        close()
    }
    drawPath(ws, Color(0xFF7DD3FC).copy(alpha = 0.78f * alpha))
    drawTinyKid(sx - 6f * u, sy + 2f * u, s * 0.86f, Color(0xFF38BDF8), Color(0xFF0F172A), Color(0xFFFDE047), alpha, facing = 1f, seated = true, leanDeg = 12f, wave = beat.t * 16f)
}
