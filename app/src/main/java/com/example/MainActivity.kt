package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.ThemeMode
import com.example.notifications.ReminderNotificationHelper
import com.example.ui.ReminderViewModel
import com.example.ui.RemindersScreen
import com.example.ui.components.DayPeriod
import com.example.ui.components.prewarmResourceBitmap
import com.example.ui.theme.NudgeTheme
import java.util.Calendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

  private var pendingRescheduleId by mutableStateOf<Long?>(null)

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    extractRescheduleIntent(intent)

    val appContext = applicationContext
    lifecycleScope.launch(Dispatchers.IO) {
      AppDatabase.getInstance(appContext)
      val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
      prewarmResourceBitmap(
        context = appContext,
        resId = DayPeriod.fromHour(hour).animalDrawableRes,
        maxDimPx = 512,
      )
    }

    setContent {
      val reminderViewModel: ReminderViewModel =
        viewModel(factory = ReminderViewModel.factory(application))
      val uiState by reminderViewModel.uiState.collectAsStateWithLifecycle()

      val darkTheme =
        when (uiState.themeMode) {
          ThemeMode.SYSTEM -> isSystemInDarkTheme()
          ThemeMode.LIGHT -> false
          ThemeMode.DARK -> true
        }

      LaunchedEffect(darkTheme) {
        enableEdgeToEdge(
          statusBarStyle =
            SystemBarStyle.auto(
              android.graphics.Color.TRANSPARENT,
              android.graphics.Color.TRANSPARENT,
            ) { darkTheme },
          navigationBarStyle =
            SystemBarStyle.auto(
              android.graphics.Color.TRANSPARENT,
              android.graphics.Color.TRANSPARENT,
            ) { darkTheme },
        )
      }

      NudgeTheme(
        darkTheme = darkTheme,
        dynamicColor = uiState.dynamicColorEnabled,
        themeStyle = uiState.themeStyle,
      ) {
        RemindersScreen(
          viewModel = reminderViewModel,
          pendingRescheduleId = pendingRescheduleId,
          onRescheduleConsumed = { pendingRescheduleId = null },
        )
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    extractRescheduleIntent(intent)
  }

  private fun extractRescheduleIntent(intent: Intent?) {
    if (intent?.action == ReminderNotificationHelper.ACTION_RESCHEDULE_REMINDER) {
      val reminderId = intent.getLongExtra(ReminderNotificationHelper.EXTRA_REMINDER_ID, -1L)
      if (reminderId > 0L) {
        pendingRescheduleId = reminderId
      }
    }
  }
}
