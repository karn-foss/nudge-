package com.example.data

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Immutable
@Entity(
  tableName = "reminders",
  indices = [
    Index(value = ["isCompleted"]),
    Index(value = ["dueAtMillis"]),
    Index(value = ["category"]),
    Index(value = ["categoryId"]),
    Index(value = ["priority"]),
  ],
)
data class ReminderEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val title: String,
  val notes: String = "",
  val dueAtMillis: Long? = null,
  val hasTime: Boolean = false,
  val priority: ReminderPriority = ReminderPriority.MEDIUM,
  val category: ReminderCategory = ReminderCategory.PERSONAL,
  val categoryId: String = category.name,
  val repeatInterval: RepeatInterval = RepeatInterval.NONE,
  val repeatDaysMask: Int = Weekday.ALL_DAYS_MASK,
  val repeatIntervalWeeks: Int = 1,
  val repeatUntilWeeks: Int? = null,
  val repeatIntervalMonths: Int = 1,
  val repeatUntilMonths: Int? = null,
  val repeatMonthlyLastDay: Boolean = false,
  val repeatUntilYears: Int? = null,
  val repeatEndMillis: Long? = null,
  val isCompleted: Boolean = false,
  val completedAtMillis: Long? = null,
  val isPinned: Boolean = false,
  val createdAtMillis: Long = System.currentTimeMillis(),
) {
  val effectiveCategoryId: String
    get() = categoryId.ifBlank { category.name }

  fun toRepeatConfig(): RepeatConfig =
    RepeatConfig(
      interval = repeatInterval,
      daysMask = repeatDaysMask,
      intervalWeeks = repeatIntervalWeeks,
      untilWeeks = repeatUntilWeeks,
      intervalMonths = repeatIntervalMonths,
      untilMonths = repeatUntilMonths,
      monthlyLastDay = repeatMonthlyLastDay,
      untilYears = repeatUntilYears,
    )
}
