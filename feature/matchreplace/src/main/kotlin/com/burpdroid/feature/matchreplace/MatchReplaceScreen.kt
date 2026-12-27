package com.burpdroid.feature.matchreplace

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
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burpdroid.core.designsystem.component.BurpCard
import com.burpdroid.core.designsystem.theme.DarkBackground
import com.burpdroid.core.designsystem.theme.Dimens
import com.burpdroid.core.designsystem.theme.PrimaryCyan
import com.burpdroid.core.designsystem.theme.TextPrimary
import com.burpdroid.core.designsystem.theme.TextSecondary

@Composable
fun MatchReplaceScreen(viewModel: MatchReplaceViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .padding(Dimens.SpaceLg)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Match & Replace",
                color = TextPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Button(onClick = { showDialog = true }) {
                Text("+ Add")
            }
        }
        Spacer(Modifier.height(Dimens.SpaceMd))

        if (state.rules.isEmpty()) {
            Text(
                text = "No rules yet. Tap + Add to create one.",
                color = TextSecondary,
                fontSize = 14.sp
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)) {
                items(state.rules, key = { it.id }) { rule ->
                    BurpCard(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = rule.enabled, onCheckedChange = { viewModel.toggleRule(rule.id) })
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rule.name, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(
                                    text = "${rule.find} → ${rule.replace}",
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                            TextButton(onClick = { viewModel.deleteRule(rule.id) }) {
                                Text("Delete", color = PrimaryCyan)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AddRuleDialog(
            onDismiss = { showDialog = false },
            onAdd = { name, find, replace, regex, dir ->
                viewModel.addRule(name, find, replace, regex, dir)
                showDialog = false
            }
        )
    }
}

@Composable
private fun AddRuleDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String, Boolean, MatchReplaceRule.Direction) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var find by remember { mutableStateOf("") }
    var replace by remember { mutableStateOf("") }
    var isRegex by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Rule") },
        text = {
            Column {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Name") }, modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(Dimens.SpaceSm))
                OutlinedTextField(
                    value = find, onValueChange = { find = it },
                    label = { Text("Find") }, modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(Dimens.SpaceSm))
                OutlinedTextField(
                    value = replace, onValueChange = { replace = it },
                    label = { Text("Replace") }, modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(Dimens.SpaceSm))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isRegex, onCheckedChange = { isRegex = it })
                    Text("Regex", color = TextPrimary)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onAdd(name, find, replace, isRegex, MatchReplaceRule.Direction.REQUEST) },
                enabled = name.isNotBlank() && find.isNotBlank()
            ) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
