package com.Luzrifi2.Pevnod.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.Luzrifi2.Pevnod.domain.repository.CollectionRepository
import com.Luzrifi2.Pevnod.domain.repository.DailyRepository
import com.Luzrifi2.Pevnod.domain.repository.ProgressRepository
import com.Luzrifi2.Pevnod.domain.repository.SettingsRepository
import com.Luzrifi2.Pevnod.domain.usecase.DailySeedUseCase
import com.Luzrifi2.Pevnod.domain.usecase.GenerateLevelUseCase
import com.Luzrifi2.Pevnod.domain.usecase.RotateSegmentUseCase
import com.Luzrifi2.Pevnod.domain.usecase.ScoreRunUseCase
import com.Luzrifi2.Pevnod.domain.usecase.SimulateDropUseCase
import com.Luzrifi2.Pevnod.domain.usecase.UnlockCoreUseCase
import com.Luzrifi2.Pevnod.presentation.app.AppViewModel
import com.Luzrifi2.Pevnod.presentation.game.GameViewModel
import com.Luzrifi2.Pevnod.presentation.gameover.GameOverViewModel
import com.Luzrifi2.Pevnod.presentation.menu.MenuViewModel
import com.Luzrifi2.Pevnod.presentation.panels.CollectionViewModel
import com.Luzrifi2.Pevnod.presentation.panels.DailyViewModel
import com.Luzrifi2.Pevnod.presentation.panels.ProgressViewModel
import com.Luzrifi2.Pevnod.presentation.panels.SettingsViewModel
import com.Luzrifi2.Pevnod.presentation.splash.SplashViewModel

class AppViewModelFactory(
    private val progress: ProgressRepository,
    private val settings: SettingsRepository,
    private val collection: CollectionRepository,
    private val daily: DailyRepository
) : ViewModelProvider.Factory {

    private val simulate = SimulateDropUseCase()
    private val generate = GenerateLevelUseCase(simulate)
    private val rotate = RotateSegmentUseCase()
    private val score = ScoreRunUseCase()
    private val dailySeed = DailySeedUseCase()
    private val unlock = UnlockCoreUseCase()

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val created: ViewModel = when {
            modelClass.isAssignableFrom(AppViewModel::class.java) ->
                AppViewModel()
            modelClass.isAssignableFrom(SplashViewModel::class.java) ->
                SplashViewModel()
            modelClass.isAssignableFrom(MenuViewModel::class.java) ->
                MenuViewModel(progress, daily, collection, dailySeed)
            modelClass.isAssignableFrom(GameViewModel::class.java) ->
                GameViewModel(
                    progress, settings, collection, daily,
                    generate, simulate, rotate, score, dailySeed
                )
            modelClass.isAssignableFrom(GameOverViewModel::class.java) ->
                GameOverViewModel(progress, collection)
            modelClass.isAssignableFrom(ProgressViewModel::class.java) ->
                ProgressViewModel(progress, daily, dailySeed)
            modelClass.isAssignableFrom(CollectionViewModel::class.java) ->
                CollectionViewModel(progress, collection, unlock)
            modelClass.isAssignableFrom(DailyViewModel::class.java) ->
                DailyViewModel(daily, dailySeed, progress)
            modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                SettingsViewModel(settings, progress)
            else -> throw IllegalArgumentException(modelClass.name)
        }
        @Suppress("UNCHECKED_CAST")
        return created as T
    }
}
