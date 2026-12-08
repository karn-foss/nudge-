package com.example.ui.components

import android.Manifest
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ThemeMode
import com.example.data.ThemeStyle
import com.example.notifications.ReminderNotificationHelper
import com.example.ui.theme.LocalNudgeThemeSpec
import com.example.ui.theme.colorSchemeForStyle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
  themeMode: ThemeMode,
  themeStyle: ThemeStyle,
  use24HourFormat: Boolean,
  dynamicColorEnabled: Boolean,
  completedCount: Int,
  totalRemindersCount: Int,
  onSelectThemeMode: (ThemeMode) -> Unit,
  onSelectThemeStyle: (ThemeStyle) -> Unit,
  onToggle24HourFormat: (Boolean) -> Unit,
  onToggleDynamicColor: (Boolean) -> Unit,
  onSendTestNotification: () -> Unit,
  onNotificationPermissionDenied: () -> Unit,
  onClearCompleted: () -> Unit,
  onExportBackup: (Uri) -> Unit,
  onRestoreBackup: (Uri) -> Unit,
  onNavigateHome: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onNavigateHome)

  val context = LocalContext.current
  val themeSpec = LocalNudgeThemeSpec.current
  val exactAlarmsAllowed = ReminderNotificationHelper.canScheduleExactAlarms(context)

  val testNotificationPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      if (granted) {
        onSendTestNotification()
      } else {
        onNotificationPermissionDenied()
      }
    }

  val exportBackupLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
      if (uri != null) {
        onExportBackup(uri)
      }
    }

  val restoreBackupLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) {
        onRestoreBackup(uri)
      }
    }

  val cardColor =
    if (themeSpec.glassAlpha < 1f) {
      MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = themeSpec.glassAlpha)
    } else {
      MaterialTheme.colorScheme.surfaceContainerLow
    }
  val cardBorder =
    themeSpec.customBorderColor?.let { BorderStroke(themeSpec.cardBorderWidth, it) }

  LazyColumn(
    modifier = modifier.widthIn(max = 680.dp).fillMaxSize().testTag("settings_screen"),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color =
          if (themeSpec.glassAlpha < 1f) {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = (themeSpec.glassAlpha + 0.12f).coerceAtMost(0.92f))
          } else {
            MaterialTheme.colorScheme.secondaryContainer
          },
        border = cardBorder,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(20.dp)) {
          Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = stringResource(R.string.settings_about_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
          )
        }
      }
    }

    item {
      Surface(
        shape = MaterialTheme.shapes.large,
        color = cardColor,
        tonalElevation = if (themeSpec.glassAlpha < 1f) 0.dp else 1.dp,
        border = cardBorder,
        modifier = Modifier.fillMaxWidth().testTag("settings_theme_style_card"),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.ColorLens,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column {
              Text(
                text = stringResource(R.string.settings_theme_style_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = stringResource(R.string.settings_theme_style_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          val styleRows = ThemeStyle.entries.chunked(2)
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            styleRows.forEach { pair ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                pair.forEach { styleOption ->
                  ThemeStylePreviewTile(
                    style = styleOption,
                    selected = themeStyle == styleOption,
                    isDark = themeSpec.isDark,
                    onClick = { onSelectThemeStyle(styleOption) },
                    modifier = Modifier.weight(1f),
                  )
                }
              }
            }
          }
        }
      }
    }

    item {
      Surface(
        shape = MaterialTheme.shapes.large,
        color = cardColor,
        tonalElevation = if (themeSpec.glassAlpha < 1f) 0.dp else 1.dp,
        border = cardBorder,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector =
                when (themeMode) {
                  ThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto
                  ThemeMode.LIGHT -> Icons.Rounded.LightMode
                  ThemeMode.DARK -> Icons.Rounded.DarkMode
                },
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column {
              Text(
                text = stringResource(R.string.settings_theme_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = stringResource(R.string.settings_theme_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          val themeOptions =
            listOf(
              Triple(ThemeMode.SYSTEM, R.string.settings_theme_system, Icons.Rounded.BrightnessAuto),
              Triple(ThemeMode.LIGHT, R.string.settings_theme_light, Icons.Rounded.LightMode),
              Triple(ThemeMode.DARK, R.string.settings_theme_dark, Icons.Rounded.DarkMode),
            )
          SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            themeOptions.forEachIndexed { index, (mode, labelRes, icon) ->
              SegmentedButton(
                selected = themeMode == mode,
                onClick = { onSelectThemeMode(mode) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = themeOptions.size),
                icon = {
                  SegmentedButtonDefaults.Icon(active = themeMode == mode) {
                    Icon(
                      imageVector = icon,
                      contentDescription = null,
                      modifier = Modifier.size(SegmentedButtonDefaults.IconSize),
                    )
                  }
                },
                modifier = Modifier.testTag("settings_theme_${mode.name.lowercase()}"),
              ) {
                Text(stringResource(labelRes))
              }
            }
          }
        }
      }
    }

    item {
      Surface(
        shape = MaterialTheme.shapes.large,
        color = cardColor,
        tonalElevation = if (themeSpec.glassAlpha < 1f) 0.dp else 1.dp,
        border = cardBorder,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.Schedule,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column {
              Text(
                text = stringResource(R.string.settings_time_format_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text =
                  stringResource(
                    if (use24HourFormat) R.string.settings_time_format_desc_24h
                    else R.string.settings_time_format_desc_12h
                  ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
              selected = !use24HourFormat,
              onClick = { onToggle24HourFormat(false) },
              shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
              modifier = Modifier.testTag("settings_time_format_12h"),
            ) {
              Text(stringResource(R.string.settings_time_format_12h))
            }
            SegmentedButton(
              selected = use24HourFormat,
              onClick = { onToggle24HourFormat(true) },
              shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
              modifier = Modifier.testTag("settings_time_format_24h"),
            ) {
              Text(stringResource(R.string.settings_time_format_24h))
            }
          }
        }
      }
    }

    item {
      Surface(
        shape = MaterialTheme.shapes.large,
        color = cardColor,
        tonalElevation = if (themeSpec.glassAlpha < 1f) 0.dp else 1.dp,
        border = cardBorder,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.Palette,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column {
              Text(
                text = stringResource(R.string.settings_dynamic_color_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = stringResource(R.string.settings_dynamic_color_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          Spacer(modifier = Modifier.width(12.dp))
          Switch(
            checked = dynamicColorEnabled,
            onCheckedChange = onToggleDynamicColor,
            modifier = Modifier.testTag("settings_dynamic_color_switch"),
          )
        }
      }
    }

    item {
      Surface(
        shape = MaterialTheme.shapes.large,
        color = cardColor,
        tonalElevation = if (themeSpec.glassAlpha < 1f) 0.dp else 1.dp,
        border = cardBorder,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.Alarm,
              contentDescription = null,
              tint =
                if (exactAlarmsAllowed) MaterialTheme.colorScheme.tertiary
                else MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.settings_exact_alarm_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text =
                  stringResource(
                    if (exactAlarmsAllowed) R.string.settings_exact_alarm_enabled
                    else R.string.settings_exact_alarm_disabled
                  ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          if (!exactAlarmsAllowed) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
              onClick = { ReminderNotificationHelper.openExactAlarmSettings(context) },
              shape = CircleShape,
              modifier = Modifier.fillMaxWidth().testTag("settings_exact_alarm_button"),
            ) {
              Text(stringResource(R.string.action_enable))
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
          OutlinedButton(
            onClick = {
              if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !ReminderNotificationHelper.hasNotificationPermission(context)
              ) {
                testNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
              } else {
                onSendTestNotification()
              }
            },
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth().testTag("settings_test_notification_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.NotificationsActive,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.action_send_test_notification))
          }
        }
      }
    }

    item {
      Surface(
        shape = MaterialTheme.shapes.large,
        color = cardColor,
        tonalElevation = if (themeSpec.glassAlpha < 1f) 0.dp else 1.dp,
        border = cardBorder,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
          Text(
            text = stringResource(R.string.action_clear_completed),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = stringResource(R.string.settings_clear_completed_desc),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(12.dp))
          OutlinedButton(
            onClick = onClearCompleted,
            enabled = completedCount > 0,
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth().testTag("settings_clear_completed_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteSweep,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("${stringResource(R.string.action_clear_completed)} ($completedCount)")
          }
        }
      }
    }

    item {
      Surface(
        shape = MaterialTheme.shapes.large,
        color = cardColor,
        tonalElevation = if (themeSpec.glassAlpha < 1f) 0.dp else 1.dp,
        border = cardBorder,
        modifier = Modifier.fillMaxWidth().testTag("settings_storage_backup_card"),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.Save,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
              text = stringResource(R.string.settings_storage_title),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = stringResource(R.string.settings_storage_desc, totalRemindersCount),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(12.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedButton(
              onClick = { exportBackupLauncher.launch("nudge-backup.json") },
              shape = CircleShape,
              modifier = Modifier.weight(1f).testTag("settings_export_backup_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.FileUpload,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(stringResource(R.string.action_export_backup))
            }
            OutlinedButton(
              onClick = { restoreBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
              shape = CircleShape,
              modifier = Modifier.weight(1f).testTag("settings_restore_backup_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.FileDownload,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(stringResource(R.string.action_restore_backup))
            }
          }
        }
      }
    }

    item {
      Surface(
        shape = MaterialTheme.shapes.large,
        color = cardColor,
        tonalElevation = if (themeSpec.glassAlpha < 1f) 0.dp else 1.dp,
        border = cardBorder,
        modifier = Modifier.fillMaxWidth().testTag("settings_about_app_card"),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.Security,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.tertiary,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
              text = stringResource(R.string.settings_about_title),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = stringResource(R.string.settings_about_app_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(12.dp))
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            InfoPill(
              icon = Icons.Rounded.WifiOff,
              label = stringResource(R.string.badge_no_internet),
              containerColor = MaterialTheme.colorScheme.tertiaryContainer,
              contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            InfoPill(
              icon = Icons.Rounded.Code,
              label = stringResource(R.string.badge_foss),
              containerColor = MaterialTheme.colorScheme.secondaryContainer,
              contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            InfoPill(
              icon = Icons.Rounded.Lock,
              label = stringResource(R.string.badge_on_device),
              containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
              contentColor = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }
    }

    item {
      Surface(
        shape = MaterialTheme.shapes.large,
        color = cardColor,
        tonalElevation = if (themeSpec.glassAlpha < 1f) 0.dp else 1.dp,
        border = cardBorder,
        modifier = Modifier.fillMaxWidth().testTag("settings_developer_card"),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.Person,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = stringResource(R.string.settings_developer_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = stringResource(R.string.settings_developer_name),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = stringResource(R.string.settings_developer_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(12.dp))
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            InfoPill(
              icon = Icons.Rounded.Android,
              label = stringResource(R.string.badge_android_lover),
              containerColor = MaterialTheme.colorScheme.primaryContainer,
              contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            InfoPill(
              icon = Icons.Rounded.Code,
              label = stringResource(R.string.badge_foss_privacy),
              containerColor = MaterialTheme.colorScheme.secondaryContainer,
              contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            InfoPill(
              icon = Icons.Rounded.AutoAwesome,
              label = stringResource(R.string.badge_vibe_coded),
              containerColor = MaterialTheme.colorScheme.tertiaryContainer,
              contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ThemeStylePreviewTile(
  style: ThemeStyle,
  selected: Boolean,
  isDark: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val previewScheme = colorSchemeForStyle(style, isDark)
  val tileRadius =
    when (style) {
      ThemeStyle.LIQUID_GLASS -> 22.dp
      ThemeStyle.RETRO -> 6.dp
      ThemeStyle.CYBER_SYNTH -> 12.dp
      ThemeStyle.BOTANICAL -> 18.dp
    }
  val tileShape = RoundedCornerShape(tileRadius)
  val borderStroke =
    when {
      selected -> BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
      style == ThemeStyle.RETRO -> BorderStroke(1.5.dp, previewScheme.outline)
      style == ThemeStyle.CYBER_SYNTH -> BorderStroke(1.dp, previewScheme.primary.copy(alpha = 0.45f))
      style == ThemeStyle.LIQUID_GLASS ->
        BorderStroke(1.dp, if (isDark) Color.White.copy(alpha = 0.25f) else Color.White)
      else -> BorderStroke(1.dp, previewScheme.outlineVariant.copy(alpha = 0.7f))
    }

  Surface(
    shape = tileShape,
    color = previewScheme.surfaceContainerLow,
    border = borderStroke,
    modifier =
      modifier
        .clip(tileShape)
        .clickable(onClick = onClick)
        .testTag("settings_theme_style_${style.name.lowercase()}"),
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          Box(
            modifier =
              Modifier.size(16.dp)
                .clip(if (style == ThemeStyle.RETRO) RoundedCornerShape(3.dp) else CircleShape)
                .background(previewScheme.primary)
          )
          Box(
            modifier =
              Modifier.size(16.dp)
                .clip(if (style == ThemeStyle.RETRO) RoundedCornerShape(3.dp) else CircleShape)
                .background(previewScheme.secondary)
          )
          Box(
            modifier =
              Modifier.size(16.dp)
                .clip(if (style == ThemeStyle.RETRO) RoundedCornerShape(3.dp) else CircleShape)
                .background(previewScheme.tertiary)
          )
        }
        if (selected) {
          Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
        }
      }
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = style.label,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = previewScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = style.tagline,
          style = MaterialTheme.typography.labelSmall,
          color = previewScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun InfoPill(
  icon: ImageVector,
  label: String,
  containerColor: Color,
  contentColor: Color,
) {
  Surface(
    shape = CircleShape,
    color = containerColor,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = contentColor,
        modifier = Modifier.size(14.dp),
      )
      Spacer(modifier = Modifier.width(5.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = contentColor,
      )
    }
  }
}
