package com.example.utils

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object LocationHelper {
    private val _userCoordinates = MutableStateFlow<Pair<Double, Double>>(Pair(-0.2200, -78.5120)) // Default historic center center
    val userCoordinates: StateFlow<Pair<Double, Double>> = _userCoordinates

    private val _isPermissionGranted = MutableStateFlow(false)
    val isPermissionGranted: StateFlow<Boolean> = _isPermissionGranted

    fun setPermissionGranted(granted: Boolean) {
        _isPermissionGranted.value = granted
    }

    @SuppressLint("MissingPermission")
    fun requestLocationUpdates(context: Context) {
        if (!_isPermissionGranted.value) return

        try {
            // Priority 1: FusedLocationProvider
            val fusedClient = LocationServices.getFusedLocationProviderClient(context)
            fusedClient.lastLocation.addOnSuccessListener { loc: Location? ->
                if (loc != null) {
                    _userCoordinates.value = Pair(loc.latitude, loc.longitude)
                } else {
                    // Try traditional LocationManager fallback
                    requestLocationFromManager(context)
                }
            }
        } catch (e: Exception) {
            requestLocationFromManager(context)
        }
    }

    @SuppressLint("MissingPermission")
    private fun requestLocationFromManager(context: Context) {
        try {
            val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val provider = if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                LocationManager.GPS_PROVIDER
            } else if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                LocationManager.NETWORK_PROVIDER
            } else {
                null
            }

            if (provider != null) {
                val loc = locationManager.getLastKnownLocation(provider)
                if (loc != null) {
                    _userCoordinates.value = Pair(loc.latitude, loc.longitude)
                }
                
                locationManager.requestLocationUpdates(provider, 5000L, 5f, object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        _userCoordinates.value = Pair(location.latitude, location.longitude)
                    }
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                    override fun onProviderEnabled(provider: String) {}
                    override fun onProviderDisabled(provider: String) {}
                })
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Manual simulator option in case user wants to jump to different spots in Quito
    fun simulateLocation(latitude: Double, longitude: Double) {
        _userCoordinates.value = Pair(latitude, longitude)
    }
}
