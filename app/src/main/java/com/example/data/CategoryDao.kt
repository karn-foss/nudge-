package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
  @Query("SELECT * FROM categories ORDER BY sortOrder ASC, createdAtMillis ASC")
  fun observeAllCategories(): Flow<List<CategoryEntity>>

  @Query("SELECT * FROM categories ORDER BY sortOrder ASC, createdAtMillis ASC")
  suspend fun getAllSnapshot(): List<CategoryEntity>

  @Query("SELECT * FROM categories WHERE id = :id")
  suspend fun getById(id: String): CategoryEntity?

  @Query("SELECT COUNT(*) FROM categories")
  suspend fun getCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(category: CategoryEntity)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertIgnore(categories: List<CategoryEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(categories: List<CategoryEntity>)

  @Query("DELETE FROM categories WHERE id = :id")
  suspend fun deleteById(id: String)
}
