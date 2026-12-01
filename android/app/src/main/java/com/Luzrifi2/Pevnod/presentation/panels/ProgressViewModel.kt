package com.Luzrifi2.Pevnod.presentation.panels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Luzrifi2.Pevnod.core.config.GameConfig
import com.Luzrifi2.Pevnod.domain.repository.DailyRepository
import com.Luzrifi2.Pevnod.domain.repository.ProgressRepository
import com.Luzrifi2.Pevnod.domain.usecase.DailySeedUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProgressUiState(
    val clearedCount: Int = 0,
    val totalStars: Int = 0,
    val flux: Int = 0,
    val streak: Int = 0,
    val totalRoutes: Int = GameConfig.TOTAL_ROUTES,
    val starsByLevel: Map<Int, Int> = emptyMap()
)

class ProgressViewModel(
    private val progress: ProgressRepository,
    private val daily: DailyRepository,
    private val dailySeed: DailySeedUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ProgressUiState())
    val state: StateFlow<ProgressUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val profile = progress.load()
            val record = daily.load(dailySeed.epochDay(System.currentTimeMillis()))
            _state.update {
                it.copy(
                    clearedCount = profile.clearedCount,
                    totalStars = profile.totalStars,
                    flux = profile.flux,
                    streak = record.streak,
                    starsByLevel = profile.starsByLevel
                )
            }
        }
    }
}
