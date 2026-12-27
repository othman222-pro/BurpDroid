package com.burpdroid.app.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

enum class TopLevelDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    DASHBOARD("dashboard", "Dashboard", Icons.Filled.Dashboard),
    INTERCEPT("intercept", "Intercept", Icons.Filled.Security),
    HISTORY("history", "History", Icons.Filled.History),
    TOOLS("tools", "Tools", Icons.Filled.Build),
    SETTINGS("settings", "Settings", Icons.Filled.Settings)
}
