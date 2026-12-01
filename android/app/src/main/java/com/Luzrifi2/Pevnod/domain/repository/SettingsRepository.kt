package com.Luzrifi2.Pevnod.domain.repository

import com.Luzrifi2.Pevnod.domain.model.AppSettings

interface SettingsRepository {
    fun load(): AppSettings
    fun save(settings: AppSettings)
}
