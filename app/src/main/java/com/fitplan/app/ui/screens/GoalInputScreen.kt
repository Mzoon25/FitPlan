package com.fitplan.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fitplan.app.R
import com.fitplan.app.ui.FitPlanViewModel
import com.fitplan.app.ui.FitnessLevel
import com.fitplan.app.ui.Goal
import com.fitplan.app.ui.theme.FitPlanTheme

@Composable
internal fun GoalInputRoute(state: FitPlanViewModel, onPlanSaved: (Boolean) -> Unit) {
    val savedGoal = state.current?.goal ?: state.savedGoal
    var kcal by rememberSaveable { mutableStateOf(savedGoal?.kcal?.toString().orEmpty()) }
    var minutes by rememberSaveable { mutableStateOf(savedGoal?.minutes?.toString().orEmpty()) }
    var level by rememberSaveable { mutableStateOf(savedGoal?.level ?: FitnessLevel.Beginner) }
    val kcalValue = kcal.toIntOrNull()?.takeIf { it in 50..2000 }
    val minutesValue = minutes.toIntOrNull()?.takeIf { it in 10..240 }
    GoalInputScreen(
        kcal = kcal,
        minutes = minutes,
        level = level,
        validKcal = kcalValue != null,
        validMinutes = minutesValue != null,
        onKcal = { kcal = it },
        onMinutes = { minutes = it },
        onLevel = { level = it },
        onGenerate = {
            if (kcalValue != null && minutesValue != null) {
                val firstPlan = state.current == null
                state.generate(Goal(kcalValue, minutesValue, level)) { onPlanSaved(firstPlan) }
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun GoalInputScreen(
    kcal: String,
    minutes: String,
    level: FitnessLevel,
    validKcal: Boolean,
    validMinutes: Boolean,
    onKcal: (String) -> Unit,
    onMinutes: (String) -> Unit,
    onLevel: (FitnessLevel) -> Unit,
    onGenerate: () -> Unit
) {
    ScreenContent {
        Text(stringResource(R.string.ui_plan_your_activity_for_today), style = MaterialTheme.typography.titleMedium)
        GoalField(
            kcal, onKcal, stringResource(R.string.ui_daily_calorie_goal),
            stringResource(R.string.ui_calorie_goal_range), !validKcal
        )
        GoalField(
            minutes, onMinutes, stringResource(R.string.ui_available_time),
            stringResource(R.string.ui_available_time_range), !validMinutes
        )
        Text(stringResource(R.string.ui_fitness_level), style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FitnessLevel.entries.forEach { option ->
                FilterChip(level == option, { onLevel(option) }, label = { Text(stringResource(option.labelRes)) })
            }
        }
        Panel { Text(stringResource(R.string.ui_tip_choose_a_goal_and_an_activity_level_that_fit_the_time_you_have_today)) }
        PrimaryAction(
            stringResource(R.string.ui_generate_my_plan), onGenerate,
            enabled = validKcal && validMinutes
        )
    }
}

@Composable
private fun GoalField(value: String, update: (String) -> Unit, label: String, hint: String, invalid: Boolean) {
    OutlinedTextField(
        value = value,
        onValueChange = update,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        supportingText = { Text(hint) },
        isError = value.isNotBlank() && invalid,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
    )
}

@Preview(widthDp = 360)
@Composable
private fun GoalPreview() = FitPlanTheme { GoalInputScreen("", "", FitnessLevel.Beginner, false, false, {}, {}, {}, {}) }
