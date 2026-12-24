package com.merhafo7.sezkot.presentation.game

import com.merhafo7.sezkot.domain.model.RoundSummary

sealed interface GameEvent {
    data class Finished(val summary: RoundSummary) : GameEvent
}
