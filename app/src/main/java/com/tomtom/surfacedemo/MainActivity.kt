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
import com.tomtom.sdk.location.GeoPoint
import com.tomtom.sdk.map.display.MapOptions
import com.tomtom.sdk.map.display.TomTomMap
import com.tomtom.sdk.map.display.camera.CameraOptions
import com.tomtom.sdk.map.display.ui.MapView
import com.tomtom.sdk.map.display.ui.currentlocation.CurrentLocationButton

class MainActivity : AppCompatActivity() {

    var mode: Int = 0

    lateinit var topMapView: MapView
    lateinit var bottomMapView: MapView
    lateinit var customSurfaceView: CustomSurfaceView

    lateinit var topMap: TomTomMap
    lateinit var bottomMap: TomTomMap

    private var virtualDisplay: VirtualDisplay? = null

//    lateinit var topFlingTester: AutoFlingTester
//    lateinit var bottomFlingTester: AutoFlingTester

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
//            topFlingTester = AutoFlingTester(
//                targetView = topMapView,
//                flingDirection = AutoFlingTester.FlingDirection.VERTICAL_UP,
//                flingVelocity = 5000f
//            )
        }

        if (mode and 2 != 0) {
            bottomMapView = MapView(this, opts)
            bottomMapView.currentLocationButton.visibilityPolicy = CurrentLocationButton.VisibilityPolicy.Invisible
            customSurfaceView = CustomSurfaceView(this) { _, event ->
                bottomMapView.onTouchEvent(event)
            }
            bottomContainer.addView(customSurfaceView, FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
            bottomMapView.onCreate(savedInstanceState)
            manageMapLifecycle(bottomMapView)
            bottomMapView.getMapAsync { map ->
                bottomMap = map
                bottomMap.moveCamera(CameraOptions(position = GeoPoint(52.376372, 4.908066), zoom = 14.0))
                bottomMap.showTrafficFlow()
                bottomMap.showTrafficIncidents()
            }
            customSurfaceView.holder.addCallback(object : SurfaceHolder.Callback {
                override fun surfaceCreated(holder: SurfaceHolder) {
                    if (virtualDisplay == null) {
                        setupVirtualDisplay(bottomContainer)
                    } else {
                        virtualDisplay?.surface = holder.surface
                    }
                }

                override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
                    println("surfaceChanged ${holder.surface} $format $width x $height")
                }

                override fun surfaceDestroyed(holder: SurfaceHolder) {
                    virtualDisplay?.surface = null
                }
            })
//            bottomFlingTester = AutoFlingTester(
//                targetView = customSurfaceView,
//                flingDirection = AutoFlingTester.FlingDirection.VERTICAL_UP,
//                flingVelocity = 5000f
//            )
        }

//        Handler(Looper.getMainLooper()).postDelayed({
//            if (mode and 1 != 0) {
//                topFlingTester.startTest()
//            }
//            if (mode and 2 != 0) {
//                bottomFlingTester.startTest()
//            }
//        }, 5000)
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
        if (mode and 2 != 0) {
            virtualDisplay?.release()
        }
        super.onDestroy()
    }
}
