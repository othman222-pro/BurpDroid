package com.burpdroid.feature.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burpdroid.core.designsystem.theme.DarkBackground
import com.burpdroid.core.designsystem.theme.Dimens
import com.burpdroid.core.designsystem.theme.TextPrimary
import com.burpdroid.core.designsystem.theme.TextSecondary
import com.burpdroid.feature.dashboard.components.ProxyStatusCard
import com.burpdroid.feature.dashboard.components.StatCard

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    DashboardContent(
        state = state,
        onStartProxy = viewModel::startProxy,
        onStopProxy = viewModel::stopProxy
    )
}

@Composable
private fun DashboardContent(
    state: DashboardUiState,
    onStartProxy: () -> Unit,
    onStopProxy: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(PaddingValues(Dimens.SpaceLg))
    ) {
        Spacer(Modifier.height(Dimens.SpaceLg))

        Text(
            text = "Dashboard",
            color = TextPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "BurpDroid · v0.30.0",
            color = TextSecondary,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(Dimens.SpaceXl))

        ProxyStatusCard(
            running = state.proxyRunning,
            port = state.proxyPort,
            onStart = onStartProxy,
            onStop = onStopProxy
        )

        state.error?.let { errorMsg ->
            Spacer(Modifier.height(Dimens.SpaceMd))
            Text(
                text = "Error: $errorMsg",
                color = com.burpdroid.core.designsystem.theme.ErrorRed,
                fontSize = 13.sp
            )
        }

        Spacer(Modifier.height(Dimens.SpaceXl))

        Text(
            text = "Activity",
            color = TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(Dimens.SpaceMd))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceMd)
        ) {
            StatCard(
                label = "Requests",
                value = state.requestCount.toString(),
                icon = Icons.Filled.ArrowUpward,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                label = "Responses",
                value = state.responseCount.toString(),
                icon = Icons.Filled.Download,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(Dimens.Space2Xl))
    }
}
