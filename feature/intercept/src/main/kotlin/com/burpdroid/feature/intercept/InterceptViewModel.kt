package com.burpdroid.feature.intercept

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.burpdroid.core.network.intercept.InterceptManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InterceptViewModel @Inject constructor(
    private val interceptManager: InterceptManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(InterceptUiState())
    val uiState: StateFlow<InterceptUiState> = _uiState.asStateFlow()

    init {
        _uiState.update {
            it.copy(
                enabled = interceptManager.isEnabled(),
                pendingRequests = interceptManager.pendingRequests.value,
                pendingResponses = interceptManager.pendingResponses.value
            )
        }
        viewModelScope.launch {
            interceptManager.pendingRequests.collect { reqs ->
                _uiState.update { it.copy(pendingRequests = reqs) }
            }
        }
        viewModelScope.launch {
            interceptManager.pendingResponses.collect { resps ->
                _uiState.update { it.copy(pendingResponses = resps) }
            }
        }
    }

    fun setEnabled(value: Boolean) {
        interceptManager.setEnabled(value)
        interceptManager.setInterceptAll(value)
        _uiState.update { it.copy(enabled = value) }
    }

    fun forwardRequest(id: String) {
        val pending = _uiState.value.pendingRequests.firstOrNull { it.id == id } ?: return
        interceptManager.resolveRequest(id, pending.original)
    }

    fun dropRequest(id: String) {
        interceptManager.resolveRequest(id, null)
    }

    fun forwardResponse(id: String) {
        val pending = _uiState.value.pendingResponses.firstOrNull { it.id == id } ?: return
        interceptManager.resolveResponse(id, pending.original)
    }

    fun dropResponse(id: String) {
        interceptManager.resolveResponse(id, null)
    }
}
