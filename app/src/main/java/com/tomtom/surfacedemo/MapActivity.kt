package com.tomtom.surfacedemo

import android.os.Bundle
import android.widget.FrameLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.tomtom.sdk.map.display.MapOptions
import com.tomtom.sdk.map.display.TomTomMap
import com.tomtom.sdk.map.display.camera.CameraOptions
import com.tomtom.sdk.map.display.ui.MapView
import com.tomtom.sdk.map.display.ui.currentlocation.CurrentLocationButton
import com.tomtom.sdk.location.GeoPoint
import android.view.MotionEvent

class MapActivity : AppCompatActivity() {
    lateinit var topMapView: MapView
    lateinit var topMap: TomTomMap

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_map)

        val topContainer = findViewById<FrameLayout>(R.id.layout_top)

        val opts = MapOptions(
            mapKey = BuildConfig.TOMTOM_API_KEY,
            renderToTexture = false
        )

        topMapView = MapView(this, opts)
        topMapView.currentLocationButton.visibilityPolicy = CurrentLocationButton.VisibilityPolicy.Invisible
        topContainer.addView(topMapView, FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
        topMapView.onCreate(savedInstanceState)
        manageMapLifecycle(topMapView)
        topMapView.getMapAsync { map ->
            topMap = map
            topMap.moveCamera(CameraOptions(position = GeoPoint(52.376372, 4.908066), zoom = 14.0))
            topMap.showTrafficFlow()
            topMap.showTrafficIncidents()
        }

        TouchEventService.setActivity(this)
    }

    private fun manageMapLifecycle(mapView: MapView) {
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onDestroy(owner: LifecycleOwner) {
                super.onDestroy(owner)
                mapView.onDestroy()
                TouchEventService.setActivity(this@MapActivity)
            }

            override fun onPause(owner: LifecycleOwner) {
                super.onPause(owner)
                mapView.onPause()
            }

            override fun onResume(owner: LifecycleOwner) {
                super.onResume(owner)
                mapView.onResume()
            }

            override fun onStart(owner: LifecycleOwner) {
                super.onStart(owner)
                mapView.onStart()
            }

            override fun onStop(owner: LifecycleOwner) {
                super.onStop(owner)
                mapView.onStop()
            }
        })
    }

    fun forwardTouchEventToMapView(event: MotionEvent) {
        runOnUiThread {
            topMapView.onTouchEvent(event)
        }
    }
}