package com.burpdroid.feature.scanner

data class ScannerUiState(
    val url: String = "",
    val parametersText: String = "",
    val passiveEnabled: Boolean = true,
    val activeEnabled: Boolean = false,
    val running: Boolean = false,
    val currentStep: String = "",
    val findings: List<Finding> = emptyList(),
    val error: String? = null
) {
    val highRiskCount: Int get() = findings.count { it.severity.weight >= Severity.HIGH.weight }
}
