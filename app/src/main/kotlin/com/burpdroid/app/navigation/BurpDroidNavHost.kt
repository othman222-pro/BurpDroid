package com.burpdroid.app.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.burpdroid.core.designsystem.component.BurpCard
import com.burpdroid.core.designsystem.theme.DarkBackground
import com.burpdroid.core.designsystem.theme.Dimens
import com.burpdroid.core.designsystem.theme.PrimaryCyan
import com.burpdroid.core.designsystem.theme.TextPrimary
import com.burpdroid.feature.apitools.ApiToolsScreen
import com.burpdroid.feature.comparer.ComparerScreen
import com.burpdroid.feature.cookieeditor.CookieEditorScreen
import com.burpdroid.feature.dashboard.DashboardScreen
import com.burpdroid.feature.decoder.DecoderScreen
import com.burpdroid.feature.history.HistoryScreen
import com.burpdroid.feature.intercept.InterceptScreen
import com.burpdroid.feature.intruder.IntruderScreen
import com.burpdroid.feature.matchreplace.MatchReplaceScreen
import com.burpdroid.feature.repeater.RepeaterScreen
import com.burpdroid.feature.scanner.ScannerScreen
import com.burpdroid.feature.scope.ScopeScreen
import com.burpdroid.feature.sequencer.SequencerScreen
import com.burpdroid.feature.settings.SettingsScreen
import com.burpdroid.feature.websocket.WebSocketScreen

@Composable
fun BurpDroidNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = TopLevelDestination.DASHBOARD.route,
        modifier = modifier
    ) {
        composable(TopLevelDestination.DASHBOARD.route) { DashboardScreen() }
        composable(TopLevelDestination.INTERCEPT.route) { InterceptScreen() }
        composable(TopLevelDestination.HISTORY.route) { HistoryScreen() }
        composable(TopLevelDestination.TOOLS.route) { ToolsHubScreen() }
        composable(TopLevelDestination.SETTINGS.route) { SettingsScreen() }
    }
}

@Composable
private fun ToolsHubScreen() {
    var activeTool by remember { mutableStateOf<Tool?>(null) }
    if (activeTool != null) {
        ToolWrapper(tool = activeTool!!, onBack = { activeTool = null })
    } else {
        ToolsList(onSelect = { activeTool = it })
    }
}

private enum class Tool(val title: String, val icon: ImageVector) {
    SCANNER("Scanner", Icons.Filled.Security),
    REPEATER("Repeater", Icons.Filled.PlayArrow),
    MATCH_REPLACE("Match & Replace", Icons.Filled.SwapHoriz),
    COMPARER("Comparer", Icons.Filled.CompareArrows),
    COOKIE("Cookie Editor", Icons.Filled.Cookie),
    DECODER("Decoder", Icons.Filled.Code),
    SCOPE("Target Scope", Icons.Filled.Public),
    INTRUDER("Intruder", Icons.Filled.Send),
    SEQUENCER("Sequencer", Icons.Filled.Shuffle),
    WEBSOCKET("WebSocket Inspector", Icons.Filled.Extension),
    API_TOOLS("API Tools", Icons.Filled.BugReport)
}

@Composable
private fun ToolsList(onSelect: (Tool) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(Dimens.SpaceLg)
    ) {
        Text("Tools", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.padding(vertical = Dimens.SpaceXs))

        Tool.entries.forEach { tool ->
            BurpCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = Dimens.SpaceXs)
                    .clickable { onSelect(tool) }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(tool.icon, contentDescription = null, tint = PrimaryCyan)
                    Spacer(Modifier.width(Dimens.SpaceMd))
                    Text(tool.title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun ToolWrapper(tool: Tool, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkBackground)
                .statusBarsPadding()
                .padding(Dimens.SpaceMd)
                .clickable { onBack() },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = PrimaryCyan)
            Spacer(Modifier.width(Dimens.SpaceSm))
            Text(tool.title, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }

        Box(modifier = Modifier.weight(1f)) {
            when (tool) {
                Tool.SCANNER -> ScannerScreen()
                Tool.REPEATER -> RepeaterScreen()
                Tool.MATCH_REPLACE -> MatchReplaceScreen()
                Tool.COMPARER -> ComparerScreen()
                Tool.COOKIE -> CookieEditorScreen()
                Tool.DECODER -> DecoderScreen()
                Tool.SCOPE -> ScopeScreen()
                Tool.INTRUDER -> IntruderScreen()
                Tool.SEQUENCER -> SequencerScreen()
                Tool.WEBSOCKET -> WebSocketScreen()
                Tool.API_TOOLS -> ApiToolsScreen()
            }
        }
    }
}
