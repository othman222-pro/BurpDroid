package com.burpdroid.domain.repository

import com.burpdroid.domain.model.HistoryEntry
import kotlinx.coroutines.flow.Flow

interface HistoryRepository {
    suspend fun save(entry: HistoryEntry): Long
    suspend fun delete(entry: HistoryEntry)
    suspend fun clearAll()
    suspend fun findById(id: Long): HistoryEntry?
    fun observeRecent(limit: Int = 500): Flow<List<HistoryEntry>>
    fun search(query: String, limit: Int = 200): Flow<List<HistoryEntry>>
    suspend fun count(): Int
}
