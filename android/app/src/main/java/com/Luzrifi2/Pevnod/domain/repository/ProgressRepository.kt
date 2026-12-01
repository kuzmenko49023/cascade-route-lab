package com.Luzrifi2.Pevnod.domain.repository

import com.Luzrifi2.Pevnod.domain.model.PlayerProfile

interface ProgressRepository {
    fun load(): PlayerProfile
    fun save(profile: PlayerProfile)
    fun reset()
}
