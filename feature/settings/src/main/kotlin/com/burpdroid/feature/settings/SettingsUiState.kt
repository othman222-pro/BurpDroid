package com.burpdroid.feature.settings

data class SettingsUiState(
    val caSubject: String? = null,
    val caNotAfter: Long? = null,
    val caPem: String? = null,
    val caLoaded: Boolean = false,
    val error: String? = null
)
