package com.burpdroid.feature.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burpdroid.core.designsystem.component.BurpCard
import com.burpdroid.core.designsystem.theme.DarkBackground
import com.burpdroid.core.designsystem.theme.Dimens
import com.burpdroid.core.designsystem.theme.TextPrimary
import com.burpdroid.core.designsystem.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(Dimens.SpaceLg)
    ) {
        Text("Settings", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(Dimens.SpaceXl))

        Text("Certificate Authority", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(Dimens.SpaceSm))

        if (state.caLoaded) {
            BurpCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text("Subject", color = TextSecondary, fontSize = 11.sp)
                    Text(state.caSubject ?: "", color = TextPrimary, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                    Spacer(Modifier.height(Dimens.SpaceSm))
                    Text("Expires", color = TextSecondary, fontSize = 11.sp)
                    Text(
                        state.caNotAfter?.let {
                            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(it))
                        } ?: "?",
                        color = TextPrimary,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(Dimens.SpaceMd))
                    Button(onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("BurpDroid CA", state.caPem ?: ""))
                    }) {
                        Text("Copy CA PEM")
                    }
                }
            }
        } else if (state.error != null) {
            Text("Error: ${state.error}", color = com.burpdroid.core.designsystem.theme.ErrorRed, fontSize = 13.sp)
        } else {
            Text("Loading CA...", color = TextSecondary, fontSize = 13.sp)
        }

        Spacer(Modifier.height(Dimens.SpaceXl))

        Text("Install CA (Manual)", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(Dimens.SpaceSm))
        Text(
            "1. Copy CA PEM above\n2. Save as .crt file\n3. Settings → Security → Install cert\n4. Use Magisk for system store (advanced)",
            color = TextSecondary,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(Dimens.Space2Xl))
    }
}
