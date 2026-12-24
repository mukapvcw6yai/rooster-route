package com.merhafo7.sezkot.core.config

object GameConfig {
    const val LOADER_DURATION_MS = 8000L
    const val COLS = 6
    const val ROWS = 8
    const val BASE_STRIDE = 3
    const val MAX_STRIDE = 6
    const val SACK_TARGET = 3
    const val WALK_STEP_MS = 220L
    const val RESOLVE_MS = 260L
    const val CAUGHT_FLASH_MS = 400L
    const val HINT_MS = 2000L
    const val IDLE_BACKSTOP_MS = 25_000L
    const val BACKSTOP_REARM_MS = 12_000L
    const val BACKSTOP_HOLD_MS = 800L
    const val BACKSTOP_GATES = 5
    const val SOLVER_NODE_CAP = 20_000
    const val SOLVER_FRONTIER_CAP = 1_200
    const val SOLVER_MAX_TURNS = 10
    const val MAX_GEN_ATTEMPTS = 20
    const val LEVELS = 12
}
