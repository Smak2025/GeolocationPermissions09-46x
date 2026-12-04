package ru.gr09462.geolocationpermissions09_46x.viewmodels

import java.security.Provider

sealed interface LocationUiState {
    data object NoPermission: LocationUiState
    data object LocationDisabled: LocationUiState
    data object Waiting: LocationUiState
    data class Coordinates(
        val latitude: Double,
        val longitude: Double,
        val accuracyMeters: Float,
        val precise: Boolean,
        val provider: String,
    ) : LocationUiState
}