package com.manikandan.applock.domain

import kotlinx.coroutines.flow.Flow

interface LockedAppsRepository {
    val lockedPackages: Flow<Set<String>>
    suspend fun setLocked(packageName: String, locked: Boolean)
}
