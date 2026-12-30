package com.manikandan.applock.core.data.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.manikandan.applock.core.data.local.db.AppDatabase
import com.manikandan.applock.core.data.local.db.LockedAppsDao
import com.manikandan.applock.core.data.repository.InstalledAppsRepositoryImpl
import com.manikandan.applock.core.data.repository.LockedAppsRepositoryImpl
import com.manikandan.applock.core.data.repository.SettingsRepositoryImpl
import com.manikandan.applock.domain.InstalledAppsRepository
import com.manikandan.applock.domain.LockedAppsRepository
import com.manikandan.applock.domain.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataRepositoryModule {

    @Binds
    @Singleton
    abstract fun bindInstalledAppsRepository(
        impl: InstalledAppsRepositoryImpl
    ): InstalledAppsRepository

    @Binds
    @Singleton
    abstract fun bindLockedAppsRepository(
        impl: LockedAppsRepositoryImpl
    ): LockedAppsRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(
        impl: SettingsRepositoryImpl
    ): SettingsRepository
}

@Module
@InstallIn(SingletonComponent::class)
object DataProvidersModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "applock_database"
        ).build()
    }

    @Provides
    @Singleton
    fun provideLockedAppsDao(
        database: AppDatabase
    ): LockedAppsDao {
        return database.lockedAppsDao()
    }

    @Provides
    @Singleton
    fun provideDataStore(
        @ApplicationContext context: Context
    ): DataStore<Preferences> {
        return PreferenceDataStoreFactory.create(
            produceFile = { context.preferencesDataStoreFile("applock_settings") }
        )
    }
}
