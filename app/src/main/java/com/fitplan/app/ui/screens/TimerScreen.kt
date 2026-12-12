package com.fitplan.app.ui.screens

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.fitplan.app.R
import com.fitplan.app.ui.FitPlanViewModel
import com.fitplan.app.ui.PlanItem
import com.fitplan.app.ui.previewPlan
import com.fitplan.app.ui.theme.FitPlanTheme
import kotlinx.coroutines.delay

@Composable
internal fun TimerRoute(state: FitPlanViewModel, id: Long, onExit: () -> Unit) {
    val item = state.current?.items?.find { it.id == id && it.elapsedSeconds == null }
    if (item == null) {
        TimerUnavailableScreen(onExit)
        return
    }
    val totalMillis = item.minutes * 60_000L
    var runningSince by rememberSaveable(item.id) { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    var accumulated by rememberSaveable(item.id) { mutableLongStateOf(0L) }
    var now by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    var confirmCancel by rememberSaveable { mutableStateOf(false) }
    val elapsed = (accumulated + if (runningSince != 0L) (now - runningSince).coerceAtLeast(0L) else 0L)
        .coerceAtMost(totalMillis)
    LaunchedEffect(runningSince) {
        if (runningSince != 0L) {
            while (now - runningSince + accumulated < totalMillis) {
                now = SystemClock.elapsedRealtime()
                delay(200)
            }
        }
    }
    BackHandler { confirmCancel = true }
    TimerScreen(
        item = item,
        remainingSeconds = ((totalMillis - elapsed + 999) / 1000).toInt(),
        fraction = (totalMillis - elapsed).toFloat() / totalMillis,
        running = runningSince != 0L,
        confirmCancel = confirmCancel,
        onToggle = {
            now = SystemClock.elapsedRealtime()
            if (runningSince == 0L) {
                runningSince = now
            } else {
                accumulated = (accumulated + now - runningSince).coerceIn(0L, totalMillis)
                runningSince = 0L
            }
        },
        onFinish = {
            val activeMillis = accumulated +
                if (runningSince == 0L) 0L else SystemClock.elapsedRealtime() - runningSince
            state.finish(id, (activeMillis.coerceIn(0L, totalMillis) / 1000).toInt(), onExit)
        },
        onRequestCancel = { confirmCancel = true },
        onDismissCancel = { confirmCancel = false },
        onConfirmCancel = onExit
    )
}

@Composable
private fun TimerUnavailableScreen(onBack: () -> Unit) {
    ScreenContent {
        Text(stringResource(R.string.ui_this_activity_is_no_longer_available))
        PrimaryAction(stringResource(R.string.ui_back_to_plan), onBack)
    }
}

@Composable
internal fun TimerScreen(
    item: PlanItem,
    remainingSeconds: Int,
    fraction: Float,
    running: Boolean,
    confirmCancel: Boolean,
    onToggle: () -> Unit,
    onFinish: () -> Unit,
    onRequestCancel: () -> Unit,
    onDismissCancel: () -> Unit,
    onConfirmCancel: () -> Unit
) {
    val remaining = formatTime(remainingSeconds)
    ScreenContent {
        Text(item.activityLabel(), style = MaterialTheme.typography.headlineSmall)
        ProgressRing(
            fraction, remaining, stringResource(R.string.ui_remaining),
            stringResource(R.string.a11y_timer_remaining, remainingSeconds / 60, remainingSeconds % 60)
        )
        Panel { Text(stringResource(R.string.ui_estimated_burn, item.kcal)) }
        if (remainingSeconds > 0) {
            SecondaryAction(stringResource(if (running) R.string.ui_pause else R.string.ui_resume), onToggle)
        }
        PrimaryAction(stringResource(R.string.ui_finish_activity), onFinish)
        SecondaryAction(stringResource(R.string.ui_cancel_activity), onRequestCancel)
    }
    if (confirmCancel) {
        AlertDialog(
            onDismissRequest = onDismissCancel,
            title = { Text(stringResource(R.string.ui_confirm_cancel_activity)) },
            text = { Text(stringResource(R.string.ui_the_activity_will_remain_incomplete)) },
            confirmButton = { TextButton(onConfirmCancel) { Text(stringResource(R.string.ui_cancel_activity)) } },
            dismissButton = { TextButton(onDismissCancel) { Text(stringResource(R.string.ui_keep_going)) } }
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun TimerPreview() = FitPlanTheme {
    TimerScreen(previewPlan.items.first(), 900, 1f, true, false, {}, {}, {}, {}, {})
}
