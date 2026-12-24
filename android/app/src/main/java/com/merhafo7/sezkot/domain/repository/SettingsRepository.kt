package com.merhafo7.sezkot.domain.repository

interface SettingsRepository {
    fun forecastEnabled(): Boolean
    fun setForecastEnabled(value: Boolean)
    fun markersEnabled(): Boolean
    fun setMarkersEnabled(value: Boolean)
}
