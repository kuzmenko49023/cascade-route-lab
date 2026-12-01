package com.Luzrifi2.Pevnod.domain.usecase

import com.Luzrifi2.Pevnod.domain.model.CoreSkin
import com.Luzrifi2.Pevnod.domain.model.PlayerProfile

class UnlockCoreUseCase {

    fun affordable(profile: PlayerProfile, core: CoreSkin): Boolean =
        profile.totalStars >= core.starCost && profile.flux >= core.fluxCost

    operator fun invoke(profile: PlayerProfile, core: CoreSkin): PlayerProfile {
        if (profile.ownedCores.contains(core.id)) {
            return profile.copy(equippedCore = core.id)
        }
        if (!affordable(profile, core)) {
            return profile
        }
        return profile.copy(
            flux = profile.flux - core.fluxCost,
            ownedCores = profile.ownedCores + core.id,
            equippedCore = core.id
        )
    }
}
