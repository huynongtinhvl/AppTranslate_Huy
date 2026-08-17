package com.example.translatorappproject.utils

import android.content.res.Resources
import android.view.MotionEvent
import kotlin.math.abs

/**
 * Helper class to block swipe-up gestures from the navigation bar area.
 * This prevents accidental navigation bar triggers during ad display.
 *
 * Usage:
 * ```
 * class MyActivity : AppCompatActivity() {
 *     private val swipeBlocker = SwipeUpGestureBlocker()
 *
 *     override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
 *         if (swipeBlocker.shouldBlockEvent(ev, resources)) {
 *             return true
 *         }
 *         return super.dispatchTouchEvent(ev)
 *     }
 * }
 * ```
 */
class SwipeUpGestureBlocker {

    private var startX = 0f
    private var startY = 0f
    private var isBlockingGesture = false

    /**
     * Check if the touch event should be blocked.
     * Blocks swipe-up gestures that start from the navigation bar area
     * to prevent ViewPager from scrolling when user tries to show system navigation.
     *
     * @param ev The motion event to check
     * @param resources Resources to get display metrics
     * @param enabled Whether blocking is enabled
     * @return true if the event should be blocked, false otherwise
     */
    fun shouldBlockEvent(ev: MotionEvent?, resources: Resources, enabled: Boolean = true): Boolean {
        if (!enabled || ev == null) {
            return false
        }

        val screenHeight = Resources.getSystem().displayMetrics.heightPixels
        val navBarHeightThreshold = 48 * resources.displayMetrics.density * 2

        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                startY = ev.y
                startX = ev.x
                isBlockingGesture = startY > screenHeight - navBarHeightThreshold
            }

            MotionEvent.ACTION_MOVE -> {
                if (isBlockingGesture) {
                    val diffY = startY - ev.y
                    val diffX = abs(ev.x - startX)
                    if (diffY > CLICK_THRESHOLD && diffY > diffX) {
                        return true
                    }
                }
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                val wasBlocking = isBlockingGesture
                isBlockingGesture = false
                if (wasBlocking) {
                    val diffY = startY - ev.y
                    val diffX = abs(ev.x - startX)
                    if (diffY > CLICK_THRESHOLD && diffY > diffX) {
                        return true
                    }
                }
            }
        }
        return false
    }

    companion object {
        private const val CLICK_THRESHOLD = 100
    }
}