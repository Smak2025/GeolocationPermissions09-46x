package ru.gr09462.geolocationpermissions09_46x.viewmodels

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LocationViewModel(private val app: Application) :
    AndroidViewModel(app) {

    private val _state = MutableStateFlow<LocationUiState>(LocationUiState.Waiting)
    val state = _state.asStateFlow()

    private fun hasPermission(permission: String): Boolean =
        ContextCompat.checkSelfPermission(app, permission) == PackageManager.PERMISSION_GRANTED

    fun refresh(){
        // TODO: stop

        // Читаем ОБА разрешения: на Android 12+ пользователь мог выдать только COARSE.
        val fine = hasPermission(Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = hasPermission(Manifest.permission.ACCESS_COARSE_LOCATION)

        when {
            !fine && !coarse -> LocationUiState.NoPermission
            //TODO : Location Disabled
            else -> {
                _state.value = LocationUiState.Waiting
                viewModelScope.launch {
                    // TODO: Get coordinates
                    _state.value = LocationUiState.Coordinates(
                        0.0,
                        0.0,
                        1f,
                        false,
                        "dummy"
                    )
                }
            }
        }
    }
}