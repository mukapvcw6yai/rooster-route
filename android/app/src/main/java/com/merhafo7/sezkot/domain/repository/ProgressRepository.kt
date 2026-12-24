package com.merhafo7.sezkot.domain.repository

import com.merhafo7.sezkot.domain.model.RouteProgress

interface ProgressRepository {
    fun bestScore(): Int
    fun routesWon(): Int
    fun routesUnlocked(): Int
    fun progressFor(level: Int): RouteProgress
    fun allProgress(): List<RouteProgress>
    fun recordResult(level: Int, score: Int, stars: Int, turns: Int, won: Boolean): Boolean
}
