package com.burpdroid.feature.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.burpdroid.core.database.dao.HistoryDao
import com.burpdroid.core.database.entity.HistoryEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val historyDao: HistoryDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    private var allEntries: List<HistoryEntity> = emptyList()

    init {
        observeHistory()
    }

    private fun observeHistory() {
        viewModelScope.launch {
            historyDao.observeRecent(500).collect { list ->
                allEntries = list
                applyFilter()
            }
        }
    }

    fun onSearchChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        applyFilter()
    }

    fun onEntryClick(entry: HistoryEntity) {
        _uiState.update { it.copy(selectedEntry = entry) }
    }

    fun onEntryClose() {
        _uiState.update { it.copy(selectedEntry = null) }
    }

    fun clearAll() {
        viewModelScope.launch {
            historyDao.deleteAll()
        }
    }

    private fun applyFilter() {
        val q = _uiState.value.searchQuery.lowercase()
        val filtered = if (q.isEmpty()) allEntries
        else allEntries.filter {
            it.url.lowercase().contains(q) ||
                it.method.lowercase().contains(q) ||
                it.host.lowercase().contains(q)
        }
        _uiState.update { it.copy(entries = filtered) }
    }
}
