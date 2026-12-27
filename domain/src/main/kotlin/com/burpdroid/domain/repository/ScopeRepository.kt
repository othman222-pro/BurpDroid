package com.burpdroid.domain.repository

import com.burpdroid.domain.model.ScopeRule
import kotlinx.coroutines.flow.Flow

interface ScopeRepository {
    suspend fun save(rule: ScopeRule): Long
    suspend fun delete(rule: ScopeRule)
    fun observeEnabled(): Flow<List<ScopeRule>>
    fun observeAll(): Flow<List<ScopeRule>>
}
