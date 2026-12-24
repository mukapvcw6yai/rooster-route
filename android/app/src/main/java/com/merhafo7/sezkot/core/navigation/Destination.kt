package com.merhafo7.sezkot.core.navigation

import com.merhafo7.sezkot.domain.model.RoundSummary

sealed interface AppScreen {

    data object Splash : AppScreen

    data object Menu : AppScreen

    data class Game(val level: Int, val attempt: Int) : AppScreen

    data class GameOver(val summary: RoundSummary) : AppScreen

    data object Levels : AppScreen

    data object HowTo : AppScreen
}
