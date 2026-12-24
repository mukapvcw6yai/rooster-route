package com.merhafo7.sezkot.data.repository

import com.merhafo7.sezkot.core.config.GameConfig
import com.merhafo7.sezkot.data.local.RoutePreferences
import com.merhafo7.sezkot.domain.model.RouteProgress
import com.merhafo7.sezkot.domain.repository.ProgressRepository

class ProgressRepositoryImpl(private val prefs: RoutePreferences) : ProgressRepository {

    override fun bestScore(): Int = prefs.readInt(KEY_BEST, 0)

    override fun routesWon(): Int = prefs.readInt(KEY_WON, 0)

    override fun routesUnlocked(): Int = prefs.readInt(KEY_UNLOCKED, 1)

    override fun progressFor(level: Int): RouteProgress = RouteProgress(
        level = level,
        stars = prefs.readInt(starsKey(level), 0),
        bestTurns = prefs.readInt(turnsKey(level), 0),
        unlocked = level <= routesUnlocked()
    )

    override fun allProgress(): List<RouteProgress> =
        (1..GameConfig.LEVELS).map { progressFor(it) }

    override fun recordResult(level: Int, score: Int, stars: Int, turns: Int, won: Boolean): Boolean {
        if (score > bestScore()) prefs.writeInt(KEY_BEST, score)
        if (!won) return false
        prefs.writeInt(KEY_WON, routesWon() + 1)
        if (stars > prefs.readInt(starsKey(level), 0)) prefs.writeInt(starsKey(level), stars)
        val previousTurns = prefs.readInt(turnsKey(level), 0)
        if (previousTurns == 0 || turns < previousTurns) prefs.writeInt(turnsKey(level), turns)
        val unlocked = routesUnlocked()
        if (level >= unlocked && unlocked < GameConfig.LEVELS) {
            prefs.writeInt(KEY_UNLOCKED, unlocked + 1)
            return true
        }
        return false
    }

    private fun starsKey(level: Int) = "stars_" + level

    private fun turnsKey(level: Int) = "best_turns_" + level

    private companion object {
        const val KEY_BEST = "best_score"
        const val KEY_WON = "routes_won"
        const val KEY_UNLOCKED = "routes_unlocked"
    }
}
