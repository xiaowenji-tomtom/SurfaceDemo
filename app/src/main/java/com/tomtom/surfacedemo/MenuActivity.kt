package com.tomtom.surfacedemo

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MenuActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
            launchMapDemo(2)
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