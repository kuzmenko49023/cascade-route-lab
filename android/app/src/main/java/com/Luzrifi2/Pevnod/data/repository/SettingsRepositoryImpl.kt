package com.Luzrifi2.Pevnod.data.repository

import com.Luzrifi2.Pevnod.data.local.PreferencesStore
import com.Luzrifi2.Pevnod.domain.model.AppSettings
import com.Luzrifi2.Pevnod.domain.repository.SettingsRepository

class SettingsRepositoryImpl(private val store: PreferencesStore) : SettingsRepository {

    override fun load(): AppSettings = AppSettings(
        traceAssist = store.readBoolean(KEY_TRACE_ASSIST, false),
        fastCascade = store.readBoolean(KEY_FAST_CASCADE, false),
        highContrast = store.readBoolean(KEY_HIGH_CONTRAST, false)
    )

    override fun save(settings: AppSettings) {
        store.writeBoolean(KEY_TRACE_ASSIST, settings.traceAssist)
        store.writeBoolean(KEY_FAST_CASCADE, settings.fastCascade)
        store.writeBoolean(KEY_HIGH_CONTRAST, settings.highContrast)
    }

    private companion object {
        const val KEY_TRACE_ASSIST = "setting_trace_assist"
        const val KEY_FAST_CASCADE = "setting_fast_cascade"
        const val KEY_HIGH_CONTRAST = "setting_high_contrast"
    }
}
