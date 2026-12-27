package com.burpdroid.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String?,
    val cookiesJson: String?,
    val headersJson: String?,
    val tokensJson: String?,
    val createdAt: Long,
    val updatedAt: Long
)
