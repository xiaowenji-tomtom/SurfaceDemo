package com.tomtom.surfacedemo

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.ViewTreeObserver
import android.view.WindowManager
import android.view.SurfaceHolder
import android.widget.FrameLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.tomtom.sdk.init.TomTomSdk
import com.tomtom.sdk.annotations.InternalTomTomSdkApi
import com.tomtom.sdk.location.GeoPoint
import com.tomtom.sdk.map.display.MapOptions
import com.tomtom.sdk.map.display.StandardDisplayEngine
import com.tomtom.sdk.map.display.TomTomMap
import com.tomtom.sdk.map.display.annotation.ExperimentalRendererApi
import com.tomtom.sdk.map.display.camera.CameraOptions
import com.tomtom.sdk.map.display.camera.InitialCameraOptions
import com.tomtom.sdk.map.display.ui.MapView
import com.tomtom.sdk.map.display.ui.currentlocation.CurrentLocationButton

@OptIn(ExperimentalRendererApi::class, InternalTomTomSdkApi::class)
class MainActivity : AppCompatActivity() {

    var mode: Int = 0

    lateinit var topMapView: MapView
    lateinit var customSurfaceView: CustomSurfaceView

    lateinit var topMap: TomTomMap
    lateinit var bottomMap: TomTomMap

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        mode = intent.getIntExtra("mode", 0)
        assert(mode in 1..3)

        val topContainer = findViewById<FrameLayout>(R.id.layout_top)
        val bottomContainer = findViewById<FrameLayout>(R.id.layout_bottom)

        val opts = MapOptions(
            mapKey = BuildConfig.TOMTOM_API_KEY,
            renderToTexture = false
        )

        if (mode and 1 != 0) {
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
        }

        if (mode and 2 != 0) {
            val displayEngine = StandardDisplayEngine(application, BuildConfig.TOMTOM_API_KEY, TomTomSdk.sdkContext)
            val displayManager = application.getSystemService(DISPLAY_SERVICE) as DisplayManager
            val display = displayManager.getDisplay(display.displayId)
            val displayContext = application.createDisplayContext(display)
            val uiContext = displayContext.createWindowContext(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, null)
            val renderer = displayEngine.createRenderer(uiContext, InitialCameraOptions.LocationBased(
                GeoPoint(52.376372, 4.908066)
            ))

            val customSurfaceView = CustomSurfaceView(this) { _, event ->
                renderer.handleMotionEvent(event)
            }
            bottomContainer.addView(customSurfaceView, FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)

            customSurfaceView.holder.addCallback(object : SurfaceHolder.Callback {
                override fun surfaceCreated(holder: SurfaceHolder) {
                    renderer.attach(holder.surface)
                }

                override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
                    renderer.setSurfaceParameters(format, width, height)
                }

                override fun surfaceDestroyed(holder: SurfaceHolder) {
                    renderer.detach()
                }
            })

            renderer.getMapAsync { map ->
                bottomMap = map
                bottomMap.moveCamera(CameraOptions(position = GeoPoint(52.376372, 4.908066), zoom = 14.0))
                bottomMap.showTrafficFlow()
                bottomMap.showTrafficIncidents()
            }
        }
    }

    private fun manageMapLifecycle(mapView: MapView) {
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onDestroy(owner: LifecycleOwner) {
                super.onDestroy(owner)
                mapView.onDestroy()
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

    override fun onDestroy() {
        super.onDestroy()
    }
}
