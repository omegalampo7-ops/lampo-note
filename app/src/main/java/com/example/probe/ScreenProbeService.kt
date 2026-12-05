package com.example.probe

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Build
import android.os.SystemClock
import android.util.Log
import android.view.Display
import android.view.accessibility.AccessibilityEvent
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Answers three questions about an app-declared accessibility service on the CI emulator:
 * 1. does it connect at all once adb turns it on, and with which capabilities,
 * 2. does takeScreenshot hand back a real bitmap on API 34, and how long it takes,
 * 3. is that bitmap the foreground activity (the solid green ProbeActivity) rather than
 *    anything belonging to this app's own screens.
 */
class ScreenProbeService : AccessibilityService() {

    companion object {
        private const val TAG = "ScreenProbeService"
        private const val PROBE_GREEN = "#00C853"
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {}

    override fun onServiceConnected() {
        super.onServiceConnected()
        val info = serviceInfo
        val caps = info?.capabilities ?: -1
        Log.i(TAG, "PROBE step1 connected=true capabilities=$caps")
        Log.i(
            TAG,
            "PROBE step1 canTakeScreenshot=" +
                ((caps and AccessibilityServiceInfo.CAPABILITY_CAN_TAKE_SCREENSHOT) != 0)
        )
        Log.i(
            TAG,
            "PROBE step1 canRetrieveWindowContent=" +
                ((caps and AccessibilityServiceInfo.CAPABILITY_CAN_RETRIEVE_WINDOW_CONTENT) != 0)
        )
        Thread { runProbe() }.start()
    }

    private fun runProbe() {
        try {
            Thread.sleep(5000)
        } catch (e: InterruptedException) {
            return
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            Log.i(TAG, "PROBE step2 result=NO_API sdk=" + Build.VERSION.SDK_INT)
            return
        }
        val latch = CountDownLatch(1)
        val start = SystemClock.elapsedRealtime()
        var shot: Bitmap? = null
        takeScreenshot(Display.DEFAULT_DISPLAY, mainExecutor, object : TakeScreenshotCallback {
            override fun onSuccess(screenshot: ScreenshotResult) {
                val elapsed = SystemClock.elapsedRealtime() - start
                Log.i(TAG, "PROBE step2 callback=success elapsedMs=$elapsed")
                try {
                    shot = Bitmap.wrapHardwareBuffer(screenshot.hardwareBuffer, screenshot.colorSpace)
                        ?.copy(Bitmap.Config.ARGB_8888, false)
                } catch (e: Throwable) {
                    Log.i(TAG, "PROBE step2 wrap_error=" + e.javaClass.simpleName + ": " + e.message)
                }
                try {
                    screenshot.hardwareBuffer.close()
                } catch (e: Throwable) {
                    Log.i(TAG, "PROBE step2 close_error=" + e.message)
                }
                latch.countDown()
            }

            override fun onFailure(errorCode: Int) {
                val elapsed = SystemClock.elapsedRealtime() - start
                Log.i(TAG, "PROBE step2 callback=failure errorCode=$errorCode elapsedMs=$elapsed")
                latch.countDown()
            }
        })
        val awaited = try {
            latch.await(20, TimeUnit.SECONDS)
        } catch (e: InterruptedException) {
            false
        }
        Log.i(TAG, "PROBE step2 awaited=$awaited")
        val bmp = shot
        if (bmp == null) {
            Log.i(TAG, "PROBE step2 result=NULL")
            return
        }
        Log.i(TAG, "PROBE step2 result=OK width=" + bmp.width + " height=" + bmp.height)

        try {
            val file = File(getExternalFilesDir(null), "probe-shot.png")
            FileOutputStream(file).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            Log.i(TAG, "PROBE step3 png=" + file.absolutePath + " bytes=" + file.length())
        } catch (e: Throwable) {
            Log.i(TAG, "PROBE step3 png_error=" + e.message)
        }

        val w = bmp.width
        val h = bmp.height
        val centre = bmp.getPixel(w / 2, h / 2)
        Log.i(TAG, "PROBE step3 centre=#" + Integer.toHexString(centre))

        var green = 0
        var samples = 0
        var y = 0
        while (y < h) {
            var x = 0
            while (x < w) {
                val c = bmp.getPixel(x, y)
                samples++
                val r = Color.red(c)
                val g = Color.green(c)
                val b = Color.blue(c)
                if (g > 150 && r < 90 && b < 130) green++
                x += 8
            }
            y += 8
        }
        val pct = if (samples == 0) 0 else green * 100 / samples
        Log.i(TAG, "PROBE step3 greenPercent=$pct samples=$samples expectColour=$PROBE_GREEN")

        val marker = bmp.getPixel((w * 0.15f).toInt(), (h * 0.12f).toInt())
        val markerWhite = Color.red(marker) > 240 && Color.green(marker) > 240 && Color.blue(marker) > 240
        Log.i(TAG, "PROBE step3 markerPixel=#" + Integer.toHexString(marker) + " markerWhite=$markerWhite")

        val looksRight = pct > 60 && markerWhite
        Log.i(TAG, "PROBE step3 foreground_match=$looksRight")
        Log.i(TAG, "PROBE result=DONE")
    }
}
