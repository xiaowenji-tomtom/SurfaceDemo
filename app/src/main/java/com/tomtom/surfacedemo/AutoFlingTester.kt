package com.tomtom.surfacedemo

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AutoFlingTester(
    private val targetView: View,
    private val flingDirection: FlingDirection = FlingDirection.VERTICAL_DOWN,
    private val flingVelocity: Float = 1000f // pixels per second
) {

    init {
        targetView.requestFocusFromTouch()
    }

    enum class FlingDirection {
        VERTICAL_UP,
        VERTICAL_DOWN,
        HORIZONTAL_LEFT,
        HORIZONTAL_RIGHT
    }

    private val handler = Handler(Looper.getMainLooper())
    private var testJob: Job? = null

    companion object {
        private const val TEST_DURATION_MS = 20000L // 20 seconds
        private const val FLING_INTERVAL_MS = 2000L // Interval between flings
        private const val SWIPE_DURATION_MS = 100L // Duration of each swipe gesture
        private const val TOUCH_POINTS = 50 // Number of touch points in swipe
    }

    /**
     * Starts the auto fling test.
     * @param onComplete Callback invoked when the test is complete.
     */
    fun startTest(onComplete: () -> Unit = {}) {
        stopTest() // Ensure previous tests are stopped.

        testJob = GlobalScope.launch(Dispatchers.Main) {
            val startTime = SystemClock.elapsedRealtime()
            var flingCount = 0

            while (SystemClock.elapsedRealtime() - startTime < TEST_DURATION_MS) {
                performFling()
                flingCount++
                println("Performed fling #$flingCount at ${SystemClock.elapsedRealtime() - startTime}ms")

                delay(FLING_INTERVAL_MS)
            }

            println("Test completed. Total flings: $flingCount")
            onComplete()
        }
    }

    /**
     * Stops the ongoing fling test.
     */
    fun stopTest() {
        testJob?.cancel()
        testJob = null
    }

    /**
     * Executes a single fling gesture.
     */
    private suspend fun performFling() = withContext(Dispatchers.Main) {
        val viewLocation = IntArray(2)
        targetView.getLocationOnScreen(viewLocation)

        val viewWidth = targetView.width
        val viewHeight = targetView.height
        val centerX = viewLocation[0] + viewWidth / 2f
        val centerY = viewLocation[1] + viewHeight / 2f

        // Calculate start and end coordinates for the fling.
        val (startX, startY, endX, endY) = calculateFlingCoordinates(
            centerX, centerY, viewWidth, viewHeight
        )

        // Dispatch the swipe gesture with simulated velocity.
        dispatchSwipeGesture(startX, startY, endX, endY)
    }

    /**
     * Calculates the start and end coordinates based on the fling direction.
     */
    private fun calculateFlingCoordinates(
        centerX: Float,
        centerY: Float,
        viewWidth: Int,
        viewHeight: Int
    ): FlingCoordinates {
        val swipeDistance = when (flingDirection) {
            FlingDirection.VERTICAL_UP, FlingDirection.VERTICAL_DOWN -> flingVelocity * SWIPE_DURATION_MS / 1000
            FlingDirection.HORIZONTAL_LEFT, FlingDirection.HORIZONTAL_RIGHT -> flingVelocity * SWIPE_DURATION_MS / 1000
        }

        return when (flingDirection) {
            FlingDirection.VERTICAL_UP -> FlingCoordinates(
                centerX, centerY, centerX, centerY - swipeDistance
            )
            FlingDirection.VERTICAL_DOWN -> FlingCoordinates(
                centerX, centerY, centerX, centerY + swipeDistance
            )
            FlingDirection.HORIZONTAL_LEFT -> FlingCoordinates(
                centerX, centerY, centerX - swipeDistance, centerY
            )
            FlingDirection.HORIZONTAL_RIGHT -> FlingCoordinates(
                centerX, centerY, centerX + swipeDistance, centerY
            )
        }
    }

    /**
     * Dispatches touch events for a swipe gesture, simulating velocity.
     */
    private suspend fun dispatchSwipeGesture(
        startX: Float,
        startY: Float,
        endX: Float,
        endY: Float
    ) = withContext(Dispatchers.Main) {
        val startTime = SystemClock.uptimeMillis()
        val timePerPoint = SWIPE_DURATION_MS / TOUCH_POINTS

        // ACTION_DOWN
        var eventTime = startTime
        dispatchTouchEvent(
            MotionEvent.ACTION_DOWN,
            startX, startY,
            startTime, eventTime
        )
        println("Dispatched ACTION_DOWN at ($startX, $startY) $targetView")

        // ACTION_MOVE events for incremental steps
        for (i in 1 until TOUCH_POINTS) {
            val progress = i.toFloat() / TOUCH_POINTS
            val x = startX + (endX - startX) * progress
            val y = startY + (endY - startY) * progress
            eventTime = startTime + (timePerPoint * i)

            dispatchTouchEvent(
                MotionEvent.ACTION_MOVE,
                x, y,
                startTime, eventTime
            )

            delay(timePerPoint / 2) // Smooth delay between move events
        }
        println("Dispatched ACTION_MOVE to ($endX, $endY) $targetView")

        // ACTION_UP to complete the gesture
        eventTime = startTime + SWIPE_DURATION_MS
        dispatchTouchEvent(
            MotionEvent.ACTION_UP,
            endX, endY,
            startTime, eventTime
        )
        println("Dispatched ACTION_UP at ($endX, $endY) $targetView")
    }

    /**
     * Dispatches a single touch event to the target view.
     */
    private fun dispatchTouchEvent(
        action: Int,
        x: Float,
        y: Float,
        downTime: Long,
        eventTime: Long
    ) {
        val event = MotionEvent.obtain(
            downTime,
            eventTime,
            action,
            x,
            y,
            0
        )

        // Set the source to touchscreen.
        event.source = android.view.InputDevice.SOURCE_TOUCHSCREEN

        // Post the event to the target view.
        handler.post {
            targetView.dispatchTouchEvent(event)
        }

        event.recycle()
    }

    private data class FlingCoordinates(
        val startX: Float,
        val startY: Float,
        val endX: Float,
        val endY: Float
    )
}
