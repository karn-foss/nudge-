package com.example.data

import androidx.room.TypeConverter

class ReminderConverters {
  @TypeConverter
  fun fromCategory(value: ReminderCategory): String = value.name

  @TypeConverter
  fun toCategory(value: String): ReminderCategory =
    ReminderCategory.entries.firstOrNull { it.name == value } ?: ReminderCategory.PERSONAL

  @TypeConverter
  fun fromPriority(value: ReminderPriority): String = value.name

  @TypeConverter
  fun toPriority(value: String): ReminderPriority =
    ReminderPriority.entries.firstOrNull { it.name == value } ?: ReminderPriority.MEDIUM

  @TypeConverter
  fun fromRepeatInterval(value: RepeatInterval): String = value.name

  @TypeConverter
  fun toRepeatInterval(value: String): RepeatInterval =
    RepeatInterval.entries.firstOrNull { it.name == value } ?: RepeatInterval.NONE
}
