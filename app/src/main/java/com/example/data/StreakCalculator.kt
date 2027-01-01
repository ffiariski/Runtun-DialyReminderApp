package com.example.data

data class StreakStats(
    val currentStreak: Int,
    val bestStreak: Int,
    val totalCompletedDays: Int,
    val completedToday: Boolean
)

object StreakCalculator {
    /**
     * Computes streak stats purely from completed day snapshots.
     * Current streak stays alive if yesterday was completed even if today is still in progress.
     */
    fun calculate(
        snapshots: List<DaySnapshotEntity>,
        todayEpochDay: Long
    ): StreakStats {
        val completedDays = snapshots
            .filter { it.allCompleted && it.totalTasks > 0 }
            .map { it.epochDay }
            .toSortedSet()

        if (completedDays.isEmpty()) {
            return StreakStats(
                currentStreak = 0,
                bestStreak = 0,
                totalCompletedDays = 0,
                completedToday = false
            )
        }

        val completedToday = completedDays.contains(todayEpochDay)

        // Current streak: walk backwards from today if done today, else from yesterday.
        var cursor = if (completedToday) todayEpochDay else todayEpochDay - 1L
        var currentStreak = 0
        while (completedDays.contains(cursor)) {
            currentStreak++
            cursor--
        }

        // Best streak: longest contiguous sequence of completed epochDays.
        var bestStreak = 0
        var run = 0
        var prevDay: Long? = null
        for (day in completedDays) {
            if (prevDay != null && day == prevDay + 1L) {
                run++
            } else {
                run = 1
            }
            if (run > bestStreak) bestStreak = run
            prevDay = day
        }

        return StreakStats(
            currentStreak = currentStreak,
            bestStreak = bestStreak,
            totalCompletedDays = completedDays.size,
            completedToday = completedToday
        )
    }
}
