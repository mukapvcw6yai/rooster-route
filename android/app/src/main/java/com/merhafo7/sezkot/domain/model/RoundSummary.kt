package com.merhafo7.sezkot.domain.model

data class RoundSummary(
    val level: Int,
    val attempt: Int,
    val outcome: RoundOutcome,
    val score: Int,
    val turnsUsed: Int,
    val turnsAllowed: Int,
    val sacks: Int,
    val stars: Int,
    val nextRouteUnlocked: Boolean
)
