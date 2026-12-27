package com.burpdroid.feature.sequencer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burpdroid.core.designsystem.component.BurpCard
import com.burpdroid.core.designsystem.theme.DarkBackground
import com.burpdroid.core.designsystem.theme.Dimens
import com.burpdroid.core.designsystem.theme.ErrorRed
import com.burpdroid.core.designsystem.theme.PrimaryCyan
import com.burpdroid.core.designsystem.theme.TextPrimary
import com.burpdroid.core.designsystem.theme.TextSecondary

@Composable
fun SequencerScreen(viewModel: SequencerViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .padding(Dimens.SpaceLg)
    ) {
        Text("Sequencer", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(Dimens.SpaceSm))
        Text(
            "Analyze randomness / entropy of tokens (session IDs, CSRF tokens, ...)",
            color = TextSecondary,
            fontSize = 12.sp
        )
        Spacer(Modifier.height(Dimens.SpaceMd))

        OutlinedTextField(
            value = state.samplesText,
            onValueChange = viewModel::setSamples,
            label = { Text("Samples (one per line)") },
            modifier = Modifier.fillMaxWidth().height(180.dp)
        )

        Spacer(Modifier.height(Dimens.SpaceMd))

        Button(onClick = viewModel::analyze) {
            Text("Analyze")
        }

        state.error?.let {
            Spacer(Modifier.height(Dimens.SpaceXs))
            Text(it, color = ErrorRed, fontSize = 12.sp)
        }

        state.analysis?.let { a ->
            Spacer(Modifier.height(Dimens.SpaceMd))
            BurpCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    AnalysisRow("Samples", a.sampleCount.toString())
                    AnalysisRow("Unique", a.uniqueCount.toString())
                    AnalysisRow("Min length", a.minLength.toString())
                    AnalysisRow("Max length", a.maxLength.toString())
                    AnalysisRow("Charset size", a.charSetSize.toString())
                    AnalysisRow("Bits / char", "%.2f".format(a.bitsPerChar))
                    AnalysisRow("Total entropy", "%.1f bits".format(a.totalEntropyBits))
                }
            }
        }
    }
}

@Composable
private fun AnalysisRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(label, color = TextSecondary, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Text(value, color = PrimaryCyan, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}
