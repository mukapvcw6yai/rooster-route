package com.merhafo7.sezkot.presentation.game

import com.merhafo7.sezkot.core.config.GameConfig
import com.merhafo7.sezkot.domain.model.Board
import com.merhafo7.sezkot.domain.model.GuardDog
import com.merhafo7.sezkot.domain.model.RoundPhase
import com.merhafo7.sezkot.domain.model.ThreatKind
import com.merhafo7.sezkot.domain.model.TileKind
import com.merhafo7.sezkot.domain.model.Tractor

data class GameUiState(
    val level: Int = 1,
    val attempt: Int = 0,
    val plotting: Boolean = true,
    val board: Board? = null,
    val kinds: List<TileKind> = emptyList(),
    val rooster: Int = 0,
    val roosterFacesLeft: Boolean = false,
    val route: List<Int> = emptyList(),
    val strideUsed: Int = 0,
    val strideBudget: Int = GameConfig.BASE_STRIDE,
    val sacksCollected: Int = 0,
    val remainingSacks: Set<Int> = emptySet(),
    val tractors: List<Tractor> = emptyList(),
    val dogs: List<GuardDog> = emptyList(),
    val turnIndex: Int = 0,
    val gatesLeft: Int = 0,
    val gatesAllowed: Int = 0,
    val phase: RoundPhase = RoundPhase.PLANNING,
    val threats: Map<Int, ThreatKind> = emptyMap(),
    val forecastEnabled: Boolean = true,
    val markersEnabled: Boolean = false,
    val hintRes: Int? = null,
    val rejectedTile: Int? = null,
    val rejectedTick: Int = 0,
    val flashedCell: Int? = null,
    val paused: Boolean = false
) {
    val interactive: Boolean get() = phase == RoundPhase.PLANNING && !plotting && !paused

    val routeTail: Int get() = route.lastOrNull() ?: rooster

    val gateOpen: Boolean get() = board != null && turnIndex % 2 == board.gateParity

    fun stepNumber(cell: Int): Int = route.indexOf(cell) + 1
}
