package com.ambient.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ambient.R
import com.ambient.adapters.PlacesAdapter
import com.ambient.data.Place
import com.ambient.viewmodel.MainViewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.chip.Chip

class MainActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var viewModel: MainViewModel
    private lateinit var recyclerView: RecyclerView
    private var googleMap: GoogleMap? = null
    private val LOCATION_PERMISSION_CODE = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setupUI()
        setupViewModel()
        checkLocationPermission()
    }

    private fun setupUI() {
        recyclerView = findViewById(R.id.placesRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        findViewById<Chip>(R.id.chipIndoor).setOnCheckedChangeListener { _, isChecked ->
            viewModel.toggleCategory("INDOOR", isChecked)
        }
        findViewById<Chip>(R.id.chipOutdoor).setOnCheckedChangeListener { _, isChecked ->
            viewModel.toggleCategory("OUTDOOR", isChecked)
        }
    }

    private fun setupViewModel() {
        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        // Observe location
        viewModel.location.observe(this) { location ->
            location?.let {
                val userLatLng = LatLng(it.latitude, it.longitude)
                googleMap?.moveCamera(CameraUpdateFactory.newLatLngZoom(userLatLng, 14f))
                viewModel.fetchPlaces(it.latitude, it.longitude)
            }
        }

        // Observe filtered places
        viewModel.filteredPlaces.observe(this) { places ->
            recyclerView.adapter = PlacesAdapter(places)
            updateMapMarkers(places)
        }
    }

    private fun updateMapMarkers(places: List<Place>) {
        googleMap?.clear()
        for (place in places) {
            val latLng = LatLng(place.geometry.location.lat, place.geometry.location.lng)
            googleMap?.addMarker(
                MarkerOptions()
                    .position(latLng)
                    .title(place.name)
            )
        }
    }

    // -------------------------------
    // Map Ready
    // -------------------------------
    override fun onMapReady(map: GoogleMap) {
        googleMap = map
    }

    // -------------------------------
    // Permission Handling
    // -------------------------------
    private fun checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            viewModel.fetchLocation()
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_CODE
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == LOCATION_PERMISSION_CODE &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            viewModel.fetchLocation()
        } else {
            Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show()
        }
    }
}
