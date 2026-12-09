package com.example.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CategoryDefaults
import com.example.data.CategoryEntity
import com.example.data.ReminderCategory
import com.example.data.ReminderEntity
import com.example.data.ReminderPriority
import com.example.data.RepeatConfig
import com.example.data.RepeatInterval
import com.example.data.Weekday
import com.example.notifications.ReminderNotificationHelper
import com.example.ui.DateTimeUtils
import com.example.ui.theme.LocalNudgeThemeSpec
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReminderEditorSheet(
  existing: ReminderEntity?,
  categories: List<CategoryEntity> = CategoryDefaults.builtInSeeds(),
  use24HourFormat: Boolean = false,
  onDismiss: () -> Unit,
  onSave: (
    title: String,
    notes: String,
    dueAtMillis: Long?,
    hasTime: Boolean,
    priority: ReminderPriority,
    categoryId: String,
    repeatConfig: RepeatConfig,
    isPinned: Boolean,
  ) -> Unit,
  onCreateCategory: (
    name: String,
    iconKey: String,
    colorKey: String,
    onCreated: (CategoryEntity) -> Unit,
  ) -> Unit = { _, _, _, _ -> },
  onUpdateCategory: (id: String, name: String, iconKey: String, colorKey: String) -> Unit =
    { _, _, _, _ -> },
  onDeleteCategory: (CategoryEntity) -> Unit = {},
  onDelete: (() -> Unit)? = null,
  onNotificationPermissionDenied: () -> Unit,
) {
  val context = LocalContext.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var title by rememberSaveable(existing?.id) { mutableStateOf(existing?.title.orEmpty()) }
  var notes by rememberSaveable(existing?.id) { mutableStateOf(existing?.notes.orEmpty()) }
  var dueAtMillis by rememberSaveable(existing?.id) { mutableStateOf(existing?.dueAtMillis) }
  var hasTime by rememberSaveable(existing?.id) { mutableStateOf(existing?.hasTime ?: false) }
  var priority by rememberSaveable(existing?.id) {
    mutableStateOf(existing?.priority ?: ReminderPriority.MEDIUM)
  }
  var categoryId by rememberSaveable(existing?.id) {
    mutableStateOf(existing?.effectiveCategoryId ?: ReminderCategory.PERSONAL.name)
  }
  var repeatInterval by rememberSaveable(existing?.id) {
    mutableStateOf(existing?.repeatInterval ?: RepeatInterval.NONE)
  }
  var repeatDaysMask by rememberSaveable(existing?.id) {
    mutableStateOf(existing?.repeatDaysMask ?: Weekday.ALL_DAYS_MASK)
  }
  var repeatIntervalWeeks by rememberSaveable(existing?.id) {
    mutableStateOf(existing?.repeatIntervalWeeks ?: 1)
  }
  var repeatUntilWeeks by rememberSaveable(existing?.id) {
    mutableStateOf(existing?.repeatUntilWeeks)
  }
  var repeatIntervalMonths by rememberSaveable(existing?.id) {
    mutableStateOf(existing?.repeatIntervalMonths ?: 1)
  }
  var repeatUntilMonths by rememberSaveable(existing?.id) {
    mutableStateOf(existing?.repeatUntilMonths)
  }
  var repeatMonthlyLastDay by rememberSaveable(existing?.id) {
    mutableStateOf(existing?.repeatMonthlyLastDay ?: false)
  }
  var repeatUntilYears by rememberSaveable(existing?.id) {
    mutableStateOf(existing?.repeatUntilYears)
  }
  var isPinned by rememberSaveable(existing?.id) { mutableStateOf(existing?.isPinned ?: false) }

  var showDatePicker by remember { mutableStateOf(false) }
  var showTimePicker by remember { mutableStateOf(false) }
  var categoryDialogOpen by remember { mutableStateOf(false) }
  var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }

  val isDark = LocalNudgeThemeSpec.current.isDark
  val editorDayBounds = remember { DateTimeUtils.dayBounds() }
  val selectedCategoryEntity =
    remember(categories, categoryId) {
      categories.firstOrNull { it.id == categoryId } ?: categories.firstOrNull()
    }

  val repeatConfig =
    remember(
      repeatInterval,
      repeatDaysMask,
      repeatIntervalWeeks,
      repeatUntilWeeks,
      repeatIntervalMonths,
      repeatUntilMonths,
      repeatMonthlyLastDay,
      repeatUntilYears,
    ) {
      RepeatConfig(
        interval = repeatInterval,
        daysMask = repeatDaysMask,
        intervalWeeks = repeatIntervalWeeks,
        untilWeeks = repeatUntilWeeks,
        intervalMonths = repeatIntervalMonths,
        untilMonths = repeatUntilMonths,
        monthlyLastDay = repeatMonthlyLastDay,
        untilYears = repeatUntilYears,
      )
    }

  val commitSave = {
    onSave(title, notes, dueAtMillis, hasTime, priority, categoryId, repeatConfig, isPinned)
  }

  val permissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      if (!granted) {
        onNotificationPermissionDenied()
      }
      commitSave()
    }

  val handleSaveClick = {
    if (title.trim().isNotEmpty()) {
      val needsNotificationPermission =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
          hasTime &&
          dueAtMillis != null &&
          !ReminderNotificationHelper.hasNotificationPermission(context)
      if (needsNotificationPermission) {
        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
      } else {
        commitSave()
      }
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    shape = MaterialTheme.shapes.extraLarge,
    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 24.dp)
          .navigationBarsPadding()
          .imePadding()
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text =
            stringResource(
              if (existing == null) R.string.sheet_title_create else R.string.sheet_title_edit
            ),
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = { isPinned = !isPinned },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("editor_pin_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.PushPin,
              contentDescription =
                stringResource(if (isPinned) R.string.action_unpin else R.string.action_pin),
              tint =
                if (isPinned) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          if (onDelete != null) {
            IconButton(
              onClick = onDelete,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("editor_delete_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = stringResource(R.string.action_delete),
                tint = MaterialTheme.colorScheme.error,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      OutlinedTextField(
        value = title,
        onValueChange = { title = it },
        label = { Text(stringResource(R.string.field_title_label)) },
        placeholder = { Text(stringResource(R.string.field_title_placeholder)) },
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        keyboardOptions =
          KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = ImeAction.Next,
          ),
        modifier = Modifier.fillMaxWidth().testTag("editor_title_input"),
      )

      Spacer(modifier = Modifier.height(12.dp))

      OutlinedTextField(
        value = notes,
        onValueChange = { notes = it },
        label = { Text(stringResource(R.string.field_notes_label)) },
        placeholder = { Text(stringResource(R.string.field_notes_placeholder)) },
        minLines = 2,
        maxLines = 4,
        shape = MaterialTheme.shapes.medium,
        keyboardOptions =
          KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = ImeAction.Done,
          ),
        keyboardActions = KeyboardActions(onDone = { handleSaveClick() }),
        modifier = Modifier.fillMaxWidth().testTag("editor_notes_input"),
      )

      Spacer(modifier = Modifier.height(18.dp))

      Text(
        text = stringResource(R.string.section_when),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(8.dp))

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        val isAnytime = dueAtMillis == null
        val isToday = DateTimeUtils.isToday(dueAtMillis, editorDayBounds)
        val isTomorrow = DateTimeUtils.isTomorrow(dueAtMillis, editorDayBounds)

        FilterChip(
          selected = isAnytime,
          onClick = {
            dueAtMillis = null
            hasTime = false
          },
          label = { Text(stringResource(R.string.chip_anytime)) },
          shape = CircleShape,
          modifier = Modifier.testTag("chip_when_anytime"),
        )

        FilterChip(
          selected = isToday,
          onClick = {
            dueAtMillis = DateTimeUtils.defaultTodayMillis()
            hasTime = false
          },
          label = { Text(stringResource(R.string.chip_today)) },
          shape = CircleShape,
          modifier = Modifier.testTag("chip_when_today"),
        )

        FilterChip(
          selected = isTomorrow,
          onClick = {
            dueAtMillis = DateTimeUtils.defaultTomorrowMillis()
            hasTime = false
          },
          label = { Text(stringResource(R.string.chip_tomorrow)) },
          shape = CircleShape,
          modifier = Modifier.testTag("chip_when_tomorrow"),
        )

        FilterChip(
          selected = false,
          onClick = {
            dueAtMillis = DateTimeUtils.defaultWeekendMillis()
            hasTime = false
          },
          label = { Text(stringResource(R.string.chip_weekend)) },
          shape = CircleShape,
          modifier = Modifier.testTag("chip_when_weekend"),
        )

        FilterChip(
          selected = dueAtMillis != null && !isToday && !isTomorrow,
          onClick = { showDatePicker = true },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.CalendarMonth,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
          },
          label = {
            val todayStr = stringResource(R.string.label_today)
            val tomorrowStr = stringResource(R.string.label_tomorrow)
            val label =
              if (dueAtMillis != null && !isToday && !isTomorrow) {
                DateTimeUtils.formatDueLabel(
                  millis = dueAtMillis!!,
                  hasTime = false,
                  todayLabel = todayStr,
                  tomorrowLabel = tomorrowStr,
                  bounds = editorDayBounds,
                )
              } else {
                stringResource(R.string.chip_pick_date)
              }
            Text(label)
          },
          shape = CircleShape,
          modifier = Modifier.testTag("chip_when_pick_date"),
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = stringResource(R.string.section_quick_alert),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(8.dp))

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilterChip(
          selected = false,
          onClick = {
            dueAtMillis = System.currentTimeMillis() + 60_000L
            hasTime = true
          },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.NotificationsActive,
              contentDescription = null,
              modifier = Modifier.size(15.dp),
            )
          },
          label = { Text(stringResource(R.string.chip_in_1_min)) },
          shape = CircleShape,
          modifier = Modifier.testTag("chip_alert_1_min"),
        )

        FilterChip(
          selected = false,
          onClick = {
            dueAtMillis = System.currentTimeMillis() + 15 * 60_000L
            hasTime = true
          },
          label = { Text(stringResource(R.string.chip_in_15_min)) },
          shape = CircleShape,
          modifier = Modifier.testTag("chip_alert_15_min"),
        )

        FilterChip(
          selected = false,
          onClick = {
            dueAtMillis = System.currentTimeMillis() + 60 * 60_000L
            hasTime = true
          },
          label = { Text(stringResource(R.string.chip_in_1_hr)) },
          shape = CircleShape,
          modifier = Modifier.testTag("chip_alert_1_hr"),
        )

        FilterChip(
          selected = hasTime,
          onClick = { showTimePicker = true },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.AccessTime,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
          },
          label = {
            Text(
              if (hasTime && dueAtMillis != null) {
                DateTimeUtils.formatTimeOnly(dueAtMillis!!, use24Hour = use24HourFormat)
              } else {
                stringResource(R.string.chip_add_time)
              }
            )
          },
          shape = CircleShape,
          modifier = Modifier.testTag("chip_pick_time"),
        )

        if (hasTime) {
          IconButton(
            onClick = { hasTime = false },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("chip_clear_time"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = stringResource(R.string.chip_clear_time),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = stringResource(R.string.section_category),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (selectedCategoryEntity != null) {
          TextButton(
            onClick = {
              editingCategory = selectedCategoryEntity
              categoryDialogOpen = true
            },
            modifier = Modifier.testTag("editor_customize_category_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Edit,
              contentDescription = null,
              modifier = Modifier.size(15.dp),
            )
            Text(
              text = " ${stringResource(R.string.action_edit_category)}",
              style = MaterialTheme.typography.labelMedium,
            )
          }
        }
      }
      Spacer(modifier = Modifier.height(6.dp))

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        categories.forEach { cat ->
          val (catBg, catFg) = categoryColors(cat, isDark)
          FilterChip(
            selected = categoryId == cat.id,
            onClick = { categoryId = cat.id },
            leadingIcon = {
              Icon(
                imageVector = categoryIcon(cat),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            },
            label = { Text(cat.name) },
            shape = CircleShape,
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = catBg,
                selectedLabelColor = catFg,
                selectedLeadingIconColor = catFg,
              ),
            modifier = Modifier.testTag("editor_category_${cat.id.lowercase()}"),
          )
        }

        FilterChip(
          selected = false,
          onClick = {
            editingCategory = null
            categoryDialogOpen = true
          },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.Add,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
          },
          label = { Text(stringResource(R.string.chip_new_category)) },
          shape = CircleShape,
          modifier = Modifier.testTag("editor_new_category_chip"),
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      Text(
        text = stringResource(R.string.section_priority),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(8.dp))

      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        ReminderPriority.entries.forEachIndexed { index, item ->
          SegmentedButton(
            selected = priority == item,
            onClick = { priority = item },
            shape = SegmentedButtonDefaults.itemShape(index = index, count = ReminderPriority.entries.size),
            modifier = Modifier.testTag("editor_priority_${item.name.lowercase()}"),
          ) {
            Text(item.label)
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      RepeatOptionsSection(
        repeatConfig = repeatConfig,
        onRepeatConfigChange = { updated ->
          repeatInterval = updated.interval
          repeatDaysMask = updated.daysMask
          repeatIntervalWeeks = updated.intervalWeeks
          repeatUntilWeeks = updated.untilWeeks
          repeatIntervalMonths = updated.intervalMonths
          repeatUntilMonths = updated.untilMonths
          repeatMonthlyLastDay = updated.monthlyLastDay
          repeatUntilYears = updated.untilYears
          if (updated.interval != RepeatInterval.NONE && dueAtMillis == null) {
            dueAtMillis = DateTimeUtils.defaultTodayMillis()
          }
        },
      )

      Spacer(modifier = Modifier.height(22.dp))

      Button(
        onClick = handleSaveClick,
        enabled = title.trim().isNotEmpty(),
        shape = CircleShape,
        modifier = Modifier.fillMaxWidth().height(54.dp).testTag("editor_save_button"),
      ) {
        Text(
          text =
            stringResource(
              if (existing == null) R.string.action_save else R.string.action_update
            ),
          style = MaterialTheme.typography.titleMedium,
        )
      }

      Spacer(modifier = Modifier.height(20.dp))
    }
  }

  if (showDatePicker) {
    val initialUtcMillis =
      dueAtMillis?.let { DateTimeUtils.localMillisToUtcDateMillis(it) }
        ?: DateTimeUtils.localMillisToUtcDateMillis(System.currentTimeMillis())
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialUtcMillis)

    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            val selectedUtc = datePickerState.selectedDateMillis
            if (selectedUtc != null) {
              dueAtMillis =
                DateTimeUtils.mergeUtcDateWithLocalTime(selectedUtc, dueAtMillis, hasTime)
            }
            showDatePicker = false
          },
          modifier = Modifier.testTag("date_picker_confirm"),
        ) {
          Text(stringResource(R.string.cd_date_picker_confirm))
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) {
          Text(stringResource(R.string.action_cancel))
        }
      },
    ) {
      DatePicker(state = datePickerState)
    }
  }

  if (showTimePicker) {
    val defaultFutureCal = Calendar.getInstance().apply { add(Calendar.MINUTE, 5) }
    val initialCal =
      if (hasTime && dueAtMillis != null) {
        Calendar.getInstance().apply { timeInMillis = dueAtMillis!! }
      } else {
        defaultFutureCal
      }
    val timePickerState =
      rememberTimePickerState(
        initialHour = initialCal.get(Calendar.HOUR_OF_DAY),
        initialMinute = initialCal.get(Calendar.MINUTE),
        is24Hour = use24HourFormat,
      )

    AlertDialog(
      onDismissRequest = { showTimePicker = false },
      title = { Text(stringResource(R.string.chip_add_time)) },
      text = { TimePicker(state = timePickerState) },
      confirmButton = {
        TextButton(
          onClick = {
            dueAtMillis =
              DateTimeUtils.mergeLocalTime(
                baseDateMillis = dueAtMillis,
                hour = timePickerState.hour,
                minute = timePickerState.minute,
              )
            hasTime = true
            showTimePicker = false
          },
          modifier = Modifier.testTag("time_picker_confirm"),
        ) {
          Text(stringResource(R.string.cd_time_picker_confirm))
        }
      },
      dismissButton = {
        TextButton(onClick = { showTimePicker = false }) {
          Text(stringResource(R.string.action_cancel))
        }
      },
    )
  }

  if (categoryDialogOpen) {
    val target = editingCategory
    CategoryEditorDialog(
      existing = target,
      onDismiss = { categoryDialogOpen = false },
      onSave = { catName, iconKey, colorKey ->
        if (target == null) {
          onCreateCategory(catName, iconKey, colorKey) { created ->
            categoryId = created.id
          }
        } else {
          onUpdateCategory(target.id, catName, iconKey, colorKey)
        }
        categoryDialogOpen = false
      },
      onDelete =
        if (target != null && !target.isBuiltIn) {
          {
            onDeleteCategory(target)
            if (categoryId == target.id) {
              categoryId = ReminderCategory.PERSONAL.name
            }
            categoryDialogOpen = false
          }
        } else {
          null
        },
    )
  }
}
