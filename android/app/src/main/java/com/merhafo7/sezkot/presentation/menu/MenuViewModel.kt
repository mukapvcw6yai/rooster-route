package com.merhafo7.sezkot.presentation.menu

import androidx.lifecycle.ViewModel
import com.merhafo7.sezkot.domain.repository.ProgressRepository
import com.merhafo7.sezkot.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MenuViewModel(
    private val progress: ProgressRepository,
    private val settings: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MenuUiState())
    val state: StateFlow<MenuUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        _state.update {
            it.copy(
                bestScore = progress.bestScore(),
                routesWon = progress.routesWon(),
                routesUnlocked = progress.routesUnlocked(),
                forecastEnabled = settings.forecastEnabled(),
                markersEnabled = settings.markersEnabled()
            )
        }
    }

    fun toggleForecast() {
        val value = !_state.value.forecastEnabled
        settings.setForecastEnabled(value)
        _state.update { it.copy(forecastEnabled = value) }
    }

    fun toggleMarkers() {
        val value = !_state.value.markersEnabled
        settings.setMarkersEnabled(value)
        _state.update { it.copy(markersEnabled = value) }
    }
}
