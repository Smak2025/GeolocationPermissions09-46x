package ru.gr09462.geolocationpermissions09_46x.domain

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Looper
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate

class LocationTracker(context: Context) {
    private val locationManager = context.applicationContext
        .getSystemService(LocationManager::class.java)

    val isLocationEnabled: Boolean get() = locationManager.isLocationEnabled

    fun chooseProvider(fine: Boolean): String? {
        val enabled = locationManager.getProviders(true)
        return when {
            !isEmulator() && Build.VERSION.SDK_INT >= 31 &&
                    LocationManager.FUSED_PROVIDER in enabled -> LocationManager.FUSED_PROVIDER
            fine && LocationManager.GPS_PROVIDER in enabled -> LocationManager.GPS_PROVIDER
            LocationManager.NETWORK_PROVIDER in enabled -> LocationManager.NETWORK_PROVIDER
            else -> null
        }
    }

    @SuppressLint("MissingPermission")
    fun locationFlow(fine: Boolean): Flow<Location> = callbackFlow {
        val provider = chooseProvider(fine)
        if (provider == null){
            close()
            return@callbackFlow
        }

        val listener = LocationListener { location ->
            trySend(location)
        }

        locationManager.requestLocationUpdates(
            provider,
            1000L,
            5f,
            listener,
            Looper.getMainLooper()
        )

        awaitClose {
            locationManager.removeUpdates(listener)
        }
    }.conflate() // UI не успевает — не копим очередь, берём свежайшую координату

    private fun isEmulator(): Boolean =
        Build.HARDWARE == "ranchu" || Build.HARDWARE == "goldfish" ||
                Build.FINGERPRINT.startsWith("generic") ||
                Build.MODEL.contains("Emulator") ||
                Build.MODEL.contains("Android SDK built for")
}