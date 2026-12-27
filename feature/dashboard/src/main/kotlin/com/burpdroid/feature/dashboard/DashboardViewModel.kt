package com.burpdroid.feature.dashboard

import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.burpdroid.core.database.dao.HistoryDao
import com.burpdroid.core.network.proxy.ProxyEngine
import com.burpdroid.core.network.proxy.ProxyEngineState
import com.burpdroid.core.network.service.ProxyForegroundService
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val proxyEngine: ProxyEngine,
    private val historyDao: HistoryDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        refreshProxyState()
        observeStats()
    }

    private fun refreshProxyState() {
        _uiState.update { it.copy(proxyRunning = proxyEngine.isRunning()) }
    }

    private fun observeStats() {
        viewModelScope.launch {
            try {
                val count = withContext(Dispatchers.IO) { historyDao.count() }
                _uiState.update { it.copy(requestCount = count) }
            } catch (_: Exception) {
            }
        }
    }

    fun startProxy() {
        viewModelScope.launch {
            val state = withContext(Dispatchers.IO) { proxyEngine.start(8080) }
            when (state) {
                is ProxyEngineState.Running -> {
                    _uiState.update {
                        it.copy(proxyRunning = true, proxyPort = state.port, error = null)
                    }
                    startForegroundService()
                }
                is ProxyEngineState.Error -> {
                    _uiState.update { it.copy(error = state.message) }
                }
                else -> {}
            }
        }
    }

    fun stopProxy() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { proxyEngine.stop() }
            _uiState.update { it.copy(proxyRunning = false) }
            stopForegroundService()
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(error = null) }
    }

    private fun startForegroundService() {
        try {
            val intent = Intent(context, ProxyForegroundService::class.java).apply {
                action = ProxyForegroundService.ACTION_START
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        } catch (_: Exception) {
        }
    }

    private fun stopForegroundService() {
        try {
            val intent = Intent(context, ProxyForegroundService::class.java).apply {
                action = ProxyForegroundService.ACTION_STOP
            }
            context.startService(intent)
        } catch (_: Exception) {
        }
    }
}
