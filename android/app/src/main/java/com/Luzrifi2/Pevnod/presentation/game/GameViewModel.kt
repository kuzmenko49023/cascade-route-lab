package com.Luzrifi2.Pevnod.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Luzrifi2.Pevnod.R
import com.Luzrifi2.Pevnod.core.config.GameConfig
import com.Luzrifi2.Pevnod.domain.model.DropOutcome
import com.Luzrifi2.Pevnod.domain.model.RunResult
import com.Luzrifi2.Pevnod.domain.repository.CollectionRepository
import com.Luzrifi2.Pevnod.domain.repository.DailyRepository
import com.Luzrifi2.Pevnod.domain.repository.ProgressRepository
import com.Luzrifi2.Pevnod.domain.repository.SettingsRepository
import com.Luzrifi2.Pevnod.domain.usecase.DailySeedUseCase
import com.Luzrifi2.Pevnod.domain.usecase.GenerateLevelUseCase
import com.Luzrifi2.Pevnod.domain.usecase.RotateSegmentUseCase
import com.Luzrifi2.Pevnod.domain.usecase.ScoreRunUseCase
import com.Luzrifi2.Pevnod.domain.usecase.SimulateDropUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(
    private val progress: ProgressRepository,
    private val settings: SettingsRepository,
    private val collection: CollectionRepository,
    private val daily: DailyRepository,
    private val generate: GenerateLevelUseCase,
    private val simulate: SimulateDropUseCase,
    private val rotate: RotateSegmentUseCase,
    private val score: ScoreRunUseCase,
    private val dailySeed: DailySeedUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val eventChannel = Channel<GameEvent>(Channel.BUFFERED)
    val events: Flow<GameEvent> = eventChannel.receiveAsFlow()

    private val attempts = HashMap<Int, Int>()
    private var cascadeJob: Job? = null
    private var traceJob: Job? = null
    private var autoJob: Job? = null
    private var preparedToken = -1

    fun prepare(levelIndex: Int, dailyRun: Boolean, token: Int) {
        if (preparedToken == token) {
            return
        }
        preparedToken = token
        cancelJobs()
        viewModelScope.launch {
            val profile = progress.load()
            val appSettings = settings.load()
            val core = collection.coreById(profile.equippedCore)
            val today = dailySeed.epochDay(System.currentTimeMillis())
            val attemptNumber = (attempts[levelIndex] ?: 0) + 1
            attempts[levelIndex] = attemptNumber
            val level = generate(
                levelIndex = levelIndex,
                attempt = attemptNumber,
                daily = dailyRun,
                dailySeed = dailySeed(today)
            )
            _state.value = GameUiState(
                levelIndex = levelIndex,
                daily = dailyRun,
                seed = level.seed,
                attempt = attemptNumber,
                cells = level.cells,
                launchColumn = level.launchColumn,
                targetPocket = level.targetPocket,
                moveLimit = level.moveLimit,
                movesLeft = level.moveLimit,
                flux = profile.flux,
                traceAssist = appSettings.traceAssist,
                fastCascade = appSettings.fastCascade,
                highContrast = appSettings.highContrast,
                fallback = level.fallback,
                coreTint = core.tint,
                orbRow = -1,
                orbColumn = level.launchColumn
            )
        }
    }

    fun onTileTap(index: Int) {
        val current = _state.value
        if (current.boardLocked) {
            return
        }
        val rotated = rotate(current.cells, index)
        if (rotated == null) {
            _state.update {
                it.copy(shakeIndex = index, shakeTick = it.shakeTick + 1)
            }
            return
        }
        val remaining = current.movesLeft - 1
        _state.update {
            it.copy(
                cells = rotated,
                movesLeft = remaining,
                shakeIndex = -1,
                traceVisible = false,
                statusRes = R.string.hint_rotate
            )
        }
        if (remaining <= 0) {
            releaseWhenOutOfMoves()
        }
    }

    fun onTrace() {
        val current = _state.value
        if (!current.canTrace) {
            return
        }
        val cost = current.traceCost
        traceJob?.cancel()
        traceJob = viewModelScope.launch {
            val preview = simulate(current.cells, current.launchColumn, current.targetPocket)
            val remainingFlux = current.flux - cost
            _state.update {
                it.copy(
                    flux = remainingFlux,
                    traceUsed = true,
                    tracePath = preview.steps,
                    traceVisible = true
                )
            }
            if (cost > 0) {
                val profile = progress.load()
                progress.save(profile.copy(flux = remainingFlux))
            }
            delay(GameConfig.TRACE_VISIBLE_MS)
            _state.update { it.copy(traceVisible = false) }
        }
    }

    fun onDrop() {
        val current = _state.value
        if (!current.canDrop) {
            return
        }
        autoJob?.cancel()
        cascadeJob?.cancel()
        cascadeJob = viewModelScope.launch {
            val result = simulate(current.cells, current.launchColumn, current.targetPocket)
            val stepMs = if (current.fastCascade) {
                GameConfig.CASCADE_FAST_MS
            } else {
                GameConfig.CASCADE_NORMAL_MS
            }
            val multiplier = if (current.daily) 2 else 1
            _state.update {
                it.copy(
                    phase = GamePhase.DROPPING,
                    trail = emptyList(),
                    traceVisible = false,
                    statusRes = R.string.state_in_flight
                )
            }
            for (step in result.steps) {
                _state.update {
                    it.copy(
                        orbRow = step.row,
                        orbColumn = step.column,
                        trail = it.trail + step,
                        flux = it.flux + if (step.charged) multiplier else 0
                    )
                }
                delay(stepMs)
            }
            val stars = score(result.outcome, current.movesLeft, current.moveLimit)
            val bonus = if (stars == 3) GameConfig.THREE_STAR_BONUS else 0
            val verdictRes = when (result.outcome) {
                DropOutcome.LOCKED -> R.string.verdict_locked
                DropOutcome.SEALED -> R.string.verdict_sealed
                DropOutcome.OFF_TARGET -> R.string.verdict_off_target
            }
            _state.update {
                it.copy(
                    phase = GamePhase.RESOLVED,
                    statusRes = verdictRes,
                    landedColumn = result.landedColumn,
                    flux = it.flux + bonus
                )
            }
            delay(GameConfig.VERDICT_HOLD_MS)
            val runResult = RunResult(
                levelIndex = current.levelIndex,
                daily = current.daily,
                outcome = result.outcome,
                stars = stars,
                movesLeft = current.movesLeft,
                moveLimit = current.moveLimit,
                fluxGained = result.fluxGained * multiplier + bonus,
                landedColumn = result.landedColumn,
                targetPocket = current.targetPocket,
                launchColumn = current.launchColumn,
                path = result.steps,
                cells = current.cells
            )
            persist(runResult, _state.value.flux)
            eventChannel.send(GameEvent.Finished(runResult))
        }
    }

    fun pause() {
        cancelJobs()
        _state.update {
            if (it.phase == GamePhase.DROPPING) {
                it.copy(
                    phase = GamePhase.IDLE,
                    trail = emptyList(),
                    orbRow = -1,
                    statusRes = R.string.hint_rotate
                )
            } else {
                it
            }
        }
    }

    fun openPause() {
        pause()
        _state.update { it.copy(paused = true) }
    }

    fun resume() {
        _state.update { it.copy(paused = false) }
    }

    fun leaveToMenu() {
        cancelJobs()
        viewModelScope.launch {
            eventChannel.send(GameEvent.LeaveToMenu)
        }
    }

    private fun releaseWhenOutOfMoves() {
        autoJob?.cancel()
        autoJob = viewModelScope.launch {
            _state.update { it.copy(statusRes = R.string.state_moves_spent) }
            delay(GameConfig.AUTO_DROP_DELAY_MS)
            onDrop()
        }
    }

    private fun persist(result: RunResult, finalFlux: Int) {
        val profile = progress.load()
        val won = result.outcome == DropOutcome.LOCKED
        val cleared = if (won) profile.clearedLevels + result.levelIndex else profile.clearedLevels
        val bestStars = maxOf(profile.starsByLevel[result.levelIndex] ?: 0, result.stars)
        val stars = if (won) profile.starsByLevel + mapOf(result.levelIndex to bestStars) else profile.starsByLevel
        val efficiency = score.efficiency(result.movesLeft, result.moveLimit)
        val nextLevel = if (won && !result.daily) {
            minOf(result.levelIndex + 1, GameConfig.TOTAL_ROUTES)
        } else {
            profile.currentLevel
        }
        progress.save(
            profile.copy(
                currentLevel = nextLevel,
                clearedLevels = cleared,
                starsByLevel = stars,
                flux = finalFlux,
                bestEfficiency = if (won) maxOf(profile.bestEfficiency, efficiency) else profile.bestEfficiency,
                lastRoute = result.levelIndex,
                lastStars = result.stars
            )
        )
        if (result.daily) {
            val today = dailySeed.epochDay(System.currentTimeMillis())
            val record = daily.load(today)
            val history = record.history.toMutableList()
            if (history.isNotEmpty()) {
                history[history.lastIndex] = if (won) 1 else 2
            }
            daily.save(
                record.copy(
                    epochDay = today,
                    playedToday = true,
                    stars = result.stars,
                    streak = if (won) record.streak + 1 else 0,
                    history = history
                )
            )
        }
    }

    private fun cancelJobs() {
        cascadeJob?.cancel()
        traceJob?.cancel()
        autoJob?.cancel()
        cascadeJob = null
        traceJob = null
        autoJob = null
    }

    override fun onCleared() {
        cancelJobs()
        super.onCleared()
    }
}
