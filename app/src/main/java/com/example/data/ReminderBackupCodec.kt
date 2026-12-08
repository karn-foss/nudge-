package com.example.data

import org.json.JSONArray
import org.json.JSONObject

data class BackupPayload(
  val reminders: List<ReminderEntity>,
  val categories: List<CategoryEntity> = emptyList(),
)

object ReminderBackupCodec {
  private const val SCHEMA_VERSION = 2

  fun encodeToJson(
    reminders: List<ReminderEntity>,
    categories: List<CategoryEntity> = emptyList(),
    nowMillis: Long = System.currentTimeMillis(),
  ): String {
    val array = JSONArray()
    reminders.forEach { r ->
      val obj =
        JSONObject().apply {
          put("title", r.title)
          put("notes", r.notes)
          put("dueAtMillis", r.dueAtMillis ?: JSONObject.NULL)
          put("hasTime", r.hasTime)
          put("priority", r.priority.name)
          put("category", r.category.name)
          put("categoryId", r.effectiveCategoryId)
          put("repeatInterval", r.repeatInterval.name)
          put("repeatDaysMask", r.repeatDaysMask)
          put("repeatIntervalWeeks", r.repeatIntervalWeeks)
          put("repeatUntilWeeks", r.repeatUntilWeeks ?: JSONObject.NULL)
          put("repeatIntervalMonths", r.repeatIntervalMonths)
          put("repeatUntilMonths", r.repeatUntilMonths ?: JSONObject.NULL)
          put("repeatMonthlyLastDay", r.repeatMonthlyLastDay)
          put("repeatUntilYears", r.repeatUntilYears ?: JSONObject.NULL)
          put("repeatEndMillis", r.repeatEndMillis ?: JSONObject.NULL)
          put("isCompleted", r.isCompleted)
          put("completedAtMillis", r.completedAtMillis ?: JSONObject.NULL)
          put("isPinned", r.isPinned)
          put("createdAtMillis", r.createdAtMillis)
        }
      array.put(obj)
    }

    val catArray = JSONArray()
    categories.forEach { c ->
      catArray.put(
        JSONObject().apply {
          put("id", c.id)
          put("name", c.name)
          put("iconKey", c.iconKey)
          put("colorKey", c.colorKey)
          put("isBuiltIn", c.isBuiltIn)
          put("sortOrder", c.sortOrder)
          put("createdAtMillis", c.createdAtMillis)
        }
      )
    }

    return JSONObject()
      .apply {
        put("app", "Nudge")
        put("schemaVersion", SCHEMA_VERSION)
        put("exportedAtMillis", nowMillis)
        put("categories", catArray)
        put("reminders", array)
      }
      .toString(2)
  }

  fun decodeFromJson(jsonText: String): List<ReminderEntity> =
    decodePayloadFromJson(jsonText).reminders

  fun decodePayloadFromJson(jsonText: String): BackupPayload {
    val trimmed = jsonText.trim()
    if (trimmed.isEmpty()) return BackupPayload(emptyList())

    val rootObj = if (trimmed.startsWith("[")) null else JSONObject(trimmed)
    val array =
      if (rootObj == null) {
        JSONArray(trimmed)
      } else {
        rootObj.getJSONArray("reminders")
      }

    val reminders = ArrayList<ReminderEntity>(array.length())
    for (i in 0 until array.length()) {
      val obj = array.optJSONObject(i) ?: continue
      val title = obj.optString("title", "").trim()
      if (title.isEmpty()) continue
      val legacyCategory =
        ReminderCategory.entries.firstOrNull {
          it.name == obj.optString("category", ReminderCategory.PERSONAL.name)
        } ?: ReminderCategory.PERSONAL
      val categoryId =
        obj.optString("categoryId", "").ifBlank { legacyCategory.name }
      reminders.add(
        ReminderEntity(
          id = 0L,
          title = title,
          notes = obj.optString("notes", ""),
          dueAtMillis = obj.optNullableLong("dueAtMillis"),
          hasTime = obj.optBoolean("hasTime", false),
          priority =
            ReminderPriority.entries.firstOrNull {
              it.name == obj.optString("priority", ReminderPriority.MEDIUM.name)
            } ?: ReminderPriority.MEDIUM,
          category = legacyCategory,
          categoryId = categoryId,
          repeatInterval =
            RepeatInterval.entries.firstOrNull {
              it.name == obj.optString("repeatInterval", RepeatInterval.NONE.name)
            } ?: RepeatInterval.NONE,
          repeatDaysMask = obj.optInt("repeatDaysMask", Weekday.ALL_DAYS_MASK),
          repeatIntervalWeeks = obj.optInt("repeatIntervalWeeks", 1).coerceAtLeast(1),
          repeatUntilWeeks = obj.optNullableInt("repeatUntilWeeks"),
          repeatIntervalMonths = obj.optInt("repeatIntervalMonths", 1).coerceAtLeast(1),
          repeatUntilMonths = obj.optNullableInt("repeatUntilMonths"),
          repeatMonthlyLastDay = obj.optBoolean("repeatMonthlyLastDay", false),
          repeatUntilYears = obj.optNullableInt("repeatUntilYears"),
          repeatEndMillis = obj.optNullableLong("repeatEndMillis"),
          isCompleted = obj.optBoolean("isCompleted", false),
          completedAtMillis = obj.optNullableLong("completedAtMillis"),
          isPinned = obj.optBoolean("isPinned", false),
          createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis()),
        )
      )
    }

    val catArray = rootObj?.optJSONArray("categories")
    val categories =
      if (catArray != null) {
        buildList(catArray.length()) {
          for (i in 0 until catArray.length()) {
            val obj = catArray.optJSONObject(i) ?: continue
            val id = obj.optString("id", "").trim()
            val name = obj.optString("name", "").trim()
            if (id.isEmpty() || name.isEmpty()) continue
            add(
              CategoryEntity(
                id = id,
                name = name,
                iconKey = CategoryIconOption.fromKey(obj.optString("iconKey", "")).key,
                colorKey = CategoryColorOption.fromKey(obj.optString("colorKey", "")).key,
                isBuiltIn = obj.optBoolean("isBuiltIn", false),
                sortOrder = obj.optInt("sortOrder", 100),
                createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis()),
              )
            )
          }
        }
      } else {
        emptyList()
      }

    return BackupPayload(reminders = reminders, categories = categories)
  }

  private fun JSONObject.optNullableLong(key: String): Long? =
    if (!has(key) || isNull(key)) null else optLong(key)

  private fun JSONObject.optNullableInt(key: String): Int? =
    if (!has(key) || isNull(key)) null else optInt(key)
}
