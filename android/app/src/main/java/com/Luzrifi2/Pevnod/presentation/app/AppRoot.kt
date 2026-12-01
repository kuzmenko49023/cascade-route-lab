package com.Luzrifi2.Pevnod.presentation.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Luzrifi2.Pevnod.core.config.GameConfig
import com.Luzrifi2.Pevnod.core.di.ServiceLocator
import com.Luzrifi2.Pevnod.core.navigation.Screen
import com.Luzrifi2.Pevnod.core.theme.BgDeep
import com.Luzrifi2.Pevnod.presentation.game.GameScreen
import com.Luzrifi2.Pevnod.presentation.gameover.GameOverScreen
import com.Luzrifi2.Pevnod.presentation.menu.MenuScreen
import com.Luzrifi2.Pevnod.presentation.panels.CollectionPanel
import com.Luzrifi2.Pevnod.presentation.panels.DailyPanel
import com.Luzrifi2.Pevnod.presentation.panels.ProgressPanel
import com.Luzrifi2.Pevnod.presentation.panels.SettingsPanel
import com.Luzrifi2.Pevnod.presentation.splash.SplashScreen

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = ServiceLocator.factory)
    val screen by appViewModel.screen.collectAsStateWithLifecycle()
    val canGoBack by appViewModel.canGoBack.collectAsStateWithLifecycle()

    BackHandler(enabled = canGoBack) {
        appViewModel.back()
    }

    Box(modifier = Modifier.fillMaxSize().background(BgDeep)) {
        AnimatedContent(
            targetState = screen,
            contentKey = { current -> current::class },
            transitionSpec = {
                (
                    fadeIn(tween(GameConfig.SCREEN_FADE_MS)) +
                        slideInVertically { full -> full / 12 }
                    ).togetherWith(fadeOut(tween(GameConfig.SCREEN_FADE_MS)))
            },
            label = "screen_host"
        ) { current ->
            when (current) {
                is Screen.Splash -> SplashScreen(
                    onFinished = { appViewModel.openMenu() }
                )

                is Screen.Menu -> MenuScreen(
                    onPlay = { level -> appViewModel.openRoute(level, false) },
                    onProgress = { appViewModel.navigate(Screen.Progress) },
                    onCollection = { appViewModel.navigate(Screen.Collection) },
                    onDaily = { appViewModel.navigate(Screen.Daily) },
                    onSettings = { appViewModel.navigate(Screen.Settings) }
                )

                is Screen.Game -> GameScreen(
                    levelIndex = current.levelIndex,
                    daily = current.daily,
                    token = current.token,
                    onGameOver = { result -> appViewModel.showResult(result) },
                    onMenu = { appViewModel.openMenu() }
                )

                is Screen.GameOver -> GameOverScreen(
                    result = current.result,
                    onPlayAgain = {
                        appViewModel.replayRoute(current.result.levelIndex, current.result.daily)
                    },
                    onNextRoute = {
                        appViewModel.replayRoute(current.result.levelIndex + 1, false)
                    },
                    onMenu = { appViewModel.openMenu() }
                )

                is Screen.Progress -> ProgressPanel(
                    onMenu = { appViewModel.openMenu() }
                )

                is Screen.Collection -> CollectionPanel(
                    onMenu = { appViewModel.openMenu() }
                )

                is Screen.Daily -> DailyPanel(
                    onMenu = { appViewModel.openMenu() },
                    onStartDaily = { level -> appViewModel.openRoute(level, true) }
                )

                is Screen.Settings -> SettingsPanel(
                    onMenu = { appViewModel.openMenu() }
                )
            }
        }
    }
}
