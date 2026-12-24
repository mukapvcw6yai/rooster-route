package com.merhafo7.sezkot.domain.usecase

import com.merhafo7.sezkot.core.config.GameConfig
import com.merhafo7.sezkot.domain.model.Grid
import com.merhafo7.sezkot.domain.model.GuardDog
import com.merhafo7.sezkot.domain.model.Tractor
import kotlin.math.abs

class ResolveTurnUseCase {

    fun stepTractor(tractor: Tractor): Tractor {
        if (tractor.lane.size <= 1) return tractor
        var dir = tractor.dir
        var next = tractor.index + dir
        if (next !in tractor.lane.indices) {
            dir = -dir
            next = tractor.index + dir
        }
        if (next !in tractor.lane.indices) return tractor
        return tractor.copy(index = next, dir = dir)
    }

    fun stepDog(dog: GuardDog, rooster: Int): GuardDog {
        if (dog.yard.size <= 1) return dog
        if (dog.yard.contains(rooster)) {
            val dc = Grid.col(rooster) - Grid.col(dog.cell)
            val dr = Grid.row(rooster) - Grid.row(dog.cell)
            val ordered = if (abs(dc) >= abs(dr)) {
                listOf(shiftCol(dog.cell, dc), shiftRow(dog.cell, dr))
            } else {
                listOf(shiftRow(dog.cell, dr), shiftCol(dog.cell, dc))
            }
            for (target in ordered) {
                if (target != null && dog.yard.contains(target)) return dog.copy(cell = target)
            }
            return dog
        }
        var dir = dog.dir
        var target = patrolTarget(dog, dir)
        if (target == null) {
            dir = -dir
            target = patrolTarget(dog, dir)
        }
        return if (target == null) dog else dog.copy(cell = target, dir = dir)
    }

    private fun patrolTarget(dog: GuardDog, dir: Int): Int? {
        val cols = dog.yard.map { Grid.col(it) }
        val rows = dog.yard.map { Grid.row(it) }
        val width = (cols.maxOrNull() ?: 0) - (cols.minOrNull() ?: 0) + 1
        val height = (rows.maxOrNull() ?: 0) - (rows.minOrNull() ?: 0) + 1
        val target = if (width >= height) shiftCol(dog.cell, dir) else shiftRow(dog.cell, dir)
        return if (target != null && dog.yard.contains(target)) target else null
    }

    private fun shiftCol(cell: Int, delta: Int): Int? {
        if (delta == 0) return null
        val col = Grid.col(cell) + if (delta > 0) 1 else -1
        if (col < 0 || col >= GameConfig.COLS) return null
        return Grid.index(col, Grid.row(cell))
    }

    private fun shiftRow(cell: Int, delta: Int): Int? {
        if (delta == 0) return null
        val row = Grid.row(cell) + if (delta > 0) 1 else -1
        if (row < 0 || row >= GameConfig.ROWS) return null
        return Grid.index(Grid.col(cell), row)
    }
}
