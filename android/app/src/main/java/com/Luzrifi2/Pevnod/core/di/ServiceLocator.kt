package com.Luzrifi2.Pevnod.core.di

import android.content.Context
import com.Luzrifi2.Pevnod.data.local.PreferencesStore
import com.Luzrifi2.Pevnod.data.repository.CollectionRepositoryImpl
import com.Luzrifi2.Pevnod.data.repository.DailyRepositoryImpl
import com.Luzrifi2.Pevnod.data.repository.ProgressRepositoryImpl
import com.Luzrifi2.Pevnod.data.repository.SettingsRepositoryImpl

object ServiceLocator {

    private var viewModelFactory: AppViewModelFactory? = null

    fun init(context: Context) {
        if (viewModelFactory != null) {
            return
        }
        val store = PreferencesStore(context.applicationContext)
        viewModelFactory = AppViewModelFactory(
            progress = ProgressRepositoryImpl(store),
            settings = SettingsRepositoryImpl(store),
            collection = CollectionRepositoryImpl(),
            daily = DailyRepositoryImpl(store)
        )
    }

    val factory: AppViewModelFactory
        get() = checkNotNull(viewModelFactory) { "ServiceLocator was not initialised" }
}
