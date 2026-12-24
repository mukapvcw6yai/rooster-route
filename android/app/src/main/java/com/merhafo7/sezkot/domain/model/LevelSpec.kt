package com.merhafo7.sezkot.domain.model

data class LevelSpec(
    val level: Int,
    val fences: Int,
    val mud: Int,
    val hay: Int,
    val gates: Int,
    val tractors: Int,
    val dogs: Int,
    val gatesAllowed: Int
)
