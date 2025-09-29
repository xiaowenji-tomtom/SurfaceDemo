package com.tomtom.surfacedemo

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.os.Bundle
import android.view.ViewTreeObserver
import android.view.WindowManager
import android.view.SurfaceHolder
import android.widget.FrameLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.tomtom.sdk.location.GeoPoint
import com.tomtom.sdk.map.display.MapOptions
import com.tomtom.sdk.map.display.TomTomMap
import com.tomtom.sdk.map.display.camera.CameraOptions
import com.tomtom.sdk.map.display.ui.MapView
import com.tomtom.sdk.map.display.ui.currentlocation.CurrentLocationButton

class MainActivity : AppCompatActivity() {

    lateinit var topMapView: MapView
    lateinit var bottomMapView: MapView
    lateinit var customSurfaceView: CustomSurfaceView

    lateinit var topMap: TomTomMap
    lateinit var bottomMap: TomTomMap

    private var virtualDisplay: VirtualDisplay? = null

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val topContainer = findViewById<FrameLayout>(R.id.layout_top)
        val bottomContainer = findViewById<FrameLayout>(R.id.layout_bottom)

        val opts = MapOptions(
            mapKey = BuildConfig.TOMTOM_API_KEY,
            renderToTexture = false
        )
        topMapView = MapView(this, opts)
        topMapView.currentLocationButton.visibilityPolicy = CurrentLocationButton.VisibilityPolicy.Invisible
        topContainer.addView(topMapView, FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)

        bottomMapView = MapView(this, opts)
        bottomMapView.currentLocationButton.visibilityPolicy = CurrentLocationButton.VisibilityPolicy.Invisible
        customSurfaceView = CustomSurfaceView(this) { _, event ->
            bottomMapView.onTouchEvent(event)
        }
        bottomContainer.addView(customSurfaceView, FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)

        topMapView.onCreate(savedInstanceState)
        bottomMapView.onCreate(savedInstanceState)

        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onDestroy(owner: LifecycleOwner) {
                super.onDestroy(owner)
                topMapView.onDestroy()
                bottomMapView.onDestroy()
            }

            override fun onPause(owner: LifecycleOwner) {
                super.onPause(owner)
                topMapView.onPause()
                bottomMapView.onPause()
            }

            override fun onResume(owner: LifecycleOwner) {
                super.onResume(owner)
                topMapView.onResume()
                bottomMapView.onResume()
            }

            override fun onStart(owner: LifecycleOwner) {
                super.onStart(owner)
                topMapView.onStart()
                bottomMapView.onStart()
            }

            override fun onStop(owner: LifecycleOwner) {
                super.onStop(owner)
                topMapView.onStop()
                bottomMapView.onStop()
            }
        })

        topMapView.getMapAsync { map ->
            topMap = map
            topMap.moveCamera(CameraOptions(position = GeoPoint(52.376372, 4.908066), zoom = 14.0))
            topMap.showTrafficFlow()
            topMap.showTrafficIncidents()
        }
        bottomMapView.getMapAsync { map ->
            bottomMap = map
            bottomMap.moveCamera(CameraOptions(position = GeoPoint(52.376372, 4.908066), zoom = 14.0))
            bottomMap.showTrafficFlow()
            bottomMap.showTrafficIncidents()
        }

        customSurfaceView.holder.addCallback(object : SurfaceHolder.Callback {
            override fun surfaceCreated(holder: SurfaceHolder) {
                setupVirtualDisplay(bottomContainer)
            }

            override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {

            }

            override fun surfaceDestroyed(holder: SurfaceHolder) {

            }
        })
    }

    private fun setupVirtualDisplay(bottomContainer: FrameLayout) {
        val displayManager = getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
        virtualDisplay = displayManager.createVirtualDisplay(
            "VD",
            bottomContainer.width,
            bottomContainer.height,
            resources.displayMetrics.densityDpi,
            customSurfaceView.holder.surface,
            0
        )

        val virtualDisplayContext = createDisplayContext(virtualDisplay!!.display)
        val windowManager = virtualDisplayContext.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        windowManager.addView(bottomMapView, WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            0,
            0,
            WindowManager.LayoutParams.TYPE_PRIVATE_PRESENTATION,
            WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
            PixelFormat.OPAQUE,
        ))
    }

    override fun onDestroy() {
        super.onDestroy()
        topMapView.onDestroy()
        bottomMapView.onDestroy()
        virtualDisplay?.release()
    }
}
