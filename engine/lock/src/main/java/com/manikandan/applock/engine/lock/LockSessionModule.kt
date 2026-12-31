package com.manikandan.applock.engine.lock

import com.manikandan.applock.domain.RelockPolicy
import com.manikandan.applock.domain.SettingsRepository
import com.manikandan.applock.domain.UnlockSessions
import com.manikandan.applock.domain.UnlockSessionsImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LockSessionModule {

    @Provides
    @Singleton
    fun provideUnlockSessions(
        settingsRepository: SettingsRepository
    ): UnlockSessions {
        val currentPolicy = AtomicReference(RelockPolicy.IMMEDIATELY)

        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            settingsRepository.relockPolicy.collect { policy ->
                currentPolicy.set(policy)
            }
        }

        return UnlockSessionsImpl(
            clock = { System.currentTimeMillis() },
            getRelockPolicy = { currentPolicy.get() }
        )
    }
}
