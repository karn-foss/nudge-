package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class CategoryColorOption(
  val key: String,
  val label: String,
  val swatchColor: Color,
  val lightContainer: Color,
  val lightContent: Color,
  val darkContainer: Color,
  val darkContent: Color,
) {
  CORAL(
    key = "CORAL",
    label = "Coral",
    swatchColor = Color(0xFFD94322),
    lightContainer = Color(0xFFFFDAD1),
    lightContent = Color(0xFF410900),
    darkContainer = Color(0xFF8C2109),
    darkContent = Color(0xFFFFDAD1),
  ),
  INDIGO(
    key = "INDIGO",
    label = "Indigo",
    swatchColor = Color(0xFF4F469C),
    lightContainer = Color(0xFFE3E0FF),
    lightContent = Color(0xFF100559),
    darkContainer = Color(0xFF372E83),
    darkContent = Color(0xFFE3E0FF),
  ),
  TEAL(
    key = "TEAL",
    label = "Teal",
    swatchColor = Color(0xFF0E6B58),
    lightContainer = Color(0xFFA2F2DB),
    lightContent = Color(0xFF002019),
    darkContainer = Color(0xFF005142),
    darkContent = Color(0xFFA2F2DB),
  ),
  AMBER(
    key = "AMBER",
    label = "Amber",
    swatchColor = Color(0xFFB36200),
    lightContainer = Color(0xFFFFDDB8),
    lightContent = Color(0xFF341A00),
    darkContainer = Color(0xFF743F00),
    darkContent = Color(0xFFFFDDB8),
  ),
  COBALT(
    key = "COBALT",
    label = "Cobalt",
    swatchColor = Color(0xFF1558B0),
    lightContainer = Color(0xFFD6E3FF),
    lightContent = Color(0xFF001B3E),
    darkContainer = Color(0xFF00458E),
    darkContent = Color(0xFFD6E3FF),
  ),
  BERRY(
    key = "BERRY",
    label = "Berry",
    swatchColor = Color(0xFF9C2763),
    lightContainer = Color(0xFFFFD8E8),
    lightContent = Color(0xFF3D0022),
    darkContainer = Color(0xFF771248),
    darkContent = Color(0xFFFFD8E8),
  ),
  FOREST(
    key = "FOREST",
    label = "Forest",
    swatchColor = Color(0xFF2B6E2F),
    lightContainer = Color(0xFFB8F3B4),
    lightContent = Color(0xFF002204),
    darkContainer = Color(0xFF14521A),
    darkContent = Color(0xFFB8F3B4),
  ),
  VIOLET(
    key = "VIOLET",
    label = "Violet",
    swatchColor = Color(0xFF6E3BC9),
    lightContainer = Color(0xFFEBDDFF),
    lightContent = Color(0xFF23005C),
    darkContainer = Color(0xFF531EA9),
    darkContent = Color(0xFFEBDDFF),
  ),
  CRIMSON(
    key = "CRIMSON",
    label = "Crimson",
    swatchColor = Color(0xFFB3261E),
    lightContainer = Color(0xFFFFDAD6),
    lightContent = Color(0xFF410002),
    darkContainer = Color(0xFF8C1D18),
    darkContent = Color(0xFFFFDAD6),
  ),
  CYAN(
    key = "CYAN",
    label = "Cyan",
    swatchColor = Color(0xFF006874),
    lightContainer = Color(0xFF9EF0FD),
    lightContent = Color(0xFF001F24),
    darkContainer = Color(0xFF004F58),
    darkContent = Color(0xFF9EF0FD),
  ),
  GOLD(
    key = "GOLD",
    label = "Gold",
    swatchColor = Color(0xFF8A6000),
    lightContainer = Color(0xFFFFE08D),
    lightContent = Color(0xFF271900),
    darkContainer = Color(0xFF634400),
    darkContent = Color(0xFFFFE08D),
  ),
  SLATE(
    key = "SLATE",
    label = "Slate",
    swatchColor = Color(0xFF4A5568),
    lightContainer = Color(0xFFDDE3EE),
    lightContent = Color(0xFF141C27),
    darkContainer = Color(0xFF394354),
    darkContent = Color(0xFFDDE3EE),
  );

  fun containerColor(isDark: Boolean): Color = if (isDark) darkContainer else lightContainer

  fun contentColor(isDark: Boolean): Color = if (isDark) darkContent else lightContent

  companion object {
    fun fromKey(key: String?): CategoryColorOption =
      entries.firstOrNull { it.key == key } ?: INDIGO
  }
}

enum class CategoryIconOption(
  val key: String,
  val label: String,
  val icon: ImageVector,
) {
  PERSON("person", "Person", Icons.Rounded.PersonOutline),
  WORK("work", "Briefcase", Icons.Rounded.WorkOutline),
  HEALTH("heart", "Heart", Icons.Rounded.FavoriteBorder),
  ERRANDS("bag", "Shopping", Icons.Rounded.ShoppingBag),
  FITNESS("fitness", "Fitness", Icons.Rounded.FitnessCenter),
  SCHOOL("school", "Study", Icons.Rounded.School),
  TRAVEL("flight", "Travel", Icons.Rounded.Flight),
  FINANCE("payments", "Finance", Icons.Rounded.Payments),
  HOME("home", "Home", Icons.Rounded.Home),
  MUSIC("music", "Music", Icons.Rounded.MusicNote),
  FOOD("food", "Dining", Icons.Rounded.Restaurant),
  PETS("pets", "Pets", Icons.Rounded.Pets),
  CODE("code", "Tech", Icons.Rounded.Code),
  BOOK("book", "Reading", Icons.AutoMirrored.Rounded.MenuBook),
  ART("brush", "Creative", Icons.Rounded.Brush),
  WELLNESS("spa", "Wellness", Icons.Rounded.Spa),
  CAR("car", "Commute", Icons.Rounded.DirectionsCar),
  STAR("star", "Favorites", Icons.Rounded.Star);

  companion object {
    fun fromKey(key: String?): CategoryIconOption =
      entries.firstOrNull { it.key == key } ?: STAR
  }
}

object CategoryDefaults {
  fun builtInSeeds(nowMillis: Long = 0L): List<CategoryEntity> =
    listOf(
      CategoryEntity(
        id = ReminderCategory.PERSONAL.name,
        name = ReminderCategory.PERSONAL.label,
        iconKey = CategoryIconOption.PERSON.key,
        colorKey = CategoryColorOption.INDIGO.key,
        isBuiltIn = true,
        sortOrder = 0,
        createdAtMillis = nowMillis,
      ),
      CategoryEntity(
        id = ReminderCategory.WORK.name,
        name = ReminderCategory.WORK.label,
        iconKey = CategoryIconOption.WORK.key,
        colorKey = CategoryColorOption.CORAL.key,
        isBuiltIn = true,
        sortOrder = 1,
        createdAtMillis = nowMillis,
      ),
      CategoryEntity(
        id = ReminderCategory.HEALTH.name,
        name = ReminderCategory.HEALTH.label,
        iconKey = CategoryIconOption.HEALTH.key,
        colorKey = CategoryColorOption.TEAL.key,
        isBuiltIn = true,
        sortOrder = 2,
        createdAtMillis = nowMillis,
      ),
      CategoryEntity(
        id = ReminderCategory.ERRANDS.name,
        name = ReminderCategory.ERRANDS.label,
        iconKey = CategoryIconOption.ERRANDS.key,
        colorKey = CategoryColorOption.AMBER.key,
        isBuiltIn = true,
        sortOrder = 3,
        createdAtMillis = nowMillis,
      ),
    )

  fun fallbackForId(categoryId: String): CategoryEntity {
    return builtInSeeds().firstOrNull { it.id == categoryId }
      ?: CategoryEntity(
        id = categoryId,
        name = categoryId.replaceFirstChar { it.uppercase() },
        iconKey = CategoryIconOption.STAR.key,
        colorKey = CategoryColorOption.INDIGO.key,
        isBuiltIn = false,
        sortOrder = 100,
        createdAtMillis = 0L,
      )
  }
}
