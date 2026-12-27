package com.burpdroid.feature.intruder

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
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
import com.burpdroid.core.designsystem.component.BurpCard
import com.burpdroid.core.designsystem.theme.DarkBackground
import com.burpdroid.core.designsystem.theme.Dimens
import com.burpdroid.core.designsystem.theme.ErrorRed
import com.burpdroid.core.designsystem.theme.PrimaryCyan
import com.burpdroid.core.designsystem.theme.SecondaryGreen
import com.burpdroid.core.designsystem.theme.TextPrimary
import com.burpdroid.core.designsystem.theme.TextSecondary

@Composable
fun IntruderScreen(viewModel: IntruderViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .padding(Dimens.SpaceLg)
    ) {
        Text("Intruder", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(Dimens.SpaceSm))

        OutlinedTextField(
            value = state.host,
            onValueChange = viewModel::setHost,
            label = { Text("Host") },
            placeholder = { Text("example.com") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(Dimens.SpaceSm))

        Row {
            OutlinedTextField(
                value = state.port,
                onValueChange = viewModel::setPort,
                label = { Text("Port") },
                singleLine = true,
                modifier = Modifier.width(96.dp)
            )
            Spacer(Modifier.width(Dimens.SpaceSm))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = state.isHttps, onCheckedChange = viewModel::setHttps)
                    Text("HTTPS", color = TextPrimary)
                }
            }
        }

        Spacer(Modifier.height(Dimens.SpaceSm))

        Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceXs)) {
            AttackType.entries.forEach { type ->
                FilterChip(
                    selected = state.attackType == type,
                    onClick = { viewModel.setAttackType(type) },
                    label = { Text(type.name.replace("_", " ")) }
                )
            }
        }

        Spacer(Modifier.height(Dimens.SpaceSm))

        OutlinedTextField(
            value = state.template,
            onValueChange = viewModel::setTemplate,
            label = { Text("Template (§ markers = payload positions)") },
            modifier = Modifier.fillMaxWidth().height(120.dp)
        )

        Spacer(Modifier.height(Dimens.SpaceSm))

        OutlinedTextField(
            value = state.payloadsText,
            onValueChange = viewModel::setPayloads,
            label = { Text("Payloads (one per line)") },
            modifier = Modifier.fillMaxWidth().height(80.dp)
        )

        Spacer(Modifier.height(Dimens.SpaceSm))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(
                onClick = viewModel::start,
                enabled = !state.running,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryCyan,
                    contentColor = DarkBackground
                )
            ) {
                Text(if (state.running) "Running..." else "Start")
            }
            if (state.total > 0) {
                Spacer(Modifier.width(Dimens.SpaceMd))
                Text(
                    text = "${state.progress} / ${state.total}",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        state.error?.let {
            Spacer(Modifier.height(Dimens.SpaceXs))
            Text(it, color = ErrorRed, fontSize = 12.sp)
        }

        Spacer(Modifier.height(Dimens.SpaceSm))

        if (state.results.isNotEmpty()) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(Dimens.SpaceXs)) {
                items(state.results, key = { it.index }) { result ->
                    BurpCard(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "#${result.index}",
                                color = TextSecondary,
                                fontSize = 11.sp,
                                modifier = Modifier.width(40.dp)
                            )
                            Text(
                                text = result.statusCode?.toString() ?: "ERR",
                                color = when {
                                    result.error != null -> ErrorRed
                                    result.statusCode in 200..299 -> SecondaryGreen
                                    else -> PrimaryCyan
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.width(48.dp)
                            )
                            Text(
                                text = "${result.responseLength}B",
                                color = TextSecondary,
                                fontSize = 11.sp,
                                modifier = Modifier.width(60.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = result.payloadsUsed.values.joinToString(","),
                                    color = TextPrimary,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    maxLines = 1
                                )
                                if (result.error != null) {
                                    Text(
                                        text = result.error,
                                        color = ErrorRed,
                                        fontSize = 10.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
