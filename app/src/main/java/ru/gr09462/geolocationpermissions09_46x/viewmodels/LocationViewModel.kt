package ru.gr09462.geolocationpermissions09_46x.viewmodels

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

class LocationViewModel(private val app: Application)
    : AndroidViewModel(app) {

    //TODO: add missing properties

    private val _state = MutableStateFlow<LocationUiState>(LocationUiState.Waiting)
    val state = _state.asStateFlow()

    private fun hasPermission(permission: String): Boolean =
        ContextCompat.checkSelfPermission(app, permission) == PackageManager.PERMISSION_GRANTED

    fun refresh(){
        //TODO: stop
        val fine = hasPermission(Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = hasPermission(Manifest.permission.ACCESS_COARSE_LOCATION)

        when {
            !fine && !coarse -> _state.value = LocationUiState.NoPermission
            //TODO: LocationDisabled
            else -> {
                _state.value = LocationUiState.Waiting
                viewModelScope.launch {
                    //TODO: LocationTracker
                    delay(3.seconds)
                    _state.value = LocationUiState.Coordinates(
                        latitude = 0.0,
                        longitude = 0.0,
                        accuracyMeters = 1f,
                        precise = false,
                        provider = "dummy"
                    )
                }
            }
        }

    }
}