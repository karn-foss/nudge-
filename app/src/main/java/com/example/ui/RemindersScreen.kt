package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterListOff
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.CategoryEntity
import com.example.data.ReminderEntity
import com.example.data.ReminderFilter
import com.example.notifications.ReminderNotificationHelper
import com.example.ui.components.AppDestination
import com.example.ui.components.CategoryEditorDialog
import com.example.ui.components.ExpressiveBottomDock
import com.example.ui.components.ExpressiveHeroHeader
import com.example.ui.components.ReminderCard
import com.example.ui.components.ReminderEditorSheet
import com.example.ui.components.RemindersDrawerSheet
import com.example.ui.components.RescheduleReminderSheet
import com.example.ui.components.SettingsScreen
import com.example.ui.components.rememberAsyncResourceBitmap
import com.example.ui.theme.LocalNudgeThemeSpec
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemindersScreen(
  viewModel: ReminderViewModel,
  pendingRescheduleId: Long? = null,
  onRescheduleConsumed: () -> Unit = {},
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val rescheduleTarget by viewModel.rescheduleTarget.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
  val scope = rememberCoroutineScope()
  val context = LocalContext.current

  var currentDestination by rememberSaveable { mutableStateOf(AppDestination.HOME) }
  var editorOpen by remember { mutableStateOf(false) }
  var editingReminder by remember { mutableStateOf<ReminderEntity?>(null) }
  var categoryDialogOpen by remember { mutableStateOf(false) }
  var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }
  var drawerMounted by remember { mutableStateOf(false) }
  val isInspection = LocalInspectionMode.current
  val themeSpec = LocalNudgeThemeSpec.current

  LaunchedEffect(Unit) {
    withFrameNanos { }
    drawerMounted = true
  }

  val shouldMountDrawer =
    isInspection ||
      drawerMounted ||
      drawerState.isOpen ||
      drawerState.targetValue == DrawerValue.Open ||
      drawerState.isAnimationRunning

  LaunchedEffect(pendingRescheduleId) {
    pendingRescheduleId?.let { id ->
      currentDestination = AppDestination.HOME
      ReminderNotificationHelper.dismissReminderNotification(context, id.toInt())
      viewModel.openRescheduleById(id)
      onRescheduleConsumed()
    }
  }

  BackHandler(enabled = drawerState.isOpen || uiState.isSearchActive) {
    if (drawerState.isOpen) {
      scope.launch { drawerState.close() }
    } else if (uiState.isSearchActive) {
      viewModel.setSearchActive(false)
    }
  }

  LaunchedEffect(viewModel) {
    viewModel.events.collect { event ->
      when (event) {
        is ReminderEvent.ShowDeletedUndo -> {
          val result =
            snackbarHostState.showSnackbar(
              message = context.getString(R.string.snackbar_deleted),
              actionLabel = context.getString(R.string.action_undo),
              duration = SnackbarDuration.Short,
            )
          if (result == SnackbarResult.ActionPerformed) {
            viewModel.undoDelete(event.reminder)
          }
        }
        ReminderEvent.ShowCompleted -> {
          snackbarHostState.showSnackbar(
            message = context.getString(R.string.snackbar_completed),
            duration = SnackbarDuration.Short,
          )
        }
        ReminderEvent.ShowRepeatRolledOver -> {
          snackbarHostState.showSnackbar(
            message = context.getString(R.string.snackbar_rolled_over),
            duration = SnackbarDuration.Short,
          )
        }
        ReminderEvent.ShowClearedCompleted -> {
          snackbarHostState.showSnackbar(
            message = context.getString(R.string.snackbar_cleared_completed),
            duration = SnackbarDuration.Short,
          )
        }
        ReminderEvent.ShowScheduledInPastWarning -> {
          snackbarHostState.showSnackbar(
            message = context.getString(R.string.snackbar_time_in_past),
            duration = SnackbarDuration.Long,
          )
        }
        ReminderEvent.ShowExactAlarmPermissionPrompt -> {
          val result =
            snackbarHostState.showSnackbar(
              message = context.getString(R.string.snackbar_exact_alarm_needed),
              actionLabel = context.getString(R.string.action_enable),
              duration = SnackbarDuration.Long,
            )
          if (result == SnackbarResult.ActionPerformed) {
            ReminderNotificationHelper.openExactAlarmSettings(context)
          }
        }
        ReminderEvent.ShowRescheduled -> {
          snackbarHostState.showSnackbar(
            message = context.getString(R.string.snackbar_rescheduled),
            duration = SnackbarDuration.Short,
          )
        }
        is ReminderEvent.ShowBackupExported -> {
          snackbarHostState.showSnackbar(
            message = context.getString(R.string.snackbar_backup_exported, event.count),
            duration = SnackbarDuration.Short,
          )
        }
        is ReminderEvent.ShowBackupRestored -> {
          snackbarHostState.showSnackbar(
            message =
              if (event.count > 0) context.getString(R.string.snackbar_backup_restored, event.count)
              else context.getString(R.string.snackbar_backup_nothing_new),
            duration = SnackbarDuration.Short,
          )
        }
        ReminderEvent.ShowBackupError -> {
          snackbarHostState.showSnackbar(
            message = context.getString(R.string.snackbar_backup_error),
            duration = SnackbarDuration.Long,
          )
        }
      }
    }
  }

  BoxWithConstraints(
    modifier =
      Modifier.fillMaxSize().drawWithCache {
        val backdropBrush =
          Brush.verticalGradient(colors = listOf(themeSpec.backdropTop, themeSpec.backdropBottom))
        onDrawBehind { drawRect(brush = backdropBrush) }
      }
  ) {
    val isPermanentDrawer = maxWidth >= 840.dp && currentDestination == AppDestination.HOME

    val mainContent: @Composable () -> Unit = {
      Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
          TopAppBar(
            colors =
              TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
                scrolledContainerColor =
                  if (themeSpec.glassAlpha < 1f) {
                    MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.82f)
                  } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                  },
              ),
            navigationIcon = {
              if (!isPermanentDrawer && currentDestination == AppDestination.HOME) {
                IconButton(
                  onClick = { scope.launch { drawerState.open() } },
                  modifier =
                    Modifier.minimumInteractiveComponentSize().testTag("drawer_menu_button"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Menu,
                    contentDescription = stringResource(R.string.action_open_drawer),
                  )
                }
              }
            },
            title = {
              val noDueDateLabel = stringResource(R.string.filter_no_due_date_label)
              val filterLabel =
                when (uiState.selectedFilter) {
                  ReminderFilter.ALL -> null
                  ReminderFilter.NO_DUE_DATE -> noDueDateLabel
                  else -> uiState.selectedFilter.label
                }
              val activeCat = uiState.activeCategoryEntity
              val (topTitle, topSubtitle) =
                when {
                  currentDestination == AppDestination.SETTINGS ->
                    stringResource(R.string.settings_page_title) to null
                  activeCat != null -> {
                    val extraParts = buildList {
                      filterLabel?.let { add(it) }
                      uiState.selectedPriority?.let { add(it.label) }
                    }
                    activeCat.name to
                      extraParts.takeIf { it.isNotEmpty() }?.joinToString(" • ")
                  }
                  filterLabel != null -> {
                    val extra = uiState.selectedPriority?.let { "${it.label} priority" }
                    filterLabel to extra
                  }
                  uiState.selectedPriority != null -> {
                    "${uiState.selectedPriority!!.label} Priority" to null
                  }
                  else -> stringResource(R.string.app_name) to null
                }

              Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(
                    text = topTitle,
                    style =
                      if (topSubtitle != null) MaterialTheme.typography.headlineMedium
                      else MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("top_bar_title"),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Box(
                    modifier =
                      Modifier.size(9.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                  )
                }
                if (topSubtitle != null) {
                  Text(
                    text = topSubtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("top_bar_subtitle"),
                  )
                }
              }
            },
            actions = {
              if (currentDestination == AppDestination.HOME) {
                if (uiState.hasActiveFilters) {
                  IconButton(
                    onClick = viewModel::clearAllFilters,
                    modifier =
                      Modifier.minimumInteractiveComponentSize()
                        .testTag("top_clear_filters_button"),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.FilterListOff,
                      contentDescription = stringResource(R.string.action_reset_filters),
                      tint = MaterialTheme.colorScheme.primary,
                    )
                  }
                }
                IconButton(
                  onClick = { viewModel.setSearchActive(!uiState.isSearchActive) },
                  modifier =
                    Modifier.minimumInteractiveComponentSize().testTag("top_search_button"),
                ) {
                  Icon(
                    imageVector =
                      if (uiState.isSearchActive) Icons.Rounded.Close else Icons.Rounded.Search,
                    contentDescription =
                      stringResource(
                        if (uiState.isSearchActive) R.string.action_close_search
                        else R.string.action_search
                      ),
                  )
                }
              }
            },
          )
        },
        bottomBar = {
          ExpressiveBottomDock(
            currentDestination = currentDestination,
            onSelectHome = { currentDestination = AppDestination.HOME },
            onNewReminder = {
              editingReminder = null
              editorOpen = true
            },
            onSelectSettings = { currentDestination = AppDestination.SETTINGS },
          )
        },
      ) { innerPadding ->
        Box(
          modifier = Modifier.fillMaxSize().padding(innerPadding),
          contentAlignment = Alignment.TopCenter,
        ) {
          when (currentDestination) {
            AppDestination.HOME -> {
              LazyColumn(
                modifier = Modifier.widthIn(max = 680.dp).fillMaxSize().testTag("home_reminders_list"),
                contentPadding =
                  PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                item(key = "search_bar") {
                  androidx.compose.animation.AnimatedVisibility(
                    visible = uiState.isSearchActive,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                  ) {
                    OutlinedTextField(
                      value = uiState.searchQuery,
                      onValueChange = viewModel::updateSearchQuery,
                      placeholder = { Text(stringResource(R.string.search_placeholder)) },
                      leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                      trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                          IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                            Icon(
                              imageVector = Icons.Rounded.Close,
                              contentDescription = stringResource(R.string.action_clear_search),
                            )
                          }
                        }
                      },
                      singleLine = true,
                      shape = CircleShape,
                      modifier = Modifier.fillMaxWidth().testTag("search_input"),
                    )
                  }
                }

                item(key = "hero_header") { ExpressiveHeroHeader(counts = uiState.counts) }

                if (uiState.isLoaded && uiState.visibleReminders.isEmpty()) {
                  item(key = "empty_state") {
                    ExpressiveEmptyState(
                      filter = uiState.selectedFilter,
                      isSearching =
                        uiState.searchQuery.isNotBlank() ||
                          uiState.selectedCategoryId != null ||
                          uiState.selectedPriority != null,
                    )
                  }
                } else {
                  items(
                    items = uiState.visibleReminders,
                    key = { it.id },
                    contentType = { "reminder_card" },
                  ) { reminder ->
                    val categoryEntity =
                      remember(reminder.effectiveCategoryId, uiState.categoryById) {
                        uiState.resolveCategory(reminder.effectiveCategoryId)
                      }
                    val onToggleComplete =
                      remember(reminder, viewModel) { { viewModel.toggleCompleted(reminder) } }
                    val onTogglePin =
                      remember(reminder, viewModel) { { viewModel.togglePinned(reminder) } }
                    val onCardClick =
                      remember(reminder) {
                        {
                          editingReminder = reminder
                          editorOpen = true
                        }
                      }
                    val onDelete =
                      remember(reminder, viewModel) { { viewModel.deleteReminder(reminder) } }
                    ReminderCard(
                      reminder = reminder,
                      categoryEntity = categoryEntity,
                      use24HourFormat = uiState.use24HourFormat,
                      dayBounds = uiState.dayBounds,
                      onToggleComplete = onToggleComplete,
                      onTogglePin = onTogglePin,
                      onClick = onCardClick,
                      onDelete = onDelete,
                    )
                  }
                }
              }
            }
            AppDestination.SETTINGS -> {
              SettingsScreen(
                themeMode = uiState.themeMode,
                themeStyle = uiState.themeStyle,
                use24HourFormat = uiState.use24HourFormat,
                dynamicColorEnabled = uiState.dynamicColorEnabled,
                completedCount = uiState.counts.completed,
                totalRemindersCount = uiState.allReminders.size,
                onSelectThemeMode = viewModel::setThemeMode,
                onSelectThemeStyle = viewModel::setThemeStyle,
                onToggle24HourFormat = viewModel::setUse24HourFormat,
                onToggleDynamicColor = viewModel::setDynamicColorEnabled,
                onSendTestNotification = viewModel::sendTestNotification,
                onNotificationPermissionDenied = {
                  scope.launch {
                    snackbarHostState.showSnackbar(
                      message = context.getString(R.string.snackbar_notification_denied),
                      duration = SnackbarDuration.Long,
                    )
                  }
                },
                onClearCompleted = viewModel::clearCompleted,
                onExportBackup = viewModel::exportBackupToUri,
                onRestoreBackup = viewModel::importBackupFromUri,
                onNavigateHome = { currentDestination = AppDestination.HOME },
              )
            }
          }
        }
      }
    }

    val onEditCategory =
      remember {
        { cat: CategoryEntity ->
          editingCategory = cat
          categoryDialogOpen = true
        }
      }
    val onCreateCategory =
      remember {
        {
          editingCategory = null
          categoryDialogOpen = true
        }
      }
    val onCloseDrawer = remember(scope, drawerState) { { scope.launch { drawerState.close() }; Unit } }

    if (isPermanentDrawer) {
      PermanentNavigationDrawer(
        drawerContent = {
          RemindersDrawerSheet(
            isPermanent = true,
            isContentMounted = true,
            categories = uiState.categories,
            counts = uiState.counts,
            selectedFilter = uiState.selectedFilter,
            selectedCategoryId = uiState.selectedCategoryId,
            selectedPriority = uiState.selectedPriority,
            hasActiveFilters = uiState.hasActiveFilters,
            onSelectFilter = viewModel::selectFilter,
            onSelectCategoryId = viewModel::selectCategoryById,
            onEditCategory = onEditCategory,
            onCreateCategory = onCreateCategory,
            onSelectPriority = viewModel::selectPriority,
            onClearAllFilters = viewModel::clearAllFilters,
            onCloseDrawer = {},
          )
        },
        content = mainContent,
      )
    } else {
      ModalNavigationDrawer(
        gesturesEnabled = currentDestination == AppDestination.HOME,
        drawerState = drawerState,
        drawerContent = {
          RemindersDrawerSheet(
            isPermanent = false,
            isContentMounted = shouldMountDrawer,
            categories = uiState.categories,
            counts = uiState.counts,
            selectedFilter = uiState.selectedFilter,
            selectedCategoryId = uiState.selectedCategoryId,
            selectedPriority = uiState.selectedPriority,
            hasActiveFilters = uiState.hasActiveFilters,
            onSelectFilter = viewModel::selectFilter,
            onSelectCategoryId = viewModel::selectCategoryById,
            onEditCategory = onEditCategory,
            onCreateCategory = onCreateCategory,
            onSelectPriority = viewModel::selectPriority,
            onClearAllFilters = viewModel::clearAllFilters,
            onCloseDrawer = onCloseDrawer,
          )
        },
        content = mainContent,
      )
    }
  }

  if (editorOpen) {
    ReminderEditorSheet(
      existing = editingReminder,
      categories = uiState.categories,
      use24HourFormat = uiState.use24HourFormat,
      onDismiss = { editorOpen = false },
      onSave = { title, notes, dueAtMillis, hasTime, priority, categoryId, repeatConfig, isPinned ->
        viewModel.saveReminder(
          existing = editingReminder,
          title = title,
          notes = notes,
          dueAtMillis = dueAtMillis,
          hasTime = hasTime,
          priority = priority,
          categoryId = categoryId,
          repeatConfig = repeatConfig,
          isPinned = isPinned,
        )
        editorOpen = false
        currentDestination = AppDestination.HOME
      },
      onCreateCategory = viewModel::createCategory,
      onUpdateCategory = viewModel::updateCategory,
      onDeleteCategory = viewModel::deleteCategory,
      onDelete =
        editingReminder?.let { existing ->
          {
            viewModel.deleteReminder(existing)
            editorOpen = false
          }
        },
      onNotificationPermissionDenied = {
        scope.launch {
          snackbarHostState.showSnackbar(
            message = context.getString(R.string.snackbar_notification_denied),
            duration = SnackbarDuration.Long,
          )
        }
      },
    )
  }

  if (categoryDialogOpen) {
    val target = editingCategory
    CategoryEditorDialog(
      existing = target,
      onDismiss = { categoryDialogOpen = false },
      onSave = { name, iconKey, colorKey ->
        if (target == null) {
          viewModel.createCategory(name, iconKey, colorKey)
        } else {
          viewModel.updateCategory(target.id, name, iconKey, colorKey)
        }
        categoryDialogOpen = false
      },
      onDelete =
        if (target != null && !target.isBuiltIn) {
          {
            viewModel.deleteCategory(target)
            categoryDialogOpen = false
          }
        } else {
          null
        },
    )
  }

  rescheduleTarget?.let { target ->
    RescheduleReminderSheet(
      reminder = target,
      use24HourFormat = uiState.use24HourFormat,
      onDismiss = viewModel::dismissReschedule,
      onConfirmReschedule = { newMillis -> viewModel.rescheduleReminder(target, newMillis) },
    )
  }
}

@Composable
private fun ExpressiveEmptyState(filter: ReminderFilter, isSearching: Boolean) {
  val (titleRes, subtitleRes) =
    if (isSearching) {
      R.string.empty_title_search to R.string.empty_subtitle_search
    } else {
      when (filter) {
        ReminderFilter.ALL -> R.string.empty_title_all to R.string.empty_subtitle_all
        ReminderFilter.TODAY -> R.string.empty_title_today to R.string.empty_subtitle_today
        ReminderFilter.OVERDUE -> R.string.empty_title_overdue to R.string.empty_subtitle_overdue
        ReminderFilter.UPCOMING -> R.string.empty_title_upcoming to R.string.empty_subtitle_upcoming
        ReminderFilter.NO_DUE_DATE -> R.string.empty_title_no_date to R.string.empty_subtitle_no_date
        ReminderFilter.COMPLETED -> R.string.empty_title_completed to R.string.empty_subtitle_completed
      }
    }

  Surface(
    shape = MaterialTheme.shapes.extraLarge,
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    modifier = Modifier.fillMaxWidth().padding(top = 8.dp).testTag("empty_state_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      val emptyIllustrationCd = stringResource(R.string.cd_empty_illustration)
      val emptyBitmap =
        rememberAsyncResourceBitmap(
          resId = R.drawable.img_empty_reminders_1796620525597,
          maxDimPx = 640,
        )
      if (emptyBitmap != null) {
        Image(
          bitmap = emptyBitmap,
          contentDescription = emptyIllustrationCd,
          contentScale = ContentScale.Crop,
          modifier =
            Modifier.fillMaxWidth()
              .height(176.dp)
              .clip(MaterialTheme.shapes.large),
        )
      } else {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .height(176.dp)
              .clip(MaterialTheme.shapes.large)
              .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f))
              .semantics { contentDescription = emptyIllustrationCd }
        )
      }
      Spacer(modifier = Modifier.height(18.dp))
      Text(
        text = stringResource(titleRes),
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = stringResource(subtitleRes),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
    }
  }
}
