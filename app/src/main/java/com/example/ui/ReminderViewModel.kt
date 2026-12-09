package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.AppDatabase
import com.example.data.CategoryDefaults
import com.example.data.CategoryEntity
import com.example.data.CategoryRepository
import com.example.data.DrawerFilterPrefs
import com.example.data.ReminderBackupCodec
import com.example.data.ReminderCategory
import com.example.data.ReminderEntity
import com.example.data.ReminderFilter
import com.example.data.ReminderPriority
import com.example.data.ReminderRepository
import com.example.data.RepeatConfig
import com.example.data.RepeatInterval
import com.example.data.ThemeMode
import com.example.data.ThemeStyle
import com.example.data.UserPreferencesRepository
import com.example.data.UserPrefsSnapshot
import com.example.notifications.ReminderNotificationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Immutable
data class ReminderCounts(
  val allActive: Int = 0,
  val todayActive: Int = 0,
  val overdueActive: Int = 0,
  val upcomingActive: Int = 0,
  val noDueDateActive: Int = 0,
  val completed: Int = 0,
  val todayCompleted: Int = 0,
  val categoryCounts: Map<ReminderCategory, Int> = emptyMap(),
  val categoryCountsById: Map<String, Int> = emptyMap(),
  val priorityCounts: Map<ReminderPriority, Int> = emptyMap(),
) {
  val todayTotal: Int
    get() = todayActive + overdueActive + todayCompleted

  val todayProgress: Float
    get() =
      if (todayTotal == 0) {
        if (allActive == 0 && completed > 0) 1f else 0f
      } else {
        todayCompleted.toFloat() / todayTotal.toFloat()
      }
}

@Immutable
data class ReminderUiState(
  val allReminders: List<ReminderEntity> = emptyList(),
  val visibleReminders: List<ReminderEntity> = emptyList(),
  val categories: List<CategoryEntity> = CategoryDefaults.builtInSeeds(),
  val categoryById: Map<String, CategoryEntity> =
    CategoryDefaults.builtInSeeds().associateBy { it.id },
  val selectedFilter: ReminderFilter = ReminderFilter.ALL,
  val selectedCategoryId: String? = null,
  val selectedPriority: ReminderPriority? = null,
  val searchQuery: String = "",
  val isSearchActive: Boolean = false,
  val dynamicColorEnabled: Boolean = false,
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val themeStyle: ThemeStyle = ThemeStyle.BOTANICAL,
  val use24HourFormat: Boolean = false,
  val counts: ReminderCounts = ReminderCounts(),
  val dayBounds: DateTimeUtils.DayBounds = DateTimeUtils.EMPTY_DAY_BOUNDS,
  val isLoaded: Boolean = false,
) {
  val selectedCategory: ReminderCategory?
    get() = selectedCategoryId?.let { id -> ReminderCategory.entries.firstOrNull { it.name == id } }

  val activeCategoryEntity: CategoryEntity?
    get() = selectedCategoryId?.let { id -> categoryById[id] ?: CategoryDefaults.fallbackForId(id) }

  fun resolveCategory(categoryId: String): CategoryEntity =
    categoryById[categoryId] ?: CategoryDefaults.fallbackForId(categoryId)

  val hasActiveFilters: Boolean
    get() =
      selectedFilter != ReminderFilter.ALL ||
        selectedCategoryId != null ||
        selectedPriority != null
}

sealed interface ReminderEvent {
  data class ShowDeletedUndo(val reminder: ReminderEntity) : ReminderEvent

  data object ShowCompleted : ReminderEvent

  data object ShowRepeatRolledOver : ReminderEvent

  data object ShowClearedCompleted : ReminderEvent

  data object ShowScheduledInPastWarning : ReminderEvent

  data object ShowExactAlarmPermissionPrompt : ReminderEvent

  data object ShowRescheduled : ReminderEvent

  data class ShowBackupExported(val count: Int) : ReminderEvent

  data class ShowBackupRestored(val count: Int) : ReminderEvent

  data object ShowBackupError : ReminderEvent
}

@Stable
class ReminderViewModel(
  application: Application,
  private val repository: ReminderRepository,
  private val categoryRepository: CategoryRepository =
    AppDatabase.getInstance(application).let { db ->
      CategoryRepository(db.categoryDao(), db.reminderDao())
    },
  private val preferencesRepository: UserPreferencesRepository = UserPreferencesRepository(application),
) : AndroidViewModel(application) {

  init {
    viewModelScope.launch(Dispatchers.IO) {
      categoryRepository.ensureSeeded()
    }
  }

  private val optimisticFilters = MutableStateFlow<DrawerFilterPrefs?>(null)
  private val searchQuery = MutableStateFlow("")
  private val isSearchActive = MutableStateFlow(false)

  private val _events = MutableSharedFlow<ReminderEvent>(extraBufferCapacity = 6)
  val events = _events.asSharedFlow()

  private val _rescheduleTarget = MutableStateFlow<ReminderEntity?>(null)
  val rescheduleTarget: StateFlow<ReminderEntity?> = _rescheduleTarget

  private data class FilterParams(
    val filter: ReminderFilter,
    val categoryId: String?,
    val priority: ReminderPriority?,
    val query: String,
    val searchActive: Boolean,
    val dynamicColor: Boolean,
    val themeMode: ThemeMode,
    val themeStyle: ThemeStyle,
    val use24HourFormat: Boolean,
  )

  private val effectivePrefs =
    combine(preferencesRepository.prefsSnapshot, optimisticFilters) { persisted, optimistic ->
      val activeFilters = optimistic ?: persisted.drawerFilters
      UserPrefsSnapshot(
        dynamicColorEnabled = persisted.dynamicColorEnabled,
        themeMode = persisted.themeMode,
        themeStyle = persisted.themeStyle,
        use24HourFormat = persisted.use24HourFormat,
        drawerFilters = activeFilters,
      )
    }

  private val filterParams =
    combine(
      effectivePrefs,
      searchQuery,
      isSearchActive,
    ) { prefs, query, searchActive ->
      FilterParams(
        filter = prefs.drawerFilters.filter,
        categoryId = prefs.drawerFilters.categoryId,
        priority = prefs.drawerFilters.priority,
        query = query,
        searchActive = searchActive,
        dynamicColor = prefs.dynamicColorEnabled,
        themeMode = prefs.themeMode,
        themeStyle = prefs.themeStyle,
        use24HourFormat = prefs.use24HourFormat,
      )
    }

  val uiState: StateFlow<ReminderUiState> =
    combine(
        repository.allReminders,
        categoryRepository.allCategories,
        filterParams,
      ) { reminders, rawCategories, params ->
        val categories =
          if (rawCategories.isEmpty()) CategoryDefaults.builtInSeeds() else rawCategories
        val categoryMap = categories.associateBy { it.id }
        val now = System.currentTimeMillis()
        val bounds = DateTimeUtils.dayBounds(now)
        val counts = computeCounts(reminders, bounds)
        val filtered =
          filterReminders(
            reminders = reminders,
            filter = params.filter,
            categoryId = params.categoryId,
            priority = params.priority,
            query = params.query,
            bounds = bounds,
            categoryMap = categoryMap,
          )
        ReminderUiState(
          allReminders = reminders,
          visibleReminders = filtered,
          categories = categories,
          categoryById = categoryMap,
          selectedFilter = params.filter,
          selectedCategoryId = params.categoryId,
          selectedPriority = params.priority,
          searchQuery = params.query,
          isSearchActive = params.searchActive,
          dynamicColorEnabled = params.dynamicColor,
          themeMode = params.themeMode,
          themeStyle = params.themeStyle,
          use24HourFormat = params.use24HourFormat,
          counts = counts,
          dayBounds = bounds,
          isLoaded = true,
        )
      }
      .distinctUntilChanged()
      .flowOn(Dispatchers.Default)
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = ReminderUiState(),
      )

  private fun updateDrawerFilters(transform: (DrawerFilterPrefs) -> DrawerFilterPrefs) {
    val current = uiState.value
    val base =
      optimisticFilters.value
        ?: DrawerFilterPrefs(
          filter = current.selectedFilter,
          categoryId = current.selectedCategoryId,
          priority = current.selectedPriority,
        )
    val updated = transform(base)
    optimisticFilters.value = updated
    viewModelScope.launch { preferencesRepository.setDrawerFilters(updated) }
  }

  fun selectFilter(filter: ReminderFilter) {
    updateDrawerFilters { it.copy(filter = filter) }
  }

  fun selectCategory(category: ReminderCategory?) {
    selectCategoryById(category?.name)
  }

  fun selectCategoryById(categoryId: String?) {
    updateDrawerFilters { current ->
      current.copy(categoryId = if (current.categoryId == categoryId) null else categoryId)
    }
  }

  fun selectPriority(priority: ReminderPriority?) {
    updateDrawerFilters { current ->
      current.copy(priority = if (current.priority == priority) null else priority)
    }
  }

  fun clearAllFilters() {
    updateDrawerFilters { DrawerFilterPrefs() }
  }

  fun setSearchActive(active: Boolean) {
    isSearchActive.value = active
    if (!active) {
      searchQuery.value = ""
    }
  }

  fun updateSearchQuery(query: String) {
    searchQuery.value = query
  }

  fun setDynamicColorEnabled(enabled: Boolean) {
    viewModelScope.launch {
      preferencesRepository.setDynamicColorEnabled(enabled)
    }
  }

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch {
      preferencesRepository.setThemeMode(mode)
    }
  }

  fun setThemeStyle(style: ThemeStyle) {
    viewModelScope.launch {
      preferencesRepository.setThemeStyle(style)
    }
  }

  fun setUse24HourFormat(use24Hour: Boolean) {
    viewModelScope.launch {
      preferencesRepository.setUse24HourFormat(use24Hour)
    }
  }

  fun createCategory(
    name: String,
    iconKey: String,
    colorKey: String,
    onCreated: ((CategoryEntity) -> Unit)? = null,
  ) {
    val clean = name.trim()
    if (clean.isEmpty()) return
    viewModelScope.launch {
      val created =
        withContext(Dispatchers.IO) {
          categoryRepository.createCategory(clean, iconKey, colorKey)
        }
      onCreated?.invoke(created)
    }
  }

  fun updateCategory(
    id: String,
    name: String,
    iconKey: String,
    colorKey: String,
  ) {
    val clean = name.trim()
    if (clean.isEmpty()) return
    viewModelScope.launch(Dispatchers.IO) {
      categoryRepository.updateCategory(id, clean, iconKey, colorKey)
    }
  }

  fun deleteCategory(category: CategoryEntity) {
    if (category.isBuiltIn) return
    if (uiState.value.selectedCategoryId == category.id) {
      updateDrawerFilters { it.copy(categoryId = null) }
    }
    viewModelScope.launch(Dispatchers.IO) {
      categoryRepository.deleteCustomCategory(category)
    }
  }

  fun exportBackupToUri(uri: Uri) {
    viewModelScope.launch {
      val result =
        withContext(Dispatchers.IO) {
          runCatching {
            val reminders = repository.getAllSnapshot()
            val categories = categoryRepository.getAllSnapshot()
            val json = ReminderBackupCodec.encodeToJson(reminders, categories)
            val app = getApplication<Application>()
            app.contentResolver.openOutputStream(uri)?.use { stream ->
              stream.write(json.toByteArray(Charsets.UTF_8))
              stream.flush()
            } ?: error("Unable to open output stream")
            reminders.size
          }
        }
      result
        .onSuccess { count -> _events.tryEmit(ReminderEvent.ShowBackupExported(count)) }
        .onFailure { _events.tryEmit(ReminderEvent.ShowBackupError) }
    }
  }

  fun importBackupFromUri(uri: Uri) {
    viewModelScope.launch {
      val result =
        withContext(Dispatchers.IO) {
          runCatching {
            val app = getApplication<Application>()
            val json =
              app.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                it.readText()
              } ?: error("Unable to open input stream")
            val payload = ReminderBackupCodec.decodePayloadFromJson(json)
            if (payload.categories.isNotEmpty()) {
              categoryRepository.importCategories(payload.categories)
            }
            val inserted = repository.importReminders(payload.reminders)
            inserted.forEach { entity ->
              if (entity.hasTime && entity.dueAtMillis != null && !entity.isCompleted) {
                ReminderNotificationHelper.scheduleReminder(app, entity)
              }
            }
            inserted.size
          }
        }
      result
        .onSuccess { count -> _events.tryEmit(ReminderEvent.ShowBackupRestored(count)) }
        .onFailure { _events.tryEmit(ReminderEvent.ShowBackupError) }
    }
  }

  fun saveReminder(
    existing: ReminderEntity?,
    title: String,
    notes: String,
    dueAtMillis: Long?,
    hasTime: Boolean,
    priority: ReminderPriority,
    categoryId: String,
    repeatConfig: RepeatConfig,
    isPinned: Boolean,
  ) {
    val cleanTitle = title.trim()
    if (cleanTitle.isEmpty()) return

    val resolvedEnum =
      ReminderCategory.entries.firstOrNull { it.name == categoryId } ?: ReminderCategory.PERSONAL

    viewModelScope.launch(Dispatchers.IO) {
      val now = System.currentTimeMillis()
      val repeatEndMillis =
        ReminderRepository.computeRepeatEndMillis(
          repeatConfig = repeatConfig,
          startDueMillis = dueAtMillis,
          nowMillis = now,
        )
      val entity =
        (existing ?: ReminderEntity(title = cleanTitle)).copy(
          title = cleanTitle,
          notes = notes.trim(),
          dueAtMillis = dueAtMillis,
          hasTime = dueAtMillis != null && hasTime,
          priority = priority,
          category = resolvedEnum,
          categoryId = categoryId,
          repeatInterval = repeatConfig.interval,
          repeatDaysMask = repeatConfig.daysMask,
          repeatIntervalWeeks = repeatConfig.intervalWeeks.coerceAtLeast(1),
          repeatUntilWeeks =
            if (repeatConfig.interval == RepeatInterval.WEEKLY) repeatConfig.untilWeeks else null,
          repeatIntervalMonths = repeatConfig.intervalMonths.coerceAtLeast(1),
          repeatUntilMonths =
            if (repeatConfig.interval == RepeatInterval.MONTHLY) repeatConfig.untilMonths else null,
          repeatMonthlyLastDay =
            repeatConfig.interval == RepeatInterval.MONTHLY && repeatConfig.monthlyLastDay,
          repeatUntilYears =
            if (repeatConfig.interval == RepeatInterval.YEARLY) repeatConfig.untilYears else null,
          repeatEndMillis = repeatEndMillis,
          isPinned = isPinned,
        )
      val savedId = repository.saveReminder(entity)
      val savedEntity = entity.copy(id = savedId)
      if (savedEntity.hasTime && savedEntity.dueAtMillis != null && !savedEntity.isCompleted) {
        val scheduled = ReminderNotificationHelper.scheduleReminder(getApplication(), savedEntity)
        if (!scheduled) {
          _events.tryEmit(ReminderEvent.ShowScheduledInPastWarning)
        } else if (!ReminderNotificationHelper.canScheduleExactAlarms(getApplication())) {
          _events.tryEmit(ReminderEvent.ShowExactAlarmPermissionPrompt)
        }
      } else {
        ReminderNotificationHelper.cancelReminder(getApplication(), savedId)
      }
    }
  }

  fun openRescheduleById(reminderId: Long) {
    viewModelScope.launch(Dispatchers.IO) {
      _rescheduleTarget.value = repository.getById(reminderId)
    }
  }

  fun dismissReschedule() {
    _rescheduleTarget.value = null
  }

  fun rescheduleReminder(reminder: ReminderEntity, newDueAtMillis: Long) {
    viewModelScope.launch(Dispatchers.IO) {
      val updated =
        reminder.copy(
          dueAtMillis = newDueAtMillis,
          hasTime = true,
          isCompleted = false,
          completedAtMillis = null,
        )
      repository.saveReminder(updated)
      val scheduled = ReminderNotificationHelper.scheduleReminder(getApplication(), updated)
      if (!scheduled) {
        _events.tryEmit(ReminderEvent.ShowScheduledInPastWarning)
      } else if (!ReminderNotificationHelper.canScheduleExactAlarms(getApplication())) {
        _events.tryEmit(ReminderEvent.ShowExactAlarmPermissionPrompt)
      } else {
        _events.tryEmit(ReminderEvent.ShowRescheduled)
      }
      _rescheduleTarget.value = null
    }
  }

  fun sendTestNotification() {
    val app = getApplication<Application>()
    val testId =
      ReminderNotificationHelper.TEST_NOTIFICATION_ID + (System.currentTimeMillis() % 1000).toInt()
    ReminderNotificationHelper.showNotificationNow(
      context = app,
      notificationId = testId,
      reminderId = 0L,
      title = app.getString(R.string.test_notification_title),
      notes = app.getString(R.string.test_notification_body),
      category = "",
    )
  }

  fun toggleCompleted(reminder: ReminderEntity) {
    viewModelScope.launch(Dispatchers.IO) {
      val nextOccurrence = repository.toggleCompleted(reminder)
      if (!reminder.isCompleted) {
        ReminderNotificationHelper.cancelReminder(getApplication(), reminder.id)
        if (nextOccurrence != null) {
          ReminderNotificationHelper.scheduleReminder(getApplication(), nextOccurrence)
          _events.tryEmit(ReminderEvent.ShowRepeatRolledOver)
        } else {
          _events.tryEmit(ReminderEvent.ShowCompleted)
        }
      } else {
        ReminderNotificationHelper.scheduleReminder(
          getApplication(),
          reminder.copy(isCompleted = false),
        )
      }
    }
  }

  fun togglePinned(reminder: ReminderEntity) {
    viewModelScope.launch(Dispatchers.IO) { repository.togglePinned(reminder) }
  }

  fun deleteReminder(reminder: ReminderEntity) {
    viewModelScope.launch(Dispatchers.IO) {
      ReminderNotificationHelper.cancelReminder(getApplication(), reminder.id)
      repository.deleteReminder(reminder)
      _events.tryEmit(ReminderEvent.ShowDeletedUndo(reminder))
    }
  }

  fun undoDelete(reminder: ReminderEntity) {
    viewModelScope.launch(Dispatchers.IO) {
      val restoredId = repository.restoreReminder(reminder)
      ReminderNotificationHelper.scheduleReminder(getApplication(), reminder.copy(id = restoredId))
    }
  }

  fun clearCompleted() {
    viewModelScope.launch(Dispatchers.IO) {
      repository.clearCompleted()
      _events.tryEmit(ReminderEvent.ShowClearedCompleted)
    }
  }

  companion object {
    fun filterReminders(
      reminders: List<ReminderEntity>,
      filter: ReminderFilter,
      category: ReminderCategory?,
      priority: ReminderPriority? = null,
      query: String,
      nowMillis: Long,
    ): List<ReminderEntity> =
      filterReminders(
        reminders = reminders,
        filter = filter,
        categoryId = category?.name,
        priority = priority,
        query = query,
        bounds = DateTimeUtils.dayBounds(nowMillis),
      )

    fun filterReminders(
      reminders: List<ReminderEntity>,
      filter: ReminderFilter,
      categoryId: String?,
      priority: ReminderPriority? = null,
      query: String,
      bounds: DateTimeUtils.DayBounds,
      categoryMap: Map<String, CategoryEntity> = emptyMap(),
    ): List<ReminderEntity> {
      val trimmedQuery = query.trim()
      val hasQuery = trimmedQuery.isNotEmpty()
      return reminders.filter { item ->
        val matchesFilter =
          when (filter) {
            ReminderFilter.ALL -> !item.isCompleted
            ReminderFilter.TODAY ->
              !item.isCompleted && DateTimeUtils.isToday(item.dueAtMillis, bounds)
            ReminderFilter.OVERDUE ->
              !item.isCompleted &&
                DateTimeUtils.isOverdue(item.dueAtMillis, item.hasTime, item.isCompleted, bounds)
            ReminderFilter.UPCOMING ->
              !item.isCompleted && DateTimeUtils.isUpcoming(item.dueAtMillis, bounds)
            ReminderFilter.NO_DUE_DATE -> !item.isCompleted && item.dueAtMillis == null
            ReminderFilter.COMPLETED -> item.isCompleted
          }
        val effectiveCatId = item.effectiveCategoryId
        val matchesCategory = categoryId == null || effectiveCatId == categoryId
        val matchesPriority = priority == null || item.priority == priority
        val catName = categoryMap[effectiveCatId]?.name ?: item.category.label
        val matchesQuery =
          !hasQuery ||
            item.title.contains(trimmedQuery, ignoreCase = true) ||
            item.notes.contains(trimmedQuery, ignoreCase = true) ||
            catName.contains(trimmedQuery, ignoreCase = true)
        matchesFilter && matchesCategory && matchesPriority && matchesQuery
      }
    }

    fun computeCounts(reminders: List<ReminderEntity>, nowMillis: Long): ReminderCounts =
      computeCounts(reminders, DateTimeUtils.dayBounds(nowMillis))

    fun computeCounts(
      reminders: List<ReminderEntity>,
      bounds: DateTimeUtils.DayBounds,
    ): ReminderCounts {
      var allActive = 0
      var todayActive = 0
      var overdueActive = 0
      var upcomingActive = 0
      var noDueDateActive = 0
      var completed = 0
      var todayCompleted = 0
      val categoryMap = java.util.EnumMap<ReminderCategory, Int>(ReminderCategory::class.java)
      val categoryByIdMap = HashMap<String, Int>()
      val priorityMap = java.util.EnumMap<ReminderPriority, Int>(ReminderPriority::class.java)

      for (item in reminders) {
        if (item.isCompleted) {
          completed++
          if (DateTimeUtils.isToday(item.completedAtMillis, bounds) ||
            DateTimeUtils.isToday(item.dueAtMillis, bounds)
          ) {
            todayCompleted++
          }
        } else {
          allActive++
          categoryMap[item.category] = (categoryMap[item.category] ?: 0) + 1
          val effectiveCatId = item.effectiveCategoryId
          categoryByIdMap[effectiveCatId] = (categoryByIdMap[effectiveCatId] ?: 0) + 1
          priorityMap[item.priority] = (priorityMap[item.priority] ?: 0) + 1
          if (item.dueAtMillis == null) {
            noDueDateActive++
          } else {
            if (DateTimeUtils.isOverdue(item.dueAtMillis, item.hasTime, item.isCompleted, bounds)) {
              overdueActive++
            }
            if (DateTimeUtils.isToday(item.dueAtMillis, bounds)) {
              todayActive++
            }
            if (DateTimeUtils.isUpcoming(item.dueAtMillis, bounds)) {
              upcomingActive++
            }
          }
        }
      }
      return ReminderCounts(
        allActive = allActive,
        todayActive = todayActive,
        overdueActive = overdueActive,
        upcomingActive = upcomingActive,
        noDueDateActive = noDueDateActive,
        completed = completed,
        todayCompleted = todayCompleted,
        categoryCounts = categoryMap,
        categoryCountsById = categoryByIdMap,
        priorityCounts = priorityMap,
      )
    }

    fun factory(application: Application): ViewModelProvider.Factory = viewModelFactory {
      initializer {
        val db = AppDatabase.getInstance(application)
        ReminderViewModel(
          application = application,
          repository = ReminderRepository(db.reminderDao()),
          categoryRepository = CategoryRepository(db.categoryDao(), db.reminderDao()),
          preferencesRepository = UserPreferencesRepository(application),
        )
      }
    }
  }
}
