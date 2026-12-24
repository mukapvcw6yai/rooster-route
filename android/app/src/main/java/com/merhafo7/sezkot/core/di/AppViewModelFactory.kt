package com.merhafo7.sezkot.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.merhafo7.sezkot.domain.repository.ProgressRepository
import com.merhafo7.sezkot.domain.repository.SettingsRepository
import com.merhafo7.sezkot.presentation.app.AppViewModel
import com.merhafo7.sezkot.presentation.game.GameViewModel
import com.merhafo7.sezkot.presentation.gameover.GameOverViewModel
import com.merhafo7.sezkot.presentation.levels.LevelSelectViewModel
import com.merhafo7.sezkot.presentation.menu.MenuViewModel
import com.merhafo7.sezkot.presentation.splash.SplashViewModel

class AppViewModelFactory(
    private val progress: ProgressRepository,
    private val settings: SettingsRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val created: ViewModel = when {
            modelClass.isAssignableFrom(AppViewModel::class.java) -> AppViewModel()
            modelClass.isAssignableFrom(SplashViewModel::class.java) -> SplashViewModel()
            modelClass.isAssignableFrom(MenuViewModel::class.java) -> MenuViewModel(progress, settings)
            modelClass.isAssignableFrom(GameViewModel::class.java) -> GameViewModel(progress, settings)
            modelClass.isAssignableFrom(GameOverViewModel::class.java) -> GameOverViewModel(progress)
            modelClass.isAssignableFrom(LevelSelectViewModel::class.java) -> LevelSelectViewModel(progress)
            else -> throw IllegalArgumentException(modelClass.name)
        }
        @Suppress("UNCHECKED_CAST")
        return created as T
    }
}
