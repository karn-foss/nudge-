package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ReminderEntity
import com.example.ui.DateTimeUtils
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RescheduleReminderSheet(
  reminder: ReminderEntity,
  use24HourFormat: Boolean = false,
  onDismiss: () -> Unit,
  onConfirmReschedule: (Long) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var selectedMillis by rememberSaveable(reminder.id) {
    mutableStateOf(
      reminder.dueAtMillis?.takeIf { it > System.currentTimeMillis() }
        ?: (System.currentTimeMillis() + 15 * 60_000L)
    )
  }

  var showDatePicker by remember { mutableStateOf(false) }
  var showTimePicker by remember { mutableStateOf(false) }
  var chainTimeAfterDate by remember { mutableStateOf(false) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    shape = MaterialTheme.shapes.extraLarge,
    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).navigationBarsPadding()
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Rounded.Schedule,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = stringResource(R.string.reschedule_sheet_title),
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Text(
            text = reminder.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text =
              DateTimeUtils.formatDueLabel(
                millis = selectedMillis,
                hasTime = true,
                todayLabel = stringResource(R.string.label_today),
                tomorrowLabel = stringResource(R.string.label_tomorrow),
                use24Hour = use24HourFormat,
              ),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilterChip(
          selected = false,
          onClick = { selectedMillis = System.currentTimeMillis() + 15 * 60_000L },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.NotificationsActive,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
          },
          label = { Text(stringResource(R.string.chip_in_15_min)) },
          shape = CircleShape,
          modifier = Modifier.testTag("reschedule_15_min"),
        )
        FilterChip(
          selected = false,
          onClick = { selectedMillis = System.currentTimeMillis() + 60 * 60_000L },
          label = { Text(stringResource(R.string.chip_in_1_hr)) },
          shape = CircleShape,
          modifier = Modifier.testTag("reschedule_1_hr"),
        )
        FilterChip(
          selected = DateTimeUtils.isTomorrow(selectedMillis),
          onClick = { selectedMillis = DateTimeUtils.defaultTomorrowMillis() },
          label = { Text(stringResource(R.string.chip_tomorrow)) },
          shape = CircleShape,
          modifier = Modifier.testTag("reschedule_tomorrow"),
        )
        FilterChip(
          selected = false,
          onClick = {
            chainTimeAfterDate = false
            showDatePicker = true
          },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.CalendarMonth,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
          },
          label = { Text(stringResource(R.string.chip_pick_date)) },
          shape = CircleShape,
          modifier = Modifier.testTag("reschedule_pick_date"),
        )
        FilterChip(
          selected = false,
          onClick = { showTimePicker = true },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.AccessTime,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
          },
          label = { Text(DateTimeUtils.formatTimeOnly(selectedMillis, use24Hour = use24HourFormat)) },
          shape = CircleShape,
          modifier = Modifier.testTag("reschedule_pick_time"),
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      OutlinedButton(
        onClick = {
          chainTimeAfterDate = true
          showDatePicker = true
        },
        shape = CircleShape,
        modifier = Modifier.fillMaxWidth().testTag("reschedule_choose_day_time_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.CalendarMonth,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(stringResource(R.string.reschedule_choose_day_time))
      }

      Spacer(modifier = Modifier.height(10.dp))

      Button(
        onClick = { onConfirmReschedule(selectedMillis) },
        shape = CircleShape,
        modifier = Modifier.fillMaxWidth().height(54.dp).testTag("reschedule_confirm_button"),
      ) {
        Text(
          text = stringResource(R.string.reschedule_save),
          style = MaterialTheme.typography.titleMedium,
        )
      }

      Spacer(modifier = Modifier.height(20.dp))
    }
  }

  if (showDatePicker) {
    val datePickerState =
      rememberDatePickerState(
        initialSelectedDateMillis = DateTimeUtils.localMillisToUtcDateMillis(selectedMillis)
      )
    DatePickerDialog(
      onDismissRequest = {
        chainTimeAfterDate = false
        showDatePicker = false
      },
      confirmButton = {
        TextButton(
          onClick = {
            val pickedUtc = datePickerState.selectedDateMillis
            if (pickedUtc != null) {
              selectedMillis =
                DateTimeUtils.mergeUtcDateWithLocalTime(pickedUtc, selectedMillis, true)
            }
            showDatePicker = false
            if (chainTimeAfterDate) {
              chainTimeAfterDate = false
              showTimePicker = true
            }
          },
          modifier = Modifier.testTag("reschedule_date_confirm"),
        ) {
          Text(stringResource(R.string.cd_date_picker_confirm))
        }
      },
      dismissButton = {
        TextButton(
          onClick = {
            chainTimeAfterDate = false
            showDatePicker = false
          }
        ) {
          Text(stringResource(R.string.action_cancel))
        }
      },
    ) {
      DatePicker(state = datePickerState)
    }
  }

  if (showTimePicker) {
    val cal = Calendar.getInstance().apply { timeInMillis = selectedMillis }
    val timePickerState =
      rememberTimePickerState(
        initialHour = cal.get(Calendar.HOUR_OF_DAY),
        initialMinute = cal.get(Calendar.MINUTE),
        is24Hour = use24HourFormat,
      )
    AlertDialog(
      onDismissRequest = { showTimePicker = false },
      title = { Text(stringResource(R.string.chip_add_time)) },
      text = { TimePicker(state = timePickerState) },
      confirmButton = {
        TextButton(
          onClick = {
            selectedMillis =
              DateTimeUtils.mergeLocalTime(
                baseDateMillis = selectedMillis,
                hour = timePickerState.hour,
                minute = timePickerState.minute,
              )
            showTimePicker = false
          },
          modifier = Modifier.testTag("reschedule_time_confirm"),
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
}
