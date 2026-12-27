package com.burpdroid.feature.cookieeditor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.burpdroid.core.database.dao.HistoryDao
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CookieEditorUiState(
    val cookies: List<CookieItem> = emptyList(),
    val domains: List<String> = emptyList(),
    val selectedDomain: String? = null,
    val isLoading: Boolean = false
)

@HiltViewModel
class CookieEditorViewModel @Inject constructor(
    private val historyDao: HistoryDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(CookieEditorUiState())
    val uiState: StateFlow<CookieEditorUiState> = _uiState.asStateFlow()

    init {
        loadCookies()
    }

    fun refresh() = loadCookies()

    fun onDomainSelect(domain: String) {
        _uiState.value = _uiState.value.copy(selectedDomain = domain)
    }

    fun clearDomainFilter() {
        _uiState.value = _uiState.value.copy(selectedDomain = null)
    }

    private fun loadCookies() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        viewModelScope.launch {
            try {
                val entries = historyDao.observeRecent(500)
                // Take a snapshot via runBlocking alternative - just collect first emission
                entries.collect { list ->
                    val all = list.flatMap { entry ->
                        parseSetCookies(entry.responseHeaders ?: "", entry.host)
                    }
                    // Deduplicate by name+domain (last wins)
                    val dedup = all.groupBy { it.name to it.domain }.map { it.value.last() }
                    val domains = dedup.map { it.domain }.distinct().sorted()
                    _uiState.value = CookieEditorUiState(
                        cookies = dedup.sortedBy { it.domain + it.name },
                        domains = domains,
                        selectedDomain = _uiState.value.selectedDomain
                    )
                    return@collect
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    private fun parseSetCookies(headers: String, domain: String): List<CookieItem> {
        val items = mutableListOf<CookieItem>()
        headers.split("\r\n", "\n").forEach { line ->
            if (line.startsWith("Set-Cookie:", ignoreCase = true)) {
                val value = line.substringAfter(":").trim()
                val parts = value.split(";").map { it.trim() }
                val nameValue = parts.firstOrNull()?.split("=", limit = 2) ?: return@forEach
                if (nameValue.size == 2) {
                    val name = nameValue[0].trim()
                    val cookieValue = nameValue[1].trim()
                    val secure = parts.any { it.equals("Secure", ignoreCase = true) }
                    val httpOnly = parts.any { it.equals("HttpOnly", ignoreCase = true) }
                    val sameSite = parts.firstOrNull { it.startsWith("SameSite=", ignoreCase = true) }
                        ?.substringAfter("=")?.trim()
                    val path = parts.firstOrNull { it.startsWith("Path=", ignoreCase = true) }
                        ?.substringAfter("=")?.trim() ?: "/"
                    items.add(
                        CookieItem(
                            name = name,
                            value = cookieValue,
                            domain = domain,
                            path = path,
                            secure = secure,
                            httpOnly = httpOnly,
                            sameSite = sameSite
                        )
                    )
                }
            }
        }
        return items
    }
}
