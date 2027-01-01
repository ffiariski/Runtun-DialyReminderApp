package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RuntunDao {
    @Query("SELECT * FROM routine_tasks WHERE isActive = 1 ORDER BY sortOrder ASC, id ASC")
    fun observeActiveTasks(): Flow<List<RoutineTaskEntity>>

    @Query("SELECT * FROM routine_tasks WHERE isActive = 1 ORDER BY sortOrder ASC, id ASC")
    suspend fun getActiveTasksOnce(): List<RoutineTaskEntity>

    @Query("SELECT * FROM routine_tasks ORDER BY sortOrder ASC, id ASC")
    fun observeAllTasks(): Flow<List<RoutineTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: RoutineTaskEntity): Long

    @Update
    suspend fun updateTask(task: RoutineTaskEntity)

    @Query("UPDATE routine_tasks SET isActive = 0 WHERE id = :taskId")
    suspend fun archiveTask(taskId: Long)

    @Query("SELECT * FROM task_completions WHERE epochDay = :epochDay")
    fun observeCompletionsForDay(epochDay: Long): Flow<List<TaskCompletionEntity>>

    @Query("SELECT * FROM task_completions WHERE epochDay = :epochDay")
    suspend fun getCompletionsForDayOnce(epochDay: Long): List<TaskCompletionEntity>

    @Query("SELECT * FROM task_completions ORDER BY epochDay DESC")
    fun observeAllCompletions(): Flow<List<TaskCompletionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletion(completion: TaskCompletionEntity)

    @Query("DELETE FROM task_completions WHERE taskId = :taskId AND epochDay = :epochDay")
    suspend fun deleteCompletion(taskId: Long, epochDay: Long)

    @Query("SELECT * FROM day_snapshots ORDER BY epochDay ASC")
    fun observeAllSnapshots(): Flow<List<DaySnapshotEntity>>

    @Query("SELECT * FROM day_snapshots ORDER BY epochDay ASC")
    suspend fun getAllSnapshotsOnce(): List<DaySnapshotEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSnapshot(snapshot: DaySnapshotEntity)

    @Query("SELECT COALESCE(MAX(sortOrder), 0) FROM routine_tasks WHERE isActive = 1")
    suspend fun getMaxSortOrder(): Int
}
