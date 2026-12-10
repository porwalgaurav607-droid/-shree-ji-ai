package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.util.ImageUtils

@Composable
fun BrandLogo(
    customLogoBase64: String,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    val customBitmap = remember(customLogoBase64) {
        if (customLogoBase64.isNotBlank()) ImageUtils.decodeBase64ToBitmap(customLogoBase64) else null
    }

    if (customBitmap != null) {
        val shape = RoundedCornerShape((size.value * 0.24f).dp)
        Image(
            bitmap = customBitmap.asImageBitmap(),
            contentDescription = "Shree Ji AI Custom Logo",
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(size)
                .clip(shape)
        )
    } else {
        // Pure transparent sculpted 4-Wing Shree Ji AI Falcon Crest (exact match to launcher & splash)
        Canvas(
            modifier = modifier
                .size(size)
                .semantics { contentDescription = "Shree Ji AI Logo" }
        ) {
            val w = this.size.width
            val h = this.size.height
            if (w <= 0f || h <= 0f) return@Canvas
            val sx = w / 24f
            val sy = h / 24f
            val unit = minOf(sx, sy)

            // 1. Top Royal Saffron-Gold Crown Flame
            val crownFlame = Path().apply {
                moveTo(12.0f * sx, 1.5f * sy)
                cubicTo(14.0f * sx, 3.9f * sy, 14.2f * sx, 6.6f * sy, 12.0f * sx, 8.7f * sy)
                cubicTo(9.8f * sx, 6.6f * sy, 10.0f * sx, 3.9f * sy, 12.0f * sx, 1.5f * sy)
                close()
            }
            drawPath(
                path = crownFlame,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFDE047), Color(0xFFF97316), Color(0xFFEA580C)),
                    start = Offset(12.0f * sx, 1.5f * sy),
                    end = Offset(12.0f * sx, 8.7f * sy)
                )
            )

            // 2. Upper-Left Razor-Sharp Swept Falcon Wing
            val upperLeftWing = Path().apply {
                moveTo(9.6f * sx, 8.8f * sy)
                cubicTo(6.8f * sx, 6.0f * sy, 3.8f * sx, 4.3f * sy, 1.2f * sx, 4.2f * sy)
                cubicTo(2.8f * sx, 6.7f * sy, 5.2f * sx, 8.5f * sy, 8.5f * sx, 10.2f * sy)
                close()
            }
            drawPath(
                path = upperLeftWing,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF67E8F9), Color(0xFF06B6D4), Color(0xFF0284C7)),
                    start = Offset(1.2f * sx, 4.2f * sy),
                    end = Offset(9.6f * sx, 10.2f * sy)
                )
            )

            // 3. Upper-Right Razor-Sharp Swept Falcon Wing
            val upperRightWing = Path().apply {
                moveTo(14.4f * sx, 8.8f * sy)
                cubicTo(17.2f * sx, 6.0f * sy, 20.2f * sx, 4.3f * sy, 22.8f * sx, 4.2f * sy)
                cubicTo(21.2f * sx, 6.7f * sy, 18.8f * sx, 8.5f * sy, 15.5f * sx, 10.2f * sy)
                close()
            }
            drawPath(
                path = upperRightWing,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFE9D5FF), Color(0xFFA855F7), Color(0xFF6366F1)),
                    start = Offset(22.8f * sx, 4.2f * sy),
                    end = Offset(14.4f * sx, 10.2f * sy)
                )
            )

            // 4. Lower-Left Main Sovereign Wing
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
                    colors = listOf(Color(0xFF22D3EE), Color(0xFF0284C7), Color(0xFF1D4ED8)),
                    start = Offset(2.2f * sx, 11.0f * sy),
                    end = Offset(11.4f * sx, 22.2f * sy)
                )
            )

            // 5. Lower-Right Main Sovereign Wing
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
                    colors = listOf(Color(0xFFC084FC), Color(0xFF7C3AED), Color(0xFF4338CA)),
                    start = Offset(21.8f * sx, 11.0f * sy),
                    end = Offset(12.6f * sx, 22.2f * sy)
                )
            )

            // 6. Luminous Outer Core Halo Ring
            drawCircle(
                color = Color(0xFF38BDF8).copy(alpha = 0.50f),
                radius = (3.35f * unit).coerceAtLeast(1f),
                center = Offset(12.0f * sx, 14.3f * sy),
                style = Stroke(width = (0.45f * unit).coerceAtLeast(0.8f))
            )

            // 7. Central Floating Luminous Quantum Core Orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFFFFF), Color(0xFF38BDF8), Color(0xFF2563EB)),
                    center = Offset(11.3f * sx, 13.5f * sy),
                    radius = (3.2f * unit).coerceAtLeast(1f)
                ),
                radius = (2.55f * unit).coerceAtLeast(1f),
                center = Offset(12.0f * sx, 14.3f * sy)
            )
        }
    }
}
