package com.burpdroid.domain.repository

import com.burpdroid.domain.model.Session
import kotlinx.coroutines.flow.Flow

interface SessionRepository {
    suspend fun save(session: Session): Long
    suspend fun delete(session: Session)
    suspend fun findById(id: Long): Session?
    fun observeAll(): Flow<List<Session>>
}
