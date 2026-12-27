package com.burpdroid.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.burpdroid.core.designsystem.component.BurpBadge
import com.burpdroid.core.designsystem.theme.DarkBackground
import com.burpdroid.core.designsystem.theme.DarkSurface
import com.burpdroid.core.designsystem.theme.Dimens
import com.burpdroid.core.designsystem.theme.PrimaryCyan
import com.burpdroid.core.designsystem.theme.PrimaryCyanDark
import com.burpdroid.core.designsystem.theme.TextPrimary
import com.burpdroid.core.designsystem.theme.TextSecondary

@Composable
fun WelcomeScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DarkBackground, DarkSurface)))
            .systemBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(Dimens.Space2Xl)
        ) {
            Box(
                modifier = Modifier
                    .size(Dimens.LogoSize)
                    .clip(RoundedCornerShape(Dimens.CornerXl))
                    .background(Brush.linearGradient(listOf(PrimaryCyan, PrimaryCyanDark))),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "B",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Black,
                    color = DarkBackground
                )
            }

            Spacer(Modifier.height(Dimens.SpaceXl))

            Text(
                text = "BurpDroid",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(Modifier.height(Dimens.SpaceSm))

            Text(
                text = "Web Application Security Testing\nfor Android",
                fontSize = 15.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )

            Spacer(Modifier.height(40.dp))

            BurpBadge(text = "Stage 15 · HTTPS MITM Core")

            Spacer(Modifier.height(60.dp))

            Text(text = "v0.15.0", color = TextSecondary, fontSize = 12.sp)
        }
    }
}
