package com.burpdroid.feature.scope

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.burpdroid.core.database.dao.ScopeDao
import com.burpdroid.core.database.entity.ScopeEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScopeViewModel @Inject constructor(
    private val scopeDao: ScopeDao
) : ViewModel() {

    private val _rules = MutableStateFlow<List<ScopeEntity>>(emptyList())
    val rules: StateFlow<List<ScopeEntity>> = _rules.asStateFlow()

    init {
        viewModelScope.launch {
            scopeDao.observeAll().collect { _rules.value = it }
        }
    }

    fun addRule(pattern: String, include: Boolean, regex: Boolean) {
        if (pattern.isBlank()) return
        viewModelScope.launch {
            scopeDao.insert(
                ScopeEntity(
                    pattern = pattern.trim(),
                    isInclude = include,
                    isRegex = regex,
                    enabled = true,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun toggle(rule: ScopeEntity) {
        viewModelScope.launch {
            scopeDao.insert(rule.copy(enabled = !rule.enabled))
        }
    }

    fun delete(rule: ScopeEntity) {
        viewModelScope.launch { scopeDao.delete(rule) }
    }
}
