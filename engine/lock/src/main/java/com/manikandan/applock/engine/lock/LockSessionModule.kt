package com.manikandan.applock.engine.lock

import com.manikandan.applock.domain.RelockPolicy
import com.manikandan.applock.domain.UnlockSessions
import com.manikandan.applock.domain.UnlockSessionsImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LockSessionModule {

    @Provides
    @Singleton
    fun provideUnlockSessions(): UnlockSessions {
        return UnlockSessionsImpl(
            clock = { System.currentTimeMillis() },
            getRelockPolicy = { RelockPolicy.IMMEDIATELY }
        )
    }
}
