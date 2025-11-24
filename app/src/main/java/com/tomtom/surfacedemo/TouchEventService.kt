package com.tomtom.surfacedemo

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import android.view.InputDevice.SOURCE_TOUCHSCREEN
import android.view.MotionEvent
import java.lang.ref.WeakReference


class TouchEventService: Service() {
    companion object {
        // Weak reference to avoid memory leaks
        private var mapActivityRef: WeakReference<MapActivity>? = null

        // Setter for activity reference
        fun setActivity(activity: MapActivity?) {
            mapActivityRef = if (activity != null) WeakReference(activity) else null
        }
    }

    // Implement the AIDL interface using the generated Stub
    private val binder = object : ITouchEventService.Stub() {
        override fun sendTouchEvent(
            action: Int,
            eventTime: Long,
            downTime: Long,
            xCoords: FloatArray,
            yCoords: FloatArray,
            pointerIds: IntArray,
            pointerCount: Int
        ) {
            Log.d("TouchEventService", "Received MotionEvent with $pointerCount pointers: action=$action")

            // Construct a MotionEvent for multi-touch
            val properties = Array(pointerCount) { i ->
                MotionEvent.PointerProperties().apply {
                    id = pointerIds[i]
                    toolType = MotionEvent.TOOL_TYPE_FINGER
                }
            }

            val coords = Array(pointerCount) { i ->
                MotionEvent.PointerCoords().apply {
                    x = xCoords[i]
                    y = yCoords[i]
                    pressure = 1.0f
                    size = 1.0f
                }
            }

            val motionEvent = MotionEvent.obtain(
                downTime,
                eventTime,
                action,
                pointerCount,
                properties,
                coords,
                0, // Meta state
                0, // Button state
                1.0f, // X precision
                1.0f, // Y precision
                0, // Device ID
                0, // Edge flags
                SOURCE_TOUCHSCREEN,
                0 // Flags
            )

            // Forward the MotionEvent to MapActivity
            val activity = mapActivityRef?.get()
            if (activity != null) {
                activity.forwardTouchEventToMapView(motionEvent)
                Log.d("TouchEventService", "MotionEvent forwarded to MapActivity")
            } else {
                Log.e("TouchEventService", "MapActivity reference is null")
            }
        }

    }

    override fun onBind(intent: Intent?): IBinder {
        Log.d("TouchEventService", "Service bound")
        return binder
    }
}