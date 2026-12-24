package com.merhafo7.sezkot.core.di

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import com.merhafo7.sezkot.data.local.RoutePreferences
import com.merhafo7.sezkot.data.repository.ProgressRepositoryImpl
import com.merhafo7.sezkot.data.repository.SettingsRepositoryImpl

object ServiceLocator {

    private var factory: ViewModelProvider.Factory? = null

    fun init(context: Context) {
        if (factory == null) {
            val preferences = RoutePreferences(context.applicationContext)
            factory = AppViewModelFactory(
                ProgressRepositoryImpl(preferences),
                SettingsRepositoryImpl(preferences)
            )
        }
    }

    fun viewModelFactory(): ViewModelProvider.Factory = checkNotNull(factory)
}
