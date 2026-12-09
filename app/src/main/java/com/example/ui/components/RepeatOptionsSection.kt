package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ReminderEntity
import com.example.data.RepeatConfig
import com.example.data.RepeatInterval
import com.example.data.Weekday
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun formatRepeatSummary(reminder: ReminderEntity): String {
  return when (reminder.repeatInterval) {
    RepeatInterval.NONE -> ""
    RepeatInterval.DAILY -> {
      val mask = reminder.repeatDaysMask and Weekday.ALL_DAYS_MASK
      when (mask) {
        0, Weekday.ALL_DAYS_MASK -> "Daily"
        Weekday.WEEKDAYS_MASK -> "Weekdays"
        Weekday.WEEKENDS_MASK -> "Weekends"
        else -> Weekday.selectedDays(mask).joinToString(", ") { it.fullLabel }
      }
    }
    RepeatInterval.WEEKLY -> {
      val weeks = reminder.repeatIntervalWeeks.coerceAtLeast(1)
      val base = if (weeks == 1) "Weekly" else "Every $weeks wks"
      val until = reminder.repeatUntilWeeks
      if (until != null) "$base • ${until}w" else base
    }
    RepeatInterval.MONTHLY -> {
      val months = reminder.repeatIntervalMonths.coerceAtLeast(1)
      val base = if (months == 1) "Monthly" else "Every $months mos"
      val dayPart = if (reminder.repeatMonthlyLastDay) "$base (last day)" else base
      val until = reminder.repeatUntilMonths
      if (until != null) "$dayPart • ${until}m" else dayPart
    }
    RepeatInterval.YEARLY -> {
      val years = reminder.repeatUntilYears
      if (years != null) "Yearly • ${years}y" else "Yearly"
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RepeatOptionsSection(
  repeatConfig: RepeatConfig,
  onRepeatConfigChange: (RepeatConfig) -> Unit,
) {
  Text(
    text = stringResource(R.string.section_repeat),
    style = MaterialTheme.typography.labelLarge,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
  )
  Spacer(modifier = Modifier.height(8.dp))

  FlowRow(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    RepeatInterval.entries.forEach { interval ->
      FilterChip(
        selected = repeatConfig.interval == interval,
        onClick = {
          val updated =
            when (interval) {
              RepeatInterval.NONE -> repeatConfig.copy(interval = RepeatInterval.NONE)
              RepeatInterval.DAILY ->
                repeatConfig.copy(
                  interval = RepeatInterval.DAILY,
                  daysMask =
                    if ((repeatConfig.daysMask and Weekday.ALL_DAYS_MASK) == 0) {
                      Weekday.ALL_DAYS_MASK
                    } else {
                      repeatConfig.daysMask
                    },
                )
              RepeatInterval.WEEKLY ->
                repeatConfig.copy(
                  interval = RepeatInterval.WEEKLY,
                  intervalWeeks = repeatConfig.intervalWeeks.coerceAtLeast(1),
                )
              RepeatInterval.MONTHLY ->
                repeatConfig.copy(
                  interval = RepeatInterval.MONTHLY,
                  intervalMonths = repeatConfig.intervalMonths.coerceAtLeast(1),
                )
              RepeatInterval.YEARLY ->
                repeatConfig.copy(
                  interval = RepeatInterval.YEARLY,
                  untilYears =
                    if (repeatConfig.interval == RepeatInterval.YEARLY) {
                      repeatConfig.untilYears
                    } else {
                      3
                    },
                )
            }
          onRepeatConfigChange(updated)
        },
        leadingIcon =
          if (interval != RepeatInterval.NONE) {
            {
              Icon(
                imageVector = Icons.Rounded.Repeat,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            }
          } else null,
        label = { Text(interval.label) },
        shape = CircleShape,
        modifier = Modifier.testTag("editor_repeat_${interval.name.lowercase()}"),
      )
    }
  }

  AnimatedVisibility(
    visible =
      repeatConfig.interval == RepeatInterval.DAILY ||
        repeatConfig.interval == RepeatInterval.WEEKLY ||
        repeatConfig.interval == RepeatInterval.MONTHLY ||
        repeatConfig.interval == RepeatInterval.YEARLY
  ) {
    Surface(
      shape = MaterialTheme.shapes.large,
      color = MaterialTheme.colorScheme.surfaceContainer,
      modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        when (repeatConfig.interval) {
          RepeatInterval.DAILY -> DailyDaysPicker(repeatConfig, onRepeatConfigChange)
          RepeatInterval.WEEKLY -> WeeklySchedulePicker(repeatConfig, onRepeatConfigChange)
          RepeatInterval.MONTHLY -> MonthlySchedulePicker(repeatConfig, onRepeatConfigChange)
          RepeatInterval.YEARLY -> YearlyDurationPicker(repeatConfig, onRepeatConfigChange)
          else -> Unit
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DailyDaysPicker(
  repeatConfig: RepeatConfig,
  onRepeatConfigChange: (RepeatConfig) -> Unit,
) {
  Text(
    text = stringResource(R.string.repeat_daily_which_days),
    style = MaterialTheme.typography.labelLarge,
    color = MaterialTheme.colorScheme.onSurface,
  )

  FlowRow(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    FilterChip(
      selected = (repeatConfig.daysMask and Weekday.ALL_DAYS_MASK) == Weekday.ALL_DAYS_MASK,
      onClick = { onRepeatConfigChange(repeatConfig.copy(daysMask = Weekday.ALL_DAYS_MASK)) },
      label = { Text(stringResource(R.string.repeat_preset_every_day)) },
      shape = CircleShape,
      modifier = Modifier.testTag("repeat_days_all"),
    )
    FilterChip(
      selected = (repeatConfig.daysMask and Weekday.ALL_DAYS_MASK) == Weekday.WEEKDAYS_MASK,
      onClick = { onRepeatConfigChange(repeatConfig.copy(daysMask = Weekday.WEEKDAYS_MASK)) },
      label = { Text(stringResource(R.string.repeat_preset_weekdays)) },
      shape = CircleShape,
      modifier = Modifier.testTag("repeat_days_weekdays"),
    )
    FilterChip(
      selected = (repeatConfig.daysMask and Weekday.ALL_DAYS_MASK) == Weekday.WEEKENDS_MASK,
      onClick = { onRepeatConfigChange(repeatConfig.copy(daysMask = Weekday.WEEKENDS_MASK)) },
      label = { Text(stringResource(R.string.repeat_preset_weekends)) },
      shape = CircleShape,
      modifier = Modifier.testTag("repeat_days_weekends"),
    )
  }

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Weekday.entries.forEach { day ->
      val selected = Weekday.isSelected(repeatConfig.daysMask, day)
      Surface(
        shape = CircleShape,
        color =
          if (selected) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.surfaceContainerHighest,
        border =
          if (selected) null
          else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier =
          Modifier.size(40.dp)
            .clip(CircleShape)
            .clickable {
              onRepeatConfigChange(
                repeatConfig.copy(daysMask = Weekday.toggle(repeatConfig.daysMask, day))
              )
            }
            .semantics { contentDescription = day.fullLabel }
            .testTag("repeat_day_${day.name.lowercase()}"),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Text(
            text = day.shortLabel,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color =
              if (selected) MaterialTheme.colorScheme.onPrimary
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WeeklySchedulePicker(
  repeatConfig: RepeatConfig,
  onRepeatConfigChange: (RepeatConfig) -> Unit,
) {
  val currentInterval = repeatConfig.intervalWeeks.coerceAtLeast(1)
  Text(
    text = stringResource(R.string.repeat_weekly_every_label),
    style = MaterialTheme.typography.labelLarge,
    color = MaterialTheme.colorScheme.onSurface,
  )

  FlowRow(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    listOf(1, 2, 3, 5).forEach { weeks ->
      FilterChip(
        selected = currentInterval == weeks,
        onClick = { onRepeatConfigChange(repeatConfig.copy(intervalWeeks = weeks)) },
        label = {
          Text(
            if (weeks == 1) stringResource(R.string.repeat_every_1_week)
            else stringResource(R.string.repeat_every_n_weeks, weeks)
          )
        },
        shape = CircleShape,
        modifier = Modifier.testTag("repeat_every_${weeks}_weeks"),
      )
    }
  }

  WeekStepperRow(
    label =
      if (currentInterval == 1) stringResource(R.string.repeat_every_1_week)
      else stringResource(R.string.repeat_every_n_weeks, currentInterval),
    canDecrease = currentInterval > 1,
    canIncrease = currentInterval < 52,
    onDecrease = {
      onRepeatConfigChange(repeatConfig.copy(intervalWeeks = (currentInterval - 1).coerceAtLeast(1)))
    },
    onIncrease = {
      onRepeatConfigChange(repeatConfig.copy(intervalWeeks = (currentInterval + 1).coerceAtMost(52)))
    },
    testTagPrefix = "repeat_interval_weeks",
  )

  Spacer(modifier = Modifier.height(2.dp))

  Text(
    text = stringResource(R.string.repeat_weekly_until_label),
    style = MaterialTheme.typography.labelLarge,
    color = MaterialTheme.colorScheme.onSurface,
  )

  FlowRow(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    FilterChip(
      selected = repeatConfig.untilWeeks == null,
      onClick = { onRepeatConfigChange(repeatConfig.copy(untilWeeks = null)) },
      label = { Text(stringResource(R.string.repeat_no_limit)) },
      shape = CircleShape,
      modifier = Modifier.testTag("repeat_until_forever"),
    )
    listOf(4, 8, 12).forEach { weeks ->
      FilterChip(
        selected = repeatConfig.untilWeeks == weeks,
        onClick = { onRepeatConfigChange(repeatConfig.copy(untilWeeks = weeks)) },
        label = { Text(stringResource(R.string.repeat_until_n_weeks, weeks)) },
        shape = CircleShape,
        modifier = Modifier.testTag("repeat_until_${weeks}_weeks"),
      )
    }
  }

  val untilWeeksValue = repeatConfig.untilWeeks ?: 0
  WeekStepperRow(
    label =
      if (repeatConfig.untilWeeks == null) stringResource(R.string.repeat_until_custom_prompt)
      else if (untilWeeksValue == 1) stringResource(R.string.repeat_until_1_week)
      else stringResource(R.string.repeat_until_n_weeks, untilWeeksValue),
    canDecrease = untilWeeksValue > 1,
    canIncrease = untilWeeksValue < 104,
    onDecrease = {
      val next = (untilWeeksValue - 1).coerceAtLeast(1)
      onRepeatConfigChange(repeatConfig.copy(untilWeeks = next))
    },
    onIncrease = {
      val next = if (untilWeeksValue <= 0) 2 else (untilWeeksValue + 1).coerceAtMost(104)
      onRepeatConfigChange(repeatConfig.copy(untilWeeks = next))
    },
    testTagPrefix = "repeat_until_weeks",
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MonthlySchedulePicker(
  repeatConfig: RepeatConfig,
  onRepeatConfigChange: (RepeatConfig) -> Unit,
) {
  val currentInterval = repeatConfig.intervalMonths.coerceAtLeast(1)
  Text(
    text = stringResource(R.string.repeat_monthly_every_label),
    style = MaterialTheme.typography.labelLarge,
    color = MaterialTheme.colorScheme.onSurface,
  )

  FlowRow(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    listOf(1, 2, 3, 6).forEach { months ->
      FilterChip(
        selected = currentInterval == months,
        onClick = { onRepeatConfigChange(repeatConfig.copy(intervalMonths = months)) },
        label = {
          Text(
            if (months == 1) stringResource(R.string.repeat_every_1_month)
            else stringResource(R.string.repeat_every_n_months, months)
          )
        },
        shape = CircleShape,
        modifier = Modifier.testTag("repeat_every_${months}_months"),
      )
    }
  }

  WeekStepperRow(
    label =
      if (currentInterval == 1) stringResource(R.string.repeat_every_1_month)
      else stringResource(R.string.repeat_every_n_months, currentInterval),
    canDecrease = currentInterval > 1,
    canIncrease = currentInterval < 24,
    onDecrease = {
      onRepeatConfigChange(
        repeatConfig.copy(intervalMonths = (currentInterval - 1).coerceAtLeast(1))
      )
    },
    onIncrease = {
      onRepeatConfigChange(
        repeatConfig.copy(intervalMonths = (currentInterval + 1).coerceAtMost(24))
      )
    },
    testTagPrefix = "repeat_interval_months",
  )

  Text(
    text = stringResource(R.string.repeat_monthly_day_label),
    style = MaterialTheme.typography.labelLarge,
    color = MaterialTheme.colorScheme.onSurface,
  )

  FlowRow(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    FilterChip(
      selected = !repeatConfig.monthlyLastDay,
      onClick = { onRepeatConfigChange(repeatConfig.copy(monthlyLastDay = false)) },
      label = { Text(stringResource(R.string.repeat_monthly_same_date)) },
      shape = CircleShape,
      modifier = Modifier.testTag("repeat_monthly_same_date"),
    )
    FilterChip(
      selected = repeatConfig.monthlyLastDay,
      onClick = { onRepeatConfigChange(repeatConfig.copy(monthlyLastDay = true)) },
      label = { Text(stringResource(R.string.repeat_monthly_last_day)) },
      shape = CircleShape,
      modifier = Modifier.testTag("repeat_monthly_last_day"),
    )
  }

  Text(
    text = stringResource(R.string.repeat_monthly_until_label),
    style = MaterialTheme.typography.labelLarge,
    color = MaterialTheme.colorScheme.onSurface,
  )

  FlowRow(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    FilterChip(
      selected = repeatConfig.untilMonths == null,
      onClick = { onRepeatConfigChange(repeatConfig.copy(untilMonths = null)) },
      label = { Text(stringResource(R.string.repeat_no_limit)) },
      shape = CircleShape,
      modifier = Modifier.testTag("repeat_until_months_forever"),
    )
    listOf(3, 6, 12).forEach { months ->
      FilterChip(
        selected = repeatConfig.untilMonths == months,
        onClick = { onRepeatConfigChange(repeatConfig.copy(untilMonths = months)) },
        label = { Text(stringResource(R.string.repeat_until_n_months, months)) },
        shape = CircleShape,
        modifier = Modifier.testTag("repeat_until_${months}_months"),
      )
    }
  }

  val untilMonthsValue = repeatConfig.untilMonths ?: 0
  WeekStepperRow(
    label =
      if (repeatConfig.untilMonths == null) stringResource(R.string.repeat_until_custom_month_prompt)
      else if (untilMonthsValue == 1) stringResource(R.string.repeat_until_1_month)
      else stringResource(R.string.repeat_until_n_months, untilMonthsValue),
    canDecrease = untilMonthsValue > 1,
    canIncrease = untilMonthsValue < 60,
    onDecrease = {
      val next = (untilMonthsValue - 1).coerceAtLeast(1)
      onRepeatConfigChange(repeatConfig.copy(untilMonths = next))
    },
    onIncrease = {
      val next = if (untilMonthsValue <= 0) 2 else (untilMonthsValue + 1).coerceAtMost(60)
      onRepeatConfigChange(repeatConfig.copy(untilMonths = next))
    },
    testTagPrefix = "repeat_until_months",
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun YearlyDurationPicker(
  repeatConfig: RepeatConfig,
  onRepeatConfigChange: (RepeatConfig) -> Unit,
) {
  Text(
    text = stringResource(R.string.repeat_yearly_until_label),
    style = MaterialTheme.typography.labelLarge,
    color = MaterialTheme.colorScheme.onSurface,
  )

  FlowRow(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    listOf(1, 2, 3, 5).forEach { years ->
      FilterChip(
        selected = repeatConfig.untilYears == years,
        onClick = { onRepeatConfigChange(repeatConfig.copy(untilYears = years)) },
        label = {
          Text(
            if (years == 1) stringResource(R.string.repeat_until_1_year)
            else stringResource(R.string.repeat_until_n_years, years)
          )
        },
        shape = CircleShape,
        modifier = Modifier.testTag("repeat_yearly_${years}_years"),
      )
    }
    FilterChip(
      selected = repeatConfig.untilYears == null,
      onClick = { onRepeatConfigChange(repeatConfig.copy(untilYears = null)) },
      label = { Text(stringResource(R.string.repeat_no_limit)) },
      shape = CircleShape,
      modifier = Modifier.testTag("repeat_yearly_forever"),
    )
  }

  val yearsLimit = repeatConfig.untilYears
  if (yearsLimit != null && yearsLimit > 0) {
    val formattedEndDate =
      remember(yearsLimit) {
        val endDateMillis =
          Calendar.getInstance()
            .apply { add(Calendar.YEAR, yearsLimit) }
            .timeInMillis
        SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(endDateMillis))
      }
    Text(
      text = stringResource(R.string.repeat_until_date_preview, formattedEndDate),
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.primary,
    )
  }
}

@Composable
private fun WeekStepperRow(
  label: String,
  canDecrease: Boolean,
  canIncrease: Boolean,
  onDecrease: () -> Unit,
  onIncrease: () -> Unit,
  testTagPrefix: String,
) {
  Surface(
    shape = CircleShape,
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      IconButton(
        onClick = onDecrease,
        enabled = canDecrease,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("${testTagPrefix}_dec"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Remove,
          contentDescription = stringResource(R.string.cd_decrease),
        )
      }
      Text(
        text = label,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      IconButton(
        onClick = onIncrease,
        enabled = canIncrease,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("${testTagPrefix}_inc"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Add,
          contentDescription = stringResource(R.string.cd_increase),
        )
      }
    }
  }
}
