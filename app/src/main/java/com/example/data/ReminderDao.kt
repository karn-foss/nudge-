package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {
  @Query(
    """
    SELECT * FROM reminders
    ORDER BY isCompleted ASC,
             isPinned DESC,
             CASE WHEN dueAtMillis IS NULL THEN 1 ELSE 0 END ASC,
             dueAtMillis ASC,
             createdAtMillis DESC
    """
  )
  fun observeAllReminders(): Flow<List<ReminderEntity>>

  @Query("SELECT * FROM reminders ORDER BY createdAtMillis ASC")
  suspend fun getAllSnapshot(): List<ReminderEntity>

  @Query("SELECT * FROM reminders WHERE id = :id")
  suspend fun getById(id: Long): ReminderEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(reminder: ReminderEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(reminders: List<ReminderEntity>): List<Long>

  @Update
  suspend fun update(reminder: ReminderEntity)

  @Delete
  suspend fun delete(reminder: ReminderEntity)

  @Query("DELETE FROM reminders WHERE isCompleted = 1")
  suspend fun clearCompleted()

  @Query(
    "UPDATE reminders SET category = 'PERSONAL', categoryId = 'PERSONAL' WHERE categoryId = :deletedCategoryId"
  )
  suspend fun reassignCategoryToPersonal(deletedCategoryId: String)

  @Transaction
  suspend fun completeAndInsertNext(
    updated: ReminderEntity,
    nextOccurrence: ReminderEntity?,
  ): Long? {
    update(updated)
    return if (nextOccurrence != null) insert(nextOccurrence) else null
  }
}
