package com.fitplan.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fitplan.app.R
import com.fitplan.app.ui.DayPlan
import com.fitplan.app.ui.FitPlanViewModel
import com.fitplan.app.ui.previewPlan
import com.fitplan.app.ui.theme.FitPlanTheme
import kotlinx.coroutines.delay

@Composable
internal fun PlanRoute(state: FitPlanViewModel, date: String, onTimer: (Long) -> Unit, onGoal: () -> Unit) {
    var loading by remember { mutableStateOf(false) }
    LaunchedEffect(loading) {
        if (loading) {
            delay(250)
            state.current?.goal?.let { state.generate(it, regenerate = true) }
            loading = false
        }
    }
    PlanScreen(state.planFor(date), loading, onTimer, { loading = true }, onGoal)
}

@Composable
internal fun PlanScreen(
    plan: DayPlan?, loading: Boolean, onTimer: (Long) -> Unit, onRegenerate: () -> Unit, onGoal: () -> Unit
) {
    ScreenContent {
        if (loading) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
            repeat(2) {
                Panel {
                    Text(stringResource(R.string.ui_preparing_activity), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(16.dp))
                }
            }
        } else if (plan == null) {
            Panel { Text(stringResource(R.string.ui_no_plan_for_today_yet)) }
            PrimaryAction(stringResource(R.string.ui_set_your_goal), onGoal)
        } else {
            Text(pluralStringResource(R.plurals.ui_completion_count, plan.items.size, plan.completed.size, plan.items.size))
            Text(stringResource(R.string.ui_plan_total, plan.items.sumOf { it.minutes }, plan.items.sumOf { it.kcal }))
            if (plan.remaining == 0) Text(stringResource(R.string.ui_calorie_goal_reached))
            plan.items.forEach { item ->
                Panel {
                    val label = item.activityLabel()
                    Text(label, style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.ui_activity_duration_calories, item.minutes, item.kcal))
                    if (item.elapsedSeconds == null) {
                        val actionLabel = stringResource(R.string.a11y_start_activity, label)
                        TextButton(
                            onClick = { onTimer(item.id) },
                            modifier = Modifier.semantics { contentDescription = actionLabel }
                        ) {
                            Text(stringResource(R.string.ui_start_activity), Modifier.clearAndSetSemantics {})
                        }
                    } else {
                        Text(stringResource(R.string.ui_completed), color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            Panel { Text(stringResource(R.string.ui_plan_progress, plan.burned, plan.goal.kcal)) }
            plan.items.firstOrNull { it.elapsedSeconds == null }?.let { next ->
                PrimaryAction(stringResource(R.string.ui_start_next_activity), { onTimer(next.id) })
            }
            SecondaryAction(stringResource(R.string.ui_regenerate_plan), onRegenerate)
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun PlanPreview() = FitPlanTheme { PlanScreen(previewPlan, false, {}, {}, {}) }
