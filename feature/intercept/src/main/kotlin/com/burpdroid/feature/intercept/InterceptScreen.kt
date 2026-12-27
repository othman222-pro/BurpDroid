package com.burpdroid.feature.intercept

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Switch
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
fun InterceptScreen(viewModel: InterceptViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .padding(Dimens.SpaceLg)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Intercept", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = if (state.enabled) "On · ${state.totalPending} pending" else "Off",
                    color = if (state.enabled) SecondaryGreen else TextSecondary,
                    fontSize = 12.sp
                )
            }
            Switch(checked = state.enabled, onCheckedChange = viewModel::setEnabled)
        }

        Spacer(Modifier.height(Dimens.SpaceMd))

        if (state.pendingRequests.isEmpty() && state.pendingResponses.isEmpty()) {
            Text(
                text = if (state.enabled)
                    "Waiting for requests... Configure your browser/app to use proxy 127.0.0.1:8080"
                else "Turn on intercept to pause requests.",
                color = TextSecondary,
                fontSize = 13.sp
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm),
                contentPadding = PaddingValues(vertical = Dimens.SpaceSm)
            ) {
                items(state.pendingRequests, key = { it.id }) { req ->
                    BurpCard(modifier = Modifier.fillMaxWidth()) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("REQ", color = PrimaryCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(0.dp))
                                Text(
                                    " ${req.original.method.name} ",
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    req.original.host + req.original.target,
                                    color = TextPrimary,
                                    fontSize = 12.sp,
                                    maxLines = 1
                                )
                            }
                            Spacer(Modifier.height(Dimens.SpaceSm))
                            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)) {
                                Button(
                                    onClick = { viewModel.forwardRequest(req.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = SecondaryGreen),
                                    modifier = Modifier.weight(1f)
                                ) { Text("Forward") }
                                Button(
                                    onClick = { viewModel.dropRequest(req.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                                    modifier = Modifier.weight(1f)
                                ) { Text("Drop") }
                            }
                        }
                    }
                }
                items(state.pendingResponses, key = { it.id }) { resp ->
                    BurpCard(modifier = Modifier.fillMaxWidth()) {
                        Column {
                            Text(
                                "RESP ${resp.original.statusCode} ${resp.original.reasonPhrase}",
                                color = PrimaryCyan,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(Modifier.height(Dimens.SpaceSm))
                            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)) {
                                Button(
                                    onClick = { viewModel.forwardResponse(resp.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = SecondaryGreen),
                                    modifier = Modifier.weight(1f)
                                ) { Text("Forward") }
                                Button(
                                    onClick = { viewModel.dropResponse(resp.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                                    modifier = Modifier.weight(1f)
                                ) { Text("Drop") }
                            }
                        }
                    }
                }
            }
        }
    }
}
