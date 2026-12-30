package com.manikandan.applock.core.`data`.local.db

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class LockedAppsDao_Impl(
  __db: RoomDatabase,
) : LockedAppsDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfLockedAppEntity: EntityInsertAdapter<LockedAppEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfLockedAppEntity = object : EntityInsertAdapter<LockedAppEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `locked_apps` (`packageName`) VALUES (?)"

      protected override fun bind(statement: SQLiteStatement, entity: LockedAppEntity) {
        statement.bindText(1, entity.packageName)
      }
    }
  }

  public override suspend fun insertLocked(entity: LockedAppEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfLockedAppEntity.insert(_connection, entity)
  }

  public override fun getLockedPackages(): Flow<List<String>> {
    val _sql: String = "SELECT packageName FROM locked_apps"
    return createFlow(__db, false, arrayOf("locked_apps")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: MutableList<String> = mutableListOf()
        while (_stmt.step()) {
          val _item: String
          _item = _stmt.getText(0)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteLocked(packageName: String) {
    val _sql: String = "DELETE FROM locked_apps WHERE packageName = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, packageName)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
