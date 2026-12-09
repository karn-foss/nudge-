package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.ClearAll
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.FilterListOff
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemColors
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CategoryColorOption
import com.example.data.CategoryEntity
import com.example.data.ReminderFilter
import com.example.data.ReminderPriority
import com.example.ui.ReminderCounts
import com.example.ui.theme.LocalNudgeThemeSpec

@Composable
fun RemindersDrawerSheet(
  isPermanent: Boolean,
  isContentMounted: Boolean = true,
  categories: List<CategoryEntity>,
  counts: ReminderCounts,
  selectedFilter: ReminderFilter,
  selectedCategoryId: String?,
  selectedPriority: ReminderPriority?,
  hasActiveFilters: Boolean,
  onSelectFilter: (ReminderFilter) -> Unit,
  onSelectCategoryId: (String?) -> Unit,
  onEditCategory: (CategoryEntity) -> Unit,
  onCreateCategory: () -> Unit,
  onSelectPriority: (ReminderPriority?) -> Unit,
  onClearAllFilters: () -> Unit,
  onCloseDrawer: () -> Unit,
) {
  if (isPermanent) {
    PermanentDrawerSheet(
      drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
      modifier = Modifier.width(304.dp),
    ) {
      DrawerBody(
        categories = categories,
        counts = counts,
        selectedFilter = selectedFilter,
        selectedCategoryId = selectedCategoryId,
        selectedPriority = selectedPriority,
        hasActiveFilters = hasActiveFilters,
        onSelectFilter = onSelectFilter,
        onSelectCategoryId = onSelectCategoryId,
        onEditCategory = onEditCategory,
        onCreateCategory = onCreateCategory,
        onSelectPriority = onSelectPriority,
        onClearAllFilters = onClearAllFilters,
        onCloseDrawer = onCloseDrawer,
      )
    }
  } else {
    ModalDrawerSheet(
      drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
      drawerShape = MaterialTheme.shapes.extraLarge,
      modifier = Modifier.width(316.dp),
    ) {
      if (isContentMounted) {
        DrawerBody(
          categories = categories,
          counts = counts,
          selectedFilter = selectedFilter,
          selectedCategoryId = selectedCategoryId,
          selectedPriority = selectedPriority,
          hasActiveFilters = hasActiveFilters,
          onSelectFilter = onSelectFilter,
          onSelectCategoryId = onSelectCategoryId,
          onEditCategory = onEditCategory,
          onCreateCategory = onCreateCategory,
          onSelectPriority = onSelectPriority,
          onClearAllFilters = onClearAllFilters,
          onCloseDrawer = onCloseDrawer,
        )
      }
    }
  }
}

@Composable
private fun DrawerBody(
  categories: List<CategoryEntity>,
  counts: ReminderCounts,
  selectedFilter: ReminderFilter,
  selectedCategoryId: String?,
  selectedPriority: ReminderPriority?,
  hasActiveFilters: Boolean,
  onSelectFilter: (ReminderFilter) -> Unit,
  onSelectCategoryId: (String?) -> Unit,
  onEditCategory: (CategoryEntity) -> Unit,
  onCreateCategory: () -> Unit,
  onSelectPriority: (ReminderPriority?) -> Unit,
  onClearAllFilters: () -> Unit,
  onCloseDrawer: () -> Unit,
) {
  val drawerColors = unifiedDrawerItemColors()
  val isDark = LocalNudgeThemeSpec.current.isDark

  Column(
    modifier =
      Modifier.fillMaxHeight()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 14.dp, vertical = 18.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.width(6.dp))
          Box(
            modifier =
              Modifier.size(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary)
          )
        }
        Text(
          text = stringResource(R.string.drawer_subtitle),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      if (hasActiveFilters) {
        TextButton(
          onClick = {
            onClearAllFilters()
            onCloseDrawer()
          },
          modifier = Modifier.testTag("drawer_reset_filters"),
        ) {
          Icon(
            imageVector = Icons.Rounded.FilterListOff,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(stringResource(R.string.action_reset_filters))
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    DrawerSectionHeader(title = stringResource(R.string.drawer_section_due_date))

    DueDateDrawerItem(
      filter = ReminderFilter.ALL,
      label = ReminderFilter.ALL.label,
      icon = Icons.Rounded.Inbox,
      count = counts.allActive,
      selected = selectedFilter == ReminderFilter.ALL,
      colors = drawerColors,
      onClick = {
        onSelectFilter(ReminderFilter.ALL)
        onCloseDrawer()
      },
    )
    DueDateDrawerItem(
      filter = ReminderFilter.TODAY,
      label = ReminderFilter.TODAY.label,
      icon = Icons.Rounded.Today,
      count = counts.todayActive,
      selected = selectedFilter == ReminderFilter.TODAY,
      colors = drawerColors,
      onClick = {
        onSelectFilter(ReminderFilter.TODAY)
        onCloseDrawer()
      },
    )
    DueDateDrawerItem(
      filter = ReminderFilter.OVERDUE,
      label = ReminderFilter.OVERDUE.label,
      icon = Icons.Rounded.WarningAmber,
      count = counts.overdueActive,
      selected = selectedFilter == ReminderFilter.OVERDUE,
      badgeError = counts.overdueActive > 0,
      colors = drawerColors,
      onClick = {
        onSelectFilter(ReminderFilter.OVERDUE)
        onCloseDrawer()
      },
    )
    DueDateDrawerItem(
      filter = ReminderFilter.UPCOMING,
      label = ReminderFilter.UPCOMING.label,
      icon = Icons.Rounded.CalendarMonth,
      count = counts.upcomingActive,
      selected = selectedFilter == ReminderFilter.UPCOMING,
      colors = drawerColors,
      onClick = {
        onSelectFilter(ReminderFilter.UPCOMING)
        onCloseDrawer()
      },
    )
    DueDateDrawerItem(
      filter = ReminderFilter.NO_DUE_DATE,
      label = stringResource(R.string.filter_no_due_date_label),
      icon = Icons.Rounded.EventBusy,
      count = counts.noDueDateActive,
      selected = selectedFilter == ReminderFilter.NO_DUE_DATE,
      colors = drawerColors,
      onClick = {
        onSelectFilter(ReminderFilter.NO_DUE_DATE)
        onCloseDrawer()
      },
    )
    DueDateDrawerItem(
      filter = ReminderFilter.COMPLETED,
      label = ReminderFilter.COMPLETED.label,
      icon = Icons.Rounded.CheckCircleOutline,
      count = counts.completed,
      selected = selectedFilter == ReminderFilter.COMPLETED,
      colors = drawerColors,
      onClick = {
        onSelectFilter(ReminderFilter.COMPLETED)
        onCloseDrawer()
      },
    )

    HorizontalDivider(
      modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
      color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
    )

    DrawerSectionHeader(title = stringResource(R.string.drawer_section_category))

    NavigationDrawerItem(
      selected = selectedCategoryId == null,
      onClick = {
        onSelectCategoryId(null)
        onCloseDrawer()
      },
      icon = { Icon(Icons.Rounded.ClearAll, contentDescription = null) },
      label = { Text(stringResource(R.string.drawer_all_categories)) },
      badge = { CountBadge(count = counts.allActive, selected = selectedCategoryId == null) },
      shape = CircleShape,
      colors = drawerColors,
      modifier = Modifier.padding(vertical = 2.dp).testTag("drawer_category_all"),
    )

    categories.forEach { category ->
      val isSelected = selectedCategoryId == category.id
      val count = counts.categoryCountsById[category.id] ?: 0
      val colorOpt = CategoryColorOption.fromKey(category.colorKey)
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        NavigationDrawerItem(
          selected = isSelected,
          onClick = {
            onSelectCategoryId(category.id)
            onCloseDrawer()
          },
          icon = {
            Icon(
              imageVector = categoryIcon(category),
              contentDescription = null,
              tint =
                if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                else if (isDark) colorOpt.contentColor(true)
                else colorOpt.swatchColor,
            )
          },
          label = {
            Text(
              text = category.name,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
          badge = { CountBadge(count = count, selected = isSelected) },
          shape = CircleShape,
          colors = drawerColors,
          modifier =
            Modifier.weight(1f).testTag("drawer_category_${category.id.lowercase()}"),
        )
        IconButton(
          onClick = { onEditCategory(category) },
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .testTag("drawer_edit_category_${category.id.lowercase()}"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Edit,
            contentDescription = stringResource(R.string.action_edit_category),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }

    NavigationDrawerItem(
      selected = false,
      onClick = onCreateCategory,
      icon = {
        Icon(
          imageVector = Icons.Rounded.Add,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
      },
      label = {
        Text(
          text = stringResource(R.string.action_new_category),
          color = MaterialTheme.colorScheme.primary,
        )
      },
      shape = CircleShape,
      colors = drawerColors,
      modifier = Modifier.padding(vertical = 2.dp).testTag("drawer_new_category"),
    )

    HorizontalDivider(
      modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
      color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
    )

    DrawerSectionHeader(title = stringResource(R.string.drawer_section_priority))

    NavigationDrawerItem(
      selected = selectedPriority == null,
      onClick = {
        onSelectPriority(null)
        onCloseDrawer()
      },
      icon = { Icon(Icons.Rounded.ClearAll, contentDescription = null) },
      label = { Text(stringResource(R.string.drawer_all_priorities)) },
      badge = { CountBadge(count = counts.allActive, selected = selectedPriority == null) },
      shape = CircleShape,
      colors = drawerColors,
      modifier = Modifier.padding(vertical = 2.dp).testTag("drawer_priority_all"),
    )

    listOf(ReminderPriority.HIGH, ReminderPriority.MEDIUM, ReminderPriority.LOW).forEach { priority ->
      val isSelected = selectedPriority == priority
      val count = counts.priorityCounts[priority] ?: 0
      NavigationDrawerItem(
        selected = isSelected,
        onClick = {
          onSelectPriority(priority)
          onCloseDrawer()
        },
        icon = {
          Icon(
            imageVector = Icons.Rounded.Flag,
            contentDescription = null,
          )
        },
        label = { Text(priority.label) },
        badge = { CountBadge(count = count, selected = isSelected) },
        shape = CircleShape,
        colors = drawerColors,
        modifier =
          Modifier.padding(vertical = 2.dp).testTag("drawer_priority_${priority.name.lowercase()}"),
      )
    }

    Spacer(modifier = Modifier.height(16.dp))
  }
}

@Composable
private fun DrawerSectionHeader(title: String) {
  Text(
    text = title,
    style = MaterialTheme.typography.labelLarge,
    color = MaterialTheme.colorScheme.primary,
    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
  )
}

@Composable
private fun unifiedDrawerItemColors(): NavigationDrawerItemColors =
  NavigationDrawerItemDefaults.colors(
    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
    selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
    selectedBadgeColor = MaterialTheme.colorScheme.onPrimaryContainer,
    unselectedContainerColor = Color.Transparent,
    unselectedTextColor = MaterialTheme.colorScheme.onSurface,
    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
    unselectedBadgeColor = MaterialTheme.colorScheme.onSurfaceVariant,
  )

@Composable
private fun DueDateDrawerItem(
  filter: ReminderFilter,
  label: String,
  icon: ImageVector,
  count: Int,
  selected: Boolean,
  badgeError: Boolean = false,
  colors: NavigationDrawerItemColors,
  onClick: () -> Unit,
) {
  NavigationDrawerItem(
    selected = selected,
    onClick = onClick,
    icon = {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint =
          when {
            selected -> MaterialTheme.colorScheme.onPrimaryContainer
            badgeError -> MaterialTheme.colorScheme.error
            else -> MaterialTheme.colorScheme.onSurfaceVariant
          },
      )
    },
    label = { Text(label) },
    badge = { CountBadge(count = count, selected = selected, isError = badgeError) },
    shape = CircleShape,
    colors = colors,
    modifier = Modifier.padding(vertical = 2.dp).testTag("drawer_date_${filter.name.lowercase()}"),
  )
}

@Composable
private fun CountBadge(count: Int, selected: Boolean = false, isError: Boolean = false) {
  if (count > 0) {
    val bgColor =
      when {
        isError && !selected -> MaterialTheme.colorScheme.errorContainer
        selected -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.surfaceContainerHighest
      }
    val fgColor =
      when {
        isError && !selected -> MaterialTheme.colorScheme.onErrorContainer
        selected -> MaterialTheme.colorScheme.onPrimary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
      }
    Box(
      modifier =
        Modifier.clip(CircleShape)
          .background(bgColor)
          .padding(horizontal = 8.dp, vertical = 2.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = count.toString(),
        style = MaterialTheme.typography.labelMedium,
        color = fgColor,
      )
    }
  }
}
