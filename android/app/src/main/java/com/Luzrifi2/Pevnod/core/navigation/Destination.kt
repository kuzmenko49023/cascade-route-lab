package com.Luzrifi2.Pevnod.core.navigation

import com.Luzrifi2.Pevnod.domain.model.RunResult

sealed interface Screen {
    data object Splash : Screen
    data object Menu : Screen
    data class Game(val levelIndex: Int, val daily: Boolean, val token: Int) : Screen
    data class GameOver(val result: RunResult) : Screen
    data object Progress : Screen
    data object Collection : Screen
    data object Daily : Screen
    data object Settings : Screen
}
