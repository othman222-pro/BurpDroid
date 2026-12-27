package com.burpdroid.feature.scanner

enum class Severity(val label: String, val weight: Int) {
    INFO("Info", 0),
    LOW("Low", 1),
    MEDIUM("Medium", 2),
    HIGH("High", 3),
    CRITICAL("Critical", 4)
}
