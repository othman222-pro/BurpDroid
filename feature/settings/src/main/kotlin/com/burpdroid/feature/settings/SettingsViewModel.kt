package com.burpdroid.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.burpdroid.core.network.tls.KeyStoreManager
import com.burpdroid.core.network.tls.TlsConfig
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val keyStoreManager: KeyStoreManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadCa()
    }

    fun loadCa() {
        viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    keyStoreManager.loadOrCreateCa(TlsConfig())
                }
                if (result != null) {
                    val (_, _, info) = result
                    _uiState.value = SettingsUiState(
                        caSubject = info.subject,
                        caNotAfter = info.notAfter,
                        caPem = info.pem,
                        caLoaded = true
                    )
                } else {
                    _uiState.value = SettingsUiState(error = "Failed to load CA")
                }
            } catch (e: Exception) {
                _uiState.value = SettingsUiState(error = e.message ?: "Unknown error")
            }
        }
    }
}
