package com.fitplan.app.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import androidx.room.withTransaction
import kotlinx.coroutines.flow.first

private val Context.settings by preferencesDataStore("fitplan")
private val targetKey = intPreferencesKey("target_kcal")
private val minutesKey = intPreferencesKey("available_minutes")
private val levelKey = stringPreferencesKey("fitness_level")
private val firstLaunchKey = booleanPreferencesKey("is_first_launch")
private val reminderKey = booleanPreferencesKey("activity_reminders_enabled")
private val timeKey = stringPreferencesKey("reminder_time")
private val alertKey = booleanPreferencesKey("goal_reached_alerts_enabled")

data class ReminderPreferences(
    val enabled: Boolean = false,
    val time: String = "18:00",
    val goalAlerts: Boolean = false
)

class FitPlanRepository(context: Context) {
    private val app = context.applicationContext
    private val database = Room.databaseBuilder(app, FitPlanDatabase::class.java, "fitplan.db").build()
    private val dao = database.dao()

    suspend fun records() = dao.records()

    suspend fun savedGoal(): DailyRecordEntity? {
        val prefs = app.settings.data.first()
        val kcal = prefs[targetKey] ?: return null
        val minutes = prefs[minutesKey] ?: return null
        val level = prefs[levelKey] ?: return null
        return DailyRecordEntity(localDate = "", targetKcal = kcal, availableMinutes = minutes, fitnessLevel = level)
    }

    suspend fun savePlan(record: DailyRecordEntity, items: List<PlanItemEntity>) {
        database.withTransaction {
            val existing = dao.record(record.localDate)
            val id = if (existing == null) dao.insertRecord(record) else existing.id.also {
                dao.updateRecord(record.copy(id = it))
                dao.deleteUnfinished(it)
            }
            dao.insertItems(items.map { it.copy(dailyRecordId = id) })
        }
        app.settings.edit {
            it[targetKey] = record.targetKcal
            it[minutesKey] = record.availableMinutes
            it[levelKey] = record.fitnessLevel
            it[firstLaunchKey] = false
        }
    }

    suspend fun finish(id: Long, seconds: Int) = dao.complete(id, System.currentTimeMillis(), seconds)
    suspend fun clearHistory(today: String) = dao.clearHistory(today)

    suspend fun reminders(): ReminderPreferences {
        val p = app.settings.data.first()
        return ReminderPreferences(p[reminderKey] ?: false, p[timeKey] ?: "18:00", p[alertKey] ?: false)
    }

    suspend fun saveReminders(value: ReminderPreferences) {
        app.settings.edit {
            it[reminderKey] = value.enabled
            it[timeKey] = value.time
            it[alertKey] = value.goalAlerts
        }
    }
}
