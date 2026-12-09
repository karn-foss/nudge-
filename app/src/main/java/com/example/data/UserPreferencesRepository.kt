package com.example.data

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemeMode {
  SYSTEM,
  LIGHT,
  DARK;

  companion object {
    fun fromStorage(value: String?): ThemeMode =
      entries.firstOrNull { it.name == value } ?: SYSTEM
  }
}

enum class ThemeStyle(val label: String, val tagline: String) {
  LIQUID_GLASS("Liquid Glass", "Frosted glass & glowing refractions"),
  RETRO("Retro", "Chunky ink borders & warm arcade paper"),
  CYBER_SYNTH("Cyber Synth", "Electric neon accents & midnight depth"),
  BOTANICAL("Botanical", "Warm terracotta, sage & organic linen");

  companion object {
    fun fromStorage(value: String?): ThemeStyle =
      entries.firstOrNull { it.name == value } ?: BOTANICAL
  }
}

@Immutable
data class DrawerFilterPrefs(
  val filter: ReminderFilter = ReminderFilter.ALL,
  val categoryId: String? = null,
  val priority: ReminderPriority? = null,
) {
  constructor(
    filter: ReminderFilter = ReminderFilter.ALL,
    category: ReminderCategory?,
    priority: ReminderPriority? = null,
  ) : this(filter = filter, categoryId = category?.name, priority = priority)

  val category: ReminderCategory?
    get() = categoryId?.let { id -> ReminderCategory.entries.firstOrNull { it.name == id } }
}

@Immutable
data class UserPrefsSnapshot(
  val dynamicColorEnabled: Boolean = false,
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val themeStyle: ThemeStyle = ThemeStyle.BOTANICAL,
  val use24HourFormat: Boolean = false,
  val drawerFilters: DrawerFilterPrefs = DrawerFilterPrefs(),
)

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "nudge_prefs")

class UserPreferencesRepository(private val context: Context) {

  private object Keys {
    val DYNAMIC_COLOR_ENABLED = booleanPreferencesKey("dynamic_color_enabled")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val THEME_STYLE = stringPreferencesKey("theme_style")
    val USE_24_HOUR_FORMAT = booleanPreferencesKey("use_24_hour_format")
    val SELECTED_FILTER = stringPreferencesKey("selected_filter")
    val SELECTED_CATEGORY = stringPreferencesKey("selected_category")
    val SELECTED_PRIORITY = stringPreferencesKey("selected_priority")
  }

  val prefsSnapshot: Flow<UserPrefsSnapshot> =
    context.dataStore.data.map { preferences ->
      val filter =
        ReminderFilter.entries.firstOrNull { it.name == preferences[Keys.SELECTED_FILTER] }
          ?: ReminderFilter.ALL
      val categoryId = preferences[Keys.SELECTED_CATEGORY]?.takeIf { it.isNotBlank() }
      val priority =
        preferences[Keys.SELECTED_PRIORITY]?.let { stored ->
          ReminderPriority.entries.firstOrNull { it.name == stored }
        }
      UserPrefsSnapshot(
        dynamicColorEnabled = preferences[Keys.DYNAMIC_COLOR_ENABLED] ?: false,
        themeMode = ThemeMode.fromStorage(preferences[Keys.THEME_MODE]),
        themeStyle = ThemeStyle.fromStorage(preferences[Keys.THEME_STYLE]),
        use24HourFormat = preferences[Keys.USE_24_HOUR_FORMAT] ?: false,
        drawerFilters =
          DrawerFilterPrefs(filter = filter, categoryId = categoryId, priority = priority),
      )
    }

  val dynamicColorEnabled: Flow<Boolean> =
    prefsSnapshot.map { it.dynamicColorEnabled }

  val themeMode: Flow<ThemeMode> =
    prefsSnapshot.map { it.themeMode }

  val themeStyle: Flow<ThemeStyle> =
    prefsSnapshot.map { it.themeStyle }

  val use24HourFormat: Flow<Boolean> =
    prefsSnapshot.map { it.use24HourFormat }

  val drawerFilters: Flow<DrawerFilterPrefs> =
    prefsSnapshot.map { it.drawerFilters }

  suspend fun setDynamicColorEnabled(enabled: Boolean) {
    context.dataStore.edit { preferences ->
      preferences[Keys.DYNAMIC_COLOR_ENABLED] = enabled
    }
  }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.dataStore.edit { preferences ->
      preferences[Keys.THEME_MODE] = mode.name
    }
  }

  suspend fun setThemeStyle(style: ThemeStyle) {
    context.dataStore.edit { preferences ->
      preferences[Keys.THEME_STYLE] = style.name
    }
  }

  suspend fun setUse24HourFormat(use24Hour: Boolean) {
    context.dataStore.edit { preferences ->
      preferences[Keys.USE_24_HOUR_FORMAT] = use24Hour
    }
  }

  suspend fun setDrawerFilters(filters: DrawerFilterPrefs) {
    context.dataStore.edit { preferences ->
      preferences[Keys.SELECTED_FILTER] = filters.filter.name
      if (!filters.categoryId.isNullOrBlank()) {
        preferences[Keys.SELECTED_CATEGORY] = filters.categoryId
      } else {
        preferences.remove(Keys.SELECTED_CATEGORY)
      }
      if (filters.priority != null) {
        preferences[Keys.SELECTED_PRIORITY] = filters.priority.name
      } else {
        preferences.remove(Keys.SELECTED_PRIORITY)
      }
    }
  }
}
