package com.burpdroid.feature.cookieeditor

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
import com.burpdroid.core.designsystem.component.BurpBadge
import com.burpdroid.core.designsystem.component.BurpCard
import com.burpdroid.core.designsystem.theme.DarkBackground
import com.burpdroid.core.designsystem.theme.Dimens
import com.burpdroid.core.designsystem.theme.PrimaryCyan
import com.burpdroid.core.designsystem.theme.TextPrimary
import com.burpdroid.core.designsystem.theme.TextSecondary

@Composable
fun CookieEditorScreen(viewModel: CookieEditorViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val visible = state.selectedDomain?.let { d -> state.cookies.filter { it.domain == d } }
        ?: state.cookies

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .padding(Dimens.SpaceLg)
    ) {
        Text("Cookie Editor", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(Dimens.SpaceMd))

        if (state.cookies.isEmpty()) {
            Text(
                "No cookies captured yet. Cookies appear after proxy captures Set-Cookie headers.",
                color = TextSecondary,
                fontSize = 13.sp
            )
        } else {
            if (state.selectedDomain != null) {
                Text(
                    text = "Filtered: ${state.selectedDomain} (tap to clear)",
                    color = PrimaryCyan,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(bottom = Dimens.SpaceSm)
                )
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)) {
                items(visible) { cookie ->
                    BurpCard(modifier = Modifier.fillMaxWidth()) {
                        Column {
                            Row {
                                Text(
                                    cookie.name,
                                    color = PrimaryCyan,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                if (cookie.secure) BurpBadge(text = "Secure", textColor = PrimaryCyan)
                            }
                            Text(
                                cookie.value,
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${cookie.domain}${cookie.path}${if (cookie.httpOnly) " · HttpOnly" else ""}${cookie.sameSite?.let { " · $it" } ?: ""}",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

private val Int.dp: androidx.compose.ui.unit.Dp
    get() = androidx.compose.ui.unit.Dp(this.toFloat())
