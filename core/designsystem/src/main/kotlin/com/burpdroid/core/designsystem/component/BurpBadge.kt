package com.burpdroid.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.burpdroid.core.designsystem.theme.DarkSurfaceVariant
import com.burpdroid.core.designsystem.theme.Dimens
import com.burpdroid.core.designsystem.theme.PrimaryCyan

@Composable
fun BurpBadge(
    text: String,
    modifier: Modifier = Modifier,
    textColor: Color = PrimaryCyan,
    backgroundColor: Color = DarkSurfaceVariant
) {
    Text(
        text = text,
        color = textColor,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        modifier = modifier
            .clip(RoundedCornerShape(Dimens.CornerPill))
            .background(backgroundColor)
            .padding(horizontal = 20.dp, vertical = 10.dp)
    )
}
