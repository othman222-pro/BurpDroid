package com.burpdroid.feature.decoder

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burpdroid.core.designsystem.component.BurpCard
import com.burpdroid.core.designsystem.theme.DarkBackground
import com.burpdroid.core.designsystem.theme.Dimens
import com.burpdroid.core.designsystem.theme.ErrorRed
import com.burpdroid.core.designsystem.theme.TextPrimary
import com.burpdroid.core.designsystem.theme.TextSecondary

@Composable
fun DecoderScreen(viewModel: DecoderViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val modes = listOf("URL", "Base64", "Hex", "HTML", "JWT")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .padding(Dimens.SpaceLg)
    ) {
        Text("Decoder", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(Dimens.SpaceMd))

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceXs)
        ) {
            modes.forEach { m ->
                FilterChip(
                    selected = state.mode == m,
                    onClick = { viewModel.setMode(m) },
                    label = { Text(m) }
                )
            }
        }

        Spacer(Modifier.height(Dimens.SpaceMd))

        OutlinedTextField(
            value = state.input,
            onValueChange = viewModel::setInput,
            label = { Text("Input") },
            modifier = Modifier.fillMaxWidth().height(120.dp)
        )

        Spacer(Modifier.height(Dimens.SpaceSm))

        Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)) {
            Button(onClick = viewModel::encode, modifier = Modifier.weight(1f)) { Text("Encode") }
            Button(onClick = viewModel::decode, modifier = Modifier.weight(1f)) { Text("Decode") }
        }

        Spacer(Modifier.height(Dimens.SpaceMd))

        if (state.error != null) {
            Text("Error: ${state.error}", color = ErrorRed, fontSize = 13.sp)
        }

        if (state.output.isNotEmpty()) {
            BurpCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text("Output", color = TextSecondary, fontSize = 11.sp)
                    Spacer(Modifier.height(Dimens.SpaceXs))
                    Text(
                        text = state.output,
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

private val Int.dp: androidx.compose.ui.unit.Dp
    get() = androidx.compose.ui.unit.Dp(this.toFloat())
