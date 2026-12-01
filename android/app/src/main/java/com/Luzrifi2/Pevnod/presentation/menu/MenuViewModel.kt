package com.Luzrifi2.Pevnod.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Luzrifi2.Pevnod.domain.repository.CollectionRepository
import com.Luzrifi2.Pevnod.domain.repository.DailyRepository
import com.Luzrifi2.Pevnod.domain.repository.ProgressRepository
import com.Luzrifi2.Pevnod.domain.usecase.DailySeedUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MenuViewModel(
    private val progress: ProgressRepository,
    private val daily: DailyRepository,
    private val collection: CollectionRepository,
    private val dailySeed: DailySeedUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(MenuUiState())
    val state: StateFlow<MenuUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val profile = progress.load()
            val today = dailySeed.epochDay(System.currentTimeMillis())
            val record = daily.load(today)
            val catalogue = collection.catalogue()
            _state.update {
                it.copy(
                    currentLevel = profile.currentLevel,
                    flux = profile.flux,
                    clearedCount = profile.clearedCount,
                    ownedCores = profile.ownedCores.size,
                    totalCores = catalogue.size,
                    streak = record.streak,
                    streakHistory = record.history,
                    lastRoute = profile.lastRoute,
                    lastStars = profile.lastStars,
                    bestEfficiency = profile.bestEfficiency
                )
            }
        }
    }
}
