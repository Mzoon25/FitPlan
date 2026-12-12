package com.fitplan.app.ui.screens

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.fitplan.app.R
import com.fitplan.app.ui.DayPlan
import com.fitplan.app.ui.FitPlanViewModel
import com.fitplan.app.ui.previewPlan
import com.fitplan.app.ui.theme.FitPlanTheme

@Composable
internal fun HistoryRoute(
    state: FitPlanViewModel, onDay: (String) -> Unit, onWeekly: () -> Unit, onPlan: () -> Unit
) {
    HistoryScreen(state.history, onDay, onWeekly, onPlan)
}

@Composable
internal fun HistoryScreen(days: List<DayPlan>, onDay: (String) -> Unit, onWeekly: () -> Unit, onPlan: () -> Unit) {
    ScreenContent {
        if (days.isEmpty()) {
            Panel { Text(stringResource(R.string.ui_no_past_days_yet)) }
            PrimaryAction(stringResource(R.string.ui_go_to_today_s_plan), onPlan)
        }
        days.forEach { day ->
            Panel {
                Text(day.date, style = MaterialTheme.typography.titleMedium)
                Text(pluralStringResource(R.plurals.ui_history_summary, day.completed.size, day.burned, day.goal.kcal, day.completed.size))
                if (day.remaining == 0) Text(stringResource(R.string.ui_goal_reached))
                val actionLabel = stringResource(R.string.a11y_history_progress, day.date)
                TextButton(
                    onClick = { onDay(day.date) },
                    modifier = Modifier.semantics { contentDescription = actionLabel }
                ) {
                    Text(stringResource(R.string.ui_view_progress), Modifier.clearAndSetSemantics {})
                }
            }
        }
        SecondaryAction(stringResource(R.string.ui_view_weekly_statistics), onWeekly)
    }
}

@Preview(widthDp = 360)
@Composable
private fun HistoryPreview() = FitPlanTheme { HistoryScreen(listOf(previewPlan), {}, {}, {}) }
