package com.Luzrifi2.Pevnod.presentation.panels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Luzrifi2.Pevnod.domain.model.AppSettings
import com.Luzrifi2.Pevnod.domain.repository.ProgressRepository
import com.Luzrifi2.Pevnod.domain.repository.SettingsRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val traceAssist: Boolean = false,
    val fastCascade: Boolean = false,
    val highContrast: Boolean = false
)

class SettingsViewModel(
    private val settings: SettingsRepository,
    private val progress: ProgressRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    private val resetChannel = Channel<Boolean>(Channel.BUFFERED)
    val resetEvents: Flow<Boolean> = resetChannel.receiveAsFlow()

    init {
        reload()
    }

    fun reload() {
        viewModelScope.launch {
            val stored = settings.load()
            _state.update {
                it.copy(
                    traceAssist = stored.traceAssist,
                    fastCascade = stored.fastCascade,
                    highContrast = stored.highContrast
                )
            }
        }
    }

    fun toggleTraceAssist() {
        apply(_state.value.copy(traceAssist = !_state.value.traceAssist))
    }

    fun toggleCascadeSpeed() {
        apply(_state.value.copy(fastCascade = !_state.value.fastCascade))
    }

    fun toggleHighContrast() {
        apply(_state.value.copy(highContrast = !_state.value.highContrast))
    }

    fun resetProgress() {
        viewModelScope.launch {
            progress.reset()
            resetChannel.send(true)
        }
    }

    private fun apply(next: SettingsUiState) {
        _state.value = next
        viewModelScope.launch {
            settings.save(
                AppSettings(
                    traceAssist = next.traceAssist,
                    fastCascade = next.fastCascade,
                    highContrast = next.highContrast
                )
            )
        }
    }
}
