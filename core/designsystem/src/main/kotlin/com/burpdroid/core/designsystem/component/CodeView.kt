package com.burpdroid.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import com.burpdroid.core.designsystem.theme.DarkBackground
import com.burpdroid.core.designsystem.theme.Dimens
import com.burpdroid.core.designsystem.theme.TextPrimary

enum class CodeViewMode { RAW, HEX }

@Composable
fun CodeView(
    content: String,
    mode: CodeViewMode,
    modifier: Modifier = Modifier
) {
    val displayed = when (mode) {
        CodeViewMode.RAW -> content
        CodeViewMode.HEX -> toHex(content)
    }
    Box(
        modifier = modifier
            .background(DarkBackground)
            .verticalScroll(rememberScrollState())
            .horizontalScroll(rememberScrollState())
            .padding(Dimens.SpaceMd)
    ) {
        Text(
            text = displayed,
            color = TextPrimary,
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace,
            lineHeight = 18.sp
        )
    }
}

private fun toHex(input: String): String {
    val bytes = input.toByteArray(Charsets.UTF_8)
    val sb = StringBuilder()
    for ((i, b) in bytes.withIndex()) {
        sb.append("%02X ".format(b))
        if ((i + 1) % 16 == 0) sb.append('\n')
    }
    return sb.toString()
}
