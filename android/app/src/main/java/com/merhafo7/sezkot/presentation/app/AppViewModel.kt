package com.merhafo7.sezkot.presentation.app

import androidx.lifecycle.ViewModel
import com.merhafo7.sezkot.core.navigation.AppScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val _screen = MutableStateFlow<AppScreen>(AppScreen.Splash)
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    private val _canGoBack = MutableStateFlow(false)
    val canGoBack: StateFlow<Boolean> = _canGoBack.asStateFlow()

    private val stack = ArrayList<AppScreen>()

    fun push(target: AppScreen) {
        stack.add(_screen.value)
        _screen.value = target
        sync()
    }

    fun replace(target: AppScreen) {
        _screen.value = target
        sync()
    }

    fun resetToMenu() {
        stack.clear()
        _screen.value = AppScreen.Menu
        sync()
    }

    fun back() {
        val previous = stack.removeLastOrNull() ?: return
        _screen.value = previous
        sync()
    }

    private fun sync() {
        _canGoBack.value = stack.isNotEmpty()
    }
}
