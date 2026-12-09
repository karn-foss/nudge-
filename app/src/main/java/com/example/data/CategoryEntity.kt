package com.example.data

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.PrimaryKey

@Immutable
@Entity(tableName = "categories")
data class CategoryEntity(
  @PrimaryKey val id: String,
  val name: String,
  val iconKey: String = CategoryIconOption.STAR.key,
  val colorKey: String = CategoryColorOption.INDIGO.key,
  val isBuiltIn: Boolean = false,
  val sortOrder: Int = 100,
  val createdAtMillis: Long = System.currentTimeMillis(),
)
