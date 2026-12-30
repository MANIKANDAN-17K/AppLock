package com.manikandan.applock.core.data

import com.manikandan.applock.core.data.local.db.LockedAppEntity
import com.manikandan.applock.core.data.local.db.LockedAppsDao
import com.manikandan.applock.core.data.repository.LockedAppsRepositoryImpl
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class LockedAppsRepositoryImplTest {

    private lateinit var repository: LockedAppsRepositoryImpl
    private lateinit var fakeDao: FakeLockedAppsDao

    @Before
    fun setUp() {
        fakeDao = FakeLockedAppsDao()
        repository = LockedAppsRepositoryImpl(fakeDao)
    }

    @Test
    fun testSetLocked_true_addsToLockedPackages() = runBlocking {
        repository.setLocked("com.android.chrome", true)
        val lockedSet = repository.lockedPackages.first()

        assertTrue(lockedSet.contains("com.android.chrome"))
    }

    @Test
    fun testSetLocked_false_removesFromLockedPackages() = runBlocking {
        repository.setLocked("com.android.chrome", true)
        repository.setLocked("com.android.chrome", false)

        val lockedSet = repository.lockedPackages.first()
        assertFalse(lockedSet.contains("com.android.chrome"))
    }

    private class FakeLockedAppsDao : LockedAppsDao {
        private val db = MutableStateFlow<Set<String>>(emptySet())

        override fun getLockedPackages(): Flow<List<String>> {
            return db.map { it.toList() }
        }

        override suspend fun insertLocked(entity: LockedAppEntity) {
            db.value = db.value + entity.packageName
        }

        override suspend fun deleteLocked(packageName: String) {
            db.value = db.value - packageName
        }
    }
}
