package com.fitplan.app.ui

import android.app.Application
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fitplan.app.R
import com.fitplan.app.data.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

enum class FitnessLevel(@StringRes val labelRes: Int) {
    Beginner(R.string.ui_beginner), Intermediate(R.string.ui_intermediate), Advanced(R.string.ui_advanced)
}

data class Goal(val kcal: Int, val minutes: Int, val level: FitnessLevel)

data class PlanItem(
    val id: Long,
    val name: String,
    val minutes: Int,
    val kcal: Int,
    val elapsedSeconds: Int? = null,
    val activityCode: String = ""
)

data class DayPlan(val date: String, val goal: Goal, val items: List<PlanItem>) {
    val completed get() = items.filter { it.elapsedSeconds != null }
    val burned get() = completed.sumOf { it.kcal }
    val remaining get() = (goal.kcal - burned).coerceAtLeast(0)
    val fraction get() = (burned.toFloat() / goal.kcal).coerceIn(0f, 1f)
    val activeSeconds get() = completed.sumOf { it.elapsedSeconds ?: 0 }
}

private fun dateString(daysAgo: Int = 0): String {
    val day = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -daysAgo) }
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(day.time)
}

private val sampleGoal = Goal(200, 40, FitnessLevel.Intermediate)
internal val previewPlan = DayPlan(
    dateString(),
    sampleGoal,
    listOf(
        PlanItem(1, "BRISK_WALK".displayName(), 15, 68, 900, "BRISK_WALK"),
        PlanItem(2, "JOG".displayName(), 15, 120, activityCode = "JOG")
    )
)

class FitPlanViewModel(private val app: Application) : AndroidViewModel(app) {
    private val repository = FitPlanRepository(app)
    var today by mutableStateOf(dateString())
        private set
    val weekDates get() = (6 downTo 0).map(::dateString)
    var current by mutableStateOf<DayPlan?>(null)
        private set
    var history by mutableStateOf<List<DayPlan>>(emptyList())
        private set
    var savedGoal by mutableStateOf<Goal?>(null)
        private set
    var reminders by mutableStateOf(ReminderPreferences())
        private set
    var ready by mutableStateOf(false)
        private set
    var busy by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    init { load() }

    fun load() = operation {
        reloadPlans()
        savedGoal = repository.savedGoal()?.toGoal()
        reminders = repository.reminders()
        ready = true
    }

    fun planFor(date: String): DayPlan? = if (date == today) current else history.find { it.date == date }

    private suspend fun reloadPlans() {
        today = dateString()
        val plans = repository.records().map { entry ->
            DayPlan(entry.record.localDate, entry.record.toGoal(), entry.items.sortedBy { it.id }.map {
                PlanItem(
                    it.id, it.activityCode.displayName(), it.durationMinutes,
                    it.estimatedKcal.roundToInt(), it.elapsedSeconds, it.activityCode
                )
            })
        }
        current = plans.find { it.date == today }
        history = plans.filter { it.date < today }
    }

    fun dismissError() { error = null }

    private fun operation(block: suspend () -> Unit) {
        if (busy) return
        busy = true
        viewModelScope.launch {
            try {
                block()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (exception: Exception) {
                android.util.Log.e("FitPlan", "Unable to read or save app data", exception)
                error = app.getString(R.string.ui_save_error)
            } finally {
                busy = false
            }
        }
    }

    fun generate(goal: Goal, regenerate: Boolean = false, onSaved: () -> Unit = {}) = operation {
        if (today != dateString()) reloadPlans()
        val items = generateItems(goal, regenerate)
        repository.savePlan(
            DailyRecordEntity(localDate = today, targetKcal = goal.kcal,
                availableMinutes = goal.minutes, fitnessLevel = goal.level.name),
            items
        )
        savedGoal = goal
        reloadPlans()
        onSaved()
    }

    private fun generateItems(goal: Goal, regenerate: Boolean): List<PlanItemEntity> {
        val completed = current?.completed.orEmpty()
        val existing = current?.items.orEmpty()
        val available = (goal.minutes - completed.sumOf { it.minutes }).coerceAtLeast(0)
        val activities = when (goal.level) {
            FitnessLevel.Beginner -> listOf("BRISK_WALK" to 4.5, "STAIR_CLIMB" to 7.0)
            FitnessLevel.Intermediate -> listOf("BRISK_WALK" to 4.5, "JOG" to 8.0, "STAIR_CLIMB" to 7.0)
            FitnessLevel.Advanced -> listOf("CARDIO_CIRCUIT" to 9.0, "JOG" to 8.0, "STAIR_CLIMB" to 7.0)
        }
        val previousFirst = existing.firstOrNull { it.elapsedSeconds == null }?.activityCode
        val start = if (regenerate) (activities.indexOfFirst { it.first == previousFirst } + 1) % activities.size else 0
        var minutesLeft = available
        var caloriesLeft = (goal.kcal - completed.sumOf { it.kcal }).coerceAtLeast(0)
        val items = mutableListOf<PlanItemEntity>()
        for (offset in activities.indices) {
            if (minutesLeft == 0 || caloriesLeft == 0) break
            val (activityCode, rate) = activities[(start + offset) % activities.size]
            val needed = kotlin.math.ceil(caloriesLeft / rate).toInt()
            val limit = if (offset == activities.lastIndex) minutesLeft else minOf(minutesLeft, 15)
            val minutes = minOf(needed, limit)
            val kcal = (minutes * rate).roundToInt()
            items += PlanItemEntity(dailyRecordId = 0, activityCode = activityCode,
                durationMinutes = minutes, estimatedKcal = kcal.toDouble())
            minutesLeft -= minutes
            caloriesLeft = (caloriesLeft - kcal).coerceAtLeast(0)
        }
        return items
    }

    fun finish(itemId: Long, elapsedSeconds: Int, onSaved: () -> Unit) = operation {
        val plan = current ?: return@operation
        val item = plan.items.find { it.id == itemId } ?: return@operation
        val changed = repository.finish(itemId, elapsedSeconds.coerceIn(0, item.minutes * 60))
        reloadPlans()
        if (changed == 1 && reminders.goalAlerts && plan.remaining > 0 && current?.remaining == 0) {
            Reminders.show(app, 2, R.string.notification_goal_title, R.string.notification_goal_message)
        }
        onSaved()
    }

    fun changeReminders(value: ReminderPreferences) = operation {
        val before = reminders
        repository.saveReminders(value)
        reminders = value
        if (before.enabled != value.enabled || before.time != value.time) Reminders.schedule(app, value)
    }

    fun clearHistory() = operation {
        repository.clearHistory(today)
        reloadPlans()
    }
}

private fun DailyRecordEntity.toGoal() = Goal(targetKcal, availableMinutes, FitnessLevel.valueOf(fitnessLevel))

private fun String.displayName() = lowercase(Locale.US).split('_').joinToString(" ") {
    it.replaceFirstChar(Char::uppercaseChar)
}
