package com.tomtom.surfacedemo

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.tomtom.sdk.annotations.InternalTomTomSdkApi
import com.tomtom.sdk.common.configuration.buildSdkConfiguration
import com.tomtom.sdk.featuretoggle.InternalFeatureToggleApi
import com.tomtom.sdk.init.TomTomSdk

@OptIn(InternalTomTomSdkApi::class, InternalFeatureToggleApi::class)
class MenuActivity : AppCompatActivity() {
    @SuppressLint("WrongThread", "RestrictedApi")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sdkConfig = buildSdkConfiguration(application, BuildConfig.TOMTOM_API_KEY)
        TomTomSdk.initialize(application, sdkConfig)

        enableEdgeToEdge()
        setContentView(R.layout.activity_menu)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<Button>(R.id.btn_dual_display).setOnClickListener { _ ->
            launchMapDemo(3)
        }
        findViewById<Button>(R.id.btn_direct_display).setOnClickListener { _ ->
            launchMapDemo(1)
        }
        findViewById<Button>(R.id.btn_surface_display).setOnClickListener { _ ->
//            launchMapDemo(2)
            val intent = Intent(this, SurfaceActivity::class.java)
            startActivity(intent)
        }
        findViewById<Button>(R.id.btn_ipc_demo).setOnClickListener { _ ->
            val intent = Intent(this, MapActivity::class.java)
            startActivity(intent)
        }
    }

    private fun launchMapDemo(mode: Int) {
        val intent = Intent(this, MainActivity::class.java)
        intent.putExtra("mode", mode)
        startActivity(intent)
    }
}