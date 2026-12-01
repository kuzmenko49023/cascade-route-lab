package com.Luzrifi2.Pevnod.presentation.panels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Luzrifi2.Pevnod.domain.repository.DailyRepository
import com.Luzrifi2.Pevnod.domain.repository.ProgressRepository
import com.Luzrifi2.Pevnod.domain.usecase.DailySeedUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DailyUiState(
    val epochDay: Long = 0L,
    val seed: Int = 0,
    val levelIndex: Int = 1,
    val playedToday: Boolean = false,
    val stars: Int = 0,
    val streak: Int = 0,
    val history: List<Int> = emptyList(),
    val corrupted: Boolean = false,
    val flux: Int = 0
)

class DailyViewModel(
    private val daily: DailyRepository,
    private val dailySeed: DailySeedUseCase,
    private val progress: ProgressRepository
) : ViewModel() {

    private val _state = MutableStateFlow(DailyUiState())
    val state: StateFlow<DailyUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val today = dailySeed.epochDay(System.currentTimeMillis())
            val record = daily.load(today)
            _state.update {
                it.copy(
                    epochDay = today,
                    seed = dailySeed(today),
                    levelIndex = dailySeed.levelFor(today),
                    playedToday = record.playedToday,
                    stars = record.stars,
                    streak = record.streak,
                    history = record.history,
                    corrupted = record.corrupted,
                    flux = progress.load().flux
                )
            }
        }
    }

    fun rebuild() {
        viewModelScope.launch {
            val today = dailySeed.epochDay(System.currentTimeMillis())
            val record = daily.rebuild(today)
            _state.update {
                it.copy(
                    epochDay = today,
                    playedToday = record.playedToday,
                    stars = record.stars,
                    streak = record.streak,
                    history = record.history,
                    corrupted = false
                )
            }
        }
    }
}
