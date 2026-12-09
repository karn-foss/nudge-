package com.example.data

import java.util.UUID
import kotlinx.coroutines.flow.Flow

class CategoryRepository(
  private val categoryDao: CategoryDao,
  private val reminderDao: ReminderDao,
) {
  val allCategories: Flow<List<CategoryEntity>> = categoryDao.observeAllCategories()

  suspend fun ensureSeeded() {
    if (categoryDao.getCount() == 0) {
      categoryDao.insertIgnore(CategoryDefaults.builtInSeeds())
    }
  }

  suspend fun getAllSnapshot(): List<CategoryEntity> = categoryDao.getAllSnapshot()

  suspend fun createCategory(
    name: String,
    iconKey: String,
    colorKey: String,
  ): CategoryEntity {
    val cleanName = name.trim()
    val existing = categoryDao.getAllSnapshot()
    val nextOrder = (existing.maxOfOrNull { it.sortOrder } ?: 3) + 1
    val slug =
      cleanName
        .lowercase()
        .replace(Regex("[^a-z0-9]+"), "_")
        .trim('_')
        .take(18)
        .ifEmpty { "custom" }
    val id = "cat_${slug}_${UUID.randomUUID().toString().take(6)}"
    val entity =
      CategoryEntity(
        id = id,
        name = cleanName,
        iconKey = CategoryIconOption.fromKey(iconKey).key,
        colorKey = CategoryColorOption.fromKey(colorKey).key,
        isBuiltIn = false,
        sortOrder = nextOrder,
        createdAtMillis = System.currentTimeMillis(),
      )
    categoryDao.insert(entity)
    return entity
  }

  suspend fun updateCategory(
    id: String,
    name: String,
    iconKey: String,
    colorKey: String,
  ) {
    val cleanName = name.trim()
    if (cleanName.isEmpty()) return
    val existing = categoryDao.getById(id) ?: CategoryDefaults.fallbackForId(id)
    categoryDao.insert(
      existing.copy(
        name = cleanName,
        iconKey = CategoryIconOption.fromKey(iconKey).key,
        colorKey = CategoryColorOption.fromKey(colorKey).key,
      )
    )
  }

  suspend fun deleteCustomCategory(category: CategoryEntity) {
    if (category.isBuiltIn) return
    reminderDao.reassignCategoryToPersonal(category.id)
    categoryDao.deleteById(category.id)
  }

  suspend fun importCategories(categories: List<CategoryEntity>) {
    if (categories.isEmpty()) return
    categoryDao.insertAll(categories)
  }
}
