package com.tomtom.surfacedemo

import android.annotation.SuppressLint
import android.hardware.display.DisplayManager
import android.os.Bundle
import android.view.SurfaceHolder
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.tomtom.sdk.annotations.InternalTomTomSdkApi
import com.tomtom.sdk.init.TomTomSdk
import com.tomtom.sdk.location.GeoPoint
import com.tomtom.sdk.map.display.StandardDisplayEngine
import com.tomtom.sdk.map.display.TomTomMap
import com.tomtom.sdk.map.display.annotation.ExperimentalRendererApi
import com.tomtom.sdk.map.display.camera.InitialCameraOptions

@OptIn(ExperimentalRendererApi::class, InternalTomTomSdkApi::class)
class SurfaceActivity : AppCompatActivity() {

    @SuppressLint("RestrictedApi")
    lateinit var tomtomMap: TomTomMap

    @SuppressLint("RestrictedApi", "MissingInflatedId", "ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_surface)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val displayEngine = StandardDisplayEngine(application, BuildConfig.TOMTOM_API_KEY,
            TomTomSdk.sdkContext)
        val displayManager = application.getSystemService(DISPLAY_SERVICE) as DisplayManager
        val display = displayManager.getDisplay(display.displayId)
        val displayContext = application.createDisplayContext(display)
        val uiContext = displayContext.createWindowContext(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, null)
        val renderer = displayEngine.createRenderer(uiContext, InitialCameraOptions.LocationBased(
            GeoPoint(31.22477833482776, 121.45424554296852)
        ))

        val customSurfaceView = CustomSurfaceView(this) { _, event ->
            renderer.handleMotionEvent(event)
        }
        val container = findViewById<FrameLayout>(R.id.my_container)
        container.addView(customSurfaceView, FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)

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
            tomtomMap = map
            tomtomMap.showTrafficFlow()
            tomtomMap.showTrafficIncidents()
        }

    }
}