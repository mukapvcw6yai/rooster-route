package com.merhafo7.sezkot.domain.model

data class Board(
    val kinds: List<TileKind>,
    val gateParity: Int,
    val coop: Int,
    val start: Int,
    val sacks: Set<Int>,
    val tractors: List<Tractor>,
    val dogs: List<GuardDog>,
    val gatesAllowed: Int,
    val optimalTurns: Int,
    val seed: Long
)
