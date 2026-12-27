package com.burpdroid.domain.model

data class ScopeRule(
    val id: Long,
    val pattern: String,
    val isInclude: Boolean,
    val isRegex: Boolean,
    val enabled: Boolean,
    val createdAt: Long
)
