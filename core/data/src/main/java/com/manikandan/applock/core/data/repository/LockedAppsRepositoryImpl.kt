package com.manikandan.applock.core.data.repository

import com.manikandan.applock.core.data.local.db.LockedAppEntity
import com.manikandan.applock.core.data.local.db.LockedAppsDao
import com.manikandan.applock.domain.LockedAppsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LockedAppsRepositoryImpl @Inject constructor(
    private val dao: LockedAppsDao
) : LockedAppsRepository {

    override val lockedPackages: Flow<Set<String>> = dao.getLockedPackages().map { list ->
        list.toSet()
    }

    override suspend fun setLocked(packageName: String, locked: Boolean) {
        if (locked) {
            dao.insertLocked(LockedAppEntity(packageName))
        } else {
            dao.deleteLocked(packageName)
        }
    }
}
