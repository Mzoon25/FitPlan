package com.fitplan.app.data

import androidx.room.*

@Entity(tableName = "DailyRecord", indices = [Index(value = ["localDate"], unique = true)])
data class DailyRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val localDate: String,
    val targetKcal: Int,
    val availableMinutes: Int,
    val fitnessLevel: String
)

@Entity(
    tableName = "PlanItem",
    foreignKeys = [ForeignKey(
        entity = DailyRecordEntity::class, parentColumns = ["id"],
        childColumns = ["dailyRecordId"], onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("dailyRecordId")]
)
data class PlanItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dailyRecordId: Long,
    val activityCode: String,
    val durationMinutes: Int,
    val estimatedKcal: Double,
    val isDone: Boolean = false,
    val completedAt: Long? = null,
    val elapsedSeconds: Int? = null
)

data class RecordWithItems(
    @Embedded val record: DailyRecordEntity,
    @Relation(parentColumn = "id", entityColumn = "dailyRecordId") val items: List<PlanItemEntity>
)

@Dao
interface FitPlanDao {
    @Transaction
    @Query("SELECT * FROM DailyRecord ORDER BY localDate DESC")
    suspend fun records(): List<RecordWithItems>

    @Query("SELECT * FROM DailyRecord WHERE localDate = :date LIMIT 1")
    suspend fun record(date: String): DailyRecordEntity?

    @Insert suspend fun insertRecord(record: DailyRecordEntity): Long
    @Update suspend fun updateRecord(record: DailyRecordEntity)
    @Insert suspend fun insertItems(items: List<PlanItemEntity>)

    @Query("DELETE FROM PlanItem WHERE dailyRecordId = :recordId AND isDone = 0")
    suspend fun deleteUnfinished(recordId: Long)

    @Query("""
        UPDATE PlanItem SET isDone = 1, completedAt = :timestamp, elapsedSeconds = :seconds
        WHERE id = :id AND isDone = 0
    """)
    suspend fun complete(id: Long, timestamp: Long, seconds: Int): Int

    @Query("DELETE FROM DailyRecord WHERE localDate < :today")
    suspend fun clearHistory(today: String)
}

@Database(entities = [DailyRecordEntity::class, PlanItemEntity::class], version = 1, exportSchema = false)
abstract class FitPlanDatabase : RoomDatabase() {
    abstract fun dao(): FitPlanDao
}
