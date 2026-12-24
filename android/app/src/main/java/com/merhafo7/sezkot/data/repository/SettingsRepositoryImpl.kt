package com.merhafo7.sezkot.data.repository

import com.merhafo7.sezkot.data.local.RoutePreferences
import com.merhafo7.sezkot.domain.repository.SettingsRepository

class SettingsRepositoryImpl(private val prefs: RoutePreferences) : SettingsRepository {

    override fun forecastEnabled(): Boolean = prefs.readFlag(KEY_FORECAST, true)

    override fun setForecastEnabled(value: Boolean) = prefs.writeFlag(KEY_FORECAST, value)

    override fun markersEnabled(): Boolean = prefs.readFlag(KEY_MARKERS, false)

    override fun setMarkersEnabled(value: Boolean) = prefs.writeFlag(KEY_MARKERS, value)

    private companion object {
        const val KEY_FORECAST = "threat_forecast"
        const val KEY_MARKERS = "threat_markers"
    }
}
