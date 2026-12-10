package com.example.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

object ImageUtils {
    suspend fun compressUriToBase64(context: Context, uri: Uri, maxDim: Int = 256): String? =
        withContext(Dispatchers.IO) {
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val original = BitmapFactory.decodeStream(stream) ?: return@withContext null
                    val scaled = scaleBitmap(original, maxDim)
                    val out = ByteArrayOutputStream()
                    scaled.compress(Bitmap.CompressFormat.PNG, 90, out)
                    val bytes = out.toByteArray()
                    if (bytes.size > 320_000) {
                        val jpegOut = ByteArrayOutputStream()
                        scaled.compress(Bitmap.CompressFormat.JPEG, 82, jpegOut)
                        Base64.encodeToString(jpegOut.toByteArray(), Base64.NO_WRAP)
                    } else {
                        Base64.encodeToString(bytes, Base64.NO_WRAP)
                    }
                }
            } catch (_: Exception) {
                null
            }
        }

    suspend fun compressShowcaseUriToBase64(context: Context, uri: Uri, maxDim: Int = 512): String? =
        withContext(Dispatchers.IO) {
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val original = BitmapFactory.decodeStream(stream) ?: return@withContext null
                    val scaled = scaleBitmap(original, maxDim)
                    val out = ByteArrayOutputStream()
                    var quality = 82
                    scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                    while (out.size() > 110_000 && quality > 40) {
                        out.reset()
                        quality -= 10
                        scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                    }
                    Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                }
            } catch (_: Exception) {
                null
            }
        }

    suspend fun compressChatBackgroundUriToBase64(context: Context, uri: Uri, maxDim: Int = 768): String? =
        withContext(Dispatchers.IO) {
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val original = BitmapFactory.decodeStream(stream) ?: return@withContext null
                    val scaled = scaleBitmap(original, maxDim)
                    val out = ByteArrayOutputStream()
                    var quality = 80
                    scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                    while (out.size() > 135_000 && quality > 35) {
                        out.reset()
                        quality -= 10
                        scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                    }
                    Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                }
            } catch (_: Exception) {
                null
            }
        }

    fun bitmapToCompressedBase64(bitmap: Bitmap, maxDim: Int = 768): String {
        val scaled = scaleBitmap(bitmap, maxDim)
        val out = ByteArrayOutputStream()
        var quality = 85
        scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
        while (out.size() > 300_000 && quality > 45) {
            out.reset()
            quality -= 10
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
        }
        return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    }

    fun decodeBase64ToBitmap(base64: String): Bitmap? {
        if (base64.isBlank()) return null
        return try {
            val clean = base64.substringAfter("base64,", base64)
            val bytes = Base64.decode(clean, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) {
            null
        }
    }

    suspend fun decodeUriToScaledBitmap(context: Context, uri: Uri, maxDim: Int = 1024): Bitmap? =
        withContext(Dispatchers.IO) {
            try {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, bounds)
                }
                val rawW = bounds.outWidth
                val rawH = bounds.outHeight
                if (rawW <= 0 || rawH <= 0) {
                    return@withContext context.contentResolver.openInputStream(uri)?.use { s ->
                        BitmapFactory.decodeStream(s)?.let { scaleBitmap(it, maxDim) }
                    }
                }
                var sampleSize = 1
                while (rawW / sampleSize > maxDim * 2 || rawH / sampleSize > maxDim * 2) {
                    sampleSize *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOpts)
                } ?: return@withContext null
                scaleBitmap(decoded, maxDim)
            } catch (_: Exception) {
                null
            }
        }

    suspend fun saveBitmapToGallery(context: Context, bitmap: Bitmap, title: String): Boolean =
        withContext(Dispatchers.IO) {
            try {
                val filename = "ShreeJiAI_${System.currentTimeMillis()}.jpg"
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    put(MediaStore.Images.Media.DESCRIPTION, title)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/ShreeJiAI")
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    }
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: return@withContext false
                resolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                }
                true
            } catch (_: Exception) {
                false
            }
        }

    suspend fun copyUriToInternalFile(
        context: Context,
        uri: Uri,
        fileName: String,
        maxBytes: Long = 50L * 1024L * 1024L
    ): String? = withContext(Dispatchers.IO) {
        try {
            val outFile = java.io.File(context.filesDir, fileName)
            var total = 0L
            context.contentResolver.openInputStream(uri)?.use { input ->
                java.io.FileOutputStream(outFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        total += read
                        if (total > maxBytes) {
                            output.close()
                            outFile.delete()
                            return@withContext null
                        }
                        output.write(buffer, 0, read)
                    }
                }
            } ?: return@withContext null
            if (total == 0L) {
                outFile.delete()
                null
            } else {
                outFile.absolutePath
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun createShareableImageUri(context: Context, bitmap: Bitmap): Uri? =
        withContext(Dispatchers.IO) {
            try {
                val dir = java.io.File(context.cacheDir, "shared_images").apply { mkdirs() }
                // Keep cache clean by removing older temporary share files
                dir.listFiles()?.sortedByDescending { it.lastModified() }?.drop(8)?.forEach { it.delete() }
                val file = java.io.File(dir, "shreeji_share_${System.currentTimeMillis()}.jpg")
                java.io.FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
                }
                androidx.core.content.FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )
            } catch (_: Exception) {
                null
            }
        }

    fun applyAppWatermark(
        source: Bitmap,
        customLogoBitmap: Bitmap? = null,
        label: String = "Shree Ji AI"
    ): Bitmap {
        val out = try {
            source.copy(Bitmap.Config.ARGB_8888, true)
        } catch (_: Exception) {
            return source
        }
        val canvas = android.graphics.Canvas(out)
        val w = out.width.toFloat()
        val h = out.height.toFloat()
        val minDim = minOf(w, h).coerceAtLeast(100f)

        val textSizePx = (minDim * 0.026f).coerceIn(13f, 28f)
        val textPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = textSizePx
            typeface = android.graphics.Typeface.create(
                android.graphics.Typeface.SANS_SERIF,
                android.graphics.Typeface.BOLD
            )
            setShadowLayer(2.5f, 0f, 1f, android.graphics.Color.argb(160, 0, 0, 0))
        }

        val cleanLabel = label.trim().ifBlank { "Shree Ji AI" }
        val textWidth = textPaint.measureText(cleanLabel)
        val fm = textPaint.fontMetrics
        val textHeight = fm.descent - fm.ascent

        val iconSize = (textSizePx * 1.18f)
        val padH = (textSizePx * 0.52f)
        val padV = (textSizePx * 0.34f)
        val gap = (textSizePx * 0.38f)
        val margin = (minDim * 0.022f).coerceIn(10f, 26f)

        val pillW = padH + iconSize + gap + textWidth + padH
        val pillH = maxOf(iconSize, textHeight) + padV * 2f

        val right = (w - margin).coerceAtLeast(pillW + 4f)
        val bottom = (h - margin).coerceAtLeast(pillH + 4f)
        val left = (right - pillW).coerceAtLeast(4f)
        val top = (bottom - pillH).coerceAtLeast(4f)
        val pillRect = android.graphics.RectF(left, top, right, bottom)
        val radius = pillH / 2f

        val bgPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb(175, 10, 15, 30)
            style = android.graphics.Paint.Style.FILL
        }
        canvas.drawRoundRect(pillRect, radius, radius, bgPaint)

        val borderPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb(130, 56, 189, 248)
            style = android.graphics.Paint.Style.STROKE
            strokeWidth = (minDim * 0.0022f).coerceIn(1f, 2.5f)
        }
        canvas.drawRoundRect(pillRect, radius, radius, borderPaint)

        val iconCx = left + padH + iconSize / 2f
        val iconCy = top + pillH / 2f
        val iconR = iconSize / 2f

        if (customLogoBitmap != null && !customLogoBitmap.isRecycled) {
            val logoInt = iconSize.toInt().coerceAtLeast(12)
            val scaledLogo = Bitmap.createScaledBitmap(customLogoBitmap, logoInt, logoInt, true)
            val saveCount = canvas.save()
            val clipPath = android.graphics.Path().apply {
                addCircle(iconCx, iconCy, iconR, android.graphics.Path.Direction.CW)
            }
            canvas.clipPath(clipPath)
            canvas.drawBitmap(
                scaledLogo,
                iconCx - iconR,
                iconCy - iconR,
                android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG or android.graphics.Paint.FILTER_BITMAP_FLAG)
            )
            canvas.restoreToCount(saveCount)
            if (scaledLogo !== customLogoBitmap && !scaledLogo.isRecycled) {
                scaledLogo.recycle()
            }
        } else {
            val badgeBg = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.rgb(30, 41, 59)
                style = android.graphics.Paint.Style.FILL
            }
            canvas.drawCircle(iconCx, iconCy, iconR, badgeBg)

            val starPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.rgb(56, 189, 248)
                style = android.graphics.Paint.Style.FILL
            }
            val sr = iconR * 0.78f
            val ir = sr * 0.30f
            val starPath = android.graphics.Path().apply {
                moveTo(iconCx, iconCy - sr)
                lineTo(iconCx + ir, iconCy - ir)
                lineTo(iconCx + sr, iconCy)
                lineTo(iconCx + ir, iconCy + ir)
                lineTo(iconCx, iconCy + sr)
                lineTo(iconCx - ir, iconCy + ir)
                lineTo(iconCx - sr, iconCy)
                lineTo(iconCx - ir, iconCy - ir)
                close()
            }
            canvas.drawPath(starPath, starPaint)
        }

        val textX = left + padH + iconSize + gap
        val textBaseline = iconCy - (fm.ascent + fm.descent) / 2f
        canvas.drawText(cleanLabel, textX, textBaseline, textPaint)
        return out
    }

    private fun scaleBitmap(src: Bitmap, maxDim: Int): Bitmap {
        val w = src.width
        val h = src.height
        if (w <= maxDim && h <= maxDim) return src
        val ratio = w.toFloat() / h.toFloat()
        val targetW: Int
        val targetH: Int
        if (ratio >= 1f) {
            targetW = maxDim
            targetH = (maxDim / ratio).toInt().coerceAtLeast(1)
        } else {
            targetH = maxDim
            targetW = (maxDim * ratio).toInt().coerceAtLeast(1)
        }
        return Bitmap.createScaledBitmap(src, targetW, targetH, true)
    }
}
