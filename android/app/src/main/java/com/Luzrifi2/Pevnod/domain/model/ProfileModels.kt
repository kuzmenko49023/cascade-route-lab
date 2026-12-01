package com.Luzrifi2.Pevnod.domain.model

data class CoreSkin(
    val id: String,
    val nameRes: Int,
    val tint: Long,
    val starCost: Int,
    val fluxCost: Int
)

data class PlayerProfile(
    val currentLevel: Int,
    val clearedLevels: Set<Int>,
    val starsByLevel: Map<Int, Int>,
    val flux: Int,
    val bestEfficiency: Int,
    val equippedCore: String,
    val ownedCores: Set<String>,
    val lastRoute: Int,
    val lastStars: Int
) {
    val totalStars: Int get() = starsByLevel.values.sum()
    val clearedCount: Int get() = clearedLevels.size
}

data class DailyRecord(
    val epochDay: Long,
    val playedToday: Boolean,
    val stars: Int,
    val streak: Int,
    val history: List<Int>,
    val corrupted: Boolean
)

data class AppSettings(
    val traceAssist: Boolean,
    val fastCascade: Boolean,
    val highContrast: Boolean
)
