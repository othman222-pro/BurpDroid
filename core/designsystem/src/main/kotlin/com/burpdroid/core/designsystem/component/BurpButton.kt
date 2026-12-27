package com.burpdroid.core.designsystem.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.burpdroid.core.designsystem.theme.DarkBackground
import com.burpdroid.core.designsystem.theme.Dimens
import com.burpdroid.core.designsystem.theme.PrimaryCyan
import com.burpdroid.core.designsystem.theme.TextPrimary

@Composable
fun BurpPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = RoundedCornerShape(Dimens.CornerMd),
        colors = ButtonDefaults.buttonColors(
            containerColor = PrimaryCyan,
            contentColor = DarkBackground,
            disabledContainerColor = PrimaryCyan.copy(alpha = 0.3f),
            disabledContentColor = DarkBackground
        ),
        contentPadding = PaddingValues(horizontal = Dimens.SpaceXl, vertical = Dimens.SpaceMd)
    ) {
        Text(text = text, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun BurpSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = RoundedCornerShape(Dimens.CornerMd),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = TextPrimary
        ),
        contentPadding = PaddingValues(horizontal = Dimens.SpaceXl, vertical = Dimens.SpaceMd)
    ) {
        Text(text = text, fontWeight = FontWeight.Medium)
    }
}
