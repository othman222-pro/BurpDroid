package com.burpdroid.feature.scope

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burpdroid.core.database.entity.ScopeEntity
import com.burpdroid.core.designsystem.component.BurpCard
import com.burpdroid.core.designsystem.theme.DarkBackground
import com.burpdroid.core.designsystem.theme.Dimens
import com.burpdroid.core.designsystem.theme.PrimaryCyan
import com.burpdroid.core.designsystem.theme.TextPrimary
import com.burpdroid.core.designsystem.theme.TextSecondary

@Composable
fun ScopeScreen(viewModel: ScopeViewModel = hiltViewModel()) {
    val rules by viewModel.rules.collectAsStateWithLifecycle()
    var newPattern by remember { mutableStateOf("") }
    var newInclude by remember { mutableStateOf(true) }
    var newRegex by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .padding(Dimens.SpaceLg)
    ) {
        Text("Target Scope", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(Dimens.SpaceSm))
        Text(
            "Only hosts matching include rules (and not excluded) may be tested.",
            color = TextSecondary,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(Dimens.SpaceMd))

        OutlinedTextField(
            value = newPattern,
            onValueChange = { newPattern = it },
            label = { Text("Host or pattern (e.g. example.com)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(Dimens.SpaceSm))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = newInclude, onCheckedChange = { newInclude = it })
            Text("Include", color = TextPrimary)
            Spacer(Modifier.width(Dimens.SpaceMd))
            Checkbox(checked = newRegex, onCheckedChange = { newRegex = it })
            Text("Regex", color = TextPrimary)
            Spacer(Modifier.weight(1f))
            Button(onClick = {
                viewModel.addRule(newPattern, newInclude, newRegex)
                newPattern = ""
            }) { Text("Add") }
        }

        Spacer(Modifier.height(Dimens.SpaceMd))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)) {
            items(rules, key = { it.id }) { rule ->
                BurpCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = rule.enabled, onCheckedChange = { viewModel.toggle(rule) })
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rule.pattern,
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${if (rule.isInclude) "INCLUDE" else "EXCLUDE"}${if (rule.isRegex) " · regex" else ""}",
                                color = if (rule.isInclude) PrimaryCyan else com.burpdroid.core.designsystem.theme.ErrorRed,
                                fontSize = 11.sp
                            )
                        }
                        TextButton(onClick = { viewModel.delete(rule) }) {
                            Text("Delete")
                        }
                    }
                }
            }
        }
    }
}

private val Int.dp: androidx.compose.ui.unit.Dp
    get() = androidx.compose.ui.unit.Dp(this.toFloat())
