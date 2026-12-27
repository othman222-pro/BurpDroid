package com.burpdroid.feature.repeater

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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burpdroid.core.designsystem.component.RequestResponseViewer
import com.burpdroid.core.designsystem.theme.DarkBackground
import com.burpdroid.core.designsystem.theme.DarkSurface
import com.burpdroid.core.designsystem.theme.Dimens
import com.burpdroid.core.designsystem.theme.ErrorRed
import com.burpdroid.core.designsystem.theme.PrimaryCyan
import com.burpdroid.core.designsystem.theme.TextPrimary
import com.burpdroid.core.designsystem.theme.TextSecondary

@Composable
fun RepeaterScreen(viewModel: RepeaterViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .padding(Dimens.SpaceLg)
    ) {
        Text(
            text = "Repeater",
            color = TextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(Dimens.SpaceMd))

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = state.method,
                onValueChange = viewModel::onMethodChange,
                label = { Text("Method") },
                modifier = Modifier.width(96.dp),
                singleLine = true
            )
            Spacer(Modifier.width(Dimens.SpaceSm))
            OutlinedTextField(
                value = state.host,
                onValueChange = viewModel::onHostChange,
                label = { Text("Host") },
                placeholder = { Text("example.com:443") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        Spacer(Modifier.height(Dimens.SpaceSm))
        OutlinedTextField(
            value = state.path,
            onValueChange = viewModel::onPathChange,
            label = { Text("Path") },
            placeholder = { Text("/api/v1/users") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(Dimens.SpaceSm))
        OutlinedTextField(
            value = state.headers,
            onValueChange = viewModel::onHeadersChange,
            label = { Text("Headers") },
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
        )

        Spacer(Modifier.height(Dimens.SpaceSm))
        OutlinedTextField(
            value = state.body,
            onValueChange = viewModel::onBodyChange,
            label = { Text("Body") },
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
        )

        Spacer(Modifier.height(Dimens.SpaceMd))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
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
                Text(
                    text = "${state.durationMs}ms",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
            state.error?.let {
                Spacer(Modifier.width(Dimens.SpaceMd))
                Text(
                    text = it,
                    color = ErrorRed,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        Spacer(Modifier.height(Dimens.SpaceMd))

        if (state.response.isNotEmpty()) {
            RequestResponseViewer(
                content = state.response,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Spacer(Modifier.fillMaxSize())
        }
    }
}
