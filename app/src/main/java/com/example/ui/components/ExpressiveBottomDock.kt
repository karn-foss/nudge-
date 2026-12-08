package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalNudgeThemeSpec

enum class AppDestination {
  HOME,
  SETTINGS,
}

@Composable
fun ExpressiveBottomDock(
  currentDestination: AppDestination,
  onSelectHome: () -> Unit,
  onNewReminder: () -> Unit,
  onSelectSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val themeSpec = LocalNudgeThemeSpec.current
  val addInteractionSource = remember { MutableInteractionSource() }
  val addPressed by addInteractionSource.collectIsPressedAsState()
  val addScale by
    animateFloatAsState(
      targetValue = if (addPressed) 0.91f else 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
      label = "dock_add_scale",
    )

  val dockShape =
    if (themeSpec.useRetroMonospaceMeta && themeSpec.cardCornerRadius <= 10.dp) {
      RoundedCornerShape(12.dp)
    } else {
      CircleShape
    }

  val dockColor =
    if (themeSpec.glassAlpha < 1f) {
      MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = (themeSpec.glassAlpha + 0.14f).coerceAtMost(0.94f))
    } else {
      MaterialTheme.colorScheme.surfaceContainerHigh
    }

  Box(
    modifier = modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 24.dp, vertical = 12.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = dockShape,
      color = dockColor,
      tonalElevation = if (themeSpec.glassAlpha < 1f) 0.dp else 4.dp,
      shadowElevation = if (themeSpec.cardBorderWidth >= 2.dp) 2.dp else 8.dp,
      border =
        BorderStroke(
          width = themeSpec.cardBorderWidth,
          color =
            themeSpec.customBorderColor
              ?: MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
        ),
      modifier = Modifier.testTag("expressive_bottom_dock"),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        DockNavIconButton(
          selected = currentDestination == AppDestination.HOME,
          selectedIcon = Icons.Rounded.Home,
          unselectedIcon = Icons.Outlined.Home,
          contentDescription = stringResource(R.string.nav_home),
          onClick = onSelectHome,
          modifier = Modifier.testTag("dock_home_button"),
        )

        Surface(
          shape = RoundedCornerShape(if (themeSpec.cardCornerRadius <= 10.dp) 10.dp else 22.dp),
          color = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
          shadowElevation = 3.dp,
          modifier =
            Modifier.size(width = 64.dp, height = 52.dp)
              .scale(addScale)
              .clip(RoundedCornerShape(22.dp))
              .clickable(
                interactionSource = addInteractionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onNewReminder,
              )
              .testTag("dock_new_reminder_button"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.Add,
              contentDescription = stringResource(R.string.action_new_reminder),
              modifier = Modifier.size(28.dp),
            )
          }
        }

        DockNavIconButton(
          selected = currentDestination == AppDestination.SETTINGS,
          selectedIcon = Icons.Rounded.Settings,
          unselectedIcon = Icons.Outlined.Settings,
          contentDescription = stringResource(R.string.nav_settings),
          onClick = onSelectSettings,
          modifier = Modifier.testTag("dock_settings_button"),
        )
      }
    }
  }
}

@Composable
private fun DockNavIconButton(
  selected: Boolean,
  selectedIcon: ImageVector,
  unselectedIcon: ImageVector,
  contentDescription: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val containerColor by
    animateColorAsState(
      targetValue =
        if (selected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
      label = "dock_pill_bg",
    )
  val iconTint by
    animateColorAsState(
      targetValue =
        if (selected) MaterialTheme.colorScheme.onSecondaryContainer
        else MaterialTheme.colorScheme.onSurfaceVariant,
      label = "dock_pill_tint",
    )
  val iconScale by
    animateFloatAsState(
      targetValue = if (selected) 1.08f else 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
      label = "dock_icon_scale",
    )

  Surface(
    shape = CircleShape,
    color = containerColor,
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .width(60.dp)
        .height(48.dp)
        .clip(CircleShape)
        .clickable(onClick = onClick),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Icon(
        imageVector = if (selected) selectedIcon else unselectedIcon,
        contentDescription = contentDescription,
        tint = iconTint,
        modifier = Modifier.size(24.dp).scale(iconScale),
      )
    }
  }
}
