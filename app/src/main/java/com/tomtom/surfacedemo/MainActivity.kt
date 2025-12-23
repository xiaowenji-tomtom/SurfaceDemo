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
import com.tomtom.sdk.map.display.MapOptions
import com.tomtom.sdk.map.display.TomTomMap
import com.tomtom.sdk.map.display.ui.MapView
import com.tomtom.sdk.map.display.ui.currentlocation.CurrentLocationButton
import com.tomtom.sdk.routing.online.OnlineRoutePlanner
import com.tomtom.sdk.routing.options.Itinerary
import com.tomtom.sdk.routing.options.RouteInformationMode
import com.tomtom.sdk.routing.options.RoutePlanningOptions
import com.tomtom.sdk.routing.options.calculation.AlternativeRoutesOptions
import com.tomtom.sdk.routing.options.guidance.ExtendedSections
import com.tomtom.sdk.routing.options.guidance.GuidanceOptions
import com.tomtom.sdk.routing.options.guidance.RoadShieldReferences
import com.tomtom.sdk.datamanagement.navigationtile.NavigationTileStore
import com.tomtom.sdk.datamanagement.navigationtile.NavigationTileStoreConfiguration
import com.tomtom.sdk.navigation.online.Configuration
import com.tomtom.sdk.navigation.online.OnlineTomTomNavigationFactory
import java.util.Date
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import com.tomtom.sdk.map.display.route.RouteOptions
import com.tomtom.sdk.location.mapmatched.MapMatchedLocationProvider
import com.tomtom.sdk.location.simulation.SimulationLocationProvider
import com.tomtom.sdk.location.simulation.strategy.InterpolationStrategy
import com.tomtom.sdk.location.GeoLocation
import com.tomtom.sdk.location.LocationProvider
import com.tomtom.sdk.location.OnLocationUpdateListener
import com.tomtom.sdk.location.android.AndroidLocationProvider
import com.tomtom.sdk.location.android.AndroidLocationProviderConfig
import com.tomtom.quantity.Distance
import com.tomtom.quantity.Speed
import com.tomtom.sdk.navigation.TomTomNavigation
import com.tomtom.sdk.navigation.ProgressUpdatedListener
import com.tomtom.sdk.routing.RoutePlanningCallback
import com.tomtom.sdk.routing.RoutePlanningResponse
import com.tomtom.sdk.routing.RoutingFailure
import com.tomtom.sdk.routing.route.Route
import com.tomtom.sdk.map.display.camera.CameraOptions
import com.tomtom.sdk.map.display.camera.CameraTrackingMode
import com.tomtom.sdk.map.display.location.LocationMarkerOptions
import com.tomtom.sdk.navigation.RoutePlan
import com.tomtom.sdk.navigation.NavigationOptions
import com.tomtom.sdk.navigation.RouteAddedListener
import com.tomtom.sdk.navigation.RouteAddedReason
import com.tomtom.sdk.map.display.route.Instruction
import com.tomtom.sdk.navigation.guidance.InstructionPhase
import com.tomtom.sdk.navigation.guidance.instruction.GuidanceInstruction
import com.tomtom.sdk.location.GeoPoint
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.TextView
import android.view.ViewGroup
import android.graphics.Color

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

        val configuration = android.content.res.Configuration(this.resources.configuration)
        configuration.densityDpi = 320
        val context = this.createConfigurationContext(configuration)

        if (mode and 1 != 0) {
            topMapView = MapView(context, opts)
            topMapView.currentLocationButton.visibilityPolicy = CurrentLocationButton.VisibilityPolicy.Invisible
            topContainer.addView(topMapView, FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
            val textView = TextView(this).apply {
                layoutParams = ViewGroup.LayoutParams(WRAP_CONTENT, WRAP_CONTENT)
                text = "Direct Rendering"
                setTextColor(Color.BLACK)
                setBackgroundColor(Color.YELLOW)
            }
            topContainer.addView(textView)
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
            bottomMapView = MapView(context, opts)
            bottomMapView.currentLocationButton.visibilityPolicy = CurrentLocationButton.VisibilityPolicy.Invisible
            customSurfaceView = CustomSurfaceView(this) { _, event ->
                bottomMapView.onTouchEvent(event)
            }
            bottomContainer.addView(customSurfaceView, FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
            val textView = TextView(this).apply {
                layoutParams = ViewGroup.LayoutParams(WRAP_CONTENT, WRAP_CONTENT)
                text = "Virtual Display"
                setTextColor(Color.BLACK)
                setBackgroundColor(Color.YELLOW)
            }
            bottomContainer.addView(textView)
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

        startNavigation()
    }

    private val tileStore: NavigationTileStore by lazy {
        NavigationTileStore.create(this, NavigationTileStoreConfiguration(BuildConfig.TOMTOM_API_KEY))
    }

    lateinit var navigation: TomTomNavigation

    private val progressUpdatedListener = ProgressUpdatedListener {
        println("progress update: $it")
    }

    private fun startNavigation() {
        val routePlanner = OnlineRoutePlanner.create(this, BuildConfig.TOMTOM_API_KEY)
        val origin = GeoPoint(52.376372, 4.908066)
        val destination = GeoPoint(52.35431565529639, 4.84742157617968)
        val routePlanningOptions = RoutePlanningOptions(
            itinerary = Itinerary(origin, destination),
            mode = RouteInformationMode.Complete,
            guidanceOptions = GuidanceOptions(extendedSections = ExtendedSections.All, roadShieldReferences = RoadShieldReferences.All)
        )
        routePlanner.planRoute(routePlanningOptions, object : RoutePlanningCallback {
            override fun onRoutePlanned(route: Route) {
                println("route: $route")
                Thread.sleep(30 * 1000)
                runOnUiThread {
                    val base = Date().time
                    val strategy = InterpolationStrategy(
                        locations = route.geometry.withIndex().map { GeoLocation(it.value, time = base + it.index * 2000) },
                        startDelay = 1.seconds,
                        broadcastDelay = 200.milliseconds,
                        currentSpeed = Speed.metersPerSecond(60)
                    )
                    val simuLocationProvider = SimulationLocationProvider.create(strategy)
                    simuLocationProvider.enable()

                    navigation = OnlineTomTomNavigationFactory.create(Configuration(this@MainActivity, tileStore, simuLocationProvider, routePlanner))
                    navigation.addProgressUpdatedListener(progressUpdatedListener)
                    navigation.addRouteAddedListener(routeAddedListener)

                    val routePlan = RoutePlan(route, routePlanningOptions)
                    val navigationOptions = NavigationOptions(routePlan)
                    navigation.start(navigationOptions)
                    val mmLocationProvider = MapMatchedLocationProvider(navigation)
                    mmLocationProvider.enable()

                    if (mode and 1 != 0) {
                        topMap.cameraTrackingMode = CameraTrackingMode.FollowRouteDirection
                        topMap.enableLocationMarker(LocationMarkerOptions(LocationMarkerOptions.Type.Chevron))
                        topMap.setLocationProvider(mmLocationProvider)
                    }
                    if (mode and 2 != 0) {
                        bottomMap.cameraTrackingMode = CameraTrackingMode.FollowRouteDirection
                        bottomMap.enableLocationMarker(LocationMarkerOptions(LocationMarkerOptions.Type.Chevron))
                        bottomMap.setLocationProvider(mmLocationProvider)
                    }
                }
            }

            override fun onFailure(failure: RoutingFailure) {

            }

            override fun onSuccess(result: RoutePlanningResponse) {
                println("route planning success")
            }
        })
    }

    private val routeAddedListener by lazy {
        RouteAddedListener { route, _, routeAddedReason ->
            if (routeAddedReason !is RouteAddedReason.NavigationStarted) {
                drawRoute(
                    route = route,
                    color = RouteOptions.DEFAULT_COLOR,
                    withDepartureMarker = false,
                    withZoom = false
                )
            }
        }
    }

    private fun drawRoute(
        route: Route,
        color: Int = RouteOptions.DEFAULT_COLOR,
        withDepartureMarker: Boolean = true,
        withZoom: Boolean = true
    ) {
        val instructions = route.legs
            .flatMap { routeLeg -> routeLeg.instructions }
            .map {
                Instruction(
                    routeOffset = it.routeOffset
                )
            }
        val routeOptions = RouteOptions(
            geometry = route.geometry,
            destinationMarkerVisible = true,
            departureMarkerVisible = withDepartureMarker,
            instructions = instructions,
            routeOffset = route.routePoints.map { it.routeOffset },
            color = color,
            tag = route.id.toString()
        )
        topMap.addRoute(routeOptions)
        bottomMap.addRoute(routeOptions)
        if (withZoom) {
            topMap.zoomToRoutes(100)
            bottomMap.zoomToRoutes(100)
        }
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
