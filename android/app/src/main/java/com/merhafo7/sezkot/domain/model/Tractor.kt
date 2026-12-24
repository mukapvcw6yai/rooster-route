package com.merhafo7.sezkot.domain.model

data class Tractor(
    val lane: List<Int>,
    val index: Int,
    val dir: Int
) {
    val cell: Int get() = lane[index]

    val facingLeft: Boolean get() = dir < 0
}
