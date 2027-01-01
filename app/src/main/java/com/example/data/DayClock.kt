package com.example.data

import java.util.Calendar
import java.util.TimeZone

/**
 * Utility for timezone-safe local epoch day calculations compatible with API 24+
 * without requiring java.time desugaring.
 */
object DayClock {
    private const val MILLIS_PER_DAY = 86_400_000L

    fun todayEpochDay(nowMillis: Long = System.currentTimeMillis()): Long {
        val tz = TimeZone.getDefault()
        val offset = tz.getOffset(nowMillis).toLong()
        return floorDiv(nowMillis + offset, MILLIS_PER_DAY)
    }

    fun epochDayToCalendar(epochDay: Long): Calendar {
        val cal = Calendar.getInstance()
        val utcMidnight = epochDay * MILLIS_PER_DAY
        val tz = TimeZone.getDefault()
        val approxLocal = utcMidnight - tz.getOffset(utcMidnight)
        cal.timeInMillis = approxLocal
        cal.set(Calendar.HOUR_OF_DAY, 12)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal
    }

    fun calendarToEpochDay(cal: Calendar): Long {
        val copy = cal.clone() as Calendar
        copy.set(Calendar.HOUR_OF_DAY, 12)
        copy.set(Calendar.MINUTE, 0)
        copy.set(Calendar.SECOND, 0)
        copy.set(Calendar.MILLISECOND, 0)
        return todayEpochDay(copy.timeInMillis)
    }

    fun yearMonthToFirstDay(year: Int, monthZeroBased: Int): Calendar {
        return Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 12)
        }
    }

    fun dayOfWeekShortLabel(epochDay: Long): String {
        val cal = epochDayToCalendar(epochDay)
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "Sen"
            Calendar.TUESDAY -> "Sel"
            Calendar.WEDNESDAY -> "Rab"
            Calendar.THURSDAY -> "Kam"
            Calendar.FRIDAY -> "Jum"
            Calendar.SATURDAY -> "Sab"
            Calendar.SUNDAY -> "Min"
            else -> ""
        }
    }

    fun monthYearLabel(year: Int, monthZeroBased: Int): String {
        val months = listOf(
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
        )
        return "${months.getOrElse(monthZeroBased) { "" }} $year"
    }

    fun formattedFullDate(epochDay: Long): String {
        val cal = epochDayToCalendar(epochDay)
        val dayName = when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "Senin"
            Calendar.TUESDAY -> "Selasa"
            Calendar.WEDNESDAY -> "Rabu"
            Calendar.THURSDAY -> "Kamis"
            Calendar.FRIDAY -> "Jumat"
            Calendar.SATURDAY -> "Sabtu"
            Calendar.SUNDAY -> "Minggu"
            else -> ""
        }
        val months = listOf(
            "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
            "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
        )
        val dayNum = cal.get(Calendar.DAY_OF_MONTH)
        val monthName = months.getOrElse(cal.get(Calendar.MONTH)) { "" }
        val year = cal.get(Calendar.YEAR)
        return "$dayName, $dayNum $monthName $year"
    }

    fun formatTime(hour: Int, minute: Int): String {
        val h = hour.toString().padStart(2, '0')
        val m = minute.toString().padStart(2, '0')
        return "$h:$m"
    }

    private fun floorDiv(x: Long, y: Long): Long {
        var r = x / y
        if ((x xor y) < 0 && r * y != x) {
            r--
        }
        return r
    }
}
