package com.burpdroid.feature.websocket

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.burpdroid.core.designsystem.theme.PrimaryCyan
import com.burpdroid.core.designsystem.theme.SecondaryGreen
import com.burpdroid.core.designsystem.theme.TextPrimary
import com.burpdroid.core.designsystem.theme.TextSecondary

@Composable
fun WebSocketScreen(viewModel: WebSocketViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .padding(Dimens.SpaceLg)
    ) {
        Text("WebSocket Inspector", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(Dimens.SpaceSm))

        if (state.connections.isEmpty()) {
            Text(
                "No WebSocket connections recorded yet.\nConnections appear after proxy captures Upgrade: websocket.",
                color = TextSecondary,
                fontSize = 13.sp
            )
        } else {
            Text(
                "${state.connections.size} connection(s) · ${state.frames.size} frame(s)",
                color = TextSecondary,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(Dimens.SpaceSm))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(Dimens.SpaceXs)) {
                items(state.connections, key = { it.id }) { conn ->
                    BurpCard(modifier = Modifier.fillMaxWidth()) {
                        Column {
                            Text(conn.url, color = PrimaryCyan, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "${conn.state} · ${conn.host}${conn.path}",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
                items(state.frames.takeLast(200)) { frame ->
                    BurpCard(modifier = Modifier.fillMaxWidth()) {
                        Column {
                            Row {
                                Text(
                                    text = frame.direction.name,
                                    color = if (frame.direction.name.contains("CLIENT"))
                                        PrimaryCyan else SecondaryGreen,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = if (frame.isText) "TEXT" else "BIN",
                                    color = TextSecondary,
                                    fontSize = 10.sp
                                )
                            }
                            Text(
                                text = frame.payload.take(200),
                                color = TextPrimary,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }
    }
}
