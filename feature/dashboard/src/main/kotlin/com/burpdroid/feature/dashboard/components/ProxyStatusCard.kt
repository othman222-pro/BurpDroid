package com.burpdroid.feature.dashboard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.burpdroid.core.designsystem.component.BurpCard
import com.burpdroid.core.designsystem.theme.DarkBackground
import com.burpdroid.core.designsystem.theme.DarkSurfaceVariant
import com.burpdroid.core.designsystem.theme.Dimens
import com.burpdroid.core.designsystem.theme.ErrorRed
import com.burpdroid.core.designsystem.theme.PrimaryCyan
import com.burpdroid.core.designsystem.theme.SecondaryGreen
import com.burpdroid.core.designsystem.theme.TextPrimary
import com.burpdroid.core.designsystem.theme.TextSecondary

@Composable
fun ProxyStatusCard(
    running: Boolean,
    port: Int,
    onStart: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    BurpCard(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(Dimens.CornerMd))
                    .background(
                        if (running) SecondaryGreen.copy(alpha = 0.2f) else DarkSurfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Security,
                    contentDescription = null,
                    tint = if (running) SecondaryGreen else TextSecondary,
                    modifier = Modifier.size(Dimens.IconMd)
                )
            }

            Spacer(Modifier.width(Dimens.SpaceLg))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Proxy Status",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (running) "Running · Port $port" else "Stopped",
                    color = if (running) SecondaryGreen else TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(Modifier.height(Dimens.SpaceLg))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceMd)
        ) {
            Button(
                onClick = if (running) onStop else onStart,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(Dimens.CornerMd),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (running) ErrorRed else PrimaryCyan,
                    contentColor = if (running) TextPrimary else DarkBackground
                )
            ) {
                Text(
                    text = if (running) "Stop Proxy" else "Start Proxy",
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
