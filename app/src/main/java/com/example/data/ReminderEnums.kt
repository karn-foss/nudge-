package com.example.data

import java.util.Calendar

enum class ReminderCategory(val label: String) {
  PERSONAL("Personal"),
  WORK("Work"),
  HEALTH("Health"),
  ERRANDS("Errands"),
}

enum class ReminderPriority(val label: String, val sortRank: Int) {
  LOW("Low", 1),
  MEDIUM("Medium", 2),
  HIGH("Urgent", 3),
}

enum class RepeatInterval(val label: String) {
  NONE("Once"),
  DAILY("Daily"),
  WEEKLY("Weekly"),
  MONTHLY("Monthly"),
  YEARLY("Yearly"),
}

enum class Weekday(val calendarDay: Int, val shortLabel: String, val fullLabel: String) {
  MONDAY(Calendar.MONDAY, "M", "Mon"),
  TUESDAY(Calendar.TUESDAY, "T", "Tue"),
  WEDNESDAY(Calendar.WEDNESDAY, "W", "Wed"),
  THURSDAY(Calendar.THURSDAY, "T", "Thu"),
  FRIDAY(Calendar.FRIDAY, "F", "Fri"),
  SATURDAY(Calendar.SATURDAY, "S", "Sat"),
  SUNDAY(Calendar.SUNDAY, "S", "Sun");

  val bit: Int
    get() = 1 shl (calendarDay - 1)

  companion object {
    const val ALL_DAYS_MASK = 0b1111111
    val WEEKDAYS_MASK =
      MONDAY.bit or TUESDAY.bit or WEDNESDAY.bit or THURSDAY.bit or FRIDAY.bit
    val WEEKENDS_MASK = SATURDAY.bit or SUNDAY.bit

    fun isSelected(mask: Int, weekday: Weekday): Boolean = (mask and weekday.bit) != 0

    fun toggle(mask: Int, weekday: Weekday): Int {
      val updated = mask xor weekday.bit
      return if (updated == 0) mask else updated
    }

    fun selectedDays(mask: Int): List<Weekday> {
      val effective = if (mask and ALL_DAYS_MASK == 0) ALL_DAYS_MASK else mask
      return entries.filter { isSelected(effective, it) }
    }
  }
}

data class RepeatConfig(
  val interval: RepeatInterval = RepeatInterval.NONE,
  val daysMask: Int = Weekday.ALL_DAYS_MASK,
  val intervalWeeks: Int = 1,
  val untilWeeks: Int? = null,
  val intervalMonths: Int = 1,
  val untilMonths: Int? = null,
  val monthlyLastDay: Boolean = false,
  val untilYears: Int? = null,
)

enum class ReminderFilter(val label: String) {
  ALL("All"),
  TODAY("Today"),
  OVERDUE("Overdue"),
  UPCOMING("Upcoming"),
  NO_DUE_DATE("No Date"),
  COMPLETED("Done"),
}
