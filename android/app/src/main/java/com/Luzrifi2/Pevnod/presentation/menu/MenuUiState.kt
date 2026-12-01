package com.Luzrifi2.Pevnod.presentation.menu

import com.Luzrifi2.Pevnod.core.config.GameConfig

data class MenuUiState(
    val currentLevel: Int = 1,
    val totalRoutes: Int = GameConfig.TOTAL_ROUTES,
    val flux: Int = 0,
    val clearedCount: Int = 0,
    val ownedCores: Int = 1,
    val totalCores: Int = 1,
    val streak: Int = 0,
    val streakHistory: List<Int> = emptyList(),
    val lastRoute: Int = 0,
    val lastStars: Int = 0,
    val bestEfficiency: Int = 0
)
