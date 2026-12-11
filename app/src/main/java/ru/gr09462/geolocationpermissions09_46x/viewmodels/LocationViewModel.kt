package ru.gr09462.geolocationpermissions09_46x.viewmodels

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.gr09462.geolocationpermissions09_46x.domain.LocationTracker

class LocationViewModel(private val app: Application) : AndroidViewModel(app) {

    private val tracker = LocationTracker(app)

    private val _state = MutableStateFlow<LocationUiState>(LocationUiState.Waiting)
    val state: StateFlow<LocationUiState> = _state.asStateFlow()

    private var updatesJob: Job? = null

    private fun hasPermission(permission: String): Boolean =
        ContextCompat.checkSelfPermission(app, permission) == PackageManager.PERMISSION_GRANTED

    /** Явное «выключить». Вызывается на ON_PAUSE. */
    fun stop() {
        updatesJob?.cancel()
        updatesJob = null
    }

    fun refresh(){
        stop()

        val fine = hasPermission(Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = hasPermission(Manifest.permission.ACCESS_COARSE_LOCATION)

        when {
            !fine && !coarse ->
                _state.value = LocationUiState.NoPermission
            !tracker.isLocationEnabled ->
                _state.value = LocationUiState.LocationDisabled
            else -> {
                _state.value = LocationUiState.Waiting
                updatesJob = viewModelScope.launch {
                    tracker.locationFlow(fine).collect { location ->
                        _state.value = LocationUiState.Coordinates(
                            latitude = location.latitude,
                            longitude = location.longitude,
                            accuracyMeters = location.accuracy,
                            precise = fine,
                            provider = location.provider ?: "unknown"
                        )
                    }
                }
            }
        }
    }
}