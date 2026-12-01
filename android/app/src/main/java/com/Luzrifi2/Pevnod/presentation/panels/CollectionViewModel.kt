package com.Luzrifi2.Pevnod.presentation.panels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Luzrifi2.Pevnod.domain.model.CoreSkin
import com.Luzrifi2.Pevnod.domain.repository.CollectionRepository
import com.Luzrifi2.Pevnod.domain.repository.ProgressRepository
import com.Luzrifi2.Pevnod.domain.usecase.UnlockCoreUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CollectionUiState(
    val cores: List<CoreSkin> = emptyList(),
    val owned: Set<String> = emptySet(),
    val equipped: String = "",
    val flux: Int = 0,
    val totalStars: Int = 0
)

class CollectionViewModel(
    private val progress: ProgressRepository,
    private val collection: CollectionRepository,
    private val unlock: UnlockCoreUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(CollectionUiState())
    val state: StateFlow<CollectionUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val profile = progress.load()
            _state.update {
                it.copy(
                    cores = collection.catalogue(),
                    owned = profile.ownedCores,
                    equipped = profile.equippedCore,
                    flux = profile.flux,
                    totalStars = profile.totalStars
                )
            }
        }
    }

    fun select(core: CoreSkin) {
        viewModelScope.launch {
            val profile = progress.load()
            val updated = unlock(profile, core)
            if (updated != profile) {
                progress.save(updated)
            }
            _state.update {
                it.copy(
                    owned = updated.ownedCores,
                    equipped = updated.equippedCore,
                    flux = updated.flux,
                    totalStars = updated.totalStars
                )
            }
        }
    }

    fun affordable(core: CoreSkin): Boolean {
        val current = _state.value
        return current.totalStars >= core.starCost && current.flux >= core.fluxCost
    }
}
