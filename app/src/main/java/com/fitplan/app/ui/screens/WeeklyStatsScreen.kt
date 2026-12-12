package com.fitplan.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fitplan.app.R
import com.fitplan.app.ui.DayPlan
import com.fitplan.app.ui.FitPlanViewModel
import com.fitplan.app.ui.previewPlan
import com.fitplan.app.ui.theme.FitPlanTheme

@Composable
internal fun WeeklyStatsRoute(state: FitPlanViewModel, onPlan: () -> Unit) {
    WeeklyStatsScreen(state.weekDates, state.history + listOfNotNull(state.current), onPlan)
}

@Composable
internal fun WeeklyStatsScreen(dates: List<String>, days: List<DayPlan>, onPlan: () -> Unit) {
    val totals = days.filter { it.date in dates }.associateBy { it.date }
    ScreenContent {
        Text(stringResource(R.string.ui_last_7_days), style = MaterialTheme.typography.titleLarge)
        if (totals.values.none { it.completed.isNotEmpty() }) {
            Panel { Text(stringResource(R.string.ui_no_past_days_yet)) }
            PrimaryAction(stringResource(R.string.ui_go_to_today_s_plan), onPlan)
        } else {
            val maximum = (totals.values.maxOfOrNull { it.burned } ?: 0).coerceAtLeast(1)
            Panel {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    dates.forEach { date ->
                        val kcal = totals[date]?.burned ?: 0
                        val fraction = kcal.toFloat() / maximum
                        val description = pluralStringResource(R.plurals.a11y_week_day, kcal, date, kcal)
                        Column(
                            Modifier.weight(1f).clearAndSetSemantics { contentDescription = description },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(kcal.toString(), style = MaterialTheme.typography.labelSmall)
                            Box(
                                Modifier.fillMaxWidth().height(110.dp)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                if (kcal > 0) {
                                    Box(
                                        Modifier.fillMaxWidth().fillMaxHeight(fraction)
                                            .background(MaterialTheme.colorScheme.primary)
                                    )
                                }
                            }
                            Text(date.takeLast(2), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                Text(stringResource(R.string.ui_estimated_kcal_per_day), style = MaterialTheme.typography.bodySmall)
            }
            Panel {
                Text(stringResource(R.string.ui_week_total, totals.values.sumOf { it.burned }))
                Text(stringResource(R.string.ui_week_activities, totals.values.sumOf { it.completed.size }))
                Text(stringResource(R.string.ui_week_goals, totals.values.count { it.remaining == 0 }))
            }
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun WeeklyPreview() = FitPlanTheme {
    WeeklyStatsScreen(listOf(previewPlan.date), listOf(previewPlan)) {}
}
