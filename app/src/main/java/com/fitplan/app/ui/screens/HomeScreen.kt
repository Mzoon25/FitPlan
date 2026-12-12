package com.fitplan.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import com.fitplan.app.R
import com.fitplan.app.ui.DayPlan
import com.fitplan.app.ui.FitPlanViewModel
import com.fitplan.app.ui.previewPlan
import com.fitplan.app.ui.theme.FitPlanTheme

@Composable
internal fun HomeRoute(
    state: FitPlanViewModel,
    onPlan: () -> Unit,
    onEditGoal: () -> Unit,
    onProgress: () -> Unit,
    onHistory: () -> Unit,
    onWeekly: () -> Unit,
    onSettings: () -> Unit
) {
    HomeScreen(state.current, onPlan, onEditGoal, onProgress, onHistory, onWeekly, onSettings)
}

@Composable
internal fun HomeScreen(
    plan: DayPlan?,
    onPlan: () -> Unit,
    onEditGoal: () -> Unit,
    onProgress: () -> Unit,
    onHistory: () -> Unit,
    onWeekly: () -> Unit,
    onSettings: () -> Unit
) {
    ScreenContent {
        Text(stringResource(R.string.ui_today_s_progress), style = MaterialTheme.typography.headlineSmall)
        if (plan == null) {
            Panel { Text(stringResource(R.string.ui_set_a_daily_goal_to_get_started)) }
        } else {
            Text(plan.date, style = MaterialTheme.typography.bodyMedium)
            Box(Modifier.clickable(
                onClickLabel = stringResource(R.string.ui_view_progress_details), role = Role.Button, onClick = onProgress
            )) {
                ProgressRing(
                    plan.fraction, plan.burned.toString(), stringResource(R.string.ui_of_goal_calories, plan.goal.kcal),
                    pluralStringResource(R.plurals.a11y_goal_progress, plan.goal.kcal, plan.burned, plan.goal.kcal)
                )
            }
            Panel {
                Text(stringResource(R.string.ui_remaining_calories, plan.remaining))
                Text(pluralStringResource(R.plurals.ui_completion_count, plan.items.size, plan.completed.size, plan.items.size))
            }
            plan.items.firstOrNull { it.elapsedSeconds == null }?.let {
                Panel {
                    Text(stringResource(R.string.ui_next_activity), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.ui_activity_summary, it.activityLabel(), it.minutes, it.kcal))
                }
            }
            PrimaryAction(stringResource(R.string.ui_view_today_s_plan), onPlan)
            SecondaryAction(stringResource(R.string.ui_view_progress_details), onProgress)
        }
        SecondaryAction(stringResource(R.string.ui_edit_goal_new_plan), onEditGoal)
        TextButton(onHistory, Modifier.fillMaxWidth()) { Text(stringResource(R.string.ui_history)) }
        TextButton(onWeekly, Modifier.fillMaxWidth()) { Text(stringResource(R.string.ui_weekly_statistics)) }
        TextButton(onSettings, Modifier.fillMaxWidth()) { Text(stringResource(R.string.ui_reminder_settings)) }
    }
}

@Preview(widthDp = 360)
@Composable
private fun HomePreview() = FitPlanTheme { HomeScreen(previewPlan, {}, {}, {}, {}, {}, {}) }
