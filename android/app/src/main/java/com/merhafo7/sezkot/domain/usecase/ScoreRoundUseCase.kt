package com.merhafo7.sezkot.domain.usecase

class ScoreRoundUseCase {

    fun score(sacks: Int, gatesLeft: Int, hayLeft: Int): Int =
        100 * sacks + 50 * gatesLeft + 25 * hayLeft

    fun stars(turnsUsed: Int, optimalTurns: Int): Int = when {
        turnsUsed <= optimalTurns + 1 -> 3
        turnsUsed <= optimalTurns + 4 -> 2
        else -> 1
    }
}
