package com.fitplan.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.fitplan.app.R
import com.fitplan.app.ui.PlanItem

@Composable
internal fun ScreenContent(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content
    )
}

@Composable
internal fun Panel(content: @Composable ColumnScope.() -> Unit) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = Color(0xFFF2F2F2))
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp), content = content)
    }
}

@Composable
internal fun ProgressRing(fraction: Float, label: String, detail: String, description: String) {
    Box(
        Modifier.fillMaxWidth().padding(vertical = 8.dp).clearAndSetSemantics {
            contentDescription = description
        },
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            progress = { fraction.coerceIn(0f, 1f) },
            modifier = Modifier.size(150.dp),
            strokeWidth = 10.dp,
            trackColor = MaterialTheme.colorScheme.primaryContainer
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.headlineMedium)
            Text(detail, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
internal fun PrimaryAction(label: String, onClick: () -> Unit, enabled: Boolean = true) {
    Button(onClick, Modifier.fillMaxWidth(), enabled = enabled) { Text(label) }
}

@Composable
internal fun SecondaryAction(label: String, onClick: () -> Unit) {
    OutlinedButton(onClick, Modifier.fillMaxWidth()) { Text(label) }
}

@Composable
internal fun PlanItem.activityLabel(): String = when (activityCode) {
    "BRISK_WALK" -> stringResource(R.string.ui_activity_brisk_walk)
    "JOG" -> stringResource(R.string.ui_activity_jog)
    "STAIR_CLIMB" -> stringResource(R.string.ui_activity_stair_climb)
    "CARDIO_CIRCUIT" -> stringResource(R.string.ui_activity_cardio_circuit)
    else -> name
}

internal fun formatTime(seconds: Int): String =
    String.format(java.util.Locale.US, "%02d:%02d", seconds / 60, seconds % 60)
