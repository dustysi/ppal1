package com.pouchpal.app.di

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.room.Room
import com.pouchpal.app.data.AppDatabase
import com.pouchpal.app.data.PreferencesRepository
import com.pouchpal.app.data.UsageRepository
import com.pouchpal.app.ui.history.HistoryViewModel
import com.pouchpal.app.ui.home.HomeViewModel
import com.pouchpal.app.ui.settings.SettingsViewModel

object ServiceLocator {
    @Volatile
    private var database: AppDatabase? = null

    @Volatile
    private var usageRepository: UsageRepository? = null

    @Volatile
    private var preferencesRepository: PreferencesRepository? = null

    fun provideUsageRepository(context: Context): UsageRepository {
        return usageRepository ?: synchronized(this) {
            usageRepository ?: UsageRepository(provideDatabase(context).dayUsageDao()).also {
                usageRepository = it
            }
        }
    }

    fun providePreferencesRepository(context: Context): PreferencesRepository {
        return preferencesRepository ?: synchronized(this) {
            preferencesRepository ?: PreferencesRepository.getInstance(context).also {
                preferencesRepository = it
            }
        }
    }

    private fun provideDatabase(context: Context): AppDatabase {
        return database ?: synchronized(this) {
            database ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "pouchpal.db"
            ).fallbackToDestructiveMigration().build().also { database = it }
        }
    }

    fun provideHomeViewModelFactory(context: Context): ViewModelProvider.Factory {
        val usageRepo = provideUsageRepository(context)
        val preferencesRepo = providePreferencesRepository(context)
        return viewModelFactory { HomeViewModel(usageRepo, preferencesRepo) }
    }

    fun provideHistoryViewModelFactory(context: Context): ViewModelProvider.Factory {
        val usageRepo = provideUsageRepository(context)
        return viewModelFactory { HistoryViewModel(usageRepo) }
    }

    fun provideSettingsViewModelFactory(context: Context): ViewModelProvider.Factory {
        val usageRepo = provideUsageRepository(context)
        val preferencesRepo = providePreferencesRepository(context)
        return viewModelFactory { SettingsViewModel(usageRepo, preferencesRepo) }
    }

    private fun <T : ViewModel> viewModelFactory(initializer: () -> T): ViewModelProvider.Factory {
        return object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return initializer() as T
            }
        }
    }
}
