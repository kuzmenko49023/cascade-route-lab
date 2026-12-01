package com.Luzrifi2.Pevnod.domain.usecase

import com.Luzrifi2.Pevnod.core.config.GameConfig
import com.Luzrifi2.Pevnod.domain.model.DropOutcome

class ScoreRunUseCase {

    operator fun invoke(outcome: DropOutcome, movesLeft: Int, moveLimit: Int): Int {
        if (outcome != DropOutcome.LOCKED) {
            return 0
        }
        if (moveLimit <= 0) {
            return 1
        }
        val ratio = movesLeft.toFloat() / moveLimit.toFloat()
        return when {
            ratio >= GameConfig.THREE_STAR_RATIO -> 3
            ratio >= GameConfig.TWO_STAR_RATIO -> 2
            else -> 1
        }
    }

    fun efficiency(movesLeft: Int, moveLimit: Int): Int {
        if (moveLimit <= 0) {
            return 0
        }
        return (movesLeft * 100) / moveLimit
    }
}
