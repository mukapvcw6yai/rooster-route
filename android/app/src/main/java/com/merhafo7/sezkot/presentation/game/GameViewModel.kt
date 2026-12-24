package com.merhafo7.sezkot.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.merhafo7.sezkot.R
import com.merhafo7.sezkot.core.config.GameConfig
import com.merhafo7.sezkot.data.sample.SampleData
import com.merhafo7.sezkot.domain.model.Grid
import com.merhafo7.sezkot.domain.model.RoundOutcome
import com.merhafo7.sezkot.domain.model.RoundPhase
import com.merhafo7.sezkot.domain.model.RoundSummary
import com.merhafo7.sezkot.domain.model.TileKind
import com.merhafo7.sezkot.domain.repository.ProgressRepository
import com.merhafo7.sezkot.domain.repository.SettingsRepository
import com.merhafo7.sezkot.domain.usecase.ForecastThreatsUseCase
import com.merhafo7.sezkot.domain.usecase.GenerateBoardUseCase
import com.merhafo7.sezkot.domain.usecase.ResolveTurnUseCase
import com.merhafo7.sezkot.domain.usecase.ScoreRoundUseCase
import com.merhafo7.sezkot.domain.usecase.SolveBoardUseCase
import com.merhafo7.sezkot.domain.usecase.ValidateRouteUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GameViewModel(
    private val progress: ProgressRepository,
    private val settings: SettingsRepository
) : ViewModel() {

    private val rules = ValidateRouteUseCase()
    private val resolver = ResolveTurnUseCase()
    private val solver = SolveBoardUseCase(resolver, rules)
    private val generator = GenerateBoardUseCase(solver)
    private val forecaster = ForecastThreatsUseCase(resolver)
    private val scorer = ScoreRoundUseCase()

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val _events = Channel<GameEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var turnJob: Job? = null
    private var backstopJob: Job? = null
    private var hintJob: Job? = null
    private var preparedKey: Long = -1L
    private var compressed = false
    private var autoRunning = false

    fun prepare(level: Int, attempt: Int) {
        val key = level * 1000L + attempt
        if (preparedKey == key) return
        preparedKey = key
        turnJob?.cancel()
        backstopJob?.cancel()
        hintJob?.cancel()
        compressed = false
        autoRunning = false
        while (_events.tryReceive().isSuccess) {
            continue
        }
        _state.value = GameUiState(
            level = level,
            attempt = attempt,
            plotting = true,
            forecastEnabled = settings.forecastEnabled(),
            markersEnabled = settings.markersEnabled()
        )
        viewModelScope.launch {
            val spec = SampleData.levelSpec(level)
            val board = withContext(Dispatchers.Default) {
                generator.build(spec, attempt, SampleData.fallbackBoard(spec))
            }
            _state.update { current ->
                current.copy(
                    plotting = false,
                    board = board,
                    kinds = board.kinds,
                    rooster = board.start,
                    remainingSacks = board.sacks,
                    tractors = board.tractors,
                    dogs = board.dogs,
                    gatesLeft = board.gatesAllowed,
                    gatesAllowed = board.gatesAllowed,
                    strideBudget = GameConfig.BASE_STRIDE
                )
            }
            refreshThreats()
            armBackstop(GameConfig.IDLE_BACKSTOP_MS)
        }
    }

    fun onTileTap(cell: Int) {
        val current = _state.value
        if (!current.interactive) return
        touch()
        val route = current.route
        if (route.isNotEmpty() && route.last() == cell) {
            applyRoute(route.dropLast(1))
            return
        }
        if (cell == current.rooster || route.contains(cell)) {
            reject(cell)
            return
        }
        if (!Grid.neighbours(current.routeTail).contains(cell)) {
            reject(cell)
            return
        }
        val kind = current.kinds[cell]
        val parity = current.board?.gateParity ?: 0
        if (!rules.passable(kind, current.turnIndex, parity)) {
            reject(cell)
            return
        }
        if (current.strideUsed + rules.cost(kind) > current.strideBudget) {
            reject(cell)
            return
        }
        applyRoute(route + cell)
    }

    fun undo() {
        val current = _state.value
        if (!current.interactive || current.route.isEmpty()) return
        touch()
        applyRoute(current.route.dropLast(1))
    }

    fun clearRoute() {
        val current = _state.value
        if (!current.interactive || current.route.isEmpty()) return
        touch()
        applyRoute(emptyList())
    }

    fun commit() {
        val current = _state.value
        if (!current.interactive || current.board == null) return
        touch()
        turnJob?.cancel()
        turnJob = viewModelScope.launch { runTurn() }
    }

    fun openPause() {
        if (_state.value.phase == RoundPhase.FINISHED) return
        backstopJob?.cancel()
        _state.update { it.copy(paused = true) }
    }

    fun closePause() {
        _state.update { it.copy(paused = false) }
        touch()
    }

    fun pauseRound() {
        turnJob?.cancel()
        backstopJob?.cancel()
        hintJob?.cancel()
        preparedKey = -1L
    }

    override fun onCleared() {
        super.onCleared()
        pauseRound()
    }

    private fun applyRoute(route: List<Int>) {
        val current = _state.value
        val spent = route.sumOf { rules.cost(current.kinds[it]) }
        _state.update {
            it.copy(route = route, strideUsed = spent, rejectedTile = null, hintRes = null)
        }
        refreshThreats()
    }

    private fun reject(cell: Int) {
        _state.update {
            it.copy(rejectedTile = cell, rejectedTick = it.rejectedTick + 1)
        }
    }

    private fun refreshThreats() {
        val current = _state.value
        if (current.board == null) return
        val threats = forecaster.predict(current.tractors, current.dogs, current.routeTail)
        _state.update { it.copy(threats = threats) }
    }

    private suspend fun runTurn() {
        val startState = _state.value
        val board = startState.board ?: return
        _state.update {
            it.copy(phase = RoundPhase.WALKING, hintRes = null, rejectedTile = null)
        }
        var previousCell = startState.rooster
        for (cell in startState.route) {
            delay(GameConfig.WALK_STEP_MS)
            val before = _state.value
            var sacks = before.remainingSacks
            var collected = before.sacksCollected
            if (sacks.contains(cell)) {
                sacks = sacks - cell
                collected += 1
            }
            _state.update {
                it.copy(
                    rooster = cell,
                    roosterFacesLeft = Grid.col(cell) < Grid.col(previousCell),
                    remainingSacks = sacks,
                    sacksCollected = collected,
                    strideBudget = minOf(
                        GameConfig.MAX_STRIDE,
                        GameConfig.BASE_STRIDE + collected
                    )
                )
            }
            previousCell = cell
            val walkHit = obstacleOn(cell)
            if (walkHit != null) {
                flashAndFinish(cell, walkHit)
                return
            }
        }

        _state.update { it.copy(phase = RoundPhase.RESOLVING) }
        delay(GameConfig.RESOLVE_MS)

        val beforeMove = _state.value
        val movedTractors = beforeMove.tractors.map { resolver.stepTractor(it) }
        val movedDogs = beforeMove.dogs.map { resolver.stepDog(it, beforeMove.rooster) }
        _state.update { it.copy(tractors = movedTractors, dogs = movedDogs) }
        delay(GameConfig.RESOLVE_MS)

        val afterMove = _state.value
        val roosterCell = afterMove.rooster
        val tractorHit = movedTractors.any { it.cell == roosterCell }
        val dogHit = movedDogs.any { it.cell == roosterCell }
        if (tractorHit || dogHit) {
            if (afterMove.kinds[roosterCell] == TileKind.HAY) {
                val kinds = afterMove.kinds.toMutableList()
                kinds[roosterCell] = TileKind.FIELD
                val pushedTractors = movedTractors.mapIndexed { index, tractor ->
                    if (tractor.cell == roosterCell) beforeMove.tractors[index] else tractor
                }
                val pushedDogs = movedDogs.mapIndexed { index, dog ->
                    if (dog.cell == roosterCell) beforeMove.dogs[index] else dog
                }
                _state.update {
                    it.copy(kinds = kinds, tractors = pushedTractors, dogs = pushedDogs)
                }
            } else {
                flashAndFinish(
                    roosterCell,
                    if (tractorHit) RoundOutcome.CAUGHT_TRACTOR else RoundOutcome.CAUGHT_DOG
                )
                return
            }
        }

        val booked = _state.value
        val gatesLeft = (booked.gatesLeft - 1).coerceAtLeast(0)
        _state.update {
            it.copy(
                turnIndex = it.turnIndex + 1,
                gatesLeft = gatesLeft,
                route = emptyList(),
                strideUsed = 0,
                phase = RoundPhase.PLANNING
            )
        }

        val settled = _state.value
        if (settled.rooster == board.coop && settled.sacksCollected >= GameConfig.SACK_TARGET) {
            finish(RoundOutcome.ESCAPED)
            return
        }
        if (settled.rooster == board.coop) {
            showHint(R.string.hint_need_sacks)
        }
        if (gatesLeft <= 0) {
            finish(RoundOutcome.GATES_CLOSED)
            return
        }
        refreshThreats()
        maybeRearm()
    }

    private fun obstacleOn(cell: Int): RoundOutcome? {
        val current = _state.value
        if (current.tractors.any { it.cell == cell }) return RoundOutcome.CAUGHT_TRACTOR
        if (current.dogs.any { it.cell == cell }) return RoundOutcome.CAUGHT_DOG
        return null
    }

    private suspend fun flashAndFinish(cell: Int, outcome: RoundOutcome) {
        _state.update { it.copy(flashedCell = cell) }
        delay(GameConfig.CAUGHT_FLASH_MS)
        finish(outcome)
    }

    private suspend fun finish(outcome: RoundOutcome) {
        backstopJob?.cancel()
        hintJob?.cancel()
        val current = _state.value
        val board = current.board ?: return
        if (current.phase == RoundPhase.FINISHED) return
        _state.update { it.copy(phase = RoundPhase.FINISHED, paused = false) }
        val won = outcome == RoundOutcome.ESCAPED
        val hayLeft = current.kinds.count { it == TileKind.HAY }
        val score = if (won) {
            scorer.score(current.sacksCollected, current.gatesLeft, hayLeft)
        } else {
            scorer.score(current.sacksCollected, 0, 0)
        }
        val turnsUsed = (current.turnIndex).coerceAtLeast(1)
        val stars = if (won) scorer.stars(turnsUsed, board.optimalTurns) else 0
        val unlockedNext = progress.recordResult(current.level, score, stars, turnsUsed, won)
        _events.send(
            GameEvent.Finished(
                RoundSummary(
                    level = current.level,
                    attempt = current.attempt,
                    outcome = outcome,
                    score = score,
                    turnsUsed = turnsUsed,
                    turnsAllowed = current.gatesAllowed,
                    sacks = current.sacksCollected,
                    stars = stars,
                    nextRouteUnlocked = unlockedNext
                )
            )
        )
    }

    private fun showHint(resId: Int) {
        hintJob?.cancel()
        hintJob = viewModelScope.launch {
            _state.update { it.copy(hintRes = resId) }
            delay(GameConfig.HINT_MS)
            _state.update { it.copy(hintRes = null) }
        }
    }

    private fun touch() {
        autoRunning = false
        armBackstop(
            if (compressed) GameConfig.BACKSTOP_REARM_MS else GameConfig.IDLE_BACKSTOP_MS
        )
    }

    private fun maybeRearm() {
        if (autoRunning) return
        armBackstop(
            if (compressed) GameConfig.BACKSTOP_REARM_MS else GameConfig.IDLE_BACKSTOP_MS
        )
    }

    private fun armBackstop(waitMs: Long) {
        backstopJob?.cancel()
        backstopJob = viewModelScope.launch {
            delay(waitMs)
            compressed = true
            autoRunning = true
            _state.update {
                it.copy(gatesLeft = minOf(it.gatesLeft, GameConfig.BACKSTOP_GATES))
            }
            while (isActive && _state.value.phase != RoundPhase.FINISHED) {
                delay(GameConfig.BACKSTOP_HOLD_MS)
                val current = _state.value
                if (current.phase == RoundPhase.PLANNING && !current.plotting) {
                    _state.update { it.copy(route = emptyList(), strideUsed = 0) }
                    turnJob?.cancel()
                    turnJob = viewModelScope.launch { runTurn() }
                }
            }
        }
    }
}
