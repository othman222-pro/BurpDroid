package com.burpdroid.feature.matchreplace

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

data class MatchReplaceUiState(
    val rules: List<MatchReplaceRule> = emptyList()
)

@HiltViewModel
class MatchReplaceViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(MatchReplaceUiState())
    val uiState: StateFlow<MatchReplaceUiState> = _uiState.asStateFlow()

    fun addRule(name: String, find: String, replace: String, isRegex: Boolean, direction: MatchReplaceRule.Direction) {
        val rule = MatchReplaceRule(
            id = UUID.randomUUID().toString(),
            name = name,
            find = find,
            replace = replace,
            isRegex = isRegex,
            direction = direction
        )
        _uiState.update { it.copy(rules = it.rules + rule) }
    }

    fun toggleRule(id: String) {
        _uiState.update { state ->
            state.copy(rules = state.rules.map {
                if (it.id == id) it.copy(enabled = !it.enabled) else it
            })
        }
    }

    fun deleteRule(id: String) {
        _uiState.update { it.copy(rules = it.rules.filterNot { r -> r.id == id }) }
    }
}
