package com.burpdroid.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.burpdroid.core.designsystem.theme.DarkSurface
import com.burpdroid.core.designsystem.theme.Dimens
import com.burpdroid.core.designsystem.theme.PrimaryCyan
import com.burpdroid.core.designsystem.theme.TextSecondary

enum class ViewerTab { RAW, PRETTY, HEX }

@Composable
fun RequestResponseViewer(
    content: String,
    modifier: Modifier = Modifier,
    initialTab: ViewerTab = ViewerTab.RAW
) {
    var selectedTab by remember { mutableStateOf(initialTab) }

    Column(modifier = modifier.background(DarkSurface)) {
        Row(
            modifier = Modifier.fillMaxWidth().background(DarkSurface),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ViewerTab.entries.forEach { tab ->
                val selected = tab == selectedTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedTab = tab }
                        .padding(Dimens.SpaceMd),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab.name,
                        color = if (selected) PrimaryCyan else TextSecondary,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        fontSize = 12.sp
                    )
                }
            }
        }
        val mode = when (selectedTab) {
            ViewerTab.RAW -> CodeViewMode.RAW
            ViewerTab.PRETTY -> CodeViewMode.RAW
            ViewerTab.HEX -> CodeViewMode.HEX
        }
        CodeView(
            content = content,
            mode = mode,
            modifier = Modifier.weight(1f).fillMaxWidth()
        )
    }
}
