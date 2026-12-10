package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import androidx.test.core.app.ApplicationProvider
import com.example.util.ImageUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Shree Ji AI", appName)
  }

  @Test
  fun `applyAppWatermark draws small corner badge without resizing photo`() {
    val src = Bitmap.createBitmap(512, 512, Bitmap.Config.ARGB_8888)
    src.eraseColor(Color.WHITE)

    val watermarked = ImageUtils.applyAppWatermark(src, null, "Shree Ji AI")
    assertEquals(512, watermarked.width)
    assertEquals(512, watermarked.height)
    // Top-left remains untouched white
    assertEquals(Color.WHITE, watermarked.getPixel(20, 20))
    // Bottom-right corner inside the pill margin is watermarked
    assertNotEquals(Color.WHITE, watermarked.getPixel(480, 490))

    val logo = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.CYAN) }
    val withCustomLogo = ImageUtils.applyAppWatermark(src, logo, "Shree Ji AI")
    assertEquals(512, withCustomLogo.width)
    assertNotEquals(Color.WHITE, withCustomLogo.getPixel(480, 490))
  }
}
