package com.mindful.scroll

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Display
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast

class ScrollService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var prefs: Prefs
    private var filter: NsfwFilter? = null
    private var onVideo = 0      // seconds since our last swipe
    private var autoCount = 0    // auto swipes since last check-in
    private var lastSkip = 0L

    private val tick = object : Runnable {
        override fun run() {
            step()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onServiceConnected() {
        prefs = Prefs(this)
        filter = NsfwFilter.load(this)
        handler.removeCallbacks(tick)
        handler.post(tick)
    }

    private fun currentApp() = rootInActiveWindow?.packageName?.toString() ?: ""

    private fun step() {
        val app = currentApp()
        if (!prefs.allowed(app)) { onVideo = 0; return }

        prefs.usedToday = prefs.usedToday + 1
        if (prefs.usedToday >= prefs.number("limit", 30) * 60) {
            stopAndReflect("Your time for today is finished.")
            return
        }

        if (hasBlockedWord(rootInActiveWindow, 0)) { skip(); return }
        checkImage()

        if (!prefs.flag("auto", false)) return
        onVideo++
        if (onVideo >= prefs.number("interval", 20)) {
            swipeUp()
            autoCount++
            if (autoCount >= prefs.number("checkin", 15)) {
                autoCount = 0
                stopAndReflect("Check-in: are you still choosing this?")
            }
        }
    }

    private fun hasBlockedWord(node: AccessibilityNodeInfo?, depth: Int): Boolean {
        if (node == null || depth > 30 || !node.isVisibleToUser) return false
        val text = "${node.text ?: ""} ${node.contentDescription ?: ""}".lowercase()
        val tokens = text.split(Regex("[^\\p{L}\\p{N}]+")).toSet()
        if (prefs.words.lowercase().split(",").any { it.trim().isNotEmpty() && it.trim() in tokens }) return true
        for (i in 0 until node.childCount) {
            if (hasBlockedWord(node.getChild(i), depth + 1)) return true
        }
        return false
    }

    private fun checkImage() {
        val ai = filter ?: return
        takeScreenshot(Display.DEFAULT_DISPLAY, mainExecutor, object : TakeScreenshotCallback {
            override fun onSuccess(result: ScreenshotResult) {
                val buffer = result.hardwareBuffer
                val bitmap = Bitmap.wrapHardwareBuffer(buffer, result.colorSpace)
                    ?.copy(Bitmap.Config.ARGB_8888, false)
                buffer.close()
                if (bitmap != null && prefs.allowed(currentApp()) &&
                    ai.isUnsafe(bitmap, prefs.number("strict", 5))) skip()
            }
            override fun onFailure(errorCode: Int) {}
        })
    }

    private fun skip() {
        val now = SystemClock.elapsedRealtime()
        if (now - lastSkip < 1500) return
        lastSkip = now
        swipeUp()
        Toast.makeText(this, "Skipped by your filter", Toast.LENGTH_SHORT).show()
    }

    private fun swipeUp() {
        onVideo = 0
        val m = resources.displayMetrics
        val path = Path().apply {
            moveTo(m.widthPixels * 0.5f, m.heightPixels * 0.75f)
            lineTo(m.widthPixels * 0.5f, m.heightPixels * 0.25f)
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 250))
            .build()
        dispatchGesture(gesture, null, null)
    }

    private fun stopAndReflect(message: String) {
        onVideo = 0
        performGlobalAction(GLOBAL_ACTION_HOME)
        startActivity(Intent(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            .putExtra("message", message))
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    override fun onDestroy() {
        handler.removeCallbacks(tick)
        filter?.close()
        super.onDestroy()
    }
}
