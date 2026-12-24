package com.merhafo7.sezkot.presentation.menu

import com.merhafo7.sezkot.core.config.GameConfig

data class MenuUiState(
    val bestScore: Int = 0,
    val routesWon: Int = 0,
    val routesUnlocked: Int = 1,
    val totalRoutes: Int = GameConfig.LEVELS,
    val forecastEnabled: Boolean = true,
    val markersEnabled: Boolean = false
) {
    val visibleStats: Int
        get() {
            var count = if (routesUnlocked > 1) 1 else 0
            if (bestScore > 0) count++
            if (routesWon > 0) count++
            return count
        }

    val showStatRow: Boolean get() = visibleStats >= 2
}
