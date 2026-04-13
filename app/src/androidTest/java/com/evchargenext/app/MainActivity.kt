package com.evchargenext.app // Fixed package declaration

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.preference.PreferenceManager
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

class MainActivity : AppCompatActivity() {

    // Lateinit is fine, but we will
    //  initialization in lifecycle methods
    private lateinit var map: MapView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // BUG FIX 1: Load configuration BEFORE layout inflation
        // Osmdroid needs this to handle tile caching and user-agent requirements
        val ctx = applicationContext
        Configuration.getInstance().load(ctx, PreferenceManager.getDefaultSharedPreferences(ctx))

        // BUG FIX 2: Explicitly set User Agent to prevent being blocked by OSM servers
        Configuration.getInstance().userAgentValue = packageName

        setContentView(R.layout.activity_map)

        // BUG FIX 3: Initialize MapView
        // Ensure your activity_map.xml has: <org.osmdroid.views.MapView android:id="@+id/map" ... />
        map = findViewById(R.id.map)
        map.setMultiTouchControls(true)

        val mapController = map.controller
        mapController.setZoom(15.0)

        // Set focus to Chennai
        val startPoint = GeoPoint(13.0827, 80.2707)
        mapController.setCenter(startPoint)

        // BUG FIX 4: Add Marker and Invalidate
        val startMarker = Marker(map)
        startMarker.position = startPoint
        startMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        startMarker.title = "Chennai EV Station"
        map.overlays.add(startMarker)

        // Force map to redraw the marker
        map.invalidate()
    }

    // BUG FIX 5: Mandatory Lifecycle Management with Initialization Checks
    // This prevents UninitializedPropertyAccessException if the app is closed quickly
    override fun onResume() {
        super.onResume()
        if (this::map.isInitialized) {
            map.onResume()
        }
    }

    override fun onPause() {
        super.onPause()
        if (this::map.isInitialized) {
            map.onPause()
        }
    }
}