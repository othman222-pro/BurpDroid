package com.burpdroid.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scope_rules")
data class ScopeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pattern: String,
    val isInclude: Boolean,
    val isRegex: Boolean,
    val enabled: Boolean,
    val createdAt: Long
)
