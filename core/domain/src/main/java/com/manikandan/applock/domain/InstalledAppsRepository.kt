package com.manikandan.applock.domain

interface InstalledAppsRepository {
    suspend fun launchableApps(): List<AppInfo>
}
