package com.burpdroid.feature.comparer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.burpdroid.core.designsystem.component.BurpCard
import com.burpdroid.core.designsystem.theme.DarkBackground
import com.burpdroid.core.designsystem.theme.Dimens
import com.burpdroid.core.designsystem.theme.ErrorRed
import com.burpdroid.core.designsystem.theme.PrimaryCyan
import com.burpdroid.core.designsystem.theme.SecondaryGreen
import com.burpdroid.core.designsystem.theme.TextPrimary
import com.burpdroid.core.designsystem.theme.TextSecondary

@Composable
fun ComparerScreen() {
    var textA by remember { mutableStateOf("") }
    var textB by remember { mutableStateOf("") }
    var onlyA by remember { mutableStateOf<List<String>>(emptyList()) }
    var onlyB by remember { mutableStateOf<List<String>>(emptyList()) }
    var compared by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(Dimens.SpaceLg)
    ) {
        Text("Comparer", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(Dimens.SpaceSm))
        Text("Diff two texts line-by-line", color = TextSecondary, fontSize = 12.sp)

        Spacer(Modifier.height(Dimens.SpaceMd))

        OutlinedTextField(
            value = textA,
            onValueChange = { textA = it },
            label = { Text("Text A") },
            modifier = Modifier.fillMaxWidth().height(120.dp)
        )

        Spacer(Modifier.height(Dimens.SpaceSm))

        OutlinedTextField(
            value = textB,
            onValueChange = { textB = it },
            label = { Text("Text B") },
            modifier = Modifier.fillMaxWidth().height(120.dp)
        )

        Spacer(Modifier.height(Dimens.SpaceSm))

        Row {
            Button(
                onClick = {
                    val linesA = textA.lines().map { it.trim() }.filter { it.isNotEmpty() }
                    val linesB = textB.lines().map { it.trim() }.filter { it.isNotEmpty() }
                    onlyA = linesA.filter { it !in linesB }
                    onlyB = linesB.filter { it !in linesA }
                    compared = true
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryCyan,
                    contentColor = DarkBackground
                )
            ) { Text("Compare") }
        }

        if (compared) {
            Spacer(Modifier.height(Dimens.SpaceMd))

            if (onlyA.isEmpty() && onlyB.isEmpty()) {
                Text("Identical", color = SecondaryGreen, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            } else {
                if (onlyA.isNotEmpty()) {
                    BurpCard(modifier = Modifier.fillMaxWidth()) {
                        Column {
                            Text("Only in A (${onlyA.size})", color = ErrorRed, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(Dimens.SpaceXs))
                            onlyA.forEach { line ->
                                Text("- $line", color = TextPrimary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }
                if (onlyB.isNotEmpty()) {
                    Spacer(Modifier.height(Dimens.SpaceSm))
                    BurpCard(modifier = Modifier.fillMaxWidth()) {
                        Column {
                            Text("Only in B (${onlyB.size})", color = SecondaryGreen, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(Dimens.SpaceXs))
                            onlyB.forEach { line ->
                                Text("+ $line", color = TextPrimary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }
            }
        }
    }
}
