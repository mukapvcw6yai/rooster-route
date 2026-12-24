package com.merhafo7.sezkot.presentation.gameover

import androidx.lifecycle.ViewModel
import com.merhafo7.sezkot.domain.model.RoundSummary
import com.merhafo7.sezkot.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class GameOverUiState(
    val summary: RoundSummary? = null,
    val bestScore: Int = 0,
    val newBest: Boolean = false
)

class GameOverViewModel(private val progress: ProgressRepository) : ViewModel() {

    private val _state = MutableStateFlow(GameOverUiState())
    val state: StateFlow<GameOverUiState> = _state.asStateFlow()

    fun load(summary: RoundSummary) {
        val best = progress.bestScore()
        _state.value = GameOverUiState(
            summary = summary,
            bestScore = best,
            newBest = summary.score >= best && summary.score > 0
        )
    }
}
