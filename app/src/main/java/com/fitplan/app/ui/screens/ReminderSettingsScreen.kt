package com.fitplan.app.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import com.fitplan.app.R
import com.fitplan.app.ui.FitPlanViewModel
import com.fitplan.app.ui.theme.FitPlanTheme
import java.util.Locale

@Composable
internal fun ReminderSettingsRoute(state: FitPlanViewModel) {
    val context = LocalContext.current
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    var confirmClear by rememberSaveable { mutableStateOf(false) }
    val settings = state.reminders
    val requestPermission = {
        if (Build.VERSION.SDK_INT >= 33) permission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
    ReminderSettingsScreen(
        reminders = settings.enabled,
        time = settings.time,
        goalAlerts = settings.goalAlerts,
        confirmClear = confirmClear,
        onReminders = {
            if (it) requestPermission()
            state.changeReminders(state.reminders.copy(enabled = it))
        },
        onPickTime = {
            TimePickerDialog(context, { _, hour, minute ->
                val time = String.format(Locale.US, "%02d:%02d", hour, minute)
                state.changeReminders(state.reminders.copy(time = time))
            }, settings.time.substringBefore(':').toInt(), settings.time.substringAfter(':').toInt(), true).show()
        },
        onGoalAlerts = {
            if (it) requestPermission()
            state.changeReminders(state.reminders.copy(goalAlerts = it))
        },
        onRequestClear = { confirmClear = true },
        onDismissClear = { confirmClear = false },
        onClearHistory = {
            state.clearHistory()
            confirmClear = false
        }
    )
}

@Composable
internal fun ReminderSettingsScreen(
    reminders: Boolean,
    time: String,
    goalAlerts: Boolean,
    confirmClear: Boolean,
    onReminders: (Boolean) -> Unit,
    onPickTime: () -> Unit,
    onGoalAlerts: (Boolean) -> Unit,
    onRequestClear: () -> Unit,
    onDismissClear: () -> Unit,
    onClearHistory: () -> Unit
) {
    ScreenContent {
        Panel {
            SettingSwitch(stringResource(R.string.ui_activity_reminders), reminders, onReminders)
            OutlinedButton(onClick = onPickTime, enabled = reminders) {
                Text(stringResource(R.string.ui_reminder_time, time))
            }
            SettingSwitch(stringResource(R.string.ui_goal_reached_alerts), goalAlerts, onGoalAlerts)
        }
        SecondaryAction(stringResource(R.string.ui_clear_history), onRequestClear)
        Text(stringResource(R.string.ui_fitplan_group_04), style = MaterialTheme.typography.bodySmall)
    }
    if (confirmClear) {
        AlertDialog(
            onDismissRequest = onDismissClear,
            title = { Text(stringResource(R.string.ui_confirm_clear_history)) },
            text = { Text(stringResource(R.string.ui_past_days_will_be_removed_today_s_plan_will_be_kept)) },
            confirmButton = {
                TextButton(onClearHistory) { Text(stringResource(R.string.ui_clear)) }
            },
            dismissButton = { TextButton(onDismissClear) { Text(stringResource(R.string.ui_cancel)) } }
        )
    }
}

@Composable
private fun SettingSwitch(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().minimumInteractiveComponentSize()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, Modifier.weight(1f))
        Switch(checked, onCheckedChange = null)
    }
}

@Preview(widthDp = 360)
@Composable
private fun SettingsPreview() = FitPlanTheme {
    ReminderSettingsScreen(true, "18:00", false, false, {}, {}, {}, {}, {}, {})
}
