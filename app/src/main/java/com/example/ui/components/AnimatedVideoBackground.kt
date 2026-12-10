package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.view.Surface
import android.view.TextureView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.CustomChatAnimation
import com.example.util.ImageUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

data class BuiltInAnimationPreset(
    val id: String,
    val title: String,
    val shortLabel: String
)

val BUILT_IN_CHAT_ANIMATIONS = AGGRESSIVE_CHAT_ANIMATIONS + listOf(
    BuiltInAnimationPreset("animated_tech", "Tech Neural Core", "Tech"),
    BuiltInAnimationPreset("animated_quantum", "Quantum Circuit", "Quantum"),
    BuiltInAnimationPreset("animated_mech_gears", "Mechanical Gears", "Gears"),
    BuiltInAnimationPreset("animated_turbine", "Jet Turbine Core", "Turbine"),
    BuiltInAnimationPreset("animated_piston_engine", "V-Engine Pistons", "Pistons"),
    BuiltInAnimationPreset("animated_clockwork", "Steampunk Clockwork", "Clockwork"),
    BuiltInAnimationPreset("animated_radar", "Tactical Radar Sonar", "Radar"),
    BuiltInAnimationPreset("animated_hud_core", "Iron HUD Telemetry", "HUD"),
    BuiltInAnimationPreset("animated_gyroscope", "3D Gyro Gimbal", "Gyro"),
    BuiltInAnimationPreset("animated_microchip", "Silicon CPU Die", "CPU"),
    BuiltInAnimationPreset("animated_oscilloscope", "Analog Oscilloscope", "Scope"),
    BuiltInAnimationPreset("animated_tesla_coil", "Tesla Arc Plasma", "Tesla"),
    BuiltInAnimationPreset("animated_reactor", "Fusion Tokamak", "Reactor"),
    BuiltInAnimationPreset("animated_laser_matrix", "Laser Lattice", "Laser"),
    BuiltInAnimationPreset("animated_cyber_grid", "Neon Cyber Grid", "Grid"),
    BuiltInAnimationPreset("animated_equalizer", "AI Waveform", "Wave"),
    BuiltInAnimationPreset("animated_helix", "Neural Helix", "Helix"),
    BuiltInAnimationPreset("animated_vortex", "Cyber Vortex", "Vortex"),
    BuiltInAnimationPreset("animated_matrix", "Cyber Matrix", "Matrix"),
    BuiltInAnimationPreset("animated_dna_prism", "Crystal Prism Vault", "Prism"),
    BuiltInAnimationPreset("animated_gravity_well", "Black Hole Singularity", "Hole"),
    BuiltInAnimationPreset("animated_solar_orrery", "Celestial Orrery", "Orrery"),
    BuiltInAnimationPreset("animated_fire_ember", "Solar Ember Forge", "Ember"),
    BuiltInAnimationPreset("animated_rgb_esport", "RGB Esports Arena", "RGB"),
    BuiltInAnimationPreset("animated_fps_crosshair", "FPS Sniper Scope", "ScopeX"),
    BuiltInAnimationPreset("animated_arcade_retro", "Retro Arcade Warp", "Arcade"),
    BuiltInAnimationPreset("animated_battle_zone", "Battle Royale Zone", "Zone"),
    BuiltInAnimationPreset("animated_cyber_katana", "Cyber Ninja Slash", "Slash"),
    BuiltInAnimationPreset("animated_nitro_racing", "Nitro Speed Drift", "Nitro"),
    BuiltInAnimationPreset("animated_dragon_aura", "Dragon Boss Aura", "Dragon"),
    BuiltInAnimationPreset("animated_neon_equalizer_ring", "Bass DJ Beat Ring", "DJ"),
    BuiltInAnimationPreset("animated_portal_warp", "Multiverse Portal", "Portal"),
    BuiltInAnimationPreset("animated_lightning_storm", "Thunder Storm", "Storm"),
    BuiltInAnimationPreset("animated_aurora", "Aurora Wave", "Aurora"),
    BuiltInAnimationPreset("animated_cosmic", "Cosmic Stars", "Cosmic"),
    BuiltInAnimationPreset("animated_gold", "Royal Gold", "Gold")
)

val ALL_CHAT_ANIMATION_TYPES: Set<String> = BUILT_IN_CHAT_ANIMATIONS.map { it.id }.toSet()

fun parseHexColorOrDefault(hex: String, fallback: Color): Color {
    return try {
        val cleaned = hex.trim()
        if (!cleaned.startsWith("#")) return fallback
        Color(android.graphics.Color.parseColor(cleaned))
    } catch (_: Exception) {
        fallback
    }
}

@Composable
fun ChatBackgroundLayer(
    bgType: String,
    imageBase64: String,
    localImagePath: String,
    localVideoPath: String,
    videoUrl: String,
    customAnimations: List<CustomChatAnimation> = emptyList(),
    isActivePulse: Boolean = false,
    modifier: Modifier = Modifier
) {
    val customMatch = remember(bgType, customAnimations) {
        customAnimations.firstOrNull { it.id == bgType }
    }
    val effectiveType = when {
        bgType == "none" -> "none"
        bgType == "video" -> "video"
        customMatch != null -> "custom"
        bgType in ALL_CHAT_ANIMATION_TYPES -> bgType
        bgType == "image" -> "image"
        localImagePath.isNotBlank() || imageBase64.isNotBlank() -> "image"
        else -> "none"
    }
    if (effectiveType == "none") return

    Box(modifier = modifier.fillMaxSize()) {
        when (effectiveType) {
            "video" -> {
                val hasLocalVideo = remember(localVideoPath) {
                    localVideoPath.isNotBlank() && File(localVideoPath).let { it.exists() && it.length() > 0L }
                }
                val cleanUrl = videoUrl.trim()
                val source = when {
                    hasLocalVideo -> localVideoPath
                    cleanUrl.startsWith("http://", ignoreCase = true) ||
                        cleanUrl.startsWith("https://", ignoreCase = true) ||
                        cleanUrl.startsWith("content://", ignoreCase = true) -> cleanUrl
                    else -> null
                }
                var videoFailed by remember(source) { mutableStateOf(false) }

                if (source != null && !videoFailed) {
                    LoopingMutedVideoSurface(
                        source = source,
                        onPlaybackFailed = { videoFailed = true },
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.62f))
                    )
                } else {
                    AnimatedMotionBackground(
                        preset = "animated_tech",
                        isActivePulse = isActivePulse,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            "custom" -> {
                val c = customMatch!!
                AnimatedMotionBackground(
                    preset = c.baseStyle.takeIf { it in ALL_CHAT_ANIMATION_TYPES } ?: "animated_quantum",
                    customPrimary = parseHexColorOrDefault(c.primaryHex, Color(0xFF38BDF8)),
                    customSecondary = parseHexColorOrDefault(c.secondaryHex, Color(0xFF6366F1)),
                    speedMultiplier = c.speedMultiplier,
                    isActivePulse = isActivePulse,
                    modifier = Modifier.fillMaxSize()
                )
            }

            in ALL_CHAT_ANIMATION_TYPES -> {
                AnimatedMotionBackground(
                    preset = effectiveType,
                    isActivePulse = isActivePulse,
                    modifier = Modifier.fillMaxSize()
                )
            }

            "image" -> {
                val localBmp by produceState<Bitmap?>(initialValue = null, localImagePath) {
                    value = if (localImagePath.isNotBlank()) {
                        withContext(Dispatchers.IO) {
                            try {
                                val f = File(localImagePath)
                                if (f.exists() && f.length() > 0L) BitmapFactory.decodeFile(f.absolutePath) else null
                            } catch (_: Exception) {
                                null
                            }
                        }
                    } else null
                }
                val remoteBmp = remember(imageBase64) {
                    if (imageBase64.isNotBlank()) ImageUtils.decodeBase64ToBitmap(imageBase64) else null
                }
                val bmp = localBmp ?: remoteBmp
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Chat Background Wallpaper",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.72f))
                    )
                }
            }
        }
    }
}

@Composable
private fun LoopingMutedVideoSurface(
    source: String,
    onPlaybackFailed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val playerHolder = remember { arrayOfNulls<MediaPlayer>(1) }

    DisposableEffect(source) {
        onDispose {
            try {
                playerHolder[0]?.reset()
                playerHolder[0]?.release()
            } catch (_: Exception) {
            } finally {
                playerHolder[0] = null
            }
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            TextureView(ctx).apply {
                isOpaque = false
                surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                    private var mVideoWidth = 0
                    private var mVideoHeight = 0

                    private fun updateCenterCropMatrix(viewW: Int, viewH: Int) {
                        if (viewW <= 0 || viewH <= 0 || mVideoWidth <= 0 || mVideoHeight <= 0) return
                        val sx = viewW.toFloat() / mVideoWidth.toFloat()
                        val sy = viewH.toFloat() / mVideoHeight.toFloat()
                        val maxScale = maxOf(sx, sy)
                        val scaleX = maxScale / sx
                        val scaleY = maxScale / sy
                        val matrix = Matrix()
                        matrix.setScale(scaleX, scaleY, viewW / 2f, viewH / 2f)
                        setTransform(matrix)
                    }

                    override fun onSurfaceTextureAvailable(surfaceTexture: SurfaceTexture, width: Int, height: Int) {
                        val textureView = this@apply
                        try {
                            playerHolder[0]?.release()
                            val surface = Surface(surfaceTexture)
                            val mp = MediaPlayer().apply {
                                setSurface(surface)
                                setDataSource(source)
                                isLooping = true
                                setVolume(0f, 0f)
                                setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING)
                                setOnVideoSizeChangedListener { _, vw, vh ->
                                    mVideoWidth = vw
                                    mVideoHeight = vh
                                    updateCenterCropMatrix(textureView.width, textureView.height)
                                }
                                setOnPreparedListener { player ->
                                    try {
                                        player.start()
                                    } catch (_: Exception) {
                                        onPlaybackFailed()
                                    }
                                }
                                setOnErrorListener { _, _, _ ->
                                    onPlaybackFailed()
                                    true
                                }
                                prepareAsync()
                            }
                            playerHolder[0] = mp
                        } catch (_: Exception) {
                            onPlaybackFailed()
                        }
                    }

                    override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {
                        updateCenterCropMatrix(width, height)
                    }

                    override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
                        try {
                            playerHolder[0]?.reset()
                            playerHolder[0]?.release()
                        } catch (_: Exception) {
                        } finally {
                            playerHolder[0] = null
                        }
                        return true
                    }

                    override fun onSurfaceTextureUpdated(surface: SurfaceTexture) = Unit
                }
            }
        },
        onRelease = {
            try {
                playerHolder[0]?.reset()
                playerHolder[0]?.release()
            } catch (_: Exception) {
            } finally {
                playerHolder[0] = null
            }
        }
    )
}

@Composable
private fun AnimatedMotionBackground(
    preset: String,
    customPrimary: Color? = null,
    customSecondary: Color? = null,
    speedMultiplier: Float = 1.0f,
    isActivePulse: Boolean,
    modifier: Modifier = Modifier
) {
    val baseSpeed = if (preset in AGGRESSIVE_ANIMATION_IDS) maxOf(speedMultiplier, 1.58f) else speedMultiplier
    val speed = baseSpeed.coerceIn(0.5f, 1.9f)
    val transition = rememberInfiniteTransition(label = "chat_bg_anim")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = (10000 / speed).toInt().coerceAtLeast(3500), easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )
    val rotationDeg by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = (14000 / speed).toInt().coerceAtLeast(4500), easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotationDeg"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.86f,
        targetValue = 1.16f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = (2800 / speed).toInt().coerceAtLeast(1200), easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val waveProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = (2400 / speed).toInt().coerceAtLeast(1000), easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveProgress"
    )

    val baseBg = MaterialTheme.colorScheme.background
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val energyBoost = if (isActivePulse) 1.32f else 1.0f

    val defaultTriple = aggressiveAnimationDefaultTriple(preset)
        ?: extraAnimationDefaultTriple(preset)
        ?: gamingAnimationDefaultTriple(preset)
        ?: when (preset) {
        "animated_tech" -> Triple(Color(0xFF38BDF8), Color(0xFF6366F1), Color(0xFF22D3EE))
        "animated_quantum" -> Triple(Color(0xFF06B6D4), Color(0xFF3B82F6), Color(0xFF10B981))
        "animated_equalizer" -> Triple(Color(0xFF818CF8), Color(0xFF22D3EE), Color(0xFFA855F7))
        "animated_helix" -> Triple(Color(0xFF38BDF8), Color(0xFFEC4899), Color(0xFF6366F1))
        "animated_vortex" -> Triple(Color(0xFFA855F7), Color(0xFF06B6D4), Color(0xFFF59E0B))
        "animated_matrix" -> Triple(Color(0xFF10B981), Color(0xFF06B6D4), Color(0xFF34D399))
        "animated_cosmic" -> Triple(Color(0xFF4F46E5), Color(0xFF06B6D4), Color(0xFFA855F7))
        "animated_gold" -> Triple(Color(0xFFF59E0B), Color(0xFFEA580C), Color(0xFFFBBF24))
        else -> Triple(primary, tertiary, Color(0xFF06B6D4))
    }

    val accentA = customPrimary ?: defaultTriple.first
    val accentB = customSecondary ?: defaultTriple.second
    val accentC = if (customPrimary != null && customSecondary != null) {
        customPrimary.copy(alpha = 0.85f)
    } else {
        defaultTriple.third
    }

    Box(modifier = modifier.background(baseBg)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            val minDim = minOf(w, h)
            val center = Offset(w * 0.5f, h * 0.48f)

            if (!drawAggressiveChatAnimation(
                    preset = preset,
                    w = w,
                    h = h,
                    minDim = minDim,
                    center = center,
                    phase = phase,
                    rotationDeg = rotationDeg,
                    pulse = pulse,
                    waveProgress = waveProgress,
                    energyBoost = energyBoost,
                    isActivePulse = isActivePulse,
                    accentA = accentA,
                    accentB = accentB,
                    accentC = accentC
                ) && !drawExtraChatAnimation(
                    preset = preset,
                    w = w,
                    h = h,
                    minDim = minDim,
                    center = center,
                    phase = phase,
                    rotationDeg = rotationDeg,
                    pulse = pulse,
                    waveProgress = waveProgress,
                    energyBoost = energyBoost,
                    isActivePulse = isActivePulse,
                    accentA = accentA,
                    accentB = accentB,
                    accentC = accentC
                ) && !drawGamingChatAnimation(
                    preset = preset,
                    w = w,
                    h = h,
                    minDim = minDim,
                    center = center,
                    phase = phase,
                    rotationDeg = rotationDeg,
                    pulse = pulse,
                    waveProgress = waveProgress,
                    energyBoost = energyBoost,
                    isActivePulse = isActivePulse,
                    accentA = accentA,
                    accentB = accentB,
                    accentC = accentC
                )
            ) {
                when (preset) {
                    "animated_tech" -> drawTechNeuralCenterAnimation(
                        w, h, minDim, center, phase, rotationDeg, pulse, waveProgress, energyBoost, isActivePulse, accentA, accentB, accentC
                    )
                    "animated_quantum" -> drawQuantumCircuitCenterAnimation(
                        w, h, minDim, center, phase, rotationDeg, pulse, waveProgress, energyBoost, accentA, accentB, accentC
                    )
                    "animated_equalizer" -> drawAiWaveformCenterAnimation(
                        w, h, minDim, center, phase, pulse, energyBoost, isActivePulse, accentA, accentB, accentC
                    )
                    "animated_helix" -> drawNeuralHelixCenterAnimation(
                        w, h, minDim, center, phase, pulse, energyBoost, accentA, accentB, accentC
                    )
                    "animated_vortex" -> drawCyberVortexCenterAnimation(
                        w, h, minDim, center, rotationDeg, pulse, waveProgress, energyBoost, accentA, accentB, accentC
                    )
                    "animated_matrix" -> drawCyberMatrixCenterAnimation(
                        w, h, minDim, center, phase, rotationDeg, pulse, waveProgress, energyBoost, isActivePulse, accentA, accentB, accentC
                    )
                    "animated_gold" -> drawRoyalGoldCenterAnimation(
                        w, h, minDim, center, phase, rotationDeg, pulse, energyBoost, isActivePulse, accentA, accentB, accentC
                    )
                    else -> drawAuroraOrCosmicCenterAnimation(
                        preset == "animated_cosmic", w, h, minDim, center, phase, rotationDeg, pulse, waveProgress, energyBoost, isActivePulse, accentA, accentB, accentC
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawQuantumCircuitCenterAnimation(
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
    val glowR = minDim * 0.52f * pulse
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accentA.copy(alpha = 0.24f), accentB.copy(alpha = 0.10f), Color.Transparent),
            center = center,
            radius = glowR
        ),
        radius = glowR,
        center = center
    )

    // Animated circuit board traces radiating from center
    val traceAngles = listOf(0.0, 45.0, 90.0, 135.0, 180.0, 225.0, 270.0, 315.0)
    traceAngles.forEachIndexed { idx, deg ->
        val rad = Math.toRadians(deg)
        val innerR = minDim * 0.14f
        val outerR = minDim * 0.48f
        val start = Offset(center.x + (innerR * cos(rad)).toFloat(), center.y + (innerR * sin(rad)).toFloat())
        val end = Offset(center.x + (outerR * cos(rad)).toFloat(), center.y + (outerR * sin(rad)).toFloat())
        drawLine(
            color = accentB.copy(alpha = 0.20f),
            start = start,
            end = end,
            strokeWidth = 2f
        )
        // Traveling data packet along trace
        val packetT = (waveProgress + idx * 0.125f) % 1.0f
        val px = start.x + (end.x - start.x) * packetT
        val py = start.y + (end.y - start.y) * packetT
        drawCircle(
            color = accentC.copy(alpha = ((1f - packetT * 0.4f) * 0.78f * energyBoost).coerceAtMost(0.95f)),
            radius = 5f,
            center = Offset(px, py)
        )
    }

    // Counter-rotating dual segmented gyro rings in middle of phone
    for (ring in 0..1) {
        val r = minDim * (if (ring == 0) 0.30f else 0.20f)
        val dir = if (ring == 0) 1f else -1.5f
        val dash = PathEffect.dashPathEffect(floatArrayOf(28f, 14f, 8f, 14f), rotationDeg * dir * 0.7f)
        drawCircle(
            color = (if (ring == 0) accentA else accentC).copy(alpha = 0.50f),
            radius = r,
            center = center,
            style = Stroke(width = 3f, pathEffect = dash)
        )
    }

    // Octagonal center core
    val coreR = minDim * 0.105f * pulse
    val oct = Path()
    for (i in 0 until 8) {
        val angle = Math.toRadians(rotationDeg * 0.5 + i * 45.0)
        val x = center.x + (coreR * cos(angle)).toFloat()
        val y = center.y + (coreR * sin(angle)).toFloat()
        if (i == 0) oct.moveTo(x, y) else oct.lineTo(x, y)
    }
    oct.close()
    drawPath(oct, color = accentA.copy(alpha = 0.65f), style = Stroke(width = 2.6f))
    drawCircle(color = accentC.copy(alpha = 0.35f), radius = minDim * 0.045f, center = center)
}

private fun DrawScope.drawAiWaveformCenterAnimation(
    w: Float,
    h: Float,
    minDim: Float,
    center: Offset,
    phase: Float,
    pulse: Float,
    energyBoost: Float,
    isActivePulse: Boolean,
    accentA: Color,
    accentB: Color,
    accentC: Color
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accentB.copy(alpha = 0.24f), Color.Transparent),
            center = center,
            radius = minDim * 0.52f * pulse
        ),
        radius = minDim * 0.52f * pulse,
        center = center
    )

    // Centered holographic audio equalizer bars
    val barCount = 24
    val spanW = minDim * 0.74f
    val startX = center.x - spanW * 0.5f
    val barSpacing = spanW / barCount.toFloat()
    val barW = (barSpacing * 0.54f).coerceAtLeast(3f)
    val maxAmp = minDim * (if (isActivePulse) 0.22f else 0.15f)

    for (i in 0 until barCount) {
        val norm = abs(i - barCount / 2f) / (barCount / 2f)
        val envelope = (1f - norm * 0.7f).coerceAtLeast(0.2f)
        val hVal = maxAmp * envelope * (0.35f + 0.65f * abs(sin(phase * 2.2f + i * 0.45f)))
        val bx = startX + i * barSpacing
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(accentB.copy(alpha = 0.72f), accentA.copy(alpha = 0.55f)),
                startY = center.y - hVal,
                endY = center.y + hVal
            ),
            topLeft = Offset(bx, center.y - hVal),
            size = Size(barW, hVal * 2f),
            cornerRadius = CornerRadius(barW / 2f, barW / 2f)
        )
    }

    // Twin harmonic wave ribbons across the phone
    for (waveIdx in 0..1) {
        val wavePath = Path()
        val steps = 40
        val amp = minDim * (if (waveIdx == 0) 0.08f else 0.055f) * energyBoost.coerceAtMost(1.25f)
        val freq = if (waveIdx == 0) 2.5f else 3.8f
        for (s in 0..steps) {
            val t = s / steps.toFloat()
            val x = w * t
            val y = center.y + sin(t * 2f * PI.toFloat() * freq + phase * (if (waveIdx == 0) 2f else -1.6f)) * amp
            if (s == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
        }
        drawPath(
            path = wavePath,
            color = (if (waveIdx == 0) accentC else accentA).copy(alpha = 0.44f),
            style = Stroke(width = 2.4f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawNeuralHelixCenterAnimation(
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
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accentC.copy(alpha = 0.22f), accentB.copy(alpha = 0.12f), Color.Transparent),
            center = center,
            radius = minDim * 0.52f * pulse
        ),
        radius = minDim * 0.52f * pulse,
        center = center
    )

    // Vertical double-helix DNA / Neural strand down the middle of the phone
    val rungCount = 18
    val helixHeight = h * 0.72f
    val topY = center.y - helixHeight * 0.5f
    val helixRadius = minDim * 0.19f
    val pathA = Path()
    val pathB = Path()

    for (i in 0..rungCount) {
        val frac = i / rungCount.toFloat()
        val y = topY + helixHeight * frac
        val angle = frac * 3.2f * PI.toFloat() + phase * 1.6f
        val xA = center.x + sin(angle) * helixRadius
        val xB = center.x + sin(angle + PI.toFloat()) * helixRadius

        if (i == 0) {
            pathA.moveTo(xA, y)
            pathB.moveTo(xB, y)
        } else {
            pathA.lineTo(xA, y)
            pathB.lineTo(xB, y)
        }

        val depthAlpha = (0.25f + 0.35f * ((cos(angle) + 1f) * 0.5f)) * energyBoost.coerceAtMost(1.25f)
        drawLine(
            color = accentC.copy(alpha = depthAlpha.coerceAtMost(0.65f)),
            start = Offset(xA, y),
            end = Offset(xB, y),
            strokeWidth = 1.6f
        )
        drawCircle(color = accentA.copy(alpha = 0.72f), radius = 4.5f, center = Offset(xA, y))
        drawCircle(color = accentB.copy(alpha = 0.72f), radius = 4.5f, center = Offset(xB, y))
    }
    drawPath(pathA, color = accentA.copy(alpha = 0.55f), style = Stroke(width = 2.6f, cap = StrokeCap.Round))
    drawPath(pathB, color = accentB.copy(alpha = 0.55f), style = Stroke(width = 2.6f, cap = StrokeCap.Round))
}

private fun DrawScope.drawCyberVortexCenterAnimation(
    w: Float,
    h: Float,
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
            colors = listOf(accentA.copy(alpha = 0.25f), accentB.copy(alpha = 0.12f), Color.Transparent),
            center = center,
            radius = minDim * 0.56f * pulse
        ),
        radius = minDim * 0.56f * pulse,
        center = center
    )

    // 7 concentric expanding/rotating hexagonal tunnel rings
    val ringCount = 7
    for (rIdx in 0 until ringCount) {
        val progress = (waveProgress + rIdx / ringCount.toFloat()) % 1.0f
        val radius = minDim * (0.06f + 0.44f * progress)
        val alpha = ((1f - progress) * 0.55f * energyBoost).coerceIn(0f, 0.72f)
        val poly = Path()
        val twist = rotationDeg + rIdx * 24f + progress * 45f
        for (v in 0 until 6) {
            val rad = Math.toRadians((twist + v * 60.0))
            val px = center.x + (radius * cos(rad)).toFloat()
            val py = center.y + (radius * sin(rad)).toFloat()
            if (v == 0) poly.moveTo(px, py) else poly.lineTo(px, py)
        }
        poly.close()
        val ringColor = when (rIdx % 3) {
            0 -> accentA
            1 -> accentB
            else -> accentC
        }
        drawPath(poly, color = ringColor.copy(alpha = alpha), style = Stroke(width = 2.5f))
    }
}

private fun DrawScope.drawTechNeuralCenterAnimation(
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
) {
    val gridStep = (minDim / 9f).coerceAtLeast(36f)
    val gridAlpha = (0.07f * energyBoost).coerceAtMost(0.14f)
    var gx = (w % gridStep) * 0.5f
    while (gx < w) {
        drawLine(accentA.copy(alpha = gridAlpha), Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
        gx += gridStep
    }
    var gy = (h % gridStep) * 0.5f
    while (gy < h) {
        drawLine(accentA.copy(alpha = gridAlpha), Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
        gy += gridStep
    }

    val glowRadius = minDim * 0.55f * pulse
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                accentA.copy(alpha = (0.24f * energyBoost).coerceAtMost(0.36f)),
                accentB.copy(alpha = 0.12f),
                Color.Transparent
            ),
            center = center,
            radius = glowRadius
        ),
        radius = glowRadius,
        center = center
    )

    val waveRadius = minDim * (0.14f + 0.34f * waveProgress)
    val waveAlpha = ((1f - waveProgress) * (if (isActivePulse) 0.50f else 0.30f)).coerceIn(0f, 0.6f)
    drawCircle(
        color = accentC.copy(alpha = waveAlpha),
        radius = waveRadius,
        center = center,
        style = Stroke(width = if (isActivePulse) 3f else 2f)
    )

    val outerRadius = minDim * 0.34f
    val outerDash = PathEffect.dashPathEffect(floatArrayOf(22f, 14f), phase * 42f)
    drawCircle(
        color = accentA.copy(alpha = (0.34f * energyBoost).coerceAtMost(0.55f)),
        radius = outerRadius,
        center = center,
        style = Stroke(width = 2.2f, pathEffect = outerDash)
    )

    val arcRadius = minDim * 0.28f
    drawArc(
        brush = Brush.sweepGradient(
            colors = listOf(
                Color.Transparent,
                accentC.copy(alpha = (0.55f * energyBoost).coerceAtMost(0.75f)),
                accentB.copy(alpha = 0.20f),
                Color.Transparent
            ),
            center = center
        ),
        startAngle = rotationDeg,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(center.x - arcRadius, center.y - arcRadius),
        size = Size(arcRadius * 2f, arcRadius * 2f),
        style = Stroke(width = 4.5f, cap = StrokeCap.Round)
    )

    val hexRadius = minDim * 0.17f * (0.94f + 0.08f * sin(phase * 2f))
    val hexPath = Path()
    for (i in 0 until 6) {
        val angle = Math.toRadians((rotationDeg * 0.6 + i * 60.0))
        val px = center.x + (hexRadius * cos(angle)).toFloat()
        val py = center.y + (hexRadius * sin(angle)).toFloat()
        if (i == 0) hexPath.moveTo(px, py) else hexPath.lineTo(px, py)
    }
    hexPath.close()
    drawPath(
        path = hexPath,
        color = accentB.copy(alpha = (0.42f * energyBoost).coerceAtMost(0.65f)),
        style = Stroke(width = 2.4f)
    )

    val nodeOrbitR = minDim * 0.245f
    val nodeCount = 8
    for (i in 0 until nodeCount) {
        val angleRad = (phase + i * (2f * PI.toFloat() / nodeCount)).toDouble()
        val nx = center.x + (nodeOrbitR * cos(angleRad)).toFloat()
        val ny = center.y + (nodeOrbitR * sin(angleRad)).toFloat()
        val innerX = center.x + (minDim * 0.085f * cos(angleRad)).toFloat()
        val innerY = center.y + (minDim * 0.085f * sin(angleRad)).toFloat()

        drawLine(accentA.copy(alpha = 0.22f), Offset(innerX, innerY), Offset(nx, ny), strokeWidth = 1.4f)
        drawCircle(
            color = (if (i % 2 == 0) accentC else accentB).copy(alpha = (0.65f * energyBoost).coerceAtMost(0.90f)),
            radius = if (i % 2 == 0) 5.5f else 4f,
            center = Offset(nx, ny)
        )
    }

    drawCircle(
        color = accentC.copy(alpha = (0.52f * energyBoost).coerceAtMost(0.78f)),
        radius = minDim * 0.085f * pulse,
        center = center,
        style = Stroke(width = 2.6f)
    )
}

private fun DrawScope.drawCyberMatrixCenterAnimation(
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
) {
    val colCount = 14
    for (c in 0 until colCount) {
        val x = w * ((c + 0.5f) / colCount.toFloat())
        val speedFactor = 1f + (c % 3) * 0.45f
        val headY = h * (((phase / (2f * PI.toFloat())) * speedFactor + c * 0.19f) % 1.0f)
        val trailLen = h * (0.14f + (c % 4) * 0.05f)
        drawLine(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    accentA.copy(alpha = 0.22f * energyBoost.coerceAtMost(1.25f)),
                    accentC.copy(alpha = (0.48f * energyBoost).coerceAtMost(0.68f))
                ),
                startY = (headY - trailLen).coerceAtLeast(0f),
                endY = headY
            ),
            start = Offset(x, (headY - trailLen).coerceAtLeast(0f)),
            end = Offset(x, headY),
            strokeWidth = if (c % 3 == 0) 3f else 2f,
            cap = StrokeCap.Round
        )
        drawCircle(accentB.copy(alpha = 0.60f), radius = 3.2f, center = Offset(x, headY))
    }

    val glowRadius = minDim * 0.48f * pulse
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accentA.copy(alpha = (0.24f * energyBoost).coerceAtMost(0.36f)), Color.Transparent),
            center = center,
            radius = glowRadius
        ),
        radius = glowRadius,
        center = center
    )

    val pulseR = minDim * (0.12f + 0.30f * waveProgress)
    drawCircle(
        color = accentA.copy(alpha = ((1f - waveProgress) * 0.46f).coerceIn(0f, 0.55f)),
        radius = pulseR,
        center = center,
        style = Stroke(width = if (isActivePulse) 3f else 2f)
    )

    val diamondR = minDim * 0.22f
    for (shapeIdx in 0..1) {
        val offsetDeg = rotationDeg * (if (shapeIdx == 0) 1f else -0.8f) + shapeIdx * 45f
        val path = Path()
        for (k in 0 until 4) {
            val rad = Math.toRadians((offsetDeg + k * 90.0))
            val r = diamondR * (if (shapeIdx == 0) 1f else 0.72f)
            val px = center.x + (r * cos(rad)).toFloat()
            val py = center.y + (r * sin(rad)).toFloat()
            if (k == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        drawPath(
            path = path,
            color = (if (shapeIdx == 0) accentB else accentC).copy(alpha = (0.45f * energyBoost).coerceAtMost(0.70f)),
            style = Stroke(width = 2.4f)
        )
    }
}

private fun DrawScope.drawRoyalGoldCenterAnimation(
    w: Float,
    h: Float,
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
    val glowRadius = minDim * 0.56f * pulse
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                accentA.copy(alpha = (0.28f * energyBoost).coerceAtMost(0.42f)),
                accentB.copy(alpha = 0.12f),
                Color.Transparent
            ),
            center = center,
            radius = glowRadius
        ),
        radius = glowRadius,
        center = center
    )

    val rOuter = minDim * 0.30f
    drawCircle(
        color = accentA.copy(alpha = 0.34f),
        radius = rOuter,
        center = center,
        style = Stroke(width = 2.2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f), rotationDeg * 2f))
    )
    for (ring in 0..1) {
        val count = 8
        val ringR = minDim * (if (ring == 0) 0.21f else 0.14f) * (if (isActivePulse) pulse else 1f)
        val dir = if (ring == 0) 1f else -1f
        val path = Path()
        for (i in 0 until count) {
            val angle = Math.toRadians((rotationDeg * dir + i * (360.0 / count)))
            val px = center.x + (ringR * cos(angle)).toFloat()
            val py = center.y + (ringR * sin(angle)).toFloat()
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        drawPath(
            path = path,
            color = (if (ring == 0) accentC else accentB).copy(alpha = 0.44f),
            style = Stroke(width = 2.2f)
        )
    }

    for (i in 0 until 14) {
        val seed = i * 1.43f
        val px = w * ((0.10f + ((i * 0.17f) % 0.80f)) + 0.05f * sin(phase + seed))
        val py = h * (((i * 0.23f) + phase / (2f * PI.toFloat())) % 1.0f)
        val pAlpha = 0.22f + 0.26f * ((sin(phase * 2f + seed) + 1f) * 0.5f)
        drawCircle(accentC.copy(alpha = pAlpha), radius = 4.5f + (i % 3) * 1.6f, center = Offset(px.coerceIn(0f, w), py.coerceIn(0f, h)))
    }
}

private fun DrawScope.drawAuroraOrCosmicCenterAnimation(
    isCosmic: Boolean,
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
) {
    val orb1 = Offset(w * (0.28f + 0.18f * cos(phase)), h * (0.24f + 0.14f * sin(phase)))
    val orb2 = Offset(w * (0.72f + 0.16f * sin(phase * 1.2f)), h * (0.68f + 0.15f * cos(phase * 0.9f)))
    val orb3 = Offset(center.x + minDim * 0.08f * cos(phase * 0.8f), center.y + minDim * 0.08f * sin(phase * 1.1f))

    val radius = maxOf(w, h) * 0.56f * pulse
    drawCircle(
        brush = Brush.radialGradient(listOf(accentA.copy(alpha = (0.30f * energyBoost).coerceAtMost(0.42f)), Color.Transparent), orb1, radius),
        radius = radius,
        center = orb1
    )
    drawCircle(
        brush = Brush.radialGradient(listOf(accentB.copy(alpha = (0.26f * energyBoost).coerceAtMost(0.38f)), Color.Transparent), orb2, radius * 0.88f),
        radius = radius * 0.88f,
        center = orb2
    )
    drawCircle(
        brush = Brush.radialGradient(listOf(accentC.copy(alpha = (0.24f * energyBoost).coerceAtMost(0.38f)), Color.Transparent), orb3, minDim * 0.52f),
        radius = minDim * 0.52f,
        center = orb3
    )

    val centerWaveR = minDim * (0.14f + 0.28f * waveProgress)
    drawCircle(
        color = accentB.copy(alpha = ((1f - waveProgress) * (if (isActivePulse) 0.45f else 0.28f)).coerceIn(0f, 0.5f)),
        radius = centerWaveR,
        center = center,
        style = Stroke(width = 2.4f)
    )
    drawArc(
        color = accentC.copy(alpha = (0.42f * energyBoost).coerceAtMost(0.65f)),
        startAngle = rotationDeg,
        sweepAngle = 210f,
        useCenter = false,
        topLeft = Offset(center.x - minDim * 0.23f, center.y - minDim * 0.23f),
        size = Size(minDim * 0.46f, minDim * 0.46f),
        style = Stroke(width = 2.6f, cap = StrokeCap.Round)
    )

    val particleCount = if (isCosmic) 24 else 14
    for (i in 0 until particleCount) {
        val seed = i * 1.37f
        val px = w * ((0.10f + ((i * 0.19f) % 0.80f)) + 0.04f * sin(phase + seed))
        val py = h * (((i * 0.27f) + phase / (2f * PI.toFloat())) % 1.0f)
        val pAlpha = 0.22f + 0.26f * ((sin(phase * 2f + seed) + 1f) * 0.5f)
        val pColor = if (i % 2 == 0) accentB else accentC
        drawCircle(pColor.copy(alpha = pAlpha), radius = (if (isCosmic) 3.5f else 4.8f) + (i % 3) * 1.4f, center = Offset(px.coerceIn(0f, w), py.coerceIn(0f, h)))
    }
}
