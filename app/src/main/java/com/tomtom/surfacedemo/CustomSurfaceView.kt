package com.tomtom.surfacedemo

import android.content.Context
import android.view.MotionEvent
import android.view.SurfaceView

class CustomSurfaceView(
    context: Context,
    val touchListener: OnTouchListener
): SurfaceView(context) {

    override fun onTouchEvent(event: MotionEvent): Boolean {
        return touchListener.onTouch(this, event)
    }

}