package com.merhafo7.sezkot.presentation.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.merhafo7.sezkot.core.di.ServiceLocator
import com.merhafo7.sezkot.core.navigation.AppScreen
import com.merhafo7.sezkot.presentation.game.GameScreen
import com.merhafo7.sezkot.presentation.gameover.GameOverScreen
import com.merhafo7.sezkot.presentation.howto.HowToPlayPanel
import com.merhafo7.sezkot.presentation.levels.LevelSelectPanel
import com.merhafo7.sezkot.presentation.menu.MenuScreen
import com.merhafo7.sezkot.presentation.splash.SplashScreen

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = ServiceLocator.viewModelFactory())
    val screen by appViewModel.screen.collectAsStateWithLifecycle()
    val canGoBack by appViewModel.canGoBack.collectAsStateWithLifecycle()

    BackHandler(enabled = canGoBack) {
        appViewModel.back()
    }

    AnimatedContent(
        targetState = screen,
        modifier = Modifier.fillMaxSize(),
        transitionSpec = {
            (fadeIn(tween(380)) + scaleIn(initialScale = 0.96f, animationSpec = tween(380)))
                .togetherWith(fadeOut(tween(240)))
        },
        label = "appScreen"
    ) { target ->
        when (target) {
            is AppScreen.Splash -> SplashScreen(
                onFinished = { appViewModel.replace(AppScreen.Menu) }
            )

            is AppScreen.Menu -> MenuScreen(
                onPlay = { level -> appViewModel.push(AppScreen.Game(level, 0)) },
                onLevels = { appViewModel.push(AppScreen.Levels) },
                onHowTo = { appViewModel.push(AppScreen.HowTo) }
            )

            is AppScreen.Game -> GameScreen(
                level = target.level,
                attempt = target.attempt,
                onMenu = { appViewModel.resetToMenu() },
                onGameOver = { summary -> appViewModel.replace(AppScreen.GameOver(summary)) }
            )

            is AppScreen.GameOver -> GameOverScreen(
                summary = target.summary,
                onPlayAgain = {
                    appViewModel.replace(
                        AppScreen.Game(target.summary.level, target.summary.attempt + 1)
                    )
                },
                onNextRoute = {
                    appViewModel.replace(AppScreen.Game(target.summary.level + 1, 0))
                },
                onMenu = { appViewModel.resetToMenu() }
            )

            is AppScreen.Levels -> LevelSelectPanel(
                onBack = { appViewModel.back() },
                onLevel = { level -> appViewModel.push(AppScreen.Game(level, 0)) },
                onMenu = { appViewModel.resetToMenu() }
            )

            is AppScreen.HowTo -> HowToPlayPanel(
                onBack = { appViewModel.back() },
                onMenu = { appViewModel.resetToMenu() }
            )
        }
    }
}
