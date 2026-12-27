package com.burpdroid.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val method: String,
    val url: String,
    val host: String,
    val path: String,
    val requestHeaders: String,
    val requestBody: String?,
    val responseStatus: Int?,
    val responseHeaders: String?,
    val responseBody: String?,
    val responseTimeMs: Long?,
    val contentLength: Long?,
    val contentType: String?,
    val timestamp: Long
)
