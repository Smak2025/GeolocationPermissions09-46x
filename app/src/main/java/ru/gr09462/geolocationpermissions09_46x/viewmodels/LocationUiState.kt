package ru.gr09462.geolocationpermissions09_46x.viewmodels

sealed interface LocationUiState {
    data object NoPermission : LocationUiState      // разрешение не выдано
    data object LocationDisabled : LocationUiState  // тумблер геолокации выключен
    data object Waiting : LocationUiState           //updates запрошены, фикса ещё нет
    data class Coordinates(
        val latitude: Double,
        val longitude: Double,
        val accuracyMeters: Float,
        val precise: Boolean,                       // выдан ли FINE (иначе «приблизительно»)
        val provider: String,
    ) : LocationUiState
}