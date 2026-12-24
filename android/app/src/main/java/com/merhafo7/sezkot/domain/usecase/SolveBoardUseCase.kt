package com.merhafo7.sezkot.domain.usecase

import com.merhafo7.sezkot.core.config.GameConfig
import com.merhafo7.sezkot.domain.model.Board
import com.merhafo7.sezkot.domain.model.Grid
import com.merhafo7.sezkot.domain.model.GuardDog

class SolveBoardUseCase(
    private val resolve: ResolveTurnUseCase,
    private val rules: ValidateRouteUseCase
) {

    fun optimalTurns(board: Board): Int {
        val horizon = minOf(board.gatesAllowed - 3, GameConfig.SOLVER_MAX_TURNS)
        if (horizon < 1) return -1

        val tractorCells = ArrayList<List<Int>>(horizon + 2)
        var tractors = board.tractors
        for (turn in 0..horizon) {
            tractorCells.add(tractors.map { it.cell })
            tractors = tractors.map { resolve.stepTractor(it) }
        }

        val sackList = board.sacks.sorted()
        val fullMask = (1 shl sackList.size) - 1
        var frontier = listOf(encode(board.start, 0, board.dogs))
        var nodes = 0

        for (turn in 0 until horizon) {
            val next = LinkedHashSet<Long>()
            for (state in frontier) {
                nodes++
                if (nodes > GameConfig.SOLVER_NODE_CAP) return -1
                val rooster = (state and 63L).toInt()
                val mask = ((state shr 6) and 7L).toInt()
                val dogs = decodeDogs(state, board.dogs)
                val occupied = HashSet<Int>()
                occupied.addAll(tractorCells[turn])
                dogs.forEach { occupied.add(it.cell) }
                val budget = minOf(GameConfig.MAX_STRIDE, GameConfig.BASE_STRIDE + countBits(mask))
                for (key in commits(board, sackList, rooster, mask, budget, turn, occupied)) {
                    val endCell = key / 8
                    val endMask = key % 8
                    val movedDogs = dogs.map { resolve.stepDog(it, endCell) }
                    if (tractorCells[turn + 1].contains(endCell)) continue
                    if (movedDogs.any { it.cell == endCell }) continue
                    if (endCell == board.coop && endMask == fullMask) return turn + 1
                    next.add(encode(endCell, endMask, movedDogs))
                }
            }
            if (next.isEmpty()) return -1
            frontier = if (next.size > GameConfig.SOLVER_FRONTIER_CAP) {
                next.take(GameConfig.SOLVER_FRONTIER_CAP)
            } else {
                next.toList()
            }
        }
        return -1
    }

    private fun commits(
        board: Board,
        sackList: List<Int>,
        from: Int,
        startMask: Int,
        budget: Int,
        turn: Int,
        occupied: Set<Int>
    ): Set<Int> {
        val result = LinkedHashSet<Int>()
        val seen = HashMap<Int, Int>()
        val queue = ArrayDeque<IntArray>()
        val startKey = from * 8 + startMask
        seen[startKey] = 0
        result.add(startKey)
        queue.add(intArrayOf(from, startMask, 0))
        while (queue.isNotEmpty()) {
            val node = queue.removeFirst()
            for (neighbour in Grid.neighbours(node[0])) {
                if (occupied.contains(neighbour)) continue
                val kind = board.kinds[neighbour]
                if (!rules.passable(kind, turn, board.gateParity)) continue
                val spent = node[2] + rules.cost(kind)
                if (spent > budget) continue
                var mask = node[1]
                val sackIndex = sackList.indexOf(neighbour)
                if (sackIndex >= 0) mask = mask or (1 shl sackIndex)
                val key = neighbour * 8 + mask
                val previous = seen[key]
                if (previous != null && previous <= spent) continue
                seen[key] = spent
                result.add(key)
                queue.add(intArrayOf(neighbour, mask, spent))
            }
        }
        return result
    }

    private fun encode(rooster: Int, mask: Int, dogs: List<GuardDog>): Long {
        var value = rooster.toLong() or (mask.toLong() shl 6)
        dogs.forEachIndexed { index, dog ->
            if (index < 3) {
                val packed = (dog.cell * 2 + if (dog.dir > 0) 0 else 1).toLong()
                value = value or (packed shl (9 + index * 7))
            }
        }
        return value
    }

    private fun decodeDogs(state: Long, template: List<GuardDog>): List<GuardDog> =
        template.mapIndexed { index, dog ->
            if (index >= 3) {
                dog
            } else {
                val packed = ((state shr (9 + index * 7)) and 127L).toInt()
                dog.copy(cell = packed / 2, dir = if (packed % 2 == 0) 1 else -1)
            }
        }

    private fun countBits(mask: Int): Int {
        var value = mask
        var count = 0
        while (value != 0) {
            count += value and 1
            value = value shr 1
        }
        return count
    }
}
