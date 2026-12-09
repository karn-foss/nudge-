package com.example.ui

import androidx.compose.runtime.Immutable
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DateTimeUtils {
  @Immutable
  data class DayBounds(
    val nowMillis: Long,
    val startOfToday: Long,
    val endOfToday: Long,
    val startOfTomorrow: Long,
    val endOfTomorrow: Long,
  )

  val EMPTY_DAY_BOUNDS = DayBounds(0L, 0L, 0L, 0L, 0L)

  private class LocalizedFormatThreadLocal(private val pattern: String) :
    ThreadLocal<Pair<Locale, SimpleDateFormat>>() {
    fun format(millis: Long): String {
      val currentLocale = Locale.getDefault()
      val cached = get()
      val formatter =
        if (cached != null && cached.first == currentLocale) {
          cached.second
        } else {
          SimpleDateFormat(pattern, currentLocale).also { set(currentLocale to it) }
        }
      return formatter.format(Date(millis))
    }
  }

  private val dateFormatter = LocalizedFormatThreadLocal("EEE, MMM d")
  private val time24Formatter = LocalizedFormatThreadLocal("HH:mm")
  private val time12Formatter = LocalizedFormatThreadLocal("h:mm a")

  fun dayBounds(nowMillis: Long = System.currentTimeMillis()): DayBounds {
    val cal =
      Calendar.getInstance().apply {
        timeInMillis = nowMillis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
    val startToday = cal.timeInMillis
    cal.set(Calendar.HOUR_OF_DAY, 23)
    cal.set(Calendar.MINUTE, 59)
    cal.set(Calendar.SECOND, 59)
    cal.set(Calendar.MILLISECOND, 999)
    val endToday = cal.timeInMillis
    val startTomorrow = endToday + 1L
    cal.timeInMillis = startTomorrow
    cal.set(Calendar.HOUR_OF_DAY, 23)
    cal.set(Calendar.MINUTE, 59)
    cal.set(Calendar.SECOND, 59)
    cal.set(Calendar.MILLISECOND, 999)
    val endTomorrow = cal.timeInMillis
    return DayBounds(
      nowMillis = nowMillis,
      startOfToday = startToday,
      endOfToday = endToday,
      startOfTomorrow = startTomorrow,
      endOfTomorrow = endTomorrow,
    )
  }

  fun startOfTodayMillis(nowMillis: Long = System.currentTimeMillis()): Long {
    return Calendar.getInstance()
      .apply {
        timeInMillis = nowMillis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
      .timeInMillis
  }

  fun endOfTodayMillis(nowMillis: Long = System.currentTimeMillis()): Long {
    return Calendar.getInstance()
      .apply {
        timeInMillis = nowMillis
        set(Calendar.HOUR_OF_DAY, 23)
        set(Calendar.MINUTE, 59)
        set(Calendar.SECOND, 59)
        set(Calendar.MILLISECOND, 999)
      }
      .timeInMillis
  }

  fun isToday(millis: Long?, bounds: DayBounds): Boolean =
    millis != null && millis in bounds.startOfToday..bounds.endOfToday

  fun isToday(millis: Long?, nowMillis: Long = System.currentTimeMillis()): Boolean {
    if (millis == null) return false
    return millis in startOfTodayMillis(nowMillis)..endOfTodayMillis(nowMillis)
  }

  fun isTomorrow(millis: Long?, bounds: DayBounds): Boolean =
    millis != null && millis in bounds.startOfTomorrow..bounds.endOfTomorrow

  fun isTomorrow(millis: Long?, nowMillis: Long = System.currentTimeMillis()): Boolean {
    if (millis == null) return false
    return isTomorrow(millis, dayBounds(nowMillis))
  }

  fun isUpcoming(millis: Long?, bounds: DayBounds): Boolean =
    millis != null && millis > bounds.endOfToday

  fun isUpcoming(millis: Long?, nowMillis: Long = System.currentTimeMillis()): Boolean {
    if (millis == null) return false
    return millis > endOfTodayMillis(nowMillis)
  }

  fun isOverdue(
    millis: Long?,
    hasTime: Boolean,
    isCompleted: Boolean,
    bounds: DayBounds,
  ): Boolean {
    if (millis == null || isCompleted) return false
    return if (hasTime) {
      millis < bounds.nowMillis
    } else {
      millis < bounds.startOfToday
    }
  }

  fun isOverdue(
    millis: Long?,
    hasTime: Boolean,
    isCompleted: Boolean,
    nowMillis: Long = System.currentTimeMillis(),
  ): Boolean {
    if (millis == null || isCompleted) return false
    return if (hasTime) {
      millis < nowMillis
    } else {
      millis < startOfTodayMillis(nowMillis)
    }
  }

  fun defaultTodayMillis(nowMillis: Long = System.currentTimeMillis()): Long {
    return Calendar.getInstance()
      .apply {
        timeInMillis = nowMillis
        set(Calendar.HOUR_OF_DAY, 18)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
      .timeInMillis
  }

  fun defaultTomorrowMillis(nowMillis: Long = System.currentTimeMillis()): Long {
    return Calendar.getInstance()
      .apply {
        timeInMillis = nowMillis
        add(Calendar.DAY_OF_YEAR, 1)
        set(Calendar.HOUR_OF_DAY, 9)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
      .timeInMillis
  }

  fun defaultWeekendMillis(nowMillis: Long = System.currentTimeMillis()): Long {
    return Calendar.getInstance()
      .apply {
        timeInMillis = nowMillis
        val currentDay = get(Calendar.DAY_OF_WEEK)
        val daysUntilSaturday =
          when (currentDay) {
            Calendar.SATURDAY -> 7
            Calendar.SUNDAY -> 6
            else -> Calendar.SATURDAY - currentDay
          }
        add(Calendar.DAY_OF_YEAR, daysUntilSaturday)
        set(Calendar.HOUR_OF_DAY, 10)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
      .timeInMillis
  }

  /** Converts a Material3 DatePicker UTC midnight millis into local date preserving existing time. */
  fun mergeUtcDateWithLocalTime(
    utcDateMillis: Long,
    existingLocalMillis: Long?,
    hasTime: Boolean,
  ): Long {
    val utcCal =
      Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utcDateMillis }
    val localCal = Calendar.getInstance()
    if (existingLocalMillis != null && hasTime) {
      localCal.timeInMillis = existingLocalMillis
    } else {
      localCal.set(Calendar.HOUR_OF_DAY, 9)
      localCal.set(Calendar.MINUTE, 0)
    }
    localCal.set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
    localCal.set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
    localCal.set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
    localCal.set(Calendar.SECOND, 0)
    localCal.set(Calendar.MILLISECOND, 0)
    return localCal.timeInMillis
  }

  fun localMillisToUtcDateMillis(localMillis: Long): Long {
    val localCal = Calendar.getInstance().apply { timeInMillis = localMillis }
    val utcCal =
      Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(
          localCal.get(Calendar.YEAR),
          localCal.get(Calendar.MONTH),
          localCal.get(Calendar.DAY_OF_MONTH),
          0,
          0,
          0,
        )
      }
    return utcCal.timeInMillis
  }

  fun mergeLocalTime(baseDateMillis: Long?, hour: Int, minute: Int): Long {
    val cal = Calendar.getInstance()
    if (baseDateMillis != null) {
      cal.timeInMillis = baseDateMillis
    }
    cal.set(Calendar.HOUR_OF_DAY, hour)
    cal.set(Calendar.MINUTE, minute)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
  }

  fun formatDueLabel(
    millis: Long,
    hasTime: Boolean,
    todayLabel: String,
    tomorrowLabel: String,
    use24Hour: Boolean = false,
    nowMillis: Long = System.currentTimeMillis(),
    bounds: DayBounds = dayBounds(nowMillis),
  ): String {
    val datePart =
      when {
        isToday(millis, bounds) -> todayLabel
        isTomorrow(millis, bounds) -> tomorrowLabel
        else -> dateFormatter.format(millis)
      }
    return if (hasTime) {
      val timePart = formatTimeOnly(millis, use24Hour = use24Hour)
      "$datePart • $timePart"
    } else {
      datePart
    }
  }

  fun formatTimeOnly(millis: Long, use24Hour: Boolean = false): String {
    return if (use24Hour) time24Formatter.format(millis) else time12Formatter.format(millis)
  }
}
