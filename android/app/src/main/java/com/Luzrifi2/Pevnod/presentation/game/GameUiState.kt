package com.Luzrifi2.Pevnod.presentation.game

import com.Luzrifi2.Pevnod.R
import com.Luzrifi2.Pevnod.core.config.GameConfig
import com.Luzrifi2.Pevnod.domain.model.DropStep
import com.Luzrifi2.Pevnod.domain.model.RunResult
import com.Luzrifi2.Pevnod.domain.model.Segment

enum class GamePhase { IDLE, DROPPING, RESOLVED }

data class GameUiState(
    val levelIndex: Int = 1,
    val daily: Boolean = false,
    val seed: Int = 0,
    val attempt: Int = 1,
    val cells: List<Segment> = emptyList(),
    val launchColumn: Int = 0,
    val targetPocket: Int = 0,
    val moveLimit: Int = 0,
    val movesLeft: Int = 0,
    val flux: Int = 0,
    val phase: GamePhase = GamePhase.IDLE,
    val orbRow: Int = -1,
    val orbColumn: Int = 0,
    val trail: List<DropStep> = emptyList(),
    val tracePath: List<DropStep> = emptyList(),
    val traceVisible: Boolean = false,
    val traceUsed: Boolean = false,
    val traceAssist: Boolean = false,
    val fastCascade: Boolean = false,
    val highContrast: Boolean = false,
    val statusRes: Int = R.string.hint_rotate,
    val landedColumn: Int = -1,
    val fallback: Boolean = false,
    val paused: Boolean = false,
    val coreTint: Long = 0xFF00F5FF,
    val shakeIndex: Int = -1,
    val shakeTick: Int = 0
) {
    val traceCost: Int
        get() = if (traceAssist && !traceUsed) 0 else GameConfig.TRACE_COST

    val canTrace: Boolean
        get() = phase == GamePhase.IDLE && cells.isNotEmpty() && flux >= traceCost

    val canDrop: Boolean
        get() = phase == GamePhase.IDLE && cells.isNotEmpty()

    val boardLocked: Boolean
        get() = phase != GamePhase.IDLE || paused || movesLeft <= 0
}

sealed interface GameEvent {
    data class Finished(val result: RunResult) : GameEvent
    data object LeaveToMenu : GameEvent
}
