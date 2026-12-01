package com.Luzrifi2.Pevnod.presentation.gameover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Luzrifi2.Pevnod.domain.repository.CollectionRepository
import com.Luzrifi2.Pevnod.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GameOverUiState(
    val flux: Int = 0,
    val currentLevel: Int = 1,
    val totalStars: Int = 0,
    val coreTint: Long = 0xFF00F5FF
)

class GameOverViewModel(
    private val progress: ProgressRepository,
    private val collection: CollectionRepository
) : ViewModel() {

    private val _state = MutableStateFlow(GameOverUiState())
    val state: StateFlow<GameOverUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val profile = progress.load()
            val core = collection.coreById(profile.equippedCore)
            _state.update {
                it.copy(
                    flux = profile.flux,
                    currentLevel = profile.currentLevel,
                    totalStars = profile.totalStars,
                    coreTint = core.tint
                )
            }
        }
    }
}
