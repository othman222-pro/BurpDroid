package com.burpdroid.feature.history

import com.burpdroid.core.database.entity.HistoryEntity

data class HistoryUiState(
    val entries: List<HistoryEntity> = emptyList(),
    val selectedEntry: HistoryEntity? = null,
    val searchQuery: String = ""
)
