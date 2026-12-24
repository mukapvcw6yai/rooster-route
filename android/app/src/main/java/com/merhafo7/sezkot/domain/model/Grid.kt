package com.merhafo7.sezkot.domain.model

import com.merhafo7.sezkot.core.config.GameConfig

object Grid {
    const val SIZE = GameConfig.COLS * GameConfig.ROWS

    fun index(col: Int, row: Int): Int = row * GameConfig.COLS + col

    fun col(index: Int): Int = index % GameConfig.COLS

    fun row(index: Int): Int = index / GameConfig.COLS

    fun neighbours(index: Int): List<Int> {
        val c = col(index)
        val r = row(index)
        val out = ArrayList<Int>(4)
        if (c > 0) out.add(index - 1)
        if (c < GameConfig.COLS - 1) out.add(index + 1)
        if (r > 0) out.add(index - GameConfig.COLS)
        if (r < GameConfig.ROWS - 1) out.add(index + GameConfig.COLS)
        return out
    }
}
