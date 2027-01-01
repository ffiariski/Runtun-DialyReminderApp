package com.example.data

import kotlinx.coroutines.flow.Flow

data class ToggleResult(
    val becameAllCompletedToday: Boolean,
    val newStreakCount: Int
)

class RuntunRepository(
    private val dao: RuntunDao,
    val preferences: PreferencesRepository
) {
    val activeTasks: Flow<List<RoutineTaskEntity>> = dao.observeActiveTasks()
    val allTasks: Flow<List<RoutineTaskEntity>> = dao.observeAllTasks()
    val allSnapshots: Flow<List<DaySnapshotEntity>> = dao.observeAllSnapshots()
    val allCompletions: Flow<List<TaskCompletionEntity>> = dao.observeAllCompletions()

    fun observeCompletionsForDay(epochDay: Long): Flow<List<TaskCompletionEntity>> =
        dao.observeCompletionsForDay(epochDay)

    suspend fun addTask(
        title: String,
        note: String,
        preferredTime: String,
        iconKey: String
    ) {
        val today = DayClock.todayEpochDay()
        val nextOrder = dao.getMaxSortOrder() + 1
        dao.insertTask(
            RoutineTaskEntity(
                title = title.trim(),
                note = note.trim(),
                preferredTime = preferredTime.trim(),
                iconKey = iconKey,
                sortOrder = nextOrder,
                isActive = true,
                createdEpochDay = today
            )
        )
        refreshSnapshotForDay(today)
    }

    suspend fun updateTask(task: RoutineTaskEntity) {
        dao.updateTask(
            task.copy(
                title = task.title.trim(),
                note = task.note.trim(),
                preferredTime = task.preferredTime.trim()
            )
        )
    }

    suspend fun archiveTask(taskId: Long): ToggleResult {
        val today = DayClock.todayEpochDay()
        val beforeStats = getCurrentStats(today)
        dao.archiveTask(taskId)
        refreshSnapshotForDay(today)
        val afterStats = getCurrentStats(today)
        return ToggleResult(
            becameAllCompletedToday = !beforeStats.completedToday && afterStats.completedToday,
            newStreakCount = afterStats.currentStreak
        )
    }

    suspend fun toggleTaskCompletion(taskId: Long, currentlyDone: Boolean, epochDay: Long = DayClock.todayEpochDay()): ToggleResult {
        val beforeStats = getCurrentStats(epochDay)
        if (currentlyDone) {
            dao.deleteCompletion(taskId, epochDay)
        } else {
            dao.insertCompletion(TaskCompletionEntity(taskId = taskId, epochDay = epochDay))
        }
        refreshSnapshotForDay(epochDay)
        val afterStats = getCurrentStats(epochDay)
        return ToggleResult(
            becameAllCompletedToday = !beforeStats.completedToday && afterStats.completedToday,
            newStreakCount = afterStats.currentStreak
        )
    }

    suspend fun refreshSnapshotForDay(epochDay: Long) {
        val activeTasks = dao.getActiveTasksOnce()
        val activeIds = activeTasks.map { it.id }.toSet()
        val completedIds = dao.getCompletionsForDayOnce(epochDay)
            .map { it.taskId }
            .filter { it in activeIds }
            .toSet()

        val total = activeTasks.size
        val completed = completedIds.size
        val allCompleted = total > 0 && completed >= total
        dao.upsertSnapshot(
            DaySnapshotEntity(
                epochDay = epochDay,
                totalTasks = total,
                completedTasks = completed,
                allCompleted = allCompleted
            )
        )
    }

    suspend fun getCurrentStats(todayEpochDay: Long = DayClock.todayEpochDay()): StreakStats {
        val snapshots = dao.getAllSnapshotsOnce()
        return StreakCalculator.calculate(snapshots, todayEpochDay)
    }

    suspend fun getTodayIncompleteCount(todayEpochDay: Long = DayClock.todayEpochDay()): Pair<Int, Int> {
        val activeTasks = dao.getActiveTasksOnce()
        if (activeTasks.isEmpty()) return 0 to 0
        val activeIds = activeTasks.map { it.id }.toSet()
        val completedCount = dao.getCompletionsForDayOnce(todayEpochDay)
            .count { it.taskId in activeIds }
        val remaining = (activeTasks.size - completedCount).coerceAtLeast(0)
        return remaining to activeTasks.size
    }
}
