package com.merhafo7.sezkot.domain.usecase

import com.merhafo7.sezkot.core.config.GameConfig
import com.merhafo7.sezkot.domain.model.Board
import com.merhafo7.sezkot.domain.model.Grid
import com.merhafo7.sezkot.domain.model.GuardDog
import com.merhafo7.sezkot.domain.model.LevelSpec
import com.merhafo7.sezkot.domain.model.TileKind
import com.merhafo7.sezkot.domain.model.Tractor
import kotlin.random.Random

class GenerateBoardUseCase(private val solver: SolveBoardUseCase) {

    fun build(spec: LevelSpec, attempt: Int, fallback: Board): Board {
        val baseSeed = spec.level * 7919L xor ((attempt + 1) * 104729L)
        for (pass in 0 until GameConfig.MAX_GEN_ATTEMPTS) {
            val seed = baseSeed + pass * 7717L
            val candidate = layout(spec, seed) ?: continue
            val turns = solver.optimalTurns(candidate)
            if (turns in 1..(candidate.gatesAllowed - 3)) {
                return candidate.copy(optimalTurns = turns)
            }
        }
        return fallback.copy(seed = baseSeed)
    }

    private fun layout(spec: LevelSpec, seed: Long): Board? {
        val random = Random(seed)
        val kinds = MutableList(Grid.SIZE) { TileKind.FIELD }
        val start = Grid.index(2, GameConfig.ROWS - 1)
        val coop = Grid.index(1 + random.nextInt(GameConfig.COLS - 2), 0)
        kinds[coop] = TileKind.COOP

        val reserved = hashSetOf(start, coop, coop + GameConfig.COLS)
        val free = (0 until Grid.SIZE)
            .filter { Grid.row(it) in 1..6 && !reserved.contains(it) }
            .toMutableList()
        free.shuffle(random)

        place(free, kinds, spec.fences, TileKind.FENCE, 1..6)
        place(free, kinds, spec.gates, TileKind.GATE, 2..5)
        place(free, kinds, spec.mud, TileKind.MUD, 1..6)
        place(free, kinds, spec.hay, TileKind.HAY, 1..6)

        val tractors = ArrayList<Tractor>()
        val usedRows = HashSet<Int>()
        var guard = 0
        while (tractors.size < spec.tractors && guard < 40) {
            guard++
            val row = 1 + random.nextInt(6)
            if (!usedRows.add(row)) continue
            val lane = longestLane(kinds, row)
            if (lane.size < 3) continue
            tractors.add(Tractor(lane, random.nextInt(lane.size), if (random.nextBoolean()) 1 else -1))
        }
        if (tractors.size < spec.tractors) return null

        val dogs = ArrayList<GuardDog>()
        guard = 0
        while (dogs.size < spec.dogs && guard < 40) {
            guard++
            val col0 = random.nextInt(GameConfig.COLS - 2)
            val row0 = 1 + random.nextInt(4)
            val yard = ArrayList<Int>()
            for (r in row0 until row0 + 3) {
                for (c in col0 until col0 + 3) {
                    val cell = Grid.index(c, r)
                    if (kinds[cell] != TileKind.FENCE && cell != coop) yard.add(cell)
                }
            }
            if (yard.size < 6) continue
            if (dogs.any { other -> other.yard.any { yard.contains(it) } }) continue
            dogs.add(GuardDog(yard, yard[random.nextInt(yard.size)], if (random.nextBoolean()) 1 else -1))
        }
        if (dogs.size < spec.dogs) return null

        val dogCells = dogs.flatMap { it.yard }.toHashSet()
        val sacks = LinkedHashSet<Int>()
        for (band in listOf(1..2, 3..4, 5..6)) {
            val options = (0 until Grid.SIZE).filter { cell ->
                Grid.row(cell) in band &&
                    kinds[cell] != TileKind.FENCE &&
                    kinds[cell] != TileKind.GATE &&
                    kinds[cell] != TileKind.COOP &&
                    cell != start &&
                    !dogCells.contains(cell) &&
                    !sacks.contains(cell)
            }
            if (options.isEmpty()) return null
            sacks.add(options[random.nextInt(options.size)])
        }

        return Board(
            kinds = kinds,
            gateParity = random.nextInt(2),
            coop = coop,
            start = start,
            sacks = sacks,
            tractors = tractors,
            dogs = dogs,
            gatesAllowed = spec.gatesAllowed,
            optimalTurns = 0,
            seed = seed
        )
    }

    private fun place(
        free: MutableList<Int>,
        kinds: MutableList<TileKind>,
        count: Int,
        kind: TileKind,
        rows: IntRange
    ) {
        var placed = 0
        val cursor = free.iterator()
        while (cursor.hasNext() && placed < count) {
            val cell = cursor.next()
            if (Grid.row(cell) !in rows) continue
            kinds[cell] = kind
            cursor.remove()
            placed++
        }
    }

    private fun longestLane(kinds: List<TileKind>, row: Int): List<Int> {
        var best = emptyList<Int>()
        var run = ArrayList<Int>()
        for (col in 0 until GameConfig.COLS) {
            val cell = Grid.index(col, row)
            if (kinds[cell] == TileKind.FENCE) {
                if (run.size > best.size) best = run
                run = ArrayList()
            } else {
                run.add(cell)
            }
        }
        if (run.size > best.size) best = run
        return best
    }
}
