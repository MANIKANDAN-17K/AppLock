package com.manikandan.applock.core.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [LockedAppEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun lockedAppsDao(): LockedAppsDao
}
