package com.Luzrifi2.Pevnod.domain.usecase

import com.Luzrifi2.Pevnod.core.config.GameConfig

class DailySeedUseCase {

    fun epochDay(millis: Long): Long = millis / 86400000L

    operator fun invoke(epochDay: Long): Int {
        val raw = (epochDay * GameConfig.SEED_LEVEL_FACTOR) % 1000003L
        return (if (raw < 0) -raw else raw).toInt()
    }

    fun levelFor(epochDay: Long): Int {
        val span = GameConfig.TOTAL_ROUTES
        val raw = (epochDay % span).toInt()
        return (if (raw < 0) raw + span else raw) + 1
    }
}
