package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.ReminderCounts
import com.example.ui.theme.LocalNudgeThemeSpec
import java.util.Calendar
import kotlin.math.roundToInt

enum class DayPeriod(
  @param:DrawableRes val animalDrawableRes: Int,
  @param:StringRes val animalContentDescRes: Int,
) {
  MORNING(
    animalDrawableRes = R.drawable.img_morning_dog_cute_1796624413178,
    animalContentDescRes = R.string.cd_animal_morning_dog,
  ),
  AFTERNOON(
    animalDrawableRes = R.drawable.img_afternoon_tiger_cute_1796624413365,
    animalContentDescRes = R.string.cd_animal_afternoon_tiger,
  ),
  EVENING(
    animalDrawableRes = R.drawable.img_evening_penguin_cute_1796624414077,
    animalContentDescRes = R.string.cd_animal_evening_penguin,
  ),
  NIGHT(
    animalDrawableRes = R.drawable.img_night_owl_cute_1796624414786,
    animalContentDescRes = R.string.cd_animal_night_owl,
  );

  companion object {
    fun fromHour(hourOfDay: Int): DayPeriod =
      when (hourOfDay) {
        in 5..11 -> MORNING
        in 12..16 -> AFTERNOON
        in 17..20 -> EVENING
        else -> NIGHT
      }
  }
}

@Composable
fun ExpressiveHeroHeader(
  counts: ReminderCounts,
  modifier: Modifier = Modifier,
  hourOfDay: Int = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) },
) {
  val dayPeriod = remember(hourOfDay) { DayPeriod.fromHour(hourOfDay) }
  val themeSpec = LocalNudgeThemeSpec.current

  val rawContainer = MaterialTheme.colorScheme.primaryContainer
  val containerColor =
    if (themeSpec.glassAlpha < 1f) rawContainer.copy(alpha = (themeSpec.glassAlpha + 0.1f).coerceAtMost(0.92f))
    else rawContainer
  val secondaryGlow = MaterialTheme.colorScheme.secondaryContainer
  val tertiaryGlow = MaterialTheme.colorScheme.tertiaryContainer
  val trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.14f)
  val barFillColor = MaterialTheme.colorScheme.primary

  Surface(
    modifier = modifier.fillMaxWidth().testTag("hero_summary_card"),
    shape = MaterialTheme.shapes.extraLarge,
    color = containerColor,
    tonalElevation = if (themeSpec.glassAlpha < 1f) 0.dp else 2.dp,
    border =
      themeSpec.customBorderColor?.let { borderColor ->
        BorderStroke(themeSpec.cardBorderWidth, borderColor)
      },
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .drawWithCache {
            val topRightBrush =
              Brush.radialGradient(
                colors =
                  listOf(secondaryGlow.copy(alpha = 0.65f), containerColor.copy(alpha = 0f)),
                center = Offset(size.width * 0.88f, size.height * 0.18f),
                radius = size.width * 0.55f,
              )
            val bottomLeftBrush =
              Brush.radialGradient(
                colors =
                  listOf(tertiaryGlow.copy(alpha = 0.45f), containerColor.copy(alpha = 0f)),
                center = Offset(size.width * 0.12f, size.height * 1.05f),
                radius = size.width * 0.45f,
              )
            onDrawBehind {
              drawCircle(brush = topRightBrush)
              drawCircle(brush = bottomLeftBrush)
            }
          }
          .padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
      val headlineText =
        when {
          counts.allActive == 0 -> stringResource(R.string.hero_all_clear)
          counts.allActive == 1 ->
            stringResource(R.string.hero_tasks_remaining_one, counts.allActive)
          else -> stringResource(R.string.hero_tasks_remaining_many, counts.allActive)
        }

      Text(
        text = headlineText,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
      )

      Spacer(modifier = Modifier.height(14.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        val animalCd = stringResource(dayPeriod.animalContentDescRes)
        val animalBitmap =
          rememberAsyncResourceBitmap(resId = dayPeriod.animalDrawableRes, maxDimPx = 512)
        Surface(
          shape = RoundedCornerShape(26.dp),
          color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
          border =
            BorderStroke(
              width = 1.5.dp,
              color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
            ),
          shadowElevation = 2.dp,
          modifier =
            Modifier.size(108.dp)
              .semantics { contentDescription = animalCd }
              .testTag("hero_animal_avatar"),
        ) {
          if (animalBitmap != null) {
            Image(
              bitmap = animalBitmap,
              contentDescription = null,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(26.dp)),
            )
          } else {
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .clip(RoundedCornerShape(26.dp))
                  .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f))
            )
          }
        }

        Spacer(modifier = Modifier.width(14.dp))

        HeroProgressSection(
          todayProgress = counts.todayProgress,
          todayActive = counts.todayActive,
          completed = counts.completed,
          trackColor = trackColor,
          barFillColor = barFillColor,
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun HeroProgressSection(
  todayProgress: Float,
  todayActive: Int,
  completed: Int,
  trackColor: Color,
  barFillColor: Color,
  modifier: Modifier = Modifier,
) {
  val animatedProgress by
    animateFloatAsState(
      targetValue = todayProgress.coerceIn(0f, 1f),
      animationSpec =
        spring(
          dampingRatio = Spring.DampingRatioMediumBouncy,
          stiffness = Spring.StiffnessLow,
        ),
      label = "hero_progress",
    )

  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = stringResource(R.string.hero_progress_label),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
      )
      Text(
        text = "${(animatedProgress * 100).roundToInt()}%",
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.testTag("hero_progress_percent"),
      )
    }

    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(14.dp)
          .clip(CircleShape)
          .background(trackColor)
          .testTag("hero_progress_bar")
    ) {
      Box(
        modifier =
          Modifier.fillMaxWidth(fraction = animatedProgress.coerceAtLeast(0.02f))
            .fillMaxHeight()
            .clip(CircleShape)
            .background(barFillColor)
      )
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      StatPill(
        icon = Icons.Rounded.Today,
        label = stringResource(R.string.hero_today_count, todayActive),
      )
      StatPill(
        icon = Icons.Rounded.CheckCircle,
        label = stringResource(R.string.hero_done_count, completed),
      )
    }
  }
}

@Composable
private fun StatPill(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
) {
  Row(
    modifier =
      Modifier.clip(CircleShape)
        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.78f))
        .padding(horizontal = 10.dp, vertical = 5.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.secondary,
      modifier = Modifier.size(13.dp),
    )
    Spacer(modifier = Modifier.width(5.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}
