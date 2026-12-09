package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CategoryColorOption
import com.example.data.CategoryDefaults
import com.example.data.CategoryEntity
import com.example.data.CategoryIconOption
import com.example.data.ReminderCategory
import com.example.data.ReminderEntity
import com.example.data.ReminderPriority
import com.example.data.RepeatInterval
import com.example.ui.DateTimeUtils
import com.example.ui.theme.LocalExpressiveAccents
import com.example.ui.theme.LocalNudgeThemeSpec
import androidx.compose.ui.text.font.FontFamily

@Composable
fun categoryIcon(category: ReminderCategory): ImageVector =
  when (category) {
    ReminderCategory.PERSONAL -> Icons.Rounded.PersonOutline
    ReminderCategory.WORK -> Icons.Rounded.WorkOutline
    ReminderCategory.HEALTH -> Icons.Rounded.FavoriteBorder
    ReminderCategory.ERRANDS -> Icons.Rounded.ShoppingBag
  }

fun categoryIcon(category: CategoryEntity): ImageVector =
  CategoryIconOption.fromKey(category.iconKey).icon

@Composable
fun categoryColors(category: ReminderCategory): Pair<Color, Color> {
  val accents = LocalExpressiveAccents.current
  return when (category) {
    ReminderCategory.PERSONAL ->
      MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
    ReminderCategory.WORK ->
      MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
    ReminderCategory.HEALTH ->
      MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
    ReminderCategory.ERRANDS -> accents.errandsContainer to MaterialTheme.colorScheme.onSurface
  }
}

fun categoryColors(category: CategoryEntity, isDark: Boolean): Pair<Color, Color> {
  val option = CategoryColorOption.fromKey(category.colorKey)
  return option.containerColor(isDark) to option.contentColor(isDark)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReminderCard(
  reminder: ReminderEntity,
  categoryEntity: CategoryEntity = CategoryDefaults.fallbackForId(reminder.effectiveCategoryId),
  use24HourFormat: Boolean = false,
  dayBounds: DateTimeUtils.DayBounds = DateTimeUtils.EMPTY_DAY_BOUNDS,
  onToggleComplete: () -> Unit,
  onTogglePin: () -> Unit,
  onClick: () -> Unit,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val dismissState =
    rememberSwipeToDismissBoxState(
      confirmValueChange = { value ->
        when (value) {
          SwipeToDismissBoxValue.StartToEnd -> {
            onToggleComplete()
            false
          }
          SwipeToDismissBoxValue.EndToStart -> {
            onDelete()
            true
          }
          SwipeToDismissBoxValue.Settled -> false
        }
      }
    )

  val themeSpec = LocalNudgeThemeSpec.current
  val cornerRadius =
    when {
      reminder.isCompleted -> themeSpec.completedCornerRadius
      reminder.isPinned -> themeSpec.pinnedCornerRadius
      else -> themeSpec.cardCornerRadius
    }
  val cardShape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }

  val baseCardColor =
    when {
      reminder.isCompleted -> MaterialTheme.colorScheme.surfaceContainerLow
      reminder.isPinned -> MaterialTheme.colorScheme.surfaceContainerHigh
      else -> MaterialTheme.colorScheme.surfaceContainerLowest
    }
  val cardColor =
    if (themeSpec.glassAlpha < 1f) baseCardColor.copy(alpha = themeSpec.glassAlpha)
    else baseCardColor

  val resolvedBounds =
    if (dayBounds.nowMillis > 0L) dayBounds else remember { DateTimeUtils.dayBounds() }

  val isOverdue =
    remember(reminder.dueAtMillis, reminder.hasTime, reminder.isCompleted, resolvedBounds) {
      DateTimeUtils.isOverdue(
        millis = reminder.dueAtMillis,
        hasTime = reminder.hasTime,
        isCompleted = reminder.isCompleted,
        bounds = resolvedBounds,
      )
    }

  val todayLabel = stringResource(R.string.label_today)
  val tomorrowLabel = stringResource(R.string.label_tomorrow)
  val dueLabel =
    remember(
      reminder.dueAtMillis,
      reminder.hasTime,
      use24HourFormat,
      todayLabel,
      tomorrowLabel,
      resolvedBounds,
    ) {
      reminder.dueAtMillis?.let { millis ->
        DateTimeUtils.formatDueLabel(
          millis = millis,
          hasTime = reminder.hasTime,
          todayLabel = todayLabel,
          tomorrowLabel = tomorrowLabel,
          use24Hour = use24HourFormat,
          bounds = resolvedBounds,
        )
      }
    }

  val repeatSummary =
    remember(
      reminder.repeatInterval,
      reminder.repeatDaysMask,
      reminder.repeatIntervalWeeks,
      reminder.repeatUntilWeeks,
      reminder.repeatIntervalMonths,
      reminder.repeatUntilMonths,
      reminder.repeatMonthlyLastDay,
      reminder.repeatUntilYears,
    ) {
      if (reminder.repeatInterval != RepeatInterval.NONE) formatRepeatSummary(reminder) else null
    }

  SwipeToDismissBox(
    state = dismissState,
    modifier = modifier.fillMaxWidth().testTag("reminder_card_${reminder.id}"),
    backgroundContent = {
      val direction = dismissState.dismissDirection
      if (direction != SwipeToDismissBoxValue.Settled) {
        val bgColor =
          when (direction) {
            SwipeToDismissBoxValue.StartToEnd -> MaterialTheme.colorScheme.tertiaryContainer
            SwipeToDismissBoxValue.EndToStart -> MaterialTheme.colorScheme.errorContainer
            SwipeToDismissBoxValue.Settled -> Color.Transparent
          }

        Box(
          modifier =
            Modifier.fillMaxSize()
              .clip(cardShape)
              .background(bgColor)
              .padding(horizontal = 24.dp),
          contentAlignment =
            if (direction == SwipeToDismissBoxValue.StartToEnd) Alignment.CenterStart
            else Alignment.CenterEnd,
        ) {
          if (direction == SwipeToDismissBoxValue.StartToEnd) {
            Icon(
              imageVector = Icons.Rounded.DoneAll,
              contentDescription = stringResource(R.string.cd_toggle_complete),
              tint = MaterialTheme.colorScheme.onTertiaryContainer,
            )
          } else {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = stringResource(R.string.action_delete),
              tint = MaterialTheme.colorScheme.onErrorContainer,
            )
          }
        }
      }
    },
  ) {
    Surface(
      shape = cardShape,
      color = cardColor,
      tonalElevation = if (reminder.isCompleted || themeSpec.glassAlpha < 1f) 0.dp else 1.dp,
      border =
        BorderStroke(
          width =
            if (reminder.isPinned && !reminder.isCompleted) (themeSpec.cardBorderWidth + 0.5.dp)
            else themeSpec.cardBorderWidth,
          color =
            when {
              isOverdue -> MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
              reminder.isPinned && !reminder.isCompleted ->
                MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
              themeSpec.customBorderColor != null -> themeSpec.customBorderColor
              else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
            },
        ),
      modifier = Modifier.fillMaxWidth().clip(cardShape).clickable(onClick = onClick),
    ) {
      val titleColor =
        if (reminder.isCompleted) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f)
        else MaterialTheme.colorScheme.onSurface
      val notesColor =
        if (reminder.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.62f)
        else MaterialTheme.colorScheme.onSurfaceVariant

      Row(
        modifier = Modifier.fillMaxWidth().padding(start = 10.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.Top,
      ) {
        ExpressiveCheckButton(
          checked = reminder.isCompleted,
          priority = reminder.priority,
          onClick = onToggleComplete,
          modifier = Modifier.testTag("reminder_check_${reminder.id}"),
        )

        Spacer(modifier = Modifier.width(4.dp))

        Column(modifier = Modifier.weight(1f).padding(top = 6.dp)) {
          Text(
            text = reminder.title,
            style =
              MaterialTheme.typography.titleMedium.copy(
                textDecoration =
                  if (reminder.isCompleted) TextDecoration.LineThrough else TextDecoration.None
              ),
            color = titleColor,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )

          if (reminder.notes.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = reminder.notes,
              style = MaterialTheme.typography.bodyMedium,
              color = notesColor,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            val (catBg, catFg) = categoryColors(categoryEntity, themeSpec.isDark)
            MetaChip(
              icon = categoryIcon(categoryEntity),
              label = categoryEntity.name,
              containerColor = catBg,
              contentColor = catFg,
              useMonospace = themeSpec.useRetroMonospaceMeta,
            )

            if (dueLabel != null) {
              MetaChip(
                icon = Icons.Rounded.Schedule,
                label = if (isOverdue) "${stringResource(R.string.label_overdue)} • $dueLabel" else dueLabel,
                containerColor =
                  if (isOverdue) MaterialTheme.colorScheme.errorContainer
                  else MaterialTheme.colorScheme.surfaceContainerHighest,
                contentColor =
                  if (isOverdue) MaterialTheme.colorScheme.onErrorContainer
                  else MaterialTheme.colorScheme.onSurface,
                useMonospace = themeSpec.useRetroMonospaceMeta,
              )
            }

            if (reminder.priority == ReminderPriority.HIGH && !reminder.isCompleted) {
              MetaChip(
                icon = Icons.Rounded.Flag,
                label = reminder.priority.label,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                useMonospace = themeSpec.useRetroMonospaceMeta,
              )
            }

            if (repeatSummary != null) {
              MetaChip(
                icon = Icons.Rounded.Repeat,
                label = repeatSummary,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                useMonospace = themeSpec.useRetroMonospaceMeta,
              )
            }
          }
        }

        if (!reminder.isCompleted) {
          IconButton(
            onClick = onTogglePin,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("reminder_pin_${reminder.id}"),
          ) {
            Icon(
              imageVector =
                if (reminder.isPinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
              contentDescription =
                stringResource(if (reminder.isPinned) R.string.action_unpin else R.string.action_pin),
              tint =
                if (reminder.isPinned) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ExpressiveCheckButton(
  checked: Boolean,
  priority: ReminderPriority,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val borderColor =
    when {
      checked -> MaterialTheme.colorScheme.tertiary
      priority == ReminderPriority.HIGH -> MaterialTheme.colorScheme.primary
      priority == ReminderPriority.MEDIUM -> MaterialTheme.colorScheme.secondary
      else -> MaterialTheme.colorScheme.outline
    }

  val fillColor by
    animateColorAsState(
      targetValue = if (checked) MaterialTheme.colorScheme.tertiary else Color.Transparent,
      label = "check_fill",
    )

  val checkShape = remember(checked) { RoundedCornerShape(if (checked) 14.dp else 10.dp) }

  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(CircleShape)
        .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier.size(26.dp)
          .clip(checkShape)
          .background(fillColor)
          .border(2.dp, borderColor, checkShape),
      contentAlignment = Alignment.Center,
    ) {
      if (checked) {
        Icon(
          imageVector = Icons.Rounded.Check,
          contentDescription = stringResource(R.string.cd_toggle_complete),
          tint = MaterialTheme.colorScheme.onTertiary,
          modifier = Modifier.size(16.dp),
        )
      }
    }
  }
}

@Composable
private fun MetaChip(
  icon: ImageVector,
  label: String,
  containerColor: Color,
  contentColor: Color,
  useMonospace: Boolean = false,
) {
  Row(
    modifier =
      Modifier.clip(CircleShape)
        .background(containerColor)
        .padding(horizontal = 9.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = contentColor,
      modifier = Modifier.size(13.dp),
    )
    Spacer(modifier = Modifier.width(4.dp))
    Text(
      text = label,
      style =
        if (useMonospace) {
          MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace)
        } else {
          MaterialTheme.typography.labelSmall
        },
      color = contentColor,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
