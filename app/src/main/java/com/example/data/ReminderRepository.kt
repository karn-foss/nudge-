package com.example.data

import java.util.Calendar
import kotlinx.coroutines.flow.Flow

class ReminderRepository(private val reminderDao: ReminderDao) {
  val allReminders: Flow<List<ReminderEntity>> = reminderDao.observeAllReminders()

  suspend fun getById(id: Long): ReminderEntity? = reminderDao.getById(id)

  suspend fun saveReminder(reminder: ReminderEntity): Long {
    return if (reminder.id == 0L) {
      reminderDao.insert(reminder)
    } else {
      reminderDao.update(reminder)
      reminder.id
    }
  }

  suspend fun restoreReminder(reminder: ReminderEntity): Long {
    return reminderDao.insert(reminder)
  }

  /**
   * Toggles completion state. When completing a recurring reminder that has a due date, returns the
   * newly scheduled next occurrence entity (after inserting it) so notifications can be scheduled.
   */
  suspend fun toggleCompleted(reminder: ReminderEntity): ReminderEntity? {
    val now = System.currentTimeMillis()
    val markingComplete = !reminder.isCompleted
    val updated =
      reminder.copy(
        isCompleted = markingComplete,
        completedAtMillis = if (markingComplete) now else null,
      )

    val nextCandidate =
      if (markingComplete && reminder.repeatInterval != RepeatInterval.NONE && reminder.dueAtMillis != null) {
        computeNextDueMillis(reminder)?.let { nextDue ->
          reminder.copy(
            id = 0L,
            dueAtMillis = nextDue,
            isCompleted = false,
            completedAtMillis = null,
            createdAtMillis = now,
          )
        }
      } else {
        null
      }

    val insertedId = reminderDao.completeAndInsertNext(updated, nextCandidate)
    return if (nextCandidate != null && insertedId != null) {
      nextCandidate.copy(id = insertedId)
    } else {
      null
    }
  }

  suspend fun togglePinned(reminder: ReminderEntity) {
    reminderDao.update(reminder.copy(isPinned = !reminder.isPinned))
  }

  suspend fun deleteReminder(reminder: ReminderEntity) {
    reminderDao.delete(reminder)
  }

  suspend fun clearCompleted() {
    reminderDao.clearCompleted()
  }

  suspend fun getAllSnapshot(): List<ReminderEntity> = reminderDao.getAllSnapshot()

  suspend fun importReminders(candidates: List<ReminderEntity>): List<ReminderEntity> {
    if (candidates.isEmpty()) return emptyList()
    val existingKeys =
      reminderDao
        .getAllSnapshot()
        .map { DedupeKey(it.title, it.dueAtMillis, it.hasTime, it.createdAtMillis) }
        .toHashSet()
    val toInsert =
      candidates
        .filter { item ->
          existingKeys.add(DedupeKey(item.title, item.dueAtMillis, item.hasTime, item.createdAtMillis))
        }
        .map { it.copy(id = 0L) }
    if (toInsert.isEmpty()) return emptyList()
    val insertedIds = reminderDao.insertAll(toInsert)
    return toInsert.zip(insertedIds) { item, id -> item.copy(id = id) }
  }

  private data class DedupeKey(
    val title: String,
    val dueAtMillis: Long?,
    val hasTime: Boolean,
    val createdAtMillis: Long,
  )

  companion object {
    fun computeRepeatEndMillis(
      repeatConfig: RepeatConfig,
      startDueMillis: Long?,
      nowMillis: Long = System.currentTimeMillis(),
    ): Long? {
      return when (repeatConfig.interval) {
        RepeatInterval.WEEKLY -> {
          val weeks = repeatConfig.untilWeeks?.takeIf { it > 0 } ?: return null
          val anchor = startDueMillis ?: nowMillis
          Calendar.getInstance()
            .apply {
              timeInMillis = anchor
              add(Calendar.WEEK_OF_YEAR, weeks)
              set(Calendar.HOUR_OF_DAY, 23)
              set(Calendar.MINUTE, 59)
              set(Calendar.SECOND, 59)
              set(Calendar.MILLISECOND, 999)
            }
            .timeInMillis
        }
        RepeatInterval.MONTHLY -> {
          val months = repeatConfig.untilMonths?.takeIf { it > 0 } ?: return null
          val anchor = startDueMillis ?: nowMillis
          Calendar.getInstance()
            .apply {
              timeInMillis = anchor
              add(Calendar.MONTH, months)
              set(Calendar.HOUR_OF_DAY, 23)
              set(Calendar.MINUTE, 59)
              set(Calendar.SECOND, 59)
              set(Calendar.MILLISECOND, 999)
            }
            .timeInMillis
        }
        RepeatInterval.YEARLY -> {
          val years = repeatConfig.untilYears?.takeIf { it > 0 } ?: return null
          Calendar.getInstance()
            .apply {
              timeInMillis = nowMillis
              add(Calendar.YEAR, years)
              set(Calendar.HOUR_OF_DAY, 23)
              set(Calendar.MINUTE, 59)
              set(Calendar.SECOND, 59)
              set(Calendar.MILLISECOND, 999)
            }
            .timeInMillis
        }
        else -> null
      }
    }

    fun computeNextDueMillis(reminder: ReminderEntity): Long? {
      val currentDueMillis = reminder.dueAtMillis ?: return null
      val nextDue = computeNextDueMillis(currentDueMillis, reminder)
      val endLimit = reminder.repeatEndMillis
      return if (endLimit != null && nextDue > endLimit) {
        null
      } else {
        nextDue
      }
    }

    fun computeNextDueMillis(currentDueMillis: Long, reminder: ReminderEntity): Long {
      val calendar = Calendar.getInstance().apply { timeInMillis = currentDueMillis }
      when (reminder.repeatInterval) {
        RepeatInterval.NONE -> Unit
        RepeatInterval.DAILY -> {
          val mask =
            if ((reminder.repeatDaysMask and Weekday.ALL_DAYS_MASK) == 0) {
              Weekday.ALL_DAYS_MASK
            } else {
              reminder.repeatDaysMask
            }
          for (step in 1..7) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
            val dayBit = 1 shl (calendar.get(Calendar.DAY_OF_WEEK) - 1)
            if ((mask and dayBit) != 0) {
              break
            }
          }
        }
        RepeatInterval.WEEKLY -> {
          val intervalWeeks = reminder.repeatIntervalWeeks.coerceAtLeast(1)
          calendar.add(Calendar.WEEK_OF_YEAR, intervalWeeks)
        }
        RepeatInterval.MONTHLY -> {
          val intervalMonths = reminder.repeatIntervalMonths.coerceAtLeast(1)
          if (reminder.repeatMonthlyLastDay) {
            calendar.set(Calendar.DAY_OF_MONTH, 1)
            calendar.add(Calendar.MONTH, intervalMonths)
            calendar.set(
              Calendar.DAY_OF_MONTH,
              calendar.getActualMaximum(Calendar.DAY_OF_MONTH),
            )
          } else {
            calendar.add(Calendar.MONTH, intervalMonths)
          }
        }
        RepeatInterval.YEARLY -> calendar.add(Calendar.YEAR, 1)
      }
      return calendar.timeInMillis
    }

    fun computeNextDueMillis(currentDueMillis: Long, repeatInterval: RepeatInterval): Long =
      computeNextDueMillis(
        currentDueMillis,
        ReminderEntity(title = "", repeatInterval = repeatInterval),
      )
  }
}
