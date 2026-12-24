package com.merhafo7.sezkot.domain.usecase

import com.merhafo7.sezkot.domain.model.TileKind

class ValidateRouteUseCase {

    fun cost(kind: TileKind): Int = if (kind == TileKind.MUD) 2 else 1

    fun passable(kind: TileKind, turnIndex: Int, gateParity: Int): Boolean = when (kind) {
        TileKind.FENCE -> false
        TileKind.GATE -> turnIndex % 2 == gateParity
        else -> true
    }

    fun gateOpen(turnIndex: Int, gateParity: Int): Boolean = turnIndex % 2 == gateParity
}
