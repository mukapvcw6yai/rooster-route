package com.merhafo7.sezkot.presentation.levels

import androidx.lifecycle.ViewModel
import com.merhafo7.sezkot.domain.model.RouteProgress
import com.merhafo7.sezkot.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LevelSelectViewModel(private val progress: ProgressRepository) : ViewModel() {

    private val _state = MutableStateFlow<List<RouteProgress>>(emptyList())
    val state: StateFlow<List<RouteProgress>> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        _state.value = progress.allProgress()
    }
}
