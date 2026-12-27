package com.burpdroid.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.burpdroid.core.database.entity.ScopeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScopeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(rule: ScopeEntity): Long

    @Delete
    suspend fun delete(rule: ScopeEntity)

    @Query("SELECT * FROM scope_rules WHERE enabled = 1")
    fun observeEnabled(): Flow<List<ScopeEntity>>

    @Query("SELECT * FROM scope_rules")
    fun observeAll(): Flow<List<ScopeEntity>>
}
