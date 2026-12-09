package com.example

import android.content.Context
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.DrawerFilterPrefs
import com.example.data.ThemeMode
import com.example.data.ThemeStyle
import com.example.data.UserPreferencesRepository
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NudgeUiCujTest {

  @get:Rule val composeRule = createAndroidComposeRule<MainActivity>()

  @After
  fun resetPreferences() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = UserPreferencesRepository(context)
    prefs.setThemeStyle(ThemeStyle.BOTANICAL)
    prefs.setThemeMode(ThemeMode.SYSTEM)
    prefs.setUse24HourFormat(false)
    prefs.setDynamicColorEnabled(false)
    prefs.setDrawerFilters(DrawerFilterPrefs())
  }

  @Test
  fun createReminderWithCustomCategory_andFilterInDrawer() {
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("top_bar_title").assertTextEquals("Nudge")

    // Open side drawer and create a new custom category "Music"
    composeRule.onNodeWithTag("drawer_menu_button").performClick()
    composeRule.waitUntil(5_000) {
      composeRule.onAllNodesWithTag("drawer_new_category").fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithTag("drawer_new_category").performScrollTo().performClick()
    composeRule.waitUntil(5_000) {
      composeRule.onAllNodesWithTag("category_name_input").fetchSemanticsNodes().isNotEmpty()
    }

    composeRule.onNodeWithTag("category_name_input").performTextInput("Music")
    composeRule.onNodeWithTag("category_color_violet").performScrollTo().performClick()
    composeRule.onNodeWithTag("category_icon_music").performScrollTo().performClick()
    composeRule.onNodeWithTag("category_save_button").performClick()

    // Wait for Room IO insert + Flow update so "Music" appears in drawer, then select & filter by it
    composeRule.waitUntil(5_000) {
      composeRule.onAllNodesWithText("Music").fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithText("Music").performScrollTo().performClick()
    composeRule.waitUntil(5_000) {
      composeRule.onAllNodes(hasTestTag("top_bar_title") and hasText("Music")).fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithTag("top_bar_title").assertTextEquals("Music")

    // Open New Reminder sheet, pick the custom "Music" category, and save
    composeRule.onNodeWithTag("dock_new_reminder_button").performClick()
    composeRule.waitUntil(5_000) {
      composeRule.onAllNodesWithTag("editor_title_input").fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithTag("editor_title_input").performTextInput("Practice acoustic guitar")
    composeRule
      .onNode(
        androidx.compose.ui.test.SemanticsMatcher("editor_category_prefix") { node ->
          node.config
            .getOrNull(androidx.compose.ui.semantics.SemanticsProperties.TestTag)
            ?.startsWith("editor_category_") == true
        } and hasText("Music")
      )
      .performScrollTo()
      .performClick()
    composeRule.onNodeWithTag("editor_save_button").performScrollTo().performClick()

    composeRule.waitUntil(5_000) {
      composeRule.onAllNodesWithTag("editor_title_input").fetchSemanticsNodes().isEmpty() &&
        composeRule.onAllNodesWithText("Practice acoustic guitar").fetchSemanticsNodes().isNotEmpty()
    }
    composeRule
      .onNodeWithTag("home_reminders_list")
      .performScrollToNode(hasText("Practice acoustic guitar"))
    composeRule.onNodeWithText("Practice acoustic guitar").assertIsDisplayed()

    // Open side drawer and filter by built-in Work category -> top bar shows "Work"
    composeRule.onNodeWithTag("drawer_menu_button").performClick()
    composeRule.waitUntil(5_000) {
      composeRule.onAllNodesWithTag("drawer_category_work").fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithTag("drawer_category_work").performScrollTo().performClick()
    composeRule.waitUntil(5_000) {
      composeRule.onAllNodes(hasTestTag("top_bar_title") and hasText("Work")).fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithTag("top_bar_title").assertTextEquals("Work")

    // Clear filters from top bar button -> returns to "Nudge" and shows our reminder again
    composeRule.onNodeWithTag("top_clear_filters_button").performClick()
    composeRule.waitUntil(5_000) {
      composeRule.onAllNodes(hasTestTag("top_bar_title") and hasText("Nudge")).fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithTag("top_bar_title").assertTextEquals("Nudge")
    composeRule
      .onNodeWithTag("home_reminders_list")
      .performScrollToNode(hasText("Practice acoustic guitar"))
    composeRule.onNodeWithText("Practice acoustic guitar").assertIsDisplayed()
  }

  @Test
  fun settingsScreen_switchesThemeStylesModesFormats_andShowsDeveloperInfo() {
    composeRule.waitForIdle()

    // Navigate to Settings tab
    composeRule.onNodeWithTag("dock_settings_button").performClick()
    composeRule.waitUntil(5_000) {
      composeRule.onAllNodesWithTag("settings_screen").fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithTag("top_bar_title").assertTextEquals("Settings")

    // Switch through all 4 theme styles
    composeRule.onNodeWithTag("settings_theme_style_liquid_glass").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("settings_theme_style_retro").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("settings_theme_style_cyber_synth").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("settings_theme_style_botanical").performClick()
    composeRule.waitForIdle()

    // Scroll LazyColumn to theme mode & 12/24h time format cards
    composeRule
      .onNodeWithTag("settings_screen")
      .performScrollToNode(hasTestTag("settings_theme_dark"))
    composeRule.onNodeWithTag("settings_theme_dark").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("settings_theme_light").performClick()
    composeRule.waitForIdle()

    composeRule
      .onNodeWithTag("settings_screen")
      .performScrollToNode(hasTestTag("settings_time_format_24h"))
    composeRule.onNodeWithTag("settings_time_format_24h").performClick()
    composeRule.waitForIdle()

    // Scroll to About Nudge & About the Developer cards
    composeRule
      .onNodeWithTag("settings_screen")
      .performScrollToNode(hasTestTag("settings_about_app_card"))
    composeRule.onNodeWithTag("settings_about_app_card").assertIsDisplayed()

    composeRule
      .onNodeWithTag("settings_screen")
      .performScrollToNode(hasTestTag("settings_developer_card"))
    composeRule.onNodeWithTag("settings_developer_card").assertIsDisplayed()
    composeRule.onNodeWithText("Karn").assertIsDisplayed()
  }
}
