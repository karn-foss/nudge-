package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CategoryColorOption
import com.example.data.CategoryEntity
import com.example.data.CategoryIconOption
import com.example.ui.theme.LocalNudgeThemeSpec

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryEditorDialog(
  existing: CategoryEntity?,
  onDismiss: () -> Unit,
  onSave: (name: String, iconKey: String, colorKey: String) -> Unit,
  onDelete: (() -> Unit)? = null,
) {
  val isDark = LocalNudgeThemeSpec.current.isDark
  var name by rememberSaveable(existing?.id) { mutableStateOf(existing?.name.orEmpty()) }
  var selectedColorKey by rememberSaveable(existing?.id) {
    mutableStateOf(existing?.colorKey ?: CategoryColorOption.INDIGO.key)
  }
  var selectedIconKey by rememberSaveable(existing?.id) {
    mutableStateOf(existing?.iconKey ?: CategoryIconOption.STAR.key)
  }

  val selectedColor = CategoryColorOption.fromKey(selectedColorKey)
  val selectedIcon = CategoryIconOption.fromKey(selectedIconKey)
  val previewContainer = selectedColor.containerColor(isDark)
  val previewContent = selectedColor.contentColor(isDark)

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text =
          stringResource(
            if (existing == null) R.string.category_dialog_create_title
            else R.string.category_dialog_edit_title
          ),
        style = MaterialTheme.typography.headlineSmall,
      )
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = stringResource(R.string.category_preview_label),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Surface(
            shape = CircleShape,
            color = previewContainer,
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = selectedIcon.icon,
                contentDescription = null,
                tint = previewContent,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = name.trim().ifEmpty { stringResource(R.string.category_field_name_label) },
                style = MaterialTheme.typography.labelLarge,
                color = previewContent,
              )
            }
          }
        }

        OutlinedTextField(
          value = name,
          onValueChange = { if (it.length <= 24) name = it },
          label = { Text(stringResource(R.string.category_field_name_label)) },
          placeholder = { Text(stringResource(R.string.category_field_name_placeholder)) },
          singleLine = true,
          shape = MaterialTheme.shapes.medium,
          keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
          modifier = Modifier.fillMaxWidth().testTag("category_name_input"),
        )

        Text(
          text = stringResource(R.string.category_section_color),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          CategoryColorOption.entries.forEach { option ->
            val selected = option.key == selectedColorKey
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .size(40.dp)
                  .clip(CircleShape)
                  .background(option.swatchColor)
                  .then(
                    if (selected) {
                      Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                    } else {
                      Modifier.border(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        CircleShape,
                      )
                    }
                  )
                  .clickable { selectedColorKey = option.key }
                  .testTag("category_color_${option.key.lowercase()}"),
              contentAlignment = Alignment.Center,
            ) {
              if (selected) {
                Icon(
                  imageVector = Icons.Rounded.Check,
                  contentDescription = option.label,
                  tint = Color.White,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
          }
        }

        Text(
          text = stringResource(R.string.category_section_icon),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          CategoryIconOption.entries.forEach { option ->
            val selected = option.key == selectedIconKey
            Surface(
              shape = CircleShape,
              color =
                if (selected) previewContainer
                else MaterialTheme.colorScheme.surfaceContainerHigh,
              border =
                if (selected) BorderStroke(1.5.dp, previewContent.copy(alpha = 0.55f)) else null,
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .size(44.dp)
                  .clip(CircleShape)
                  .clickable { selectedIconKey = option.key }
                  .testTag("category_icon_${option.key}"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = option.icon,
                  contentDescription = option.label,
                  tint =
                    if (selected) previewContent
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
          }
        }

        if (existing != null && !existing.isBuiltIn && onDelete != null) {
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = stringResource(R.string.category_delete_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          TextButton(
            onClick = onDelete,
            modifier = Modifier.testTag("category_delete_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.error,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.action_delete_category),
              color = MaterialTheme.colorScheme.error,
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val trimmed = name.trim()
          if (trimmed.isNotEmpty()) {
            onSave(trimmed, selectedIconKey, selectedColorKey)
          }
        },
        enabled = name.trim().isNotEmpty(),
        modifier = Modifier.testTag("category_save_button"),
      ) {
        Text(
          stringResource(
            if (existing == null) R.string.action_create_category
            else R.string.action_save_category
          )
        )
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(stringResource(R.string.action_cancel))
      }
    },
  )
}
