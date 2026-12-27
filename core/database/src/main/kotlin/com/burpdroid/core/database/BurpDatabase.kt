package com.burpdroid.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.burpdroid.core.database.converter.Converters
import com.burpdroid.core.database.dao.HistoryDao
import com.burpdroid.core.database.dao.ScopeDao
import com.burpdroid.core.database.dao.SessionDao
import com.burpdroid.core.database.entity.HistoryEntity
import com.burpdroid.core.database.entity.ScopeEntity
import com.burpdroid.core.database.entity.SessionEntity

@Database(
    entities = [HistoryEntity::class, SessionEntity::class, ScopeEntity::class],
    version = 1,
    exportSchema = false
)
@androidx.room.TypeConverters(Converters::class)
abstract class BurpDatabase : RoomDatabase() {
    abstract fun historyDao(): HistoryDao
    abstract fun sessionDao(): SessionDao
    abstract fun scopeDao(): ScopeDao
}
