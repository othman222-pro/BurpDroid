package com.burpdroid.feature.apitools

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burpdroid.core.designsystem.component.RequestResponseViewer
import com.burpdroid.core.designsystem.theme.DarkBackground
import com.burpdroid.core.designsystem.theme.Dimens
import com.burpdroid.core.designsystem.theme.ErrorRed
import com.burpdroid.core.designsystem.theme.PrimaryCyan
import com.burpdroid.core.designsystem.theme.TextPrimary
import com.burpdroid.core.designsystem.theme.TextSecondary

@Composable
fun ApiToolsScreen(viewModel: ApiToolsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .padding(Dimens.SpaceLg)
    ) {
        Text("API Tools", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(Dimens.SpaceSm))

        OutlinedTextField(
            value = state.baseUrl,
            onValueChange = viewModel::setBaseUrl,
            label = { Text("Base URL") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(Dimens.SpaceSm))

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = state.method,
                onValueChange = viewModel::setMethod,
                label = { Text("Method") },
                singleLine = true,
                modifier = Modifier.width(96.dp)
            )
            Spacer(Modifier.width(Dimens.SpaceSm))
            OutlinedTextField(
                value = state.endpoint,
                onValueChange = viewModel::setEndpoint,
                label = { Text("Endpoint") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(Dimens.SpaceSm))

        OutlinedTextField(
            value = state.bearerToken,
            onValueChange = viewModel::setBearer,
            label = { Text("Bearer token (optional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(Dimens.SpaceSm))

        OutlinedTextField(
            value = state.body,
            onValueChange = viewModel::setBody,
            label = { Text("Body (JSON)") },
            modifier = Modifier.fillMaxWidth().height(96.dp)
        )

        Spacer(Modifier.height(Dimens.SpaceSm))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(
                onClick = viewModel::send,
                enabled = !state.isSending,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryCyan,
                    contentColor = DarkBackground
                )
            ) {
                Text(if (state.isSending) "Sending..." else "Send")
            }
            if (state.durationMs > 0) {
                Spacer(Modifier.width(Dimens.SpaceMd))
                Text("${state.durationMs}ms", color = TextSecondary, fontSize = 12.sp)
            }
        }

        state.error?.let {
            Spacer(Modifier.height(Dimens.SpaceXs))
            Text(it, color = ErrorRed, fontSize = 12.sp)
        }

        if (state.response.isNotEmpty()) {
            Spacer(Modifier.height(Dimens.SpaceSm))
            RequestResponseViewer(
                content = state.response,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
