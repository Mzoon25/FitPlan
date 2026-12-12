package com.fitplan.app.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import com.fitplan.app.R
import com.fitplan.app.ui.DayPlan
import com.fitplan.app.ui.FitPlanViewModel
import com.fitplan.app.ui.previewPlan
import com.fitplan.app.ui.theme.FitPlanTheme

@Composable
internal fun ProgressDetailsRoute(state: FitPlanViewModel, date: String, onPlan: () -> Unit) {
    ProgressDetailsScreen(state.planFor(date), date, date == state.today, onPlan)
}

@Composable
internal fun ProgressDetailsScreen(plan: DayPlan?, date: String, today: Boolean, onPlan: () -> Unit) {
    ScreenContent {
        Text(date, style = MaterialTheme.typography.titleMedium)
        if (plan == null) {
            Panel { Text(stringResource(R.string.ui_no_progress_for_this_date_yet)) }
        } else {
            Panel {
                Text(stringResource(R.string.ui_calorie_progress, plan.burned, plan.goal.kcal))
                LinearProgressIndicator(progress = { plan.fraction }, modifier = Modifier.fillMaxWidth())
                Text(stringResource(R.string.ui_remaining_calories, plan.remaining))
                Text(stringResource(R.string.ui_active_time, formatTime(plan.activeSeconds)))
            }
            Text(stringResource(R.string.ui_completed_activities), style = MaterialTheme.typography.titleMedium)
            if (plan.completed.isEmpty()) {
                Panel { Text(stringResource(R.string.ui_no_completed_activities_yet)) }
            }
            plan.completed.forEach { item ->
                val name = item.activityLabel()
                val description = pluralStringResource(R.plurals.a11y_completed_item, item.kcal, name, item.kcal)
                Panel {
                    Text(
                        stringResource(R.string.ui_completed_item, name, item.kcal),
                        Modifier.clearAndSetSemantics { contentDescription = description }
                    )
                }
            }
        }
        if (today) PrimaryAction(stringResource(R.string.ui_back_to_plan), onPlan)
    }
}

@Preview(widthDp = 360)
@Composable
private fun ProgressPreview() = FitPlanTheme {
    ProgressDetailsScreen(previewPlan, previewPlan.date, true) {}
}
