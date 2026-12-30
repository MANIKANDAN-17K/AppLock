package com.manikandan.applock.engine.detection

import com.manikandan.applock.domain.ForegroundAppDetector
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DetectionModule {

    @Binds
    @Singleton
    abstract fun bindForegroundAppDetector(
        impl: UsageStatsForegroundAppDetector
    ): ForegroundAppDetector
}
