package com.burpdroid.feature.scanner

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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burpdroid.core.designsystem.component.BurpBadge
import com.burpdroid.core.designsystem.component.BurpCard
import com.burpdroid.core.designsystem.theme.DarkBackground
import com.burpdroid.core.designsystem.theme.Dimens
import com.burpdroid.core.designsystem.theme.ErrorRed
import com.burpdroid.core.designsystem.theme.PrimaryCyan
import com.burpdroid.core.designsystem.theme.SecondaryGreen
import com.burpdroid.core.designsystem.theme.TextPrimary
import com.burpdroid.core.designsystem.theme.TextSecondary

@Composable
fun ScannerScreen(viewModel: ScannerViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .padding(Dimens.SpaceLg)
    ) {
        Text("Scanner", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(Dimens.SpaceXs))
        Text(
            "⚠ For authorized targets only. Scope must permit the host.",
            color = SecondaryGreen,
            fontSize = 11.sp
        )
        Spacer(Modifier.height(Dimens.SpaceSm))

        OutlinedTextField(
            value = state.url,
            onValueChange = viewModel::setUrl,
            label = { Text("Target URL") },
            placeholder = { Text("https://example.com/page?id=1") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(Dimens.SpaceSm))

        OutlinedTextField(
            value = state.parametersText,
            onValueChange = viewModel::setParameters,
            label = { Text("Parameters (comma-separated, for active scan)") },
            placeholder = { Text("id, q, url") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(Dimens.SpaceSm))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = state.passiveEnabled, onCheckedChange = viewModel::setPassive)
            Text("Passive", color = TextPrimary)
            Spacer(Modifier.padding(horizontal = Dimens.SpaceSm))
            Checkbox(checked = state.activeEnabled, onCheckedChange = viewModel::setActive)
            Text("Active", color = TextPrimary)
        }

        Spacer(Modifier.height(Dimens.SpaceSm))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(
                onClick = viewModel::start,
                enabled = !state.running,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryCyan,
                    contentColor = DarkBackground
                )
            ) {
                Text(if (state.running) "Scanning..." else "Start Scan")
            }
            if (state.currentStep.isNotEmpty()) {
                Spacer(Modifier.padding(horizontal = Dimens.SpaceSm))
                Text(state.currentStep, color = TextSecondary, fontSize = 11.sp)
            }
        }

        state.error?.let {
            Spacer(Modifier.height(Dimens.SpaceXs))
            Text(it, color = ErrorRed, fontSize = 12.sp)
        }

        if (state.findings.isNotEmpty()) {
            Spacer(Modifier.height(Dimens.SpaceMd))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Findings: ${state.findings.size}",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                if (state.highRiskCount > 0) {
                    Spacer(Modifier.padding(horizontal = Dimens.SpaceXs))
                    BurpBadge(text = "${state.highRiskCount} high+", textColor = ErrorRed)
                }
            }
            Spacer(Modifier.height(Dimens.SpaceSm))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(Dimens.SpaceXs)
            ) {
                items(state.findings, key = { it.id }) { finding ->
                    FindingCard(finding)
                }
            }
        }
    }
}

@Composable
private fun FindingCard(finding: Finding) {
    val severityColor = when (finding.severity) {
        Severity.CRITICAL -> ErrorRed
        Severity.HIGH -> ErrorRed
        Severity.MEDIUM -> com.burpdroid.core.designsystem.theme.AccentOrange
        Severity.LOW -> PrimaryCyan
        Severity.INFO -> TextSecondary
    }

    BurpCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BurpBadge(text = finding.severity.label, textColor = severityColor)
                Spacer(Modifier.padding(horizontal = Dimens.SpaceXs))
                Text(
                    text = finding.type.name,
                    color = TextSecondary,
                    fontSize = 10.sp
                )
            }
            Spacer(Modifier.height(Dimens.SpaceXs))
            Text(
                text = finding.title,
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(Dimens.SpaceXs))
            Text(
                text = finding.description,
                color = TextSecondary,
                fontSize = 11.sp
            )
            if (finding.evidence.isNotEmpty()) {
                Spacer(Modifier.height(Dimens.SpaceXs))
                Text(
                    text = "Evidence: ${finding.evidence}",
                    color = PrimaryCyan,
                    fontSize = 10.sp
                )
            }
            Spacer(Modifier.height(Dimens.SpaceXs))
            Text(
                text = "Fix: ${finding.recommendation}",
                color = SecondaryGreen,
                fontSize = 10.sp
            )
        }
    }
}
