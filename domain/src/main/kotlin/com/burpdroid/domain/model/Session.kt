package com.burpdroid.domain.model

data class Session(
    val id: Long,
    val name: String,
    val description: String?,
    val cookiesJson: String?,
    val headersJson: String?,
    val tokensJson: String?,
    val createdAt: Long,
    val updatedAt: Long
)
