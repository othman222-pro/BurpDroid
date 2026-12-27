package com.burpdroid.app.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.burpdroid.app.navigation.AppScaffold

@Composable
fun BurpDroidApp() {
    val navController = rememberNavController()
    AppScaffold(navController = navController)
}
