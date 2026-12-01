package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

object DateUtil {
    private const val MILLIS_PER_DAY = 86_400_000L

    fun todayEpochDay(): Long = calendarToEpochDay(Calendar.getInstance())

    fun epochDayFromMillis(utcMillis: Long): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = utcMillis
        return calendarToEpochDay(cal)
    }

    fun calendarToEpochDay(cal: Calendar): Long {
        val utc = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
        utc.clear()
        utc.set(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))
        return utc.timeInMillis / MILLIS_PER_DAY
    }

    fun epochDayToCalendar(epochDay: Long): Calendar {
        val utc = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
        utc.timeInMillis = epochDay * MILLIS_PER_DAY
        val local = Calendar.getInstance()
        local.clear()
        local.set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH))
        return local
    }

    fun epochDayToUtcMillis(epochDay: Long): Long = epochDay * MILLIS_PER_DAY

    fun yearMonthOf(epochDay: Long): Pair<Int, Int> {
        val cal = epochDayToCalendar(epochDay)
        return cal.get(Calendar.YEAR) to cal.get(Calendar.MONTH) // month 0..11
    }

    fun currentYearMonth(): Pair<Int, Int> {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.YEAR) to cal.get(Calendar.MONTH)
    }

    fun shiftYearMonth(year: Int, month: Int, deltaMonths: Int): Pair<Int, Int> {
        val cal = Calendar.getInstance()
        cal.clear()
        cal.set(year, month, 1)
        cal.add(Calendar.MONTH, deltaMonths)
        return cal.get(Calendar.YEAR) to cal.get(Calendar.MONTH)
    }

    fun daysInMonth(year: Int, month: Int): Int {
        val cal = Calendar.getInstance()
        cal.clear()
        cal.set(year, month, 1)
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    fun dayOfMonthToday(): Int = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)

    fun greetingPrefix(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    fun formattedTodayFull(): String {
        val sdf = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault())
        return sdf.format(Date())
    }

    fun currentMonthYearLabel(): String {
        val sdf = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        return sdf.format(Date())
    }

    fun monthYearLabel(year: Int, month: Int): String {
        val cal = Calendar.getInstance()
        cal.clear()
        cal.set(year, month, 1)
        return SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time)
    }

    fun shortMonthLabel(year: Int, month: Int): String {
        val cal = Calendar.getInstance()
        cal.clear()
        cal.set(year, month, 1)
        return SimpleDateFormat("MMM", Locale.getDefault()).format(cal.time)
    }

    fun monthRangeLabel(year: Int, month: Int): String {
        val cal = Calendar.getInstance()
        cal.clear()
        cal.set(year, month, 1)
        val shortMonth = SimpleDateFormat("MMM", Locale.getDefault()).format(cal.time)
        val lastDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val (curY, curM) = currentYearMonth()
        val suffix = if (year == curY && month == curM) " · this month" else ""
        return "1 $shortMonth – $lastDay $shortMonth$suffix"
    }

    fun relativeDateLabel(epochDay: Long): String {
        val today = todayEpochDay()
        return when (epochDay) {
            today -> "Today"
            today - 1 -> "Yesterday"
            else -> {
                val cal = epochDayToCalendar(epochDay)
                SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(cal.time)
            }
        }
    }

    fun shortDayMonth(epochDay: Long): String {
        val cal = epochDayToCalendar(epochDay)
        return SimpleDateFormat("d MMM", Locale.getDefault()).format(cal.time)
    }

    fun dayLetter(epochDay: Long): String {
        val cal = epochDayToCalendar(epochDay)
        return SimpleDateFormat("EEEEE", Locale.getDefault()).format(cal.time)
    }

    fun ordinalDay(day: Int): String {
        val mod100 = day % 100
        if (mod100 in 11..13) return "${day}th"
        return when (day % 10) {
            1 -> "${day}st"
            2 -> "${day}nd"
            3 -> "${day}rd"
            else -> "${day}th"
        }
    }

    fun yearMonthKey(year: Int, month: Int): Int = year * 100 + (month + 1)

    fun yearMonthKeyOf(epochDay: Long): Int {
        val (y, m) = yearMonthOf(epochDay)
        return yearMonthKey(y, m)
    }

    fun epochDayOf(year: Int, month: Int, day: Int): Long {
        val clampedDay = day.coerceIn(1, daysInMonth(year, month))
        val cal = Calendar.getInstance()
        cal.clear()
        cal.set(year, month, clampedDay)
        return calendarToEpochDay(cal)
    }

    /** Returns 0 for Sunday through 6 for Saturday. */
    fun firstDayOfWeekOfMonth(year: Int, month: Int): Int {
        val cal = Calendar.getInstance()
        cal.clear()
        cal.set(year, month, 1)
        return (cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)
    }

    fun formatIsoDate(epochDay: Long): String {
        val cal = epochDayToCalendar(epochDay)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    fun daysLeftInCurrentMonth(): Int {
        val (y, m) = currentYearMonth()
        val totalDays = daysInMonth(y, m)
        return (totalDays - dayOfMonthToday() + 1).coerceAtLeast(1)
    }

    fun myMoneyMonthRangeLabel(): String {
        val (y, m) = currentYearMonth()
        val shortMonth = shortMonthLabel(y, m)
        val lastDay = daysInMonth(y, m)
        val left = daysLeftInCurrentMonth()
        return "1 $shortMonth – $lastDay $shortMonth · $left ${if (left == 1) "day" else "days"} left"
    }

    fun nextDueEpochDay(dueDayOfMonth: Int, todayEpochDay: Long = todayEpochDay()): Long {
        val (y, m) = yearMonthOf(todayEpochDay)
        val clampedCur = dueDayOfMonth.coerceIn(1, daysInMonth(y, m))
        val curCandidate = epochDayOf(y, m, clampedCur)
        if (curCandidate >= todayEpochDay) return curCandidate
        val (ny, nm) = shiftYearMonth(y, m, 1)
        val clampedNext = dueDayOfMonth.coerceIn(1, daysInMonth(ny, nm))
        return epochDayOf(ny, nm, clampedNext)
    }

    fun daysUntilDue(dueDayOfMonth: Int, todayEpochDay: Long = todayEpochDay()): Int {
        return (nextDueEpochDay(dueDayOfMonth, todayEpochDay) - todayEpochDay).toInt()
    }

    fun lastStatementCloseEpochDay(statementDayOfMonth: Int, todayEpochDay: Long = todayEpochDay()): Long {
        val (y, m) = yearMonthOf(todayEpochDay)
        val clampedCur = statementDayOfMonth.coerceIn(1, daysInMonth(y, m))
        val curCandidate = epochDayOf(y, m, clampedCur)
        if (curCandidate <= todayEpochDay) return curCandidate
        val (py, pm) = shiftYearMonth(y, m, -1)
        val clampedPrev = statementDayOfMonth.coerceIn(1, daysInMonth(py, pm))
        return epochDayOf(py, pm, clampedPrev)
    }
}

object CurrencyFormatter {
    fun format(amount: Double, symbol: String = "₹", showDecimals: Boolean = false): String {
        val negative = amount < 0
        val absVal = abs(amount)
        val prefix = if (negative) "-$symbol" else symbol

        val formattedNumber = if (showDecimals) {
            val whole = absVal.toLong()
            val frac = ((absVal - whole) * 100).roundToLong().coerceIn(0, 99)
            "${formatIndianInteger(whole)}.${frac.toString().padStart(2, '0')}"
        } else {
            val rounded = absVal.roundToLong()
            if (abs(absVal - rounded) >= 0.01 && absVal < 1000) {
                val whole = absVal.toLong()
                val frac = ((absVal - whole) * 100).roundToLong().coerceIn(0, 99)
                "${formatIndianInteger(whole)}.${frac.toString().padStart(2, '0')}"
            } else {
                formatIndianInteger(rounded)
            }
        }
        return "$prefix$formattedNumber"
    }

    private fun formatIndianInteger(value: Long): String {
        val s = value.toString()
        if (s.length <= 3) return s
        val lastThree = s.takeLast(3)
        val rest = s.dropLast(3)
        val grouped = buildString {
            var idx = rest.length % 2
            if (idx > 0) {
                append(rest.substring(0, idx))
            }
            while (idx < rest.length) {
                if (isNotEmpty()) append(',')
                append(rest.substring(idx, idx + 2))
                idx += 2
            }
        }
        return "$grouped,$lastThree"
    }
}
