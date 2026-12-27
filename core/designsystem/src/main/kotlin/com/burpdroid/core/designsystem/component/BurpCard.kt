package com.burpdroid.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import com.burpdroid.core.designsystem.theme.DarkSurface
import com.burpdroid.core.designsystem.theme.Dimens

@Composable
fun BurpCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(Dimens.CornerMd))
            .background(DarkSurface)
            .padding(Dimens.SpaceLg),
        content = content
    )
}
