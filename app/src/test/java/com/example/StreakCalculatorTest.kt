package com.example

import com.example.data.DaySnapshotEntity
import com.example.data.StreakCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StreakCalculatorTest {

    @Test
    fun emptySnapshots_returnsZeroStreak() {
        val stats = StreakCalculator.calculate(emptyList(), todayEpochDay = 100L)
        assertEquals(0, stats.currentStreak)
        assertEquals(0, stats.bestStreak)
        assertEquals(0, stats.totalCompletedDays)
        assertFalse(stats.completedToday)
    }

    @Test
    fun completedTodayAndPreviousDays_incrementsStreak() {
        val snapshots = listOf(
            DaySnapshotEntity(epochDay = 98L, totalTasks = 3, completedTasks = 3, allCompleted = true),
            DaySnapshotEntity(epochDay = 99L, totalTasks = 3, completedTasks = 3, allCompleted = true),
            DaySnapshotEntity(epochDay = 100L, totalTasks = 3, completedTasks = 3, allCompleted = true)
        )
        val stats = StreakCalculator.calculate(snapshots, todayEpochDay = 100L)
        assertEquals(3, stats.currentStreak)
        assertEquals(3, stats.bestStreak)
        assertEquals(3, stats.totalCompletedDays)
        assertTrue(stats.completedToday)
    }

    @Test
    fun incompleteToday_keepsYesterdayStreakAlive() {
        val snapshots = listOf(
            DaySnapshotEntity(epochDay = 98L, totalTasks = 2, completedTasks = 2, allCompleted = true),
            DaySnapshotEntity(epochDay = 99L, totalTasks = 2, completedTasks = 2, allCompleted = true),
            DaySnapshotEntity(epochDay = 100L, totalTasks = 2, completedTasks = 1, allCompleted = false)
        )
        val stats = StreakCalculator.calculate(snapshots, todayEpochDay = 100L)
        assertEquals(2, stats.currentStreak)
        assertEquals(2, stats.bestStreak)
        assertEquals(2, stats.totalCompletedDays)
        assertFalse(stats.completedToday)
    }

    @Test
    fun missedYesterday_resetsCurrentStreakButKeepsBest() {
        val snapshots = listOf(
            DaySnapshotEntity(epochDay = 90L, totalTasks = 2, completedTasks = 2, allCompleted = true),
            DaySnapshotEntity(epochDay = 91L, totalTasks = 2, completedTasks = 2, allCompleted = true),
            DaySnapshotEntity(epochDay = 92L, totalTasks = 2, completedTasks = 2, allCompleted = true),
            DaySnapshotEntity(epochDay = 93L, totalTasks = 2, completedTasks = 2, allCompleted = true),
            DaySnapshotEntity(epochDay = 99L, totalTasks = 2, completedTasks = 1, allCompleted = false),
            DaySnapshotEntity(epochDay = 100L, totalTasks = 2, completedTasks = 0, allCompleted = false)
        )
        val stats = StreakCalculator.calculate(snapshots, todayEpochDay = 100L)
        assertEquals(0, stats.currentStreak)
        assertEquals(4, stats.bestStreak)
        assertEquals(4, stats.totalCompletedDays)
        assertFalse(stats.completedToday)
    }
}
