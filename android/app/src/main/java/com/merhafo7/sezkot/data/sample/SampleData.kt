package com.merhafo7.sezkot.data.sample

import com.merhafo7.sezkot.core.config.GameConfig
import com.merhafo7.sezkot.domain.model.Board
import com.merhafo7.sezkot.domain.model.Grid
import com.merhafo7.sezkot.domain.model.LevelSpec
import com.merhafo7.sezkot.domain.model.TileKind
import com.merhafo7.sezkot.domain.model.Tractor

object SampleData {

    val LEVEL_SPECS: List<LevelSpec> = (1..GameConfig.LEVELS).map { level ->
        when {
            level <= 3 -> LevelSpec(level, 3, 3, 3, 0, 1, 0, 20)
            level <= 6 -> LevelSpec(level, 4, 4, 3, 2, 2, 1, 18)
            level <= 9 -> LevelSpec(level, 4, 5, 2, 3, 2, 1, 16)
            else -> LevelSpec(level, 5, 5, 2, 3, 3, 2, 15)
        }
    }

    val LEGEND_TILES: List<TileKind> = listOf(
        TileKind.FIELD,
        TileKind.MUD,
        TileKind.HAY,
        TileKind.GATE,
        TileKind.FENCE
    )

    private val FALLBACK_ROWS = listOf(
        "...C..",
        "..H...",
        "F...M.",
        "..M..H",
        ".M..F.",
        "H..M..",
        ".....F",
        "......"
    )

    fun levelSpec(level: Int): LevelSpec =
        LEVEL_SPECS.getOrElse(level - 1) { LEVEL_SPECS.first() }

    fun fallbackBoard(spec: LevelSpec): Board {
        val kinds = ArrayList<TileKind>(Grid.SIZE)
        FALLBACK_ROWS.forEach { row ->
            row.forEach { symbol ->
                kinds.add(
                    when (symbol) {
                        'M' -> TileKind.MUD
                        'H' -> TileKind.HAY
                        'G' -> TileKind.GATE
                        'F' -> TileKind.FENCE
                        'C' -> TileKind.COOP
                        else -> TileKind.FIELD
                    }
                )
            }
        }
        val lane = listOf(
            Grid.index(0, 4),
            Grid.index(1, 4),
            Grid.index(2, 4),
            Grid.index(3, 4)
        )
        return Board(
            kinds = kinds,
            gateParity = 0,
            coop = Grid.index(3, 0),
            start = Grid.index(2, 7),
            sacks = linkedSetOf(Grid.index(1, 1), Grid.index(4, 3), Grid.index(1, 6)),
            tractors = listOf(Tractor(lane, 0, 1)),
            dogs = emptyList(),
            gatesAllowed = spec.gatesAllowed,
            optimalTurns = 8,
            seed = 0L
        )
    }
}
