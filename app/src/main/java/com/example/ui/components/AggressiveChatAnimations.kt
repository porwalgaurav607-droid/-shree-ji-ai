package com.example.ui.components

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
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

val AGGRESSIVE_CHAT_ANIMATIONS = listOf(
    BuiltInAnimationPreset("animated_agg_inferno", "Hellfire Inferno", "Inferno"),
    BuiltInAnimationPreset("animated_agg_thunder_god", "Thunder God Fury", "Fury"),
    BuiltInAnimationPreset("animated_agg_cyber_rampage", "Cyber Rampage Laser", "Rampage"),
    BuiltInAnimationPreset("animated_agg_blade_storm", "Katana Blade Storm", "Blades"),
    BuiltInAnimationPreset("animated_agg_supernova", "Supernova Blast", "Nova"),
    BuiltInAnimationPreset("animated_agg_drift_turbo", "Hyper Nitro Drift", "Turbo"),
    BuiltInAnimationPreset("animated_agg_volcano", "Magma Eruption", "Magma"),
    BuiltInAnimationPreset("animated_agg_beast_claw", "Beast Claw Strike", "Beast"),
    BuiltInAnimationPreset("animated_agg_mech_overdrive", "Mech Overdrive Core", "Overdrive"),
    BuiltInAnimationPreset("animated_agg_warp_cannon", "Plasma Cannon Warp", "Cannon")
)

val AGGRESSIVE_ANIMATION_IDS: Set<String> = AGGRESSIVE_CHAT_ANIMATIONS.map { it.id }.toSet()

internal fun aggressiveAnimationDefaultTriple(preset: String): Triple<Color, Color, Color>? = when (preset) {
    "animated_agg_inferno" -> Triple(Color(0xFFFF2A00), Color(0xFFFF8800), Color(0xFFFFEA00))
    "animated_agg_thunder_god" -> Triple(Color(0xFF00E5FF), Color(0xFF7C3AED), Color(0xFFFFFFFF))
    "animated_agg_cyber_rampage" -> Triple(Color(0xFFFF0055), Color(0xFF00FFCC), Color(0xFFFFD600))
    "animated_agg_blade_storm" -> Triple(Color(0xFFE11D48), Color(0xFF38BDF8), Color(0xFFF8FAFC))
    "animated_agg_supernova" -> Triple(Color(0xFFFFD700), Color(0xFFFF007F), Color(0xFF00F0FF))
    "animated_agg_drift_turbo" -> Triple(Color(0xFF00F5D4), Color(0xFFFF1E56), Color(0xFFFFAC41))
    "animated_agg_volcano" -> Triple(Color(0xFFDC2626), Color(0xFFEA580C), Color(0xFFFACC15))
    "animated_agg_beast_claw" -> Triple(Color(0xFFEF4444), Color(0xFFA855F7), Color(0xFFFDE047))
    "animated_agg_mech_overdrive" -> Triple(Color(0xFF22D3EE), Color(0xFFEF4444), Color(0xFFF59E0B))
    "animated_agg_warp_cannon" -> Triple(Color(0xFF06B6D4), Color(0xFFD946EF), Color(0xFFFFFFFF))
    else -> null
}

internal fun DrawScope.drawAggressiveChatAnimation(
    preset: String,
    w: Float,
    h: Float,
    minDim: Float,
    center: Offset,
    phase: Float,
    rotationDeg: Float,
    pulse: Float,
    waveProgress: Float,
    energyBoost: Float,
    isActivePulse: Boolean,
    accentA: Color,
    accentB: Color,
    accentC: Color
): Boolean {
    if (w <= 1f || h <= 1f || minDim <= 1f) return false
    when (preset) {
        "animated_agg_inferno" -> drawHellfireInferno(
            w, h, minDim, center, phase, rotationDeg, pulse, waveProgress, energyBoost, accentA, accentB, accentC
        )
        "animated_agg_thunder_god" -> drawThunderGodFury(
            w, h, minDim, center, phase, rotationDeg, pulse, waveProgress, energyBoost, accentA, accentB, accentC
        )
        "animated_agg_cyber_rampage" -> drawCyberRampageLaser(
            w, h, minDim, center, phase, rotationDeg, pulse, waveProgress, energyBoost, accentA, accentB, accentC
        )
        "animated_agg_blade_storm" -> drawKatanaBladeStorm(
            w, h, minDim, center, phase, rotationDeg, waveProgress, energyBoost, accentA, accentB, accentC
        )
        "animated_agg_supernova" -> drawSupernovaBlast(
            minDim, center, phase, rotationDeg, pulse, waveProgress, energyBoost, accentA, accentB, accentC
        )
        "animated_agg_drift_turbo" -> drawHyperNitroDrift(
            w, h, minDim, center, phase, pulse, waveProgress, energyBoost, accentA, accentB, accentC
        )
        "animated_agg_volcano" -> drawMagmaEruption(
            w, h, minDim, center, phase, rotationDeg, pulse, waveProgress, energyBoost, accentA, accentB, accentC
        )
        "animated_agg_beast_claw" -> drawBeastClawStrike(
            w, h, minDim, center, phase, rotationDeg, pulse, waveProgress, energyBoost, accentA, accentB, accentC
        )
        "animated_agg_mech_overdrive" -> drawMechOverdriveCore(
            minDim, center, phase, rotationDeg, pulse, waveProgress, energyBoost, isActivePulse, accentA, accentB, accentC
        )
        "animated_agg_warp_cannon" -> drawPlasmaCannonWarp(
            w, h, minDim, center, phase, rotationDeg, pulse, waveProgress, energyBoost, accentA, accentB, accentC
        )
        else -> return false
    }
    return true
}

private fun DrawScope.drawHellfireInferno(
    w: Float,
    h: Float,
    minDim: Float,
    center: Offset,
    phase: Float,
    rotationDeg: Float,
    pulse: Float,
    waveProgress: Float,
    energyBoost: Float,
    accentA: Color,
    accentB: Color,
    accentC: Color
) {
    val infernoGlowR = (minDim * 0.62f * pulse).coerceAtLeast(1f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accentC.copy(alpha = 0.28f), accentA.copy(alpha = 0.22f), Color.Transparent),
            center = center,
            radius = infernoGlowR
        ),
        radius = infernoGlowR,
        center = center
    )

    // Triple expanding inferno shockwaves
    for (ring in 0..2) {
        val t = (waveProgress + ring * 0.33f) % 1.0f
        val r = (minDim * (0.08f + 0.44f * t)).coerceAtLeast(1f)
        val alpha = ((1f - t) * 0.72f * energyBoost).coerceIn(0f, 0.92f)
        drawCircle(
            color = if (ring % 2 == 0) accentA.copy(alpha = alpha) else accentC.copy(alpha = alpha),
            radius = r,
            center = center,
            style = Stroke(width = 4.5f)
        )
    }

    // Swirling fire blades
    val flameCount = 10
    for (i in 0 until flameCount) {
        val baseAngle = rotationDeg * 1.9f + i * (360f / flameCount)
        val rad1 = Math.toRadians(baseAngle.toDouble())
        val rad2 = Math.toRadians((baseAngle + 14f).toDouble())
        val innerR = minDim * 0.12f
        val tipR = minDim * (0.34f + 0.08f * sin(phase * 3f + i))
        val p1 = Offset(center.x + (innerR * cos(rad1)).toFloat(), center.y + (innerR * sin(rad1)).toFloat())
        val tip = Offset(center.x + (tipR * cos(rad2)).toFloat(), center.y + (tipR * sin(rad2)).toFloat())
        drawLine(
            brush = Brush.linearGradient(listOf(accentC, accentA, Color.Transparent), p1, tip),
            start = p1,
            end = tip,
            strokeWidth = 6f,
            cap = StrokeCap.Round
        )
    }

    // Rising fast embers across full viewport
    for (e in 0 until 22) {
        val x = w * ((0.06f + (e * 0.137f) % 0.88f) + 0.04f * sin(phase * 3f + e))
        val y = h * (1f - (((waveProgress * 1.4f + e * 0.17f) % 1.0f)))
        drawCircle(
            color = (if (e % 3 == 0) accentC else accentB).copy(alpha = 0.75f),
            radius = (3f + (e % 4) * 1.5f).coerceAtLeast(1f),
            center = Offset(x.coerceIn(0f, w), y.coerceIn(0f, h))
        )
    }
}

private fun DrawScope.drawThunderGodFury(
    w: Float,
    h: Float,
    minDim: Float,
    center: Offset,
    phase: Float,
    rotationDeg: Float,
    pulse: Float,
    waveProgress: Float,
    energyBoost: Float,
    accentA: Color,
    accentB: Color,
    accentC: Color
) {
    val flash = (0.5f + 0.5f * sin(phase * 6f))
    val glowR = (minDim * 0.56f * pulse).coerceAtLeast(1f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accentC.copy(alpha = 0.25f * flash + 0.12f), accentB.copy(alpha = 0.22f), Color.Transparent),
            center = center,
            radius = glowR
        ),
        radius = glowR,
        center = center
    )

    // 6 jagged lightning bolts bursting outward from high-voltage core
    for (b in 0 until 6) {
        val boltAngle = Math.toRadians((rotationDeg * 1.3f + b * 60f).toDouble())
        val boltPath = Path()
        var curX = center.x
        var curY = center.y
        boltPath.moveTo(curX, curY)
        val segs = 5
        for (s in 1..segs) {
            val dist = minDim * (0.09f * s)
            val jitter = sin(phase * 8f + b * 2.1f + s * 3.4f) * (minDim * 0.045f)
            val perpAngle = boltAngle + PI / 2.0
            curX = center.x + (dist * cos(boltAngle) + jitter * cos(perpAngle)).toFloat()
            curY = center.y + (dist * sin(boltAngle) + jitter * sin(perpAngle)).toFloat()
            boltPath.lineTo(curX, curY)
        }
        drawPath(
            path = boltPath,
            color = (if (b % 2 == 0) accentA else accentC).copy(alpha = (0.80f * energyBoost).coerceAtMost(0.95f)),
            style = Stroke(width = 3.6f, cap = StrokeCap.Round)
        )
    }

    // High-voltage rotating storm ring
    val stormR = (minDim * 0.28f).coerceAtLeast(1f)
    drawCircle(
        color = accentA.copy(alpha = 0.65f),
        radius = stormR,
        center = center,
        style = Stroke(width = 3.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(24f, 10f, 8f, 10f), -rotationDeg * 2.4f))
    )

    val shockR = (minDim * (0.1f + 0.38f * waveProgress)).coerceAtLeast(1f)
    drawCircle(
        color = accentC.copy(alpha = (1f - waveProgress) * 0.6f),
        radius = shockR,
        center = center,
        style = Stroke(width = 2.8f)
    )
}

private fun DrawScope.drawCyberRampageLaser(
    w: Float,
    h: Float,
    minDim: Float,
    center: Offset,
    phase: Float,
    rotationDeg: Float,
    pulse: Float,
    waveProgress: Float,
    energyBoost: Float,
    accentA: Color,
    accentB: Color,
    accentC: Color
) {
    // Sweeping cross-screen laser beams
    for (i in 0 until 6) {
        val angle = rotationDeg * (if (i % 2 == 0) 1.8f else -2.2f) + i * 30f
        val rad = Math.toRadians(angle.toDouble())
        val span = maxOf(w, h) * 0.7f
        val dx = (span * cos(rad)).toFloat()
        val dy = (span * sin(rad)).toFloat()
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, (if (i % 2 == 0) accentA else accentB).copy(alpha = 0.72f), Color.Transparent),
                start = Offset(center.x - dx, center.y - dy),
                end = Offset(center.x + dx, center.y + dy)
            ),
            start = Offset(center.x - dx, center.y - dy),
            end = Offset(center.x + dx, center.y + dy),
            strokeWidth = if (i % 2 == 0) 4.5f else 2.5f
        )
    }

    // Horizontal glitch laser scanlines
    for (s in 0 until 5) {
        val sy = h * ((waveProgress * 1.3f + s * 0.21f) % 1.0f)
        drawLine(
            color = accentC.copy(alpha = (0.45f * energyBoost).coerceAtMost(0.75f)),
            start = Offset(0f, sy),
            end = Offset(w, sy),
            strokeWidth = 2.2f
        )
    }

    // Aggressive neon core diamond
    val coreR = (minDim * 0.20f * pulse).coerceAtLeast(1f)
    val diamond = Path()
    for (k in 0 until 4) {
        val rad = Math.toRadians((rotationDeg * 2f + k * 90f).toDouble())
        val px = center.x + (coreR * cos(rad)).toFloat()
        val py = center.y + (coreR * sin(rad)).toFloat()
        if (k == 0) diamond.moveTo(px, py) else diamond.lineTo(px, py)
    }
    diamond.close()
    drawPath(diamond, color = accentA.copy(alpha = 0.85f), style = Stroke(width = 4f))
}

private fun DrawScope.drawKatanaBladeStorm(
    w: Float,
    h: Float,
    minDim: Float,
    center: Offset,
    phase: Float,
    rotationDeg: Float,
    waveProgress: Float,
    energyBoost: Float,
    accentA: Color,
    accentB: Color,
    accentC: Color
) {
    val glowR = (minDim * 0.50f).coerceAtLeast(1f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accentA.copy(alpha = 0.22f), accentB.copy(alpha = 0.12f), Color.Transparent),
            center = center,
            radius = glowR
        ),
        radius = glowR,
        center = center
    )

    // Razor slash arcs slicing around the center
    for (arc in 0 until 5) {
        val radius = (minDim * (0.14f + arc * 0.068f)).coerceAtLeast(1f)
        val startAngle = rotationDeg * (if (arc % 2 == 0) 2.5f else -2.8f) + arc * 72f
        drawArc(
            brush = Brush.sweepGradient(
                colors = listOf(Color.Transparent, accentC.copy(alpha = 0.92f), accentA.copy(alpha = 0.85f), Color.Transparent),
                center = center
            ),
            startAngle = startAngle,
            sweepAngle = 115f,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2f, radius * 2f),
            style = Stroke(width = if (arc % 2 == 0) 5.5f else 3.8f, cap = StrokeCap.Round)
        )
    }

    // Diagonal katana flash cuts across the screen
    for (cut in 0 until 4) {
        val progress = (waveProgress + cut * 0.25f) % 1.0f
        val alpha = ((1f - progress) * 0.85f * energyBoost).coerceIn(0f, 0.95f)
        val yOff = h * (0.22f + cut * 0.18f)
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, accentC.copy(alpha = alpha), accentB.copy(alpha = alpha), Color.Transparent),
                start = Offset(0f, yOff - h * 0.12f),
                end = Offset(w, yOff + h * 0.12f)
            ),
            start = Offset(0f, yOff - h * 0.12f),
            end = Offset(w, yOff + h * 0.12f),
            strokeWidth = 4.2f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawSupernovaBlast(
    minDim: Float,
    center: Offset,
    phase: Float,
    rotationDeg: Float,
    pulse: Float,
    waveProgress: Float,
    energyBoost: Float,
    accentA: Color,
    accentB: Color,
    accentC: Color
) {
    val coreGlowR = (minDim * 0.58f * pulse).coerceAtLeast(1f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accentA.copy(alpha = 0.34f), accentB.copy(alpha = 0.22f), Color.Transparent),
            center = center,
            radius = coreGlowR
        ),
        radius = coreGlowR,
        center = center
    )

    // Explosive starburst rays
    val rayCount = 18
    for (i in 0 until rayCount) {
        val rad = Math.toRadians((rotationDeg * 1.4f + i * (360f / rayCount)).toDouble())
        val len = minDim * (0.22f + 0.26f * ((waveProgress + (i % 3) * 0.2f) % 1f))
        val end = Offset(center.x + (len * cos(rad)).toFloat(), center.y + (len * sin(rad)).toFloat())
        val rayColor = when (i % 3) {
            0 -> accentA
            1 -> accentB
            else -> accentC
        }
        drawLine(
            color = rayColor.copy(alpha = (0.72f * energyBoost).coerceAtMost(0.95f)),
            start = center,
            end = end,
            strokeWidth = if (i % 2 == 0) 4.2f else 2.2f,
            cap = StrokeCap.Round
        )
    }

    // Twin blast shockwave rings
    for (ring in 0..1) {
        val t = (waveProgress + ring * 0.5f) % 1.0f
        val r = (minDim * (0.06f + 0.44f * t)).coerceAtLeast(1f)
        drawCircle(
            color = (if (ring == 0) accentC else accentB).copy(alpha = ((1f - t) * 0.80f).coerceIn(0f, 0.9f)),
            radius = r,
            center = center,
            style = Stroke(width = 4.5f)
        )
    }
    drawCircle(color = Color.White.copy(alpha = 0.65f), radius = (minDim * 0.045f * pulse).coerceAtLeast(1f), center = center)
}

private fun DrawScope.drawHyperNitroDrift(
    w: Float,
    h: Float,
    minDim: Float,
    center: Offset,
    phase: Float,
    pulse: Float,
    waveProgress: Float,
    energyBoost: Float,
    accentA: Color,
    accentB: Color,
    accentC: Color
) {
    // Warp speedlines rushing from center toward all edges
    val streakCount = 24
    for (i in 0 until streakCount) {
        val angle = (i * (360f / streakCount)) + 15f * sin(phase)
        val rad = Math.toRadians(angle.toDouble())
        val t = (waveProgress * 1.5f + i * 0.09f) % 1.0f
        val r1 = minDim * (0.06f + 0.45f * t)
        val r2 = r1 + minDim * 0.16f
        val p1 = Offset(center.x + (r1 * cos(rad)).toFloat(), center.y + (r1 * sin(rad)).toFloat())
        val p2 = Offset(center.x + (r2 * cos(rad)).toFloat(), center.y + (r2 * sin(rad)).toFloat())
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, (if (i % 2 == 0) accentA else accentB).copy(alpha = (0.85f * energyBoost).coerceAtMost(0.95f))),
                start = p1,
                end = p2
            ),
            start = p1,
            end = p2,
            strokeWidth = 3.8f,
            cap = StrokeCap.Round
        )
    }

    // Dual racing tachometer arcs
    val tachR = (minDim * 0.25f * pulse).coerceAtLeast(1f)
    drawArc(
        color = accentC.copy(alpha = 0.85f),
        startAngle = 140f,
        sweepAngle = 260f * (0.4f + 0.6f * abs(sin(phase * 2.2f))),
        useCenter = false,
        topLeft = Offset(center.x - tachR, center.y - tachR),
        size = Size(tachR * 2f, tachR * 2f),
        style = Stroke(width = 7f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawMagmaEruption(
    w: Float,
    h: Float,
    minDim: Float,
    center: Offset,
    phase: Float,
    rotationDeg: Float,
    pulse: Float,
    waveProgress: Float,
    energyBoost: Float,
    accentA: Color,
    accentB: Color,
    accentC: Color
) {
    // Bottom volcanic magma glow
    val bottomCenter = Offset(w * 0.5f, h * 0.92f)
    val glowR = (maxOf(w, h) * 0.65f * pulse).coerceAtLeast(1f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accentC.copy(alpha = 0.30f), accentA.copy(alpha = 0.24f), Color.Transparent),
            center = bottomCenter,
            radius = glowR
        ),
        radius = glowR,
        center = bottomCenter
    )

    // Erupting lava arcs & cracked tectonic hexagon in center
    for (shard in 0 until 8) {
        val t = (waveProgress + shard * 0.125f) % 1.0f
        val x = w * (0.5f + ((shard - 3.5f) / 4.5f) * t * 0.9f)
        val y = h * (0.95f - t * 0.92f + 0.08f * t * t)
        drawCircle(
            color = (if (shard % 2 == 0) accentC else accentA).copy(alpha = (1f - t * 0.6f) * 0.9f),
            radius = (5f + (shard % 3) * 2.2f).coerceAtLeast(1f),
            center = Offset(x.coerceIn(0f, w), y.coerceIn(0f, h))
        )
    }

    val coreR = (minDim * 0.24f * pulse).coerceAtLeast(1f)
    val hex = Path()
    for (i in 0 until 6) {
        val rad = Math.toRadians((rotationDeg * 1.4f + i * 60f).toDouble())
        val px = center.x + (coreR * cos(rad)).toFloat()
        val py = center.y + (coreR * sin(rad)).toFloat()
        if (i == 0) hex.moveTo(px, py) else hex.lineTo(px, py)
    }
    hex.close()
    drawPath(hex, color = accentB.copy(alpha = (0.78f * energyBoost).coerceAtMost(0.95f)), style = Stroke(width = 4.2f))
}

private fun DrawScope.drawBeastClawStrike(
    w: Float,
    h: Float,
    minDim: Float,
    center: Offset,
    phase: Float,
    rotationDeg: Float,
    pulse: Float,
    waveProgress: Float,
    energyBoost: Float,
    accentA: Color,
    accentB: Color,
    accentC: Color
) {
    val auraR = (minDim * 0.54f * pulse).coerceAtLeast(1f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accentA.copy(alpha = 0.28f), accentB.copy(alpha = 0.16f), Color.Transparent),
            center = center,
            radius = auraR
        ),
        radius = auraR,
        center = center
    )

    // 4 parallel savage beast claw slashes tearing across the center
    val slashProgress = (waveProgress * 1.3f).coerceAtMost(1f)
    for (claw in -1..2) {
        val offsetShift = claw * minDim * 0.065f
        val start = Offset(center.x - minDim * 0.34f + offsetShift * 0.4f, center.y - minDim * 0.24f + offsetShift)
        val endFull = Offset(center.x + minDim * 0.34f + offsetShift * 0.4f, center.y + minDim * 0.24f + offsetShift)
        val curEnd = Offset(
            start.x + (endFull.x - start.x) * slashProgress,
            start.y + (endFull.y - start.y) * slashProgress
        )
        drawLine(
            brush = Brush.linearGradient(listOf(accentC, accentA, accentB), start, curEnd),
            start = start,
            end = curEnd,
            strokeWidth = if (claw == 0 || claw == 1) 7f else 4.5f,
            cap = StrokeCap.Round
        )
    }

    // Beast rage ring
    val rageR = (minDim * 0.34f).coerceAtLeast(1f)
    drawCircle(
        color = accentA.copy(alpha = (0.58f * energyBoost).coerceAtMost(0.85f)),
        radius = rageR,
        center = center,
        style = Stroke(width = 3.2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(28f, 12f), rotationDeg * 2.2f))
    )
}

private fun DrawScope.drawMechOverdriveCore(
    minDim: Float,
    center: Offset,
    phase: Float,
    rotationDeg: Float,
    pulse: Float,
    waveProgress: Float,
    energyBoost: Float,
    isActivePulse: Boolean,
    accentA: Color,
    accentB: Color,
    accentC: Color
) {
    val overdriveR = (minDim * 0.50f * pulse).coerceAtLeast(1f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accentA.copy(alpha = 0.26f), accentB.copy(alpha = 0.16f), Color.Transparent),
            center = center,
            radius = overdriveR
        ),
        radius = overdriveR,
        center = center
    )

    // 3 counter-spinning heavy mech reactor rings
    for (ring in 0..2) {
        val r = (minDim * (0.14f + ring * 0.095f)).coerceAtLeast(1f)
        val dir = if (ring % 2 == 0) 2.2f else -2.6f
        val ringColor = when (ring) {
            0 -> accentC
            1 -> accentA
            else -> accentB
        }
        drawCircle(
            color = ringColor.copy(alpha = (0.72f * energyBoost).coerceAtMost(0.95f)),
            radius = r,
            center = center,
            style = Stroke(
                width = if (isActivePulse) 5.5f else 4.2f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(24f, 10f, 10f, 10f), rotationDeg * dir)
            )
        )
    }

    // 4 heavy mechanical lockdown clamps snapping inward/outward
    val clampDist = minDim * (0.28f + 0.05f * sin(phase * 3f))
    for (i in 0 until 4) {
        val rad = Math.toRadians((rotationDeg * 0.9f + i * 90f).toDouble())
        val bx = center.x + (clampDist * cos(rad)).toFloat()
        val by = center.y + (clampDist * sin(rad)).toFloat()
        drawRoundRect(
            color = accentB.copy(alpha = 0.85f),
            topLeft = Offset(bx - 10f, by - 10f),
            size = Size(20f, 20f),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }
}

private fun DrawScope.drawPlasmaCannonWarp(
    w: Float,
    h: Float,
    minDim: Float,
    center: Offset,
    phase: Float,
    rotationDeg: Float,
    pulse: Float,
    waveProgress: Float,
    energyBoost: Float,
    accentA: Color,
    accentB: Color,
    accentC: Color
) {
    // Tunnel of concentric plasma squares & circles zooming aggressively
    val layers = 8
    for (idx in 0 until layers) {
        val t = (waveProgress + idx / layers.toFloat()) % 1.0f
        val r = (minDim * (0.04f + 0.48f * t)).coerceAtLeast(1f)
        val alpha = ((1f - t) * 0.82f * energyBoost).coerceIn(0f, 0.95f)
        val square = Path()
        val rot = rotationDeg * 1.8f + idx * 18f
        for (corner in 0 until 4) {
            val rad = Math.toRadians((rot + corner * 90f).toDouble())
            val px = center.x + (r * cos(rad)).toFloat()
            val py = center.y + (r * sin(rad)).toFloat()
            if (corner == 0) square.moveTo(px, py) else square.lineTo(px, py)
        }
        square.close()
        drawPath(
            path = square,
            color = (if (idx % 2 == 0) accentA else accentB).copy(alpha = alpha),
            style = Stroke(width = 3.2f)
        )
    }

    val coreR = (minDim * 0.12f * pulse).coerceAtLeast(1f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accentC.copy(alpha = 0.85f), accentA.copy(alpha = 0.45f), Color.Transparent),
            center = center,
            radius = coreR
        ),
        radius = coreR,
        center = center
    )
}
