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
import kotlin.math.sqrt

internal fun extraAnimationDefaultTriple(preset: String): Triple<Color, Color, Color>? = when (preset) {
    "animated_mech_gears" -> Triple(Color(0xFF94A3B8), Color(0xFF38BDF8), Color(0xFFF59E0B))
    "animated_turbine" -> Triple(Color(0xFF38BDF8), Color(0xFF0EA5E9), Color(0xFFF97316))
    "animated_piston_engine" -> Triple(Color(0xFFF97316), Color(0xFF94A3B8), Color(0xFFFACC15))
    "animated_clockwork" -> Triple(Color(0xFFFBBF24), Color(0xFFD97706), Color(0xFF38BDF8))
    "animated_radar" -> Triple(Color(0xFF22C55E), Color(0xFF10B981), Color(0xFF86EFAC))
    "animated_hud_core" -> Triple(Color(0xFF22D3EE), Color(0xFF0284C7), Color(0xFFF59E0B))
    "animated_gyroscope" -> Triple(Color(0xFF60A5FA), Color(0xFFA855F7), Color(0xFF22D3EE))
    "animated_cyber_grid" -> Triple(Color(0xFFEC4899), Color(0xFF22D3EE), Color(0xFF8B5CF6))
    "animated_microchip" -> Triple(Color(0xFF10B981), Color(0xFF38BDF8), Color(0xFFFBBF24))
    "animated_oscilloscope" -> Triple(Color(0xFF34D399), Color(0xFF22D3EE), Color(0xFFA7F3D0))
    "animated_tesla_coil" -> Triple(Color(0xFF38BDF8), Color(0xFF818CF8), Color(0xFFE0F2FE))
    "animated_reactor" -> Triple(Color(0xFF06B6D4), Color(0xFF3B82F6), Color(0xFFF43F5E))
    "animated_laser_matrix" -> Triple(Color(0xFFF43F5E), Color(0xFF38BDF8), Color(0xFFA855F7))
    "animated_dna_prism" -> Triple(Color(0xFFA855F7), Color(0xFF22D3EE), Color(0xFFF472B6))
    "animated_gravity_well" -> Triple(Color(0xFFF97316), Color(0xFF6366F1), Color(0xFFFDE047))
    "animated_solar_orrery" -> Triple(Color(0xFFFBBF24), Color(0xFF38BDF8), Color(0xFFFB7185))
    "animated_fire_ember" -> Triple(Color(0xFFEF4444), Color(0xFFF97316), Color(0xFFFDE047))
    else -> null
}

internal fun DrawScope.drawExtraChatAnimation(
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
        "animated_mech_gears" -> drawMechanicalGearsAnimation(
            minDim, center, rotationDeg, pulse, energyBoost, accentA, accentB, accentC
        )
        "animated_turbine" -> drawJetTurbineAnimation(
            minDim, center, rotationDeg, pulse, waveProgress, energyBoost, accentA, accentB, accentC
        )
        "animated_piston_engine" -> drawPistonEngineAnimation(
            minDim, center, phase, rotationDeg, pulse, energyBoost, accentA, accentB, accentC
        )
        "animated_clockwork" -> drawSteampunkClockworkAnimation(
            minDim, center, phase, rotationDeg, pulse, energyBoost, accentA, accentB, accentC
        )
        "animated_radar" -> drawTacticalRadarAnimation(
            minDim, center, rotationDeg, waveProgress, energyBoost, accentA, accentB, accentC
        )
        "animated_hud_core" -> drawHudTelemetryAnimation(
            w, h, minDim, center, phase, rotationDeg, pulse, waveProgress, energyBoost, accentA, accentB, accentC
        )
        "animated_gyroscope" -> drawGyroGimbalAnimation(
            minDim, center, phase, rotationDeg, pulse, energyBoost, accentA, accentB, accentC
        )
        "animated_cyber_grid" -> drawCyberHorizonGridAnimation(
            w, h, minDim, center, phase, waveProgress, pulse, energyBoost, accentA, accentB, accentC
        )
        "animated_microchip" -> drawMicrochipDieAnimation(
            minDim, center, waveProgress, pulse, energyBoost, accentA, accentB, accentC
        )
        "animated_oscilloscope" -> drawOscilloscopeAnimation(
            w, h, minDim, center, phase, energyBoost, isActivePulse, accentA, accentB, accentC
        )
        "animated_tesla_coil" -> drawTeslaCoilAnimation(
            minDim, center, phase, rotationDeg, pulse, energyBoost, accentA, accentB, accentC
        )
        "animated_reactor" -> drawFusionReactorAnimation(
            minDim, center, phase, rotationDeg, pulse, waveProgress, energyBoost, accentA, accentB, accentC
        )
        "animated_laser_matrix" -> drawLaserLatticeAnimation(
            w, h, minDim, center, phase, rotationDeg, pulse, energyBoost, accentA, accentB, accentC
        )
        "animated_dna_prism" -> drawCrystalPrismAnimation(
            minDim, center, phase, rotationDeg, pulse, energyBoost, accentA, accentB, accentC
        )
        "animated_gravity_well" -> drawGravitySingularityAnimation(
            minDim, center, phase, rotationDeg, pulse, waveProgress, energyBoost, accentA, accentB, accentC
        )
        "animated_solar_orrery" -> drawSolarOrreryAnimation(
            minDim, center, phase, rotationDeg, pulse, energyBoost, accentA, accentB, accentC
        )
        "animated_fire_ember" -> drawFireEmberAnimation(
            w, h, minDim, center, phase, pulse, energyBoost, accentA, accentB, accentC
        )
        else -> return false
    }
    return true
}

private fun DrawScope.drawCogWheel(
    center: Offset,
    outerR: Float,
    innerR: Float,
    teeth: Int,
    angleOffsetDeg: Float,
    color: Color,
    strokeWidth: Float = 2.4f
) {
    val path = Path()
    val step = 360f / teeth
    for (i in 0 until teeth) {
        val base = angleOffsetDeg + i * step
        val a0 = Math.toRadians((base).toDouble())
        val a1 = Math.toRadians((base + step * 0.22f).toDouble())
        val a2 = Math.toRadians((base + step * 0.32f).toDouble())
        val a3 = Math.toRadians((base + step * 0.68f).toDouble())
        val a4 = Math.toRadians((base + step * 0.78f).toDouble())

        val p0 = Offset(center.x + (innerR * cos(a0)).toFloat(), center.y + (innerR * sin(a0)).toFloat())
        val p1 = Offset(center.x + (innerR * cos(a1)).toFloat(), center.y + (innerR * sin(a1)).toFloat())
        val p2 = Offset(center.x + (outerR * cos(a2)).toFloat(), center.y + (outerR * sin(a2)).toFloat())
        val p3 = Offset(center.x + (outerR * cos(a3)).toFloat(), center.y + (outerR * sin(a3)).toFloat())
        val p4 = Offset(center.x + (innerR * cos(a4)).toFloat(), center.y + (innerR * sin(a4)).toFloat())

        if (i == 0) path.moveTo(p0.x, p0.y) else path.lineTo(p0.x, p0.y)
        path.lineTo(p1.x, p1.y)
        path.lineTo(p2.x, p2.y)
        path.lineTo(p3.x, p3.y)
        path.lineTo(p4.x, p4.y)
    }
    path.close()
    drawPath(path, color = color, style = Stroke(width = strokeWidth))
    drawCircle(color = color.copy(alpha = (color.alpha * 0.7f)), radius = innerR * 0.66f, center = center, style = Stroke(width = strokeWidth * 0.7f))
    drawCircle(color = color, radius = innerR * 0.22f, center = center, style = Stroke(width = strokeWidth * 0.8f))
    // Spokes
    val spokeCount = 4
    for (s in 0 until spokeCount) {
        val rad = Math.toRadians((angleOffsetDeg + s * (360f / spokeCount)).toDouble())
        drawLine(
            color = color.copy(alpha = (color.alpha * 0.55f)),
            start = Offset(center.x + (innerR * 0.22f * cos(rad)).toFloat(), center.y + (innerR * 0.22f * sin(rad)).toFloat()),
            end = Offset(center.x + (innerR * 0.66f * cos(rad)).toFloat(), center.y + (innerR * 0.66f * sin(rad)).toFloat()),
            strokeWidth = strokeWidth * 0.75f
        )
    }
}

private fun DrawScope.drawMechanicalGearsAnimation(
    minDim: Float,
    center: Offset,
    rotationDeg: Float,
    pulse: Float,
    energyBoost: Float,
    accentA: Color,
    accentB: Color,
    accentC: Color
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accentC.copy(alpha = 0.20f), accentB.copy(alpha = 0.08f), Color.Transparent),
            center = center,
            radius = minDim * 0.54f * pulse
        ),
        radius = minDim * 0.54f * pulse,
        center = center
    )

    // Large main central gear
    drawCogWheel(
        center = center,
        outerR = minDim * 0.23f,
        innerR = minDim * 0.19f,
        teeth = 14,
        angleOffsetDeg = rotationDeg,
        color = accentA.copy(alpha = (0.58f * energyBoost).coerceAtMost(0.85f)),
        strokeWidth = 2.6f
    )
    // Upper-left meshing gear (counter-rotating)
    drawCogWheel(
        center = Offset(center.x - minDim * 0.24f, center.y - minDim * 0.20f),
        outerR = minDim * 0.135f,
        innerR = minDim * 0.108f,
        teeth = 10,
        angleOffsetDeg = -rotationDeg * 1.4f + 12f,
        color = accentB.copy(alpha = (0.55f * energyBoost).coerceAtMost(0.82f)),
        strokeWidth = 2.2f
    )
    // Lower-right meshing gear (counter-rotating)
    drawCogWheel(
        center = Offset(center.x + minDim * 0.23f, center.y + minDim * 0.21f),
        outerR = minDim * 0.15f,
        innerR = minDim * 0.12f,
        teeth = 11,
        angleOffsetDeg = -rotationDeg * 1.27f + 22f,
        color = accentC.copy(alpha = (0.55f * energyBoost).coerceAtMost(0.82f)),
        strokeWidth = 2.2f
    )
    // Small top-right pinion
    drawCogWheel(
        center = Offset(center.x + minDim * 0.21f, center.y - minDim * 0.22f),
        outerR = minDim * 0.09f,
        innerR = minDim * 0.07f,
        teeth = 8,
        angleOffsetDeg = rotationDeg * 1.75f,
        color = accentB.copy(alpha = 0.45f),
        strokeWidth = 1.9f
    )
}

private fun DrawScope.drawJetTurbineAnimation(
    minDim: Float,
    center: Offset,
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
            colors = listOf(accentC.copy(alpha = 0.26f), accentA.copy(alpha = 0.10f), Color.Transparent),
            center = center,
            radius = minDim * 0.52f * pulse
        ),
        radius = minDim * 0.52f * pulse,
        center = center
    )

    val casingR = minDim * 0.34f
    drawCircle(color = accentA.copy(alpha = 0.42f), radius = casingR, center = center, style = Stroke(width = 3f))
    drawCircle(
        color = accentB.copy(alpha = 0.35f),
        radius = casingR * 0.88f,
        center = center,
        style = Stroke(width = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), rotationDeg * 0.5f))
    )

    // 16 curved turbine fan blades
    val blades = 16
    val innerR = minDim * 0.075f
    val outerR = casingR * 0.85f
    for (i in 0 until blades) {
        val a0 = Math.toRadians((rotationDeg * 2.2 + i * (360.0 / blades)))
        val a1 = Math.toRadians((rotationDeg * 2.2 + i * (360.0 / blades) + 18.0))
        val pStart = Offset(center.x + (innerR * cos(a0)).toFloat(), center.y + (innerR * sin(a0)).toFloat())
        val pEnd = Offset(center.x + (outerR * cos(a1)).toFloat(), center.y + (outerR * sin(a1)).toFloat())
        drawLine(
            brush = Brush.linearGradient(listOf(accentC.copy(alpha = 0.72f), accentA.copy(alpha = 0.35f)), pStart, pEnd),
            start = pStart,
            end = pEnd,
            strokeWidth = 3.2f,
            cap = StrokeCap.Round
        )
    }

    // Expanding thrust ring
    val thrustR = minDim * (0.12f + 0.34f * waveProgress)
    drawCircle(
        color = accentC.copy(alpha = ((1f - waveProgress) * 0.50f * energyBoost).coerceIn(0f, 0.72f)),
        radius = thrustR,
        center = center,
        style = Stroke(width = 2.4f)
    )
    drawCircle(color = accentC.copy(alpha = 0.72f), radius = innerR, center = center)
    drawCircle(color = Color.White.copy(alpha = 0.65f), radius = innerR * 0.42f, center = center)
}

private fun DrawScope.drawPistonEngineAnimation(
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
            colors = listOf(accentA.copy(alpha = 0.22f), Color.Transparent),
            center = center,
            radius = minDim * 0.52f * pulse
        ),
        radius = minDim * 0.52f * pulse,
        center = center
    )

    // Central crankshaft
    val crankCenter = Offset(center.x, center.y + minDim * 0.14f)
    val crankR = minDim * 0.085f
    drawCircle(color = accentB.copy(alpha = 0.55f), radius = crankR * 1.45f, center = crankCenter, style = Stroke(width = 2.6f))
    val crankAngle = phase * 3.0f
    val crankPin = Offset(
        crankCenter.x + (crankR * cos(crankAngle)),
        crankCenter.y + (crankR * sin(crankAngle))
    )
    drawLine(accentC.copy(alpha = 0.8f), crankCenter, crankPin, strokeWidth = 4f, cap = StrokeCap.Round)
    drawCircle(accentC.copy(alpha = 0.85f), radius = 5.5f, center = crankPin)

    // V-Twin Cylinder Pistons (-35 deg and +35 deg)
    val bankAngles = listOf(-35.0, 35.0)
    bankAngles.forEachIndexed { idx, deg ->
        val rad = Math.toRadians(deg - 90.0) // upward V
        val dirX = cos(rad).toFloat()
        val dirY = sin(rad).toFloat()
        val perpX = -dirY
        val perpY = dirX

        val cylBaseDist = minDim * 0.15f
        val cylLen = minDim * 0.25f
        val cylHalfW = minDim * 0.068f

        val cylStart = Offset(crankCenter.x + dirX * cylBaseDist, crankCenter.y + dirY * cylBaseDist)
        val cylEnd = Offset(crankCenter.x + dirX * (cylBaseDist + cylLen), crankCenter.y + dirY * (cylBaseDist + cylLen))

        // Cylinder walls
        drawLine(
            color = accentB.copy(alpha = 0.45f),
            start = Offset(cylStart.x + perpX * cylHalfW, cylStart.y + perpY * cylHalfW),
            end = Offset(cylEnd.x + perpX * cylHalfW, cylEnd.y + perpY * cylHalfW),
            strokeWidth = 2.4f
        )
        drawLine(
            color = accentB.copy(alpha = 0.45f),
            start = Offset(cylStart.x - perpX * cylHalfW, cylStart.y - perpY * cylHalfW),
            end = Offset(cylEnd.x - perpX * cylHalfW, cylEnd.y - perpY * cylHalfW),
            strokeWidth = 2.4f
        )
        drawLine(
            color = accentA.copy(alpha = 0.65f),
            start = Offset(cylEnd.x - perpX * cylHalfW, cylEnd.y - perpY * cylHalfW),
            end = Offset(cylEnd.x + perpX * cylHalfW, cylEnd.y + perpY * cylHalfW),
            strokeWidth = 3.2f
        )

        val strokePos = (sin(crankAngle + idx * PI.toFloat()) + 1f) * 0.5f // 0..1
        val pistonDist = cylBaseDist + cylLen * (0.28f + 0.50f * strokePos)
        val pistonPos = Offset(crankCenter.x + dirX * pistonDist, crankCenter.y + dirY * pistonDist)

        // Connecting rod
        drawLine(
            color = accentB.copy(alpha = 0.72f),
            start = crankPin,
            end = pistonPos,
            strokeWidth = 3.4f,
            cap = StrokeCap.Round
        )
        // Piston head
        drawCircle(
            color = accentA.copy(alpha = 0.78f),
            radius = cylHalfW * 0.72f,
            center = pistonPos,
            style = Stroke(width = 3f)
        )
        drawCircle(
            color = accentC.copy(alpha = (0.35f + strokePos * 0.45f) * energyBoost.coerceAtMost(1.2f)),
            radius = cylHalfW * 0.42f,
            center = pistonPos
        )
        // Ignition spark flash near TDC
        if (strokePos > 0.88f) {
            drawCircle(
                color = accentC.copy(alpha = 0.75f),
                radius = cylHalfW * 0.55f,
                center = Offset(cylEnd.x - dirX * 10f, cylEnd.y - dirY * 10f)
            )
        }
    }

    // RPM Tachometer Arc above engine
    val rpmR = minDim * 0.40f
    drawArc(
        color = accentA.copy(alpha = 0.35f),
        startAngle = 205f,
        sweepAngle = 130f,
        useCenter = false,
        topLeft = Offset(center.x - rpmR, center.y - rpmR * 0.8f),
        size = Size(rpmR * 2f, rpmR * 2f),
        style = Stroke(width = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), rotationDeg * 0.4f))
    )
}

private fun DrawScope.drawSteampunkClockworkAnimation(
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
            colors = listOf(accentA.copy(alpha = 0.24f), accentB.copy(alpha = 0.08f), Color.Transparent),
            center = center,
            radius = minDim * 0.54f * pulse
        ),
        radius = minDim * 0.54f * pulse,
        center = center
    )

    val dialR = minDim * 0.36f
    drawCircle(color = accentA.copy(alpha = 0.48f), radius = dialR, center = center, style = Stroke(width = 2.6f))
    drawCircle(color = accentB.copy(alpha = 0.32f), radius = dialR * 0.86f, center = center, style = Stroke(width = 1.6f))

    // 12 Roman-style clock tick marks
    for (i in 0 until 12) {
        val rad = Math.toRadians((i * 30.0))
        val r0 = dialR * 0.88f
        val r1 = dialR * 0.98f
        drawLine(
            color = accentA.copy(alpha = 0.65f),
            start = Offset(center.x + (r0 * cos(rad)).toFloat(), center.y + (r0 * sin(rad)).toFloat()),
            end = Offset(center.x + (r1 * cos(rad)).toFloat(), center.y + (r1 * sin(rad)).toFloat()),
            strokeWidth = if (i % 3 == 0) 3.4f else 1.8f,
            cap = StrokeCap.Round
        )
    }

    // Internal escapement gears
    drawCogWheel(
        center = Offset(center.x - minDim * 0.11f, center.y + minDim * 0.08f),
        outerR = minDim * 0.12f,
        innerR = minDim * 0.095f,
        teeth = 12,
        angleOffsetDeg = -rotationDeg * 1.5f,
        color = accentB.copy(alpha = 0.48f),
        strokeWidth = 2f
    )
    drawCogWheel(
        center = Offset(center.x + minDim * 0.12f, center.y - minDim * 0.09f),
        outerR = minDim * 0.10f,
        innerR = minDim * 0.08f,
        teeth = 10,
        angleOffsetDeg = rotationDeg * 1.8f,
        color = accentC.copy(alpha = 0.42f),
        strokeWidth = 2f
    )

    // Sweeping clock hands
    val minuteRad = Math.toRadians((rotationDeg * 1.0 - 90.0))
    val secondRad = Math.toRadians((rotationDeg * 4.0 - 90.0))
    drawLine(
        color = accentA.copy(alpha = (0.78f * energyBoost).coerceAtMost(0.95f)),
        start = center,
        end = Offset(center.x + (dialR * 0.56f * cos(minuteRad)).toFloat(), center.y + (dialR * 0.56f * sin(minuteRad)).toFloat()),
        strokeWidth = 3.5f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = accentC.copy(alpha = 0.80f),
        start = center,
        end = Offset(center.x + (dialR * 0.78f * cos(secondRad)).toFloat(), center.y + (dialR * 0.78f * sin(secondRad)).toFloat()),
        strokeWidth = 2.0f,
        cap = StrokeCap.Round
    )
    // Pendulum swing bar below dial
    val pendAngle = sin(phase * 2f) * 0.25f + (PI / 2f).toFloat()
    val pendEnd = Offset(center.x + (minDim * 0.44f * cos(pendAngle)), center.y + (minDim * 0.44f * sin(pendAngle)))
    drawLine(accentB.copy(alpha = 0.40f), center, pendEnd, strokeWidth = 2f)
    drawCircle(accentA.copy(alpha = 0.65f), radius = 8f, center = pendEnd)
    drawCircle(accentA.copy(alpha = 0.85f), radius = 5f, center = center)
}

private fun DrawScope.drawTacticalRadarAnimation(
    minDim: Float,
    center: Offset,
    rotationDeg: Float,
    waveProgress: Float,
    energyBoost: Float,
    accentA: Color,
    accentB: Color,
    accentC: Color
) {
    val maxR = minDim * 0.42f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accentA.copy(alpha = 0.20f), accentB.copy(alpha = 0.08f), Color.Transparent),
            center = center,
            radius = maxR * 1.15f
        ),
        radius = maxR * 1.15f,
        center = center
    )

    // Range rings & crosshairs
    for (ring in 1..4) {
        drawCircle(
            color = accentA.copy(alpha = 0.28f),
            radius = maxR * (ring / 4f),
            center = center,
            style = Stroke(width = 1.6f)
        )
    }
    drawLine(accentA.copy(alpha = 0.22f), Offset(center.x - maxR, center.y), Offset(center.x + maxR, center.y), 1.4f)
    drawLine(accentA.copy(alpha = 0.22f), Offset(center.x, center.y - maxR), Offset(center.x, center.y + maxR), 1.4f)

    // Sweeping radar cone
    drawArc(
        brush = Brush.sweepGradient(
            colors = listOf(Color.Transparent, accentA.copy(alpha = (0.45f * energyBoost).coerceAtMost(0.68f)), Color.Transparent),
            center = center
        ),
        startAngle = rotationDeg - 55f,
        sweepAngle = 55f,
        useCenter = true,
        topLeft = Offset(center.x - maxR, center.y - maxR),
        size = Size(maxR * 2f, maxR * 2f)
    )
    val beamRad = Math.toRadians(rotationDeg.toDouble())
    drawLine(
        color = accentC.copy(alpha = 0.85f),
        start = center,
        end = Offset(center.x + (maxR * cos(beamRad)).toFloat(), center.y + (maxR * sin(beamRad)).toFloat()),
        strokeWidth = 2.6f,
        cap = StrokeCap.Round
    )

    // Ping wave
    drawCircle(
        color = accentC.copy(alpha = ((1f - waveProgress) * 0.45f).coerceIn(0f, 0.55f)),
        radius = maxR * waveProgress,
        center = center,
        style = Stroke(width = 2f)
    )

    // Target blips
    val blips = listOf(0.32f to 40f, 0.68f to 135f, 0.52f to 230f, 0.80f to 310f)
    blips.forEach { (distFrac, deg) ->
        val diff = ((rotationDeg - deg + 360f) % 360f)
        val fade = (1f - (diff / 220f)).coerceIn(0.15f, 1.0f)
        val rad = Math.toRadians(deg.toDouble())
        val pos = Offset(center.x + (maxR * distFrac * cos(rad)).toFloat(), center.y + (maxR * distFrac * sin(rad)).toFloat())
        drawCircle(accentC.copy(alpha = fade * 0.9f), radius = 4.5f + fade * 2.5f, center = pos)
        drawCircle(accentA.copy(alpha = fade * 0.45f), radius = 11f * fade, center = pos, style = Stroke(width = 1.4f))
    }
}

private fun DrawScope.drawHudTelemetryAnimation(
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
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accentA.copy(alpha = 0.22f), Color.Transparent),
            center = center,
            radius = minDim * 0.50f * pulse
        ),
        radius = minDim * 0.50f * pulse,
        center = center
    )

    // Multi-layered segmented HUD arcs
    val radii = listOf(0.36f, 0.29f, 0.21f, 0.13f)
    radii.forEachIndexed { idx, rFrac ->
        val r = minDim * rFrac
        val dir = if (idx % 2 == 0) 1f else -1.35f
        val start = rotationDeg * dir + idx * 42f
        val color = when (idx % 3) {
            0 -> accentA
            1 -> accentB
            else -> accentC
        }
        drawArc(
            color = color.copy(alpha = (0.58f * energyBoost).coerceAtMost(0.82f)),
            startAngle = start,
            sweepAngle = 110f + idx * 25f,
            useCenter = false,
            topLeft = Offset(center.x - r, center.y - r),
            size = Size(r * 2f, r * 2f),
            style = Stroke(width = if (idx == 1) 4f else 2.2f, cap = StrokeCap.Round)
        )
        drawArc(
            color = color.copy(alpha = 0.30f),
            startAngle = start + 180f,
            sweepAngle = 75f,
            useCenter = false,
            topLeft = Offset(center.x - r, center.y - r),
            size = Size(r * 2f, r * 2f),
            style = Stroke(width = 2f)
        )
    }

    // Scanning horizontal laser line
    val scanY = center.y + sin(phase * 1.4f) * (minDim * 0.35f)
    drawLine(
        brush = Brush.horizontalGradient(listOf(Color.Transparent, accentC.copy(alpha = 0.65f), Color.Transparent)),
        start = Offset(w * 0.12f, scanY),
        end = Offset(w * 0.88f, scanY),
        strokeWidth = 2.2f
    )

    // Corner targeting brackets
    val boxHalf = minDim * 0.38f
    val len = minDim * 0.06f
    val corners = listOf(
        Offset(center.x - boxHalf, center.y - boxHalf) to (1f to 1f),
        Offset(center.x + boxHalf, center.y - boxHalf) to (-1f to 1f),
        Offset(center.x - boxHalf, center.y + boxHalf) to (1f to -1f),
        Offset(center.x + boxHalf, center.y + boxHalf) to (-1f to -1f)
    )
    corners.forEach { (pt, dirs) ->
        drawLine(accentC.copy(alpha = 0.60f), pt, Offset(pt.x + len * dirs.first, pt.y), strokeWidth = 2.4f)
        drawLine(accentC.copy(alpha = 0.60f), pt, Offset(pt.x, pt.y + len * dirs.second), strokeWidth = 2.4f)
    }
    drawCircle(accentC.copy(alpha = 0.55f), radius = minDim * 0.045f * (0.9f + 0.2f * waveProgress), center = center)
}

private fun DrawScope.drawGyroGimbalAnimation(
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
            colors = listOf(accentB.copy(alpha = 0.24f), accentA.copy(alpha = 0.10f), Color.Transparent),
            center = center,
            radius = minDim * 0.52f * pulse
        ),
        radius = minDim * 0.52f * pulse,
        center = center
    )

    // 4 3D-projected gimbal ellipses oscillating across different tilt axes
    val ringConfigs = listOf(
        Triple(0.36f, 0f, accentA),
        Triple(0.32f, 45f, accentB),
        Triple(0.28f, -45f, accentC),
        Triple(0.22f, 90f, accentA)
    )
    ringConfigs.forEachIndexed { idx, (rFrac, baseTilt, col) ->
        val r = minDim * rFrac
        val squash = (0.30f + 0.68f * abs(cos(phase + idx * 0.7f))).coerceIn(0.22f, 0.98f)
        val tiltRad = Math.toRadians((baseTilt + rotationDeg * (if (idx % 2 == 0) 0.4 else -0.5)).toDouble())
        val path = Path()
        val steps = 48
        for (s in 0..steps) {
            val theta = (s / steps.toFloat()) * 2f * PI.toFloat()
            val ex = r * cos(theta)
            val ey = r * squash * sin(theta)
            val rx = (ex * cos(tiltRad) - ey * sin(tiltRad)).toFloat() + center.x
            val ry = (ex * sin(tiltRad) + ey * cos(tiltRad)).toFloat() + center.y
            if (s == 0) path.moveTo(rx, ry) else path.lineTo(rx, ry)
        }
        path.close()
        drawPath(path, color = col.copy(alpha = (0.55f * energyBoost).coerceAtMost(0.82f)), style = Stroke(width = 2.4f))

        // Orbiting gyroscope bead
        val beadTheta = phase * (2f + idx * 0.4f)
        val bx = r * cos(beadTheta)
        val by = r * squash * sin(beadTheta)
        val bPos = Offset(
            (bx * cos(tiltRad) - by * sin(tiltRad)).toFloat() + center.x,
            (bx * sin(tiltRad) + by * cos(tiltRad)).toFloat() + center.y
        )
        drawCircle(col.copy(alpha = 0.88f), radius = 5f, center = bPos)
    }
    drawCircle(accentC.copy(alpha = 0.75f), radius = minDim * 0.055f * pulse, center = center)
}

private fun DrawScope.drawCyberHorizonGridAnimation(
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
    val horizonY = h * 0.46f
    // Glowing synthwave sun above horizon
    val sunCenter = Offset(center.x, horizonY - minDim * 0.08f)
    val sunR = minDim * 0.24f * pulse
    drawCircle(
        brush = Brush.verticalGradient(
            colors = listOf(accentC.copy(alpha = 0.55f), accentA.copy(alpha = 0.38f), Color.Transparent),
            startY = sunCenter.y - sunR,
            endY = horizonY
        ),
        radius = sunR,
        center = sunCenter
    )
    // Horizon line
    drawLine(
        color = accentB.copy(alpha = (0.72f * energyBoost).coerceAtMost(0.95f)),
        start = Offset(0f, horizonY),
        end = Offset(w, horizonY),
        strokeWidth = 2.8f
    )

    // Perspective vertical lines from horizon vanishing point
    val rayCount = 12
    for (i in -rayCount..rayCount) {
        val bottomX = center.x + i * (w * 0.14f)
        drawLine(
            color = accentB.copy(alpha = 0.30f),
            start = Offset(center.x + i * 10f, horizonY),
            end = Offset(bottomX, h),
            strokeWidth = 1.6f
        )
    }
    // Scrolling perspective horizontal lines
    val rowCount = 10
    for (r in 0 until rowCount) {
        val t = ((r / rowCount.toFloat()) + waveProgress) % 1.0f
        val y = horizonY + (h - horizonY) * (t * t)
        drawLine(
            color = accentA.copy(alpha = (0.18f + 0.45f * t) * energyBoost.coerceAtMost(1.2f)),
            start = Offset(0f, y),
            end = Offset(w, y),
            strokeWidth = 1.4f + t * 1.4f
        )
    }
}

private fun DrawScope.drawMicrochipDieAnimation(
    minDim: Float,
    center: Offset,
    waveProgress: Float,
    pulse: Float,
    energyBoost: Float,
    accentA: Color,
    accentB: Color,
    accentC: Color
) {
    val dieHalf = minDim * 0.17f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accentA.copy(alpha = 0.25f), Color.Transparent),
            center = center,
            radius = minDim * 0.50f * pulse
        ),
        radius = minDim * 0.50f * pulse,
        center = center
    )

    // Outer & inner processor die squares
    drawRoundRect(
        color = accentB.copy(alpha = 0.65f),
        topLeft = Offset(center.x - dieHalf, center.y - dieHalf),
        size = Size(dieHalf * 2f, dieHalf * 2f),
        cornerRadius = CornerRadius(14f, 14f),
        style = Stroke(width = 3f)
    )
    val coreHalf = dieHalf * 0.56f
    drawRoundRect(
        color = accentC.copy(alpha = (0.55f * energyBoost).coerceAtMost(0.85f)),
        topLeft = Offset(center.x - coreHalf, center.y - coreHalf),
        size = Size(coreHalf * 2f, coreHalf * 2f),
        cornerRadius = CornerRadius(8f, 8f),
        style = Stroke(width = 2.4f)
    )

    // Bus traces radiating on all 4 sides with moving clock pulses
    val pinsPerSide = 5
    val traceLen = minDim * 0.23f
    for (side in 0 until 4) {
        for (p in 0 until pinsPerSide) {
            val offset = ((p - (pinsPerSide - 1) / 2f) / pinsPerSide) * dieHalf * 1.6f
            val (start, end) = when (side) {
                0 -> Offset(center.x + offset, center.y - dieHalf) to Offset(center.x + offset, center.y - dieHalf - traceLen)
                1 -> Offset(center.x + offset, center.y + dieHalf) to Offset(center.x + offset, center.y + dieHalf + traceLen)
                2 -> Offset(center.x - dieHalf, center.y + offset) to Offset(center.x - dieHalf - traceLen, center.y + offset)
                else -> Offset(center.x + dieHalf, center.y + offset) to Offset(center.x + dieHalf + traceLen, center.y + offset)
            }
            drawLine(accentA.copy(alpha = 0.30f), start, end, strokeWidth = 2f)
            val t = (waveProgress + (p * 0.19f + side * 0.11f)) % 1f
            val px = start.x + (end.x - start.x) * t
            val py = start.y + (end.y - start.y) * t
            drawCircle(accentC.copy(alpha = (1f - t * 0.4f) * 0.85f), radius = 4f, center = Offset(px, py))
        }
    }
    drawCircle(accentA.copy(alpha = 0.65f), radius = coreHalf * 0.4f * pulse, center = center)
}

private fun DrawScope.drawOscilloscopeAnimation(
    w: Float,
    h: Float,
    minDim: Float,
    center: Offset,
    phase: Float,
    energyBoost: Float,
    isActivePulse: Boolean,
    accentA: Color,
    accentB: Color,
    accentC: Color
) {
    // CRT Measurement Graticule
    val step = minDim * 0.09f
    var x = center.x % step
    while (x < w) {
        drawLine(accentA.copy(alpha = 0.09f), Offset(x, 0f), Offset(x, h), 1f)
        x += step
    }
    var y = center.y % step
    while (y < h) {
        drawLine(accentA.copy(alpha = 0.09f), Offset(0f, y), Offset(w, y), 1f)
        y += step
    }

    // Center Lissajous harmonic figure
    val lissajous = Path()
    val rx = minDim * 0.33f
    val ry = minDim * 0.24f * (if (isActivePulse) 1.15f else 1f)
    val pts = 120
    for (i in 0..pts) {
        val t = (i / pts.toFloat()) * 2f * PI.toFloat()
        val px = center.x + rx * sin(3f * t + phase)
        val py = center.y + ry * sin(2f * t + phase * 0.5f)
        if (i == 0) lissajous.moveTo(px, py) else lissajous.lineTo(px, py)
    }
    drawPath(
        path = lissajous,
        color = accentA.copy(alpha = (0.65f * energyBoost).coerceAtMost(0.90f)),
        style = Stroke(width = 2.8f, cap = StrokeCap.Round)
    )

    // Secondary phase-shifted trace
    val trace = Path()
    for (i in 0..60) {
        val frac = i / 60f
        val tx = w * frac
        val ty = center.y + sin(frac * 4f * PI.toFloat() + phase * 2.5f) * minDim * 0.08f
        if (i == 0) trace.moveTo(tx, ty) else trace.lineTo(tx, ty)
    }
    drawPath(trace, color = accentB.copy(alpha = 0.45f), style = Stroke(width = 2f))
    drawCircle(accentC.copy(alpha = 0.75f), radius = 6f, center = Offset(center.x + rx * sin(phase), center.y + ry * sin(phase * 0.5f)))
}

private fun DrawScope.drawTeslaCoilAnimation(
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
            colors = listOf(accentC.copy(alpha = 0.28f), accentB.copy(alpha = 0.14f), Color.Transparent),
            center = center,
            radius = minDim * 0.54f * pulse
        ),
        radius = minDim * 0.54f * pulse,
        center = center
    )

    val electrodeR = minDim * 0.36f
    val arcCount = 6
    for (a in 0 until arcCount) {
        val baseAngle = Math.toRadians((rotationDeg * 0.6 + a * (360.0 / arcCount)))
        val endPt = Offset(
            center.x + (electrodeR * cos(baseAngle)).toFloat(),
            center.y + (electrodeR * sin(baseAngle)).toFloat()
        )
        val path = Path().apply { moveTo(center.x, center.y) }
        val segments = 6
        val perpX = -sin(baseAngle).toFloat()
        val perpY = cos(baseAngle).toFloat()
        for (s in 1 until segments) {
            val frac = s / segments.toFloat()
            val jitter = sin(phase * 14f + a * 3.1f + s * 2.7f) * (minDim * 0.042f)
            val px = center.x + (endPt.x - center.x) * frac + perpX * jitter
            val py = center.y + (endPt.y - center.y) * frac + perpY * jitter
            path.lineTo(px, py)
        }
        path.lineTo(endPt.x, endPt.y)
        drawPath(path, color = accentA.copy(alpha = (0.72f * energyBoost).coerceAtMost(0.95f)), style = Stroke(width = 2.4f, cap = StrokeCap.Round))
        drawCircle(accentC.copy(alpha = 0.85f), radius = 4.5f, center = endPt)
    }
    // Emitter torus
    drawCircle(accentB.copy(alpha = 0.72f), radius = minDim * 0.09f * pulse, center = center, style = Stroke(width = 3.2f))
    drawCircle(accentC.copy(alpha = 0.60f), radius = minDim * 0.045f, center = center)
}

private fun DrawScope.drawFusionReactorAnimation(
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
            colors = listOf(accentC.copy(alpha = 0.25f), accentA.copy(alpha = 0.14f), Color.Transparent),
            center = center,
            radius = minDim * 0.56f * pulse
        ),
        radius = minDim * 0.56f * pulse,
        center = center
    )

    // Tokamak magnetic D-coils arranged radially
    val coils = 12
    val torusR = minDim * 0.27f
    for (i in 0 until coils) {
        val rad = Math.toRadians((rotationDeg * 0.35 + i * (360.0 / coils)))
        val cPos = Offset(center.x + (torusR * cos(rad)).toFloat(), center.y + (torusR * sin(rad)).toFloat())
        drawCircle(
            color = accentB.copy(alpha = 0.42f),
            radius = minDim * 0.095f,
            center = cPos,
            style = Stroke(width = 2f)
        )
    }
    // Plasma containment ring
    drawCircle(
        color = accentA.copy(alpha = (0.68f * energyBoost).coerceAtMost(0.92f)),
        radius = torusR,
        center = center,
        style = Stroke(width = 5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(34f, 12f), -phase * 55f))
    )
    drawCircle(
        color = accentC.copy(alpha = ((1f - waveProgress) * 0.50f).coerceIn(0f, 0.7f)),
        radius = minDim * (0.08f + 0.24f * waveProgress),
        center = center,
        style = Stroke(width = 2.6f)
    )
    drawCircle(accentC.copy(alpha = 0.60f), radius = minDim * 0.065f * pulse, center = center)
}

private fun DrawScope.drawLaserLatticeAnimation(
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
    val nodeCount = 6
    val r = minDim * 0.34f
    val nodes = (0 until nodeCount).map { i ->
        val rad = Math.toRadians((rotationDeg * 0.4 + i * (360.0 / nodeCount)))
        Offset(center.x + (r * cos(rad)).toFloat(), center.y + (r * sin(rad)).toFloat())
    }
    for (i in nodes.indices) {
        for (j in i + 1 until nodes.size) {
            val col = when ((i + j) % 3) {
                0 -> accentA
                1 -> accentB
                else -> accentC
            }
            drawLine(
                color = col.copy(alpha = (0.34f * energyBoost).coerceAtMost(0.60f)),
                start = nodes[i],
                end = nodes[j],
                strokeWidth = 1.8f
            )
        }
    }
    // Sweeping diagonal laser beams
    val beamY = center.y + sin(phase * 1.3f) * (h * 0.28f)
    drawLine(accentA.copy(alpha = 0.55f), Offset(0f, beamY), Offset(w, h - beamY), strokeWidth = 2f)
    drawLine(accentB.copy(alpha = 0.55f), Offset(w, beamY), Offset(0f, h - beamY), strokeWidth = 2f)

    nodes.forEach { pt ->
        drawCircle(accentC.copy(alpha = 0.85f), radius = 5f, center = pt)
    }
    drawCircle(accentA.copy(alpha = 0.50f), radius = minDim * 0.08f * pulse, center = center)
}

private fun DrawScope.drawCrystalPrismAnimation(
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
            colors = listOf(accentA.copy(alpha = 0.24f), accentC.copy(alpha = 0.12f), Color.Transparent),
            center = center,
            radius = minDim * 0.52f * pulse
        ),
        radius = minDim * 0.52f * pulse,
        center = center
    )

    val topPt = Offset(center.x, center.y - minDim * 0.28f)
    val botPt = Offset(center.x, center.y + minDim * 0.28f)
    val rx = minDim * 0.22f
    val ry = minDim * 0.085f
    val ringPts = (0 until 4).map { idx ->
        val rad = Math.toRadians((rotationDeg * 0.9 + idx * 90.0))
        Offset(center.x + (rx * cos(rad)).toFloat(), center.y + (ry * sin(rad)).toFloat())
    }
    val beltPath = Path()
    ringPts.forEachIndexed { i, pt ->
        if (i == 0) beltPath.moveTo(pt.x, pt.y) else beltPath.lineTo(pt.x, pt.y)
        drawLine(accentA.copy(alpha = (0.62f * energyBoost).coerceAtMost(0.88f)), topPt, pt, strokeWidth = 2.4f)
        drawLine(accentB.copy(alpha = (0.62f * energyBoost).coerceAtMost(0.88f)), botPt, pt, strokeWidth = 2.4f)
    }
    beltPath.close()
    drawPath(beltPath, color = accentC.copy(alpha = 0.65f), style = Stroke(width = 2.4f))

    // Spectral refraction rays
    for (k in 0..2) {
        val angle = (phase * 0.5f + k * 0.4f)
        drawLine(
            color = (if (k == 0) accentA else if (k == 1) accentB else accentC).copy(alpha = 0.35f),
            start = center,
            end = Offset(center.x + minDim * 0.45f * cos(angle), center.y + minDim * 0.45f * sin(angle)),
            strokeWidth = 2.2f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawGravitySingularityAnimation(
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
    // Outer lensing halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.Transparent, accentA.copy(alpha = 0.34f), accentB.copy(alpha = 0.14f), Color.Transparent),
            center = center,
            radius = minDim * 0.48f * pulse
        ),
        radius = minDim * 0.48f * pulse,
        center = center
    )

    // Accretion spiral particles
    val count = 28
    for (i in 0 until count) {
        val spiralFrac = ((waveProgress + i / count.toFloat()) % 1.0f)
        val r = minDim * (0.42f * (1f - spiralFrac) + 0.10f)
        val angle = rotationDeg * 0.03f + i * 0.9f + spiralFrac * 5.2f
        val pos = Offset(center.x + r * cos(angle), center.y + r * sin(angle) * 0.72f)
        val col = if (i % 3 == 0) accentC else if (i % 2 == 0) accentA else accentB
        drawCircle(
            color = col.copy(alpha = ((1f - spiralFrac * 0.3f) * 0.75f * energyBoost).coerceAtMost(0.95f)),
            radius = 2.5f + (1f - spiralFrac) * 3.5f,
            center = pos
        )
    }
    // Event horizon ring & dark singularity center
    val holeR = minDim * 0.115f
    drawCircle(color = Color.Black.copy(alpha = 0.92f), radius = holeR, center = center)
    drawCircle(color = accentC.copy(alpha = 0.85f), radius = holeR, center = center, style = Stroke(width = 3f))
}

private fun DrawScope.drawSolarOrreryAnimation(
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
            colors = listOf(accentA.copy(alpha = 0.34f), Color.Transparent),
            center = center,
            radius = minDim * 0.25f * pulse
        ),
        radius = minDim * 0.25f * pulse,
        center = center
    )
    drawCircle(accentA.copy(alpha = 0.82f), radius = minDim * 0.068f * pulse, center = center)

    val orbits = listOf(
        Triple(0.14f, 2.2f, accentC),
        Triple(0.22f, -1.5f, accentB),
        Triple(0.31f, 1.0f, accentA),
        Triple(0.40f, -0.7f, accentB)
    )
    orbits.forEachIndexed { idx, (rFrac, speedFactor, col) ->
        val r = minDim * rFrac
        drawCircle(
            color = col.copy(alpha = 0.30f),
            radius = r,
            center = center,
            style = Stroke(width = 1.6f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), rotationDeg * 0.3f))
        )
        val angle = phase * speedFactor + idx * 1.4f
        val pPos = Offset(center.x + r * cos(angle), center.y + r * sin(angle))
        drawCircle(col.copy(alpha = (0.85f * energyBoost).coerceAtMost(1f)), radius = 5.5f + idx * 1.3f, center = pPos)
        // Mini moon on 3rd orbit
        if (idx == 2) {
            val moonPos = Offset(pPos.x + minDim * 0.045f * cos(phase * 5f), pPos.y + minDim * 0.045f * sin(phase * 5f))
            drawCircle(accentC.copy(alpha = 0.8f), radius = 3f, center = moonPos)
        }
    }
}

private fun DrawScope.drawFireEmberAnimation(
    w: Float,
    h: Float,
    minDim: Float,
    center: Offset,
    phase: Float,
    pulse: Float,
    energyBoost: Float,
    accentA: Color,
    accentB: Color,
    accentC: Color
) {
    // Furnace base glow
    val furnaceCenter = Offset(center.x, h * 0.64f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accentC.copy(alpha = 0.28f), accentB.copy(alpha = 0.16f), Color.Transparent),
            center = furnaceCenter,
            radius = minDim * 0.62f * pulse
        ),
        radius = minDim * 0.62f * pulse,
        center = furnaceCenter
    )
    // Rising glowing sparks
    val emberCount = 30
    for (i in 0 until emberCount) {
        val progress = ((phase / (2f * PI.toFloat())) * (1f + (i % 3) * 0.4f) + i * 0.13f) % 1.0f
        val py = h * (1.0f - progress)
        val px = w * ((0.08f + ((i * 0.17f) % 0.84f)) + 0.05f * sin(phase * 2.5f + i))
        val alpha = ((1f - progress) * 0.82f * energyBoost).coerceIn(0f, 0.92f)
        val col = when (i % 3) {
            0 -> accentC
            1 -> accentB
            else -> accentA
        }
        drawCircle(
            color = col.copy(alpha = alpha),
            radius = (2.5f + (i % 4) * 1.4f) * (1f - progress * 0.4f),
            center = Offset(px.coerceIn(0f, w), py)
        )
    }
    // Heat shimmer wave rings
    drawCircle(
        color = accentB.copy(alpha = 0.28f),
        radius = minDim * 0.26f * pulse,
        center = center,
        style = Stroke(width = 2.2f)
    )
}
