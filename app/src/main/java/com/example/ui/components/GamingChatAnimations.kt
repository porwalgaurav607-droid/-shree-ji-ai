package com.example.ui.components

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

internal fun gamingAnimationDefaultTriple(preset: String): Triple<Color, Color, Color>? = when (preset) {
    "animated_rgb_esport" -> Triple(Color(0xFF00F5D4), Color(0xFFFF006E), Color(0xFF8338EC))
    "animated_fps_crosshair" -> Triple(Color(0xFFEF4444), Color(0xFF22D3EE), Color(0xFFFACC15))
    "animated_arcade_retro" -> Triple(Color(0xFF22D3EE), Color(0xFFF43F5E), Color(0xFFFDE047))
    "animated_battle_zone" -> Triple(Color(0xFF3B82F6), Color(0xFF60A5FA), Color(0xFFF97316))
    "animated_cyber_katana" -> Triple(Color(0xFFF43F5E), Color(0xFF22D3EE), Color(0xFFFFFFFF))
    "animated_nitro_racing" -> Triple(Color(0xFF06B6D4), Color(0xFFEF4444), Color(0xFFFDE047))
    "animated_dragon_aura" -> Triple(Color(0xFFDC2626), Color(0xFFF59E0B), Color(0xFFFDE047))
    "animated_neon_equalizer_ring" -> Triple(Color(0xFFA855F7), Color(0xFF22D3EE), Color(0xFFEC4899))
    "animated_portal_warp" -> Triple(Color(0xFFF97316), Color(0xFFFDE047), Color(0xFF38BDF8))
    "animated_lightning_storm" -> Triple(Color(0xFF60A5FA), Color(0xFFA855F7), Color(0xFFE0F2FE))
    else -> null
}

internal fun DrawScope.drawGamingChatAnimation(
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
    when (preset) {
        "animated_rgb_esport" -> drawRgbEsportArena(
            w, h, minDim, center, phase, rotationDeg, pulse, energyBoost, accentA, accentB, accentC
        )
        "animated_fps_crosshair" -> drawFpsSniperScope(
            w, h, minDim, center, phase, rotationDeg, pulse, waveProgress, energyBoost, accentA, accentB, accentC
        )
        "animated_arcade_retro" -> drawRetroArcadeWarp(
            w, h, minDim, center, phase, waveProgress, pulse, energyBoost, accentA, accentB, accentC
        )
        "animated_battle_zone" -> drawBattleRoyaleZone(
            w, h, minDim, center, phase, rotationDeg, waveProgress, energyBoost, accentA, accentB, accentC
        )
        "animated_cyber_katana" -> drawCyberNinjaSlash(
            w, h, minDim, center, phase, rotationDeg, waveProgress, energyBoost, accentA, accentB, accentC
        )
        "animated_nitro_racing" -> drawNitroRacingDrift(
            w, h, minDim, center, phase, waveProgress, energyBoost, accentA, accentB, accentC
        )
        "animated_dragon_aura" -> drawDragonBossAura(
            w, h, minDim, center, phase, rotationDeg, pulse, energyBoost, accentA, accentB, accentC
        )
        "animated_neon_equalizer_ring" -> drawBassDjPulseRing(
            minDim, center, phase, rotationDeg, pulse, energyBoost, isActivePulse, accentA, accentB, accentC
        )
        "animated_portal_warp" -> drawMultiversePortal(
            minDim, center, phase, rotationDeg, pulse, waveProgress, energyBoost, accentA, accentB, accentC
        )
        "animated_lightning_storm" -> drawThunderLightningStorm(
            w, h, minDim, center, phase, waveProgress, energyBoost, accentA, accentB, accentC
        )
        else -> return false
    }
    return true
}

private fun DrawScope.drawRgbEsportArena(
    w: Float,
    h: Float,
    minDim: Float,
    center: Offset,
    phase: Float,
    rotationDeg: Float,
    pulse: Float,
    energyBoost: Float,
    accentA: Color,
    accentB: Color,
    accentC: Color
) {
    val rgbGlow = Brush.sweepGradient(
        colors = listOf(accentA.copy(alpha = 0.24f), accentB.copy(alpha = 0.24f), accentC.copy(alpha = 0.24f), accentA.copy(alpha = 0.24f)),
        center = center
    )
    drawCircle(brush = rgbGlow, radius = minDim * 0.46f * pulse, center = center, alpha = 0.55f)

    // Glowing RGB Arena Shield Crest
    val crestR = minDim * 0.27f
    val shield = Path()
    for (i in 0 until 6) {
        val rad = Math.toRadians((rotationDeg * 0.25 + i * 60.0 + 30.0))
        val px = center.x + (crestR * cos(rad)).toFloat()
        val py = center.y + (crestR * sin(rad)).toFloat()
        if (i == 0) shield.moveTo(px, py) else shield.lineTo(px, py)
    }
    shield.close()
    drawPath(
        path = shield,
        brush = Brush.linearGradient(listOf(accentA, accentB, accentC)),
        style = Stroke(width = 3.5f)
    )

    // Neon diagonal gaming speed bars
    for (k in -2..2) {
        val slide = ((phase / (2f * PI.toFloat()) + k * 0.22f) % 1.0f)
        val x = w * slide
        val col = when ((k + 3) % 3) {
            0 -> accentA
            1 -> accentB
            else -> accentC
        }
        drawLine(
            color = col.copy(alpha = (0.35f * energyBoost).coerceAtMost(0.65f)),
            start = Offset(x - w * 0.16f, h * 0.15f),
            end = Offset(x + w * 0.12f, h * 0.85f),
            strokeWidth = 2.6f,
            cap = StrokeCap.Round
        )
    }

    // Corner RGB frame neon brackets
    val pad = minDim * 0.08f
    val arm = minDim * 0.12f
    drawLine(accentA.copy(alpha = 0.78f), Offset(pad, pad), Offset(pad + arm, pad), 3.4f)
    drawLine(accentA.copy(alpha = 0.78f), Offset(pad, pad), Offset(pad, pad + arm), 3.4f)
    drawLine(accentB.copy(alpha = 0.78f), Offset(w - pad, pad), Offset(w - pad - arm, pad), 3.4f)
    drawLine(accentB.copy(alpha = 0.78f), Offset(w - pad, pad), Offset(w - pad, pad + arm), 3.4f)
    drawLine(accentC.copy(alpha = 0.78f), Offset(pad, h - pad), Offset(pad + arm, h - pad), 3.4f)
    drawLine(accentC.copy(alpha = 0.78f), Offset(pad, h - pad), Offset(pad, h - pad - arm), 3.4f)
    drawLine(accentA.copy(alpha = 0.78f), Offset(w - pad, h - pad), Offset(w - pad - arm, h - pad), 3.4f)
    drawLine(accentA.copy(alpha = 0.78f), Offset(w - pad, h - pad), Offset(w - pad, h - pad - arm), 3.4f)
}

private fun DrawScope.drawFpsSniperScope(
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
    // Subtle breathing scope sway
    val aim = Offset(
        center.x + sin(phase * 1.3f) * minDim * 0.045f,
        center.y + cos(phase * 0.9f) * minDim * 0.035f
    )
    val scopeR = minDim * 0.36f
    drawCircle(
        brush = Brush.radialGradient(listOf(accentA.copy(alpha = 0.16f), Color.Transparent), aim, scopeR * 1.2f),
        radius = scopeR * 1.2f,
        center = aim
    )
    drawCircle(accentB.copy(alpha = 0.58f), radius = scopeR, center = aim, style = Stroke(width = 2.8f))
    drawCircle(
        accentC.copy(alpha = 0.35f),
        radius = scopeR * 0.65f,
        center = aim,
        style = Stroke(width = 1.6f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), rotationDeg * 0.3f))
    )

    // Crosshair lines & Mil-dots
    drawLine(accentB.copy(alpha = 0.45f), Offset(0f, aim.y), Offset(aim.x - minDim * 0.06f, aim.y), 1.6f)
    drawLine(accentB.copy(alpha = 0.45f), Offset(aim.x + minDim * 0.06f, aim.y), Offset(w, aim.y), 1.6f)
    drawLine(accentB.copy(alpha = 0.45f), Offset(aim.x, 0f), Offset(aim.x, aim.y - minDim * 0.06f), 1.6f)
    drawLine(accentB.copy(alpha = 0.45f), Offset(aim.x, aim.y + minDim * 0.06f), Offset(aim.x, h), 1.6f)

    for (t in 1..4) {
        val d = scopeR * 0.18f * t
        drawCircle(accentB.copy(alpha = 0.72f), radius = 2.6f, center = Offset(aim.x + d, aim.y))
        drawCircle(accentB.copy(alpha = 0.72f), radius = 2.6f, center = Offset(aim.x - d, aim.y))
        drawCircle(accentB.copy(alpha = 0.72f), radius = 2.6f, center = Offset(aim.x, aim.y + d))
        drawCircle(accentB.copy(alpha = 0.72f), radius = 2.6f, center = Offset(aim.x, aim.y - d))
    }

    // Lock-on bracket pulse
    val lockR = minDim * (0.14f - 0.04f * abs(sin(phase * 2f)))
    drawCircle(accentA.copy(alpha = ((1f - waveProgress) * 0.65f * energyBoost).coerceAtMost(0.9f)), radius = lockR, center = aim, style = Stroke(width = 2.6f))
    drawCircle(accentA.copy(alpha = 0.92f), radius = 4.5f * pulse, center = aim)
}

private fun DrawScope.drawRetroArcadeWarp(
    w: Float,
    h: Float,
    minDim: Float,
    center: Offset,
    phase: Float,
    waveProgress: Float,
    pulse: Float,
    energyBoost: Float,
    accentA: Color,
    accentB: Color,
    accentC: Color
) {
    // High-speed 3D starfield warp streaks radiating from center
    val starCount = 32
    for (i in 0 until starCount) {
        val angle = (i * (2f * PI.toFloat() / starCount)) + sin(i * 1.7f) * 0.18f
        val progress = (waveProgress + (i * 0.137f)) % 1.0f
        val r0 = minDim * (0.04f + 0.56f * progress * progress)
        val r1 = r0 + minDim * (0.03f + 0.12f * progress)
        val p0 = Offset(center.x + r0 * cos(angle), center.y + r0 * sin(angle))
        val p1 = Offset(center.x + r1 * cos(angle), center.y + r1 * sin(angle))
        val col = if (i % 3 == 0) accentA else if (i % 3 == 1) accentB else accentC
        drawLine(
            color = col.copy(alpha = (progress * 0.85f * energyBoost).coerceAtMost(0.95f)),
            start = p0,
            end = p1,
            strokeWidth = 1.6f + progress * 2.2f,
            cap = StrokeCap.Round
        )
    }

    // Classic arcade Delta Starfighter silhouette banking in center
    val bankX = sin(phase * 1.5f) * minDim * 0.06f
    val shipCenter = Offset(center.x + bankX, center.y + minDim * 0.06f)
    val shipSize = minDim * 0.11f * pulse
    val shipPath = Path().apply {
        moveTo(shipCenter.x, shipCenter.y - shipSize)
        lineTo(shipCenter.x + shipSize * 0.88f, shipCenter.y + shipSize * 0.78f)
        lineTo(shipCenter.x, shipCenter.y + shipSize * 0.36f)
        lineTo(shipCenter.x - shipSize * 0.88f, shipCenter.y + shipSize * 0.78f)
        close()
    }
    drawPath(shipPath, color = accentA.copy(alpha = 0.82f), style = Stroke(width = 3f))
    // Thruster flame
    drawCircle(accentC.copy(alpha = 0.85f), radius = shipSize * 0.24f, center = Offset(shipCenter.x, shipCenter.y + shipSize * 0.62f))
    // Twin plasma laser shots flying upward
    val shotProgress = (waveProgress * 2f) % 1.0f
    val shotY = shipCenter.y - shipSize - shotProgress * (h * 0.35f)
    drawLine(accentB.copy(alpha = 0.88f), Offset(shipCenter.x - shipSize * 0.4f, shotY), Offset(shipCenter.x - shipSize * 0.4f, shotY - 22f), 3.2f, StrokeCap.Round)
    drawLine(accentB.copy(alpha = 0.88f), Offset(shipCenter.x + shipSize * 0.4f, shotY), Offset(shipCenter.x + shipSize * 0.4f, shotY - 22f), 3.2f, StrokeCap.Round)
}

private fun DrawScope.drawBattleRoyaleZone(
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
    // Blue Storm Safe Zone shrinking & pulsing
    val shrinkFrac = 1.0f - (waveProgress * 0.55f)
    val zoneR = minDim * 0.46f * shrinkFrac
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.Transparent, accentA.copy(alpha = 0.24f), accentB.copy(alpha = 0.08f)),
            center = center,
            radius = zoneR * 1.25f
        ),
        radius = zoneR * 1.25f,
        center = center
    )
    drawCircle(
        color = accentB.copy(alpha = (0.78f * energyBoost).coerceAtMost(0.95f)),
        radius = zoneR,
        center = center,
        style = Stroke(width = 3.2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(26f, 10f), rotationDeg * 0.8f))
    )
    // Safe inner target ring
    drawCircle(
        color = Color.White.copy(alpha = 0.42f),
        radius = minDim * 0.18f,
        center = center,
        style = Stroke(width = 1.8f)
    )

    // Vertical Supply Drop Flare Beam
    val dropX = center.x + sin(phase * 0.6f) * minDim * 0.14f
    drawLine(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, accentC.copy(alpha = 0.65f), accentC.copy(alpha = 0.12f)),
            startY = 0f,
            endY = h * 0.72f
        ),
        start = Offset(dropX, 0f),
        end = Offset(dropX, h * 0.72f),
        strokeWidth = 5f,
        cap = StrokeCap.Round
    )
    drawCircle(accentC.copy(alpha = 0.82f), radius = 6.5f, center = Offset(dropX, center.y))

    // Tactical compass bar ticks
    val barY = h * 0.18f
    for (i in -6..6) {
        val tx = center.x + i * (w * 0.065f) + sin(phase) * 14f
        drawLine(accentB.copy(alpha = 0.40f), Offset(tx, barY), Offset(tx, barY + if (i % 3 == 0) 14f else 7f), 2f)
    }
}

private fun DrawScope.drawCyberNinjaSlash(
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
    // Rotating Shuriken core
    val shurikenR = minDim * 0.15f
    for (b in 0 until 4) {
        val angle = Math.toRadians((rotationDeg * 2.5 + b * 90.0))
        val tip = Offset(center.x + (shurikenR * cos(angle)).toFloat(), center.y + (shurikenR * sin(angle)).toFloat())
        val side = Math.toRadians((rotationDeg * 2.5 + b * 90.0 + 38.0))
        val mid = Offset(center.x + (shurikenR * 0.42f * cos(side)).toFloat(), center.y + (shurikenR * 0.42f * sin(side)).toFloat())
        drawLine(accentB.copy(alpha = 0.65f), center, tip, strokeWidth = 2.6f, cap = StrokeCap.Round)
        drawLine(accentA.copy(alpha = 0.55f), tip, mid, strokeWidth = 2.0f)
    }

    // Twin dynamic diagonal Katana slash arcs
    val slashProg = (waveProgress * 1.4f).coerceIn(0f, 1f)
    val arcR = minDim * 0.35f
    drawArc(
        brush = Brush.sweepGradient(listOf(Color.Transparent, accentA.copy(alpha = 0.90f), accentC, Color.Transparent), center),
        startAngle = -35f + slashProg * 140f,
        sweepAngle = 115f,
        useCenter = false,
        topLeft = Offset(center.x - arcR, center.y - arcR),
        size = Size(arcR * 2f, arcR * 2f),
        style = Stroke(width = 5.5f * (1.1f - slashProg * 0.4f), cap = StrokeCap.Round)
    )
    drawArc(
        brush = Brush.sweepGradient(listOf(Color.Transparent, accentB.copy(alpha = 0.85f), accentC, Color.Transparent), center),
        startAngle = 145f - slashProg * 130f,
        sweepAngle = 110f,
        useCenter = false,
        topLeft = Offset(center.x - arcR * 0.82f, center.y - arcR * 0.82f),
        size = Size(arcR * 1.64f, arcR * 1.64f),
        style = Stroke(width = 4.2f, cap = StrokeCap.Round)
    )

    // Flying katana clash sparks
    for (s in 0 until 12) {
        val a = (s * 0.52f + phase * 1.2f)
        val dist = minDim * (0.12f + 0.30f * ((waveProgress + s * 0.1f) % 1f))
        val sp = Offset(center.x + dist * cos(a), center.y + dist * sin(a))
        drawCircle((if (s % 2 == 0) accentA else accentB).copy(alpha = (0.75f * energyBoost).coerceAtMost(0.95f)), radius = 3.2f, center = sp)
    }
}

private fun DrawScope.drawNitroRacingDrift(
    w: Float,
    h: Float,
    minDim: Float,
    center: Offset,
    phase: Float,
    waveProgress: Float,
    energyBoost: Float,
    accentA: Color,
    accentB: Color,
    accentC: Color
) {
    // High-speed radial wind tunnel speed lines rushing outward from horizon
    val horizon = Offset(center.x, h * 0.44f)
    val lineCount = 22
    for (i in 0 until lineCount) {
        val angle = (i / lineCount.toFloat()) * 2f * PI.toFloat()
        val p = (waveProgress + i * 0.17f) % 1.0f
        val r0 = minDim * (0.12f + 0.48f * p)
        val r1 = r0 + minDim * (0.08f + 0.16f * p)
        drawLine(
            color = (if (i % 2 == 0) accentA else accentB).copy(alpha = (p * 0.72f * energyBoost).coerceAtMost(0.9f)),
            start = Offset(horizon.x + r0 * cos(angle), horizon.y + r0 * sin(angle)),
            end = Offset(horizon.x + r1 * cos(angle), horizon.y + r1 * sin(angle)),
            strokeWidth = 2.2f + p * 2f,
            cap = StrokeCap.Round
        )
    }

    // Supercar RPM Nitro Boost Arc at center
    val gaugeR = minDim * 0.28f
    drawArc(
        color = accentA.copy(alpha = 0.35f),
        startAngle = 145f,
        sweepAngle = 250f,
        useCenter = false,
        topLeft = Offset(horizon.x - gaugeR, horizon.y - gaugeR),
        size = Size(gaugeR * 2f, gaugeR * 2f),
        style = Stroke(width = 6f, cap = StrokeCap.Round)
    )
    val boostSweep = 130f + 115f * ((sin(phase * 2.4f) + 1f) * 0.5f)
    drawArc(
        brush = Brush.sweepGradient(listOf(accentA, accentC, accentB), horizon),
        startAngle = 145f,
        sweepAngle = boostSweep,
        useCenter = false,
        topLeft = Offset(horizon.x - gaugeR, horizon.y - gaugeR),
        size = Size(gaugeR * 2f, gaugeR * 2f),
        style = Stroke(width = 7f, cap = StrokeCap.Round)
    )

    // Glowing twin tail-light drift trails curving across bottom half
    val leftTrail = Path().apply {
        moveTo(horizon.x - minDim * 0.06f, horizon.y + minDim * 0.10f)
        quadraticBezierTo(horizon.x - w * 0.25f, h * 0.72f, w * 0.12f, h * 0.96f)
    }
    val rightTrail = Path().apply {
        moveTo(horizon.x + minDim * 0.06f, horizon.y + minDim * 0.10f)
        quadraticBezierTo(horizon.x + w * 0.15f, h * 0.72f, w * 0.88f, h * 0.96f)
    }
    drawPath(leftTrail, color = accentB.copy(alpha = 0.65f), style = Stroke(width = 4.5f, cap = StrokeCap.Round))
    drawPath(rightTrail, color = accentB.copy(alpha = 0.65f), style = Stroke(width = 4.5f, cap = StrokeCap.Round))
}

private fun DrawScope.drawDragonBossAura(
    w: Float,
    h: Float,
    minDim: Float,
    center: Offset,
    phase: Float,
    rotationDeg: Float,
    pulse: Float,
    energyBoost: Float,
    accentA: Color,
    accentB: Color,
    accentC: Color
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accentA.copy(alpha = 0.30f), accentB.copy(alpha = 0.14f), Color.Transparent),
            center = center,
            radius = minDim * 0.58f * pulse
        ),
        radius = minDim * 0.58f * pulse,
        center = center
    )

    // Mystic Dragon Seal Rings
    val rOuter = minDim * 0.34f
    drawCircle(
        color = accentB.copy(alpha = 0.55f),
        radius = rOuter,
        center = center,
        style = Stroke(width = 2.6f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 8f, 6f, 8f), rotationDeg))
    )
    // Twin opposing dragon energy wisps orbiting
    for (d in 0..1) {
        val base = phase * 2f + d * PI.toFloat()
        val wispPath = Path()
        for (s in 0..14) {
            val a = base - s * 0.14f
            val rr = minDim * (0.24f + 0.04f * sin(phase * 3f + s * 0.4f))
            val pt = Offset(center.x + rr * cos(a), center.y + rr * sin(a))
            if (s == 0) wispPath.moveTo(pt.x, pt.y) else wispPath.lineTo(pt.x, pt.y)
        }
        drawPath(
            wispPath,
            color = (if (d == 0) accentA else accentC).copy(alpha = (0.78f * energyBoost).coerceAtMost(0.95f)),
            style = Stroke(width = 4.2f, cap = StrokeCap.Round)
        )
    }

    // Rising crimson aura waves
    for (k in 0 until 14) {
        val prog = ((phase / (2f * PI.toFloat())) + k * 0.15f) % 1f
        val x = w * (0.15f + ((k * 0.19f) % 0.70f)) + sin(phase * 3f + k) * 16f
        val y = h * (0.95f - prog * 0.85f)
        drawCircle(accentC.copy(alpha = (1f - prog) * 0.7f), radius = 4f + (k % 3) * 1.5f, center = Offset(x, y))
    }
}

private fun DrawScope.drawBassDjPulseRing(
    minDim: Float,
    center: Offset,
    phase: Float,
    rotationDeg: Float,
    pulse: Float,
    energyBoost: Float,
    isActivePulse: Boolean,
    accentA: Color,
    accentB: Color,
    accentC: Color
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accentA.copy(alpha = 0.25f), accentB.copy(alpha = 0.10f), Color.Transparent),
            center = center,
            radius = minDim * 0.54f * pulse
        ),
        radius = minDim * 0.54f * pulse,
        center = center
    )

    val bars = 36
    val innerR = minDim * 0.19f
    val maxBarLen = minDim * (if (isActivePulse) 0.22f else 0.15f)
    for (i in 0 until bars) {
        val rad = Math.toRadians((rotationDeg * 0.4 + i * (360.0 / bars)))
        val amp = 0.25f + 0.75f * abs(sin(phase * 3f + i * 0.55f))
        val outerR = innerR + maxBarLen * amp
        val p0 = Offset(center.x + (innerR * cos(rad)).toFloat(), center.y + (innerR * sin(rad)).toFloat())
        val p1 = Offset(center.x + (outerR * cos(rad)).toFloat(), center.y + (outerR * sin(rad)).toFloat())
        val col = when (i % 3) {
            0 -> accentA
            1 -> accentB
            else -> accentC
        }
        drawLine(
            color = col.copy(alpha = (0.76f * energyBoost).coerceAtMost(0.95f)),
            start = p0,
            end = p1,
            strokeWidth = 4.2f,
            cap = StrokeCap.Round
        )
    }
    drawCircle(accentB.copy(alpha = 0.70f), radius = innerR * 0.88f, center = center, style = Stroke(width = 2.6f))
    drawCircle(accentC.copy(alpha = 0.45f), radius = innerR * 0.45f * pulse, center = center)
}

private fun DrawScope.drawMultiversePortal(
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
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accentC.copy(alpha = 0.22f), accentA.copy(alpha = 0.16f), Color.Transparent),
            center = center,
            radius = minDim * 0.52f * pulse
        ),
        radius = minDim * 0.52f * pulse,
        center = center
    )

    val portalR = minDim * 0.30f
    // Mystic golden-orange spark arcs
    drawCircle(
        color = accentA.copy(alpha = 0.65f),
        radius = portalR,
        center = center,
        style = Stroke(width = 3.2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 10f), rotationDeg * 2.2f))
    )
    drawCircle(
        color = accentB.copy(alpha = 0.55f),
        radius = portalR * 0.86f,
        center = center,
        style = Stroke(width = 2.2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 14f), -rotationDeg * 1.8f))
    )

    // Flying sparks around perimeter
    val sparkCount = 24
    for (i in 0 until sparkCount) {
        val rad = Math.toRadians((rotationDeg * 2.4 + i * (360.0 / sparkCount)))
        val out = (waveProgress + i * 0.13f) % 1f
        val r = portalR + out * minDim * 0.11f
        val pt = Offset(center.x + (r * cos(rad)).toFloat(), center.y + (r * sin(rad)).toFloat())
        val endPt = Offset(center.x + ((r + 12f) * cos(rad + 0.16)).toFloat(), center.y + ((r + 12f) * sin(rad + 0.16)).toFloat())
        drawLine(
            color = (if (i % 3 == 0) accentC else accentB).copy(alpha = ((1f - out) * 0.88f * energyBoost).coerceAtMost(0.96f)),
            start = pt,
            end = endPt,
            strokeWidth = 2.4f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawThunderLightningStorm(
    w: Float,
    h: Float,
    minDim: Float,
    center: Offset,
    phase: Float,
    waveProgress: Float,
    energyBoost: Float,
    accentA: Color,
    accentB: Color,
    accentC: Color
) {
    // Cloud lightning flash glow
    val flashAlpha = (0.14f + 0.22f * abs(sin(phase * 4.5f))) * energyBoost.coerceAtMost(1.25f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accentB.copy(alpha = flashAlpha), accentA.copy(alpha = 0.12f), Color.Transparent),
            center = Offset(center.x, h * 0.22f),
            radius = minDim * 0.65f
        ),
        radius = minDim * 0.65f,
        center = Offset(center.x, h * 0.22f)
    )

    // Two jagged vertical sky-to-earth lightning bolts
    for (boltIdx in 0..1) {
        val boltX = w * (if (boltIdx == 0) 0.34f else 0.68f) + sin(phase * 1.5f + boltIdx) * 18f
        val boltAlpha = (0.35f + 0.60f * abs(sin(phase * 5f + boltIdx * 2.1f))).coerceIn(0f, 0.92f)
        val path = Path().apply { moveTo(boltX, h * 0.08f) }
        val segs = 9
        for (s in 1..segs) {
            val frac = s / segs.toFloat()
            val jitter = sin(phase * 11f + s * 2.9f + boltIdx) * (minDim * 0.065f)
            path.lineTo(boltX + jitter, h * (0.08f + 0.68f * frac))
        }
        drawPath(path, color = accentC.copy(alpha = boltAlpha), style = Stroke(width = 3.0f, cap = StrokeCap.Round))
    }

    // Diagonal cyber storm rain streaks
    val rainCount = 26
    for (i in 0 until rainCount) {
        val prog = (waveProgress * 1.6f + i * 0.17f) % 1f
        val rx = w * ((i * 0.13f) % 1.0f) - prog * 45f
        val ry = h * prog
        drawLine(
            color = accentA.copy(alpha = 0.36f),
            start = Offset(rx, ry),
            end = Offset(rx - 10f, ry + 26f),
            strokeWidth = 1.6f,
            cap = StrokeCap.Round
        )
    }
}
