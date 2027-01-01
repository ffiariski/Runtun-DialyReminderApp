package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "routine_tasks")
data class RoutineTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val note: String = "",
    val preferredTime: String = "",
    val iconKey: String = "check",
    val sortOrder: Int = 0,
    val isActive: Boolean = true,
    val createdEpochDay: Long
)

@Entity(
    tableName = "task_completions",
    primaryKeys = ["taskId", "epochDay"],
    foreignKeys = [
        ForeignKey(
            entity = RoutineTaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("epochDay"), Index("taskId")]
)
data class TaskCompletionEntity(
    val taskId: Long,
    val epochDay: Long,
    val completedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "day_snapshots")
data class DaySnapshotEntity(
    @PrimaryKey val epochDay: Long,
    val totalTasks: Int,
    val completedTasks: Int,
    val allCompleted: Boolean
)
