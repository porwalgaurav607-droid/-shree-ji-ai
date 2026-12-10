package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.util.ImageUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Snappy (~1.25s) fullscreen cinematic app-launch reveal:
 * Assembles the exact 4-Wing Falcon Crest (identical to BrandLogo & launcher icon):
 * 1. Upper-Left Wing swoops down from above-left
 * 2. Upper-Right Wing swoops down from above-right
 * 3. Lower-Left Wing glides in from the left
 * 4. Lower-Right Wing glides in from the right
 * 5. Royal Crown Flame & Quantum Core ignite with a shockwave ring
 * 6. Fast zoom-dissolve into the app
 */
@Composable
fun CinematicLaunchSplashOverlay(
    customLogoBase64: String,
    onSplashFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val customBitmap: Bitmap? = remember(customLogoBase64) {
        if (customLogoBase64.isNotBlank()) ImageUtils.decodeBase64ToBitmap(customLogoBase64) else null
    }

    val topLeftWingProgress = remember { Animatable(0f) }
    val topRightWingProgress = remember { Animatable(0f) }
    val sideLeftWingProgress = remember { Animatable(0f) }
    val sideRightWingProgress = remember { Animatable(0f) }
    val crownAndCoreProgress = remember { Animatable(0f) }
    val shockwaveProgress = remember { Animatable(0f) }
    val titleProgress = remember { Animatable(0f) }
    val exitProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            delay(20)
            topLeftWingProgress.animateTo(1f, tween(230, easing = FastOutSlowInEasing))
        }
        launch {
            delay(150)
            topRightWingProgress.animateTo(1f, tween(230, easing = FastOutSlowInEasing))
        }
        launch {
            delay(290)
            sideLeftWingProgress.animateTo(1f, tween(240, easing = FastOutSlowInEasing))
        }
        launch {
            delay(430)
            sideRightWingProgress.animateTo(1f, tween(240, easing = FastOutSlowInEasing))
        }
        launch {
            delay(600)
            crownAndCoreProgress.animateTo(1f, tween(220, easing = FastOutSlowInEasing))
        }
        launch {
            delay(630)
            shockwaveProgress.animateTo(1f, tween(400, easing = LinearEasing))
        }
        launch {
            delay(700)
            titleProgress.animateTo(1f, tween(220, easing = FastOutSlowInEasing))
        }
        delay(1000)
        exitProgress.animateTo(1f, tween(230, easing = FastOutSlowInEasing))
        onSplashFinished()
    }

    val overallAlpha = (1f - exitProgress.value).coerceIn(0f, 1f)
    val exitScale = 1f + exitProgress.value * 0.08f

    Box(
        modifier = modifier
            .fillMaxSize()
            .alpha(overallAlpha)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF0B162C),
                        Color(0xFF050A14),
                        Color(0xFF020409)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas
            val c = Offset(w * 0.5f, h * 0.45f)
            val minD = minOf(w, h)

            val coreGlow = crownAndCoreProgress.value
            if (coreGlow > 0.01f) {
                val glowRadius = (minD * 0.62f * (0.4f + 0.6f * coreGlow)).coerceAtLeast(1f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF22D3EE).copy(alpha = 0.25f * coreGlow),
                            Color(0xFF7C3AED).copy(alpha = 0.14f * coreGlow),
                            Color.Transparent
                        ),
                        center = c,
                        radius = glowRadius
                    ),
                    radius = glowRadius,
                    center = c
                )
            }

            val sw = shockwaveProgress.value
            if (sw in 0.01f..0.99f) {
                val swR = (minD * (0.14f + 0.48f * sw)).coerceAtLeast(1f)
                drawCircle(
                    color = Color(0xFF38BDF8).copy(alpha = (1f - sw) * 0.62f),
                    radius = swR,
                    center = c,
                    style = Stroke(width = (3.4f * (1f - sw * 0.5f)).coerceAtLeast(1f))
                )
                drawCircle(
                    color = Color(0xFFFDE047).copy(alpha = (1f - sw) * 0.42f),
                    radius = (swR * 0.78f).coerceAtLeast(1f),
                    center = c,
                    style = Stroke(width = 2.0f)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.scale(exitScale)
        ) {
            Box(
                modifier = Modifier.size(176.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    if (w <= 0f || h <= 0f) return@Canvas
                    val sx = w / 24f
                    val sy = h / 24f
                    val unit = minOf(sx, sy)

                    // 1. UPPER-LEFT FALCON WING (Swoops down from top-left)
                    val pUL = topLeftWingProgress.value
                    if (pUL > 0.01f) {
                        val inv = 1f - pUL
                        withTransform({
                            translate(left = -w * 0.50f * inv, top = -h * 0.68f * inv)
                            rotate(degrees = -22f * inv, pivot = Offset(8.5f * sx, 8.0f * sy))
                        }) {
                            val upperLeftWing = Path().apply {
                                moveTo(9.6f * sx, 8.8f * sy)
                                cubicTo(6.8f * sx, 6.0f * sy, 3.8f * sx, 4.3f * sy, 1.2f * sx, 4.2f * sy)
                                cubicTo(2.8f * sx, 6.7f * sy, 5.2f * sx, 8.5f * sy, 8.5f * sx, 10.2f * sy)
                                close()
                            }
                            drawPath(
                                path = upperLeftWing,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF67E8F9).copy(alpha = pUL),
                                        Color(0xFF06B6D4).copy(alpha = pUL),
                                        Color(0xFF0284C7).copy(alpha = pUL)
                                    ),
                                    start = Offset(1.2f * sx, 4.2f * sy),
                                    end = Offset(9.6f * sx, 10.2f * sy)
                                )
                            )
                        }
                    }

                    // 2. UPPER-RIGHT FALCON WING (Swoops down from top-right)
                    val pUR = topRightWingProgress.value
                    if (pUR > 0.01f) {
                        val inv = 1f - pUR
                        withTransform({
                            translate(left = w * 0.50f * inv, top = -h * 0.68f * inv)
                            rotate(degrees = 22f * inv, pivot = Offset(15.5f * sx, 8.0f * sy))
                        }) {
                            val upperRightWing = Path().apply {
                                moveTo(14.4f * sx, 8.8f * sy)
                                cubicTo(17.2f * sx, 6.0f * sy, 20.2f * sx, 4.3f * sy, 22.8f * sx, 4.2f * sy)
                                cubicTo(21.2f * sx, 6.7f * sy, 18.8f * sx, 8.5f * sy, 15.5f * sx, 10.2f * sy)
                                close()
                            }
                            drawPath(
                                path = upperRightWing,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFFE9D5FF).copy(alpha = pUR),
                                        Color(0xFFA855F7).copy(alpha = pUR),
                                        Color(0xFF6366F1).copy(alpha = pUR)
                                    ),
                                    start = Offset(22.8f * sx, 4.2f * sy),
                                    end = Offset(14.4f * sx, 10.2f * sy)
                                )
                            )
                        }
                    }

                    // 3. LOWER-LEFT SOVEREIGN WING (Glides in from left side)
                    val pSL = sideLeftWingProgress.value
                    if (pSL > 0.01f) {
                        val inv = 1f - pSL
                        withTransform({
                            translate(left = -w * 0.85f * inv, top = h * 0.10f * inv)
                            rotate(degrees = -16f * inv, pivot = Offset(8.5f * sx, 15f * sy))
                        }) {
                            val leftWing = Path().apply {
                                moveTo(8.3f * sx, 11.0f * sy)
                                cubicTo(5.6f * sx, 10.4f * sy, 3.4f * sx, 10.7f * sy, 2.2f * sx, 12.2f * sy)
                                cubicTo(3.8f * sx, 15.8f * sy, 6.8f * sx, 20.2f * sy, 11.4f * sx, 22.2f * sy)
                                cubicTo(8.7f * sx, 19.8f * sy, 7.5f * sx, 16.8f * sy, 7.8f * sx, 13.6f * sy)
                                cubicTo(7.9f * sx, 12.4f * sy, 8.1f * sx, 11.6f * sy, 8.3f * sx, 11.0f * sy)
                                close()
                            }
                            drawPath(
                                path = leftWing,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF22D3EE).copy(alpha = pSL),
                                        Color(0xFF0284C7).copy(alpha = pSL),
                                        Color(0xFF1D4ED8).copy(alpha = pSL)
                                    ),
                                    start = Offset(2.2f * sx, 11.0f * sy),
                                    end = Offset(11.4f * sx, 22.2f * sy)
                                )
                            )
                        }
                    }

                    // 4. LOWER-RIGHT SOVEREIGN WING (Glides in from right side)
                    val pSR = sideRightWingProgress.value
                    if (pSR > 0.01f) {
                        val inv = 1f - pSR
                        withTransform({
                            translate(left = w * 0.85f * inv, top = h * 0.10f * inv)
                            rotate(degrees = 16f * inv, pivot = Offset(15.5f * sx, 15f * sy))
                        }) {
                            val rightWing = Path().apply {
                                moveTo(15.7f * sx, 11.0f * sy)
                                cubicTo(18.4f * sx, 10.4f * sy, 20.6f * sx, 10.7f * sy, 21.8f * sx, 12.2f * sy)
                                cubicTo(20.2f * sx, 15.8f * sy, 17.2f * sx, 20.2f * sy, 12.6f * sx, 22.2f * sy)
                                cubicTo(15.3f * sx, 19.8f * sy, 16.5f * sx, 16.8f * sy, 16.2f * sx, 13.6f * sy)
                                cubicTo(16.1f * sx, 12.4f * sy, 15.9f * sx, 11.6f * sy, 15.7f * sx, 11.0f * sy)
                                close()
                            }
                            drawPath(
                                path = rightWing,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFFC084FC).copy(alpha = pSR),
                                        Color(0xFF7C3AED).copy(alpha = pSR),
                                        Color(0xFF4338CA).copy(alpha = pSR)
                                    ),
                                    start = Offset(21.8f * sx, 11.0f * sy),
                                    end = Offset(12.6f * sx, 22.2f * sy)
                                )
                            )
                        }
                    }

                    // 5. CROWN FLAME + HALO + QUANTUM CORE ORB (exact match to BrandLogo)
                    val pCore = crownAndCoreProgress.value
                    if (pCore > 0.01f && customBitmap == null) {
                        val inv = 1f - pCore
                        withTransform({
                            translate(top = -h * 0.22f * inv)
                            scale(scaleX = 0.5f + 0.5f * pCore, scaleY = 0.5f + 0.5f * pCore, pivot = Offset(12f * sx, 5.1f * sy))
                        }) {
                            val crownFlame = Path().apply {
                                moveTo(12.0f * sx, 1.5f * sy)
                                cubicTo(14.0f * sx, 3.9f * sy, 14.2f * sx, 6.6f * sy, 12.0f * sx, 8.7f * sy)
                                cubicTo(9.8f * sx, 6.6f * sy, 10.0f * sx, 3.9f * sy, 12.0f * sx, 1.5f * sy)
                                close()
                            }
                            drawPath(
                                path = crownFlame,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFFFDE047).copy(alpha = pCore),
                                        Color(0xFFF97316).copy(alpha = pCore),
                                        Color(0xFFEA580C).copy(alpha = pCore)
                                    ),
                                    start = Offset(12.0f * sx, 1.5f * sy),
                                    end = Offset(12.0f * sx, 8.7f * sy)
                                )
                            )
                        }

                        drawCircle(
                            color = Color(0xFF38BDF8).copy(alpha = 0.50f * pCore),
                            radius = (3.35f * unit * (0.5f + 0.5f * pCore)).coerceAtLeast(1f),
                            center = Offset(12.0f * sx, 14.3f * sy),
                            style = Stroke(width = (0.45f * unit).coerceAtLeast(0.8f))
                        )

                        val coreGradRadius = (3.2f * unit * (0.4f + 0.6f * pCore)).coerceAtLeast(1f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFFFFFF).copy(alpha = pCore),
                                    Color(0xFF38BDF8).copy(alpha = pCore),
                                    Color(0xFF2563EB).copy(alpha = pCore)
                                ),
                                center = Offset(11.3f * sx, 13.5f * sy),
                                radius = coreGradRadius
                            ),
                            radius = (2.55f * unit * (0.35f + 0.65f * pCore)).coerceAtLeast(1f),
                            center = Offset(12.0f * sx, 14.3f * sy)
                        )
                    }
                }

                if (customBitmap != null && crownAndCoreProgress.value > 0.02f) {
                    Image(
                        bitmap = customBitmap.asImageBitmap(),
                        contentDescription = "Shree Ji AI Launch Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(92.dp)
                            .scale(0.65f + 0.35f * crownAndCoreProgress.value)
                            .alpha(crownAndCoreProgress.value)
                            .clip(RoundedCornerShape(22.dp))
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            val tAlpha = titleProgress.value
            Text(
                text = "SHREE JI AI",
                style = TextStyle(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF38BDF8),
                            Color(0xFFFFFFFF),
                            Color(0xFFFDE047)
                        )
                    ),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (3.5f + (1f - tAlpha) * 4f).sp
                ),
                modifier = Modifier.alpha(tAlpha)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "TECHNOLOGY WORLD",
                color = Color(0xFF94A3B8),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 3.2.sp,
                modifier = Modifier.alpha(tAlpha * 0.9f)
            )
        }
    }
}
