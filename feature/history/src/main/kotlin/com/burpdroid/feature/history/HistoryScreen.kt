package com.burpdroid.feature.history

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burpdroid.core.database.entity.HistoryEntity
import com.burpdroid.core.designsystem.component.BurpCard
import com.burpdroid.core.designsystem.component.RequestResponseViewer
import com.burpdroid.core.designsystem.theme.DarkBackground
import com.burpdroid.core.designsystem.theme.Dimens
import com.burpdroid.core.designsystem.theme.ErrorRed
import com.burpdroid.core.designsystem.theme.PrimaryCyan
import com.burpdroid.core.designsystem.theme.SecondaryGreen
import com.burpdroid.core.designsystem.theme.TextPrimary
import com.burpdroid.core.designsystem.theme.TextSecondary

@Composable
fun HistoryScreen(viewModel: HistoryViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val selected = state.selectedEntry
    if (selected != null) {
        HistoryDetail(entry = selected, onClose = viewModel::onEntryClose)
    } else {
        HistoryList(
            entries = state.entries,
            query = state.searchQuery,
            onQueryChange = viewModel::onSearchChange,
            onEntryClick = viewModel::onEntryClick
        )
    }
}

@Composable
private fun HistoryList(
    entries: List<HistoryEntity>,
    query: String,
    onQueryChange: (String) -> Unit,
    onEntryClick: (HistoryEntity) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .padding(Dimens.SpaceLg)
    ) {
        Text(
            text = "HTTP History",
            color = TextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(Dimens.SpaceMd))
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("Search URL, method, host...") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(Dimens.SpaceMd))

        if (entries.isEmpty()) {
            Text(
                text = "No requests yet. Start the proxy in Dashboard.",
                color = TextSecondary,
                fontSize = 14.sp
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)
            ) {
                items(entries, key = { it.id }) { entry ->
                    HistoryItem(entry = entry, onClick = { onEntryClick(entry) })
                }
            }
        }
    }
}

@Composable
private fun HistoryItem(entry: HistoryEntity, onClick: () -> Unit) {
    BurpCard(modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = entry.method,
                color = PrimaryCyan,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(56.dp)
            )
            Text(
                text = entry.responseStatus?.toString() ?: "...",
                color = when {
                    entry.responseStatus == null -> TextSecondary
                    entry.responseStatus in 200..299 -> SecondaryGreen
                    entry.responseStatus in 400..599 -> ErrorRed
                    else -> TextSecondary
                },
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(40.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.host,
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = entry.path,
                    color = TextSecondary,
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun HistoryDetail(entry: HistoryEntity, onClose: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.SpaceLg),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "< Back",
                color = PrimaryCyan,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable { onClose() }
            )
            Spacer(Modifier.width(Dimens.SpaceLg))
            Text(
                text = "${entry.method} ${entry.path}",
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }

        var activeTab by remember { mutableStateOf("request") }
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens.SpaceLg)) {
            TabButton("Request", activeTab == "request") { activeTab = "request" }
            TabButton("Response", activeTab == "response") { activeTab = "response" }
        }

        val content = if (activeTab == "request") {
            buildRequestText(entry)
        } else {
            buildResponseText(entry)
        }

        RequestResponseViewer(
            content = content,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun TabButton(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text = label,
        color = if (selected) PrimaryCyan else TextSecondary,
        fontSize = 13.sp,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        modifier = Modifier
            .clickable { onClick() }
            .padding(Dimens.SpaceMd)
    )
}

private fun buildRequestText(entry: HistoryEntity): String {
    return buildString {
        appendLine("${entry.method} ${entry.path} HTTP/1.1")
        appendLine(entry.requestHeaders)
        if (!entry.requestBody.isNullOrEmpty()) {
            appendLine()
            appendLine(entry.requestBody)
        }
    }
}

private fun buildResponseText(entry: HistoryEntity): String {
    return buildString {
        appendLine("HTTP/1.1 ${entry.responseStatus ?: "..."} ${entry.responseStatus?.let { code ->
            when (code) { 200 -> "OK"; 404 -> "Not Found"; 500 -> "Server Error"; else -> "" }
        } ?: ""}")
        appendLine(entry.responseHeaders ?: "")
        if (!entry.responseBody.isNullOrEmpty()) {
            appendLine()
            appendLine(entry.responseBody)
        }
    }
}

private val Int.dp: androidx.compose.ui.unit.Dp
    get() = androidx.compose.ui.unit.Dp(this.toFloat())
