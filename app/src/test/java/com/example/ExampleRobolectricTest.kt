package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.data.ReminderCategory
import com.example.data.ReminderEntity
import com.example.data.ReminderFilter
import com.example.data.ReminderPriority
import com.example.data.ReminderRepository
import com.example.data.RepeatInterval
import com.example.ui.DateTimeUtils
import com.example.ui.ReminderViewModel
import java.util.Calendar
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  private lateinit var db: AppDatabase
  private lateinit var repository: ReminderRepository

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
    repository = ReminderRepository(db.reminderDao())
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun `app name matches Nudge`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Nudge", appName)
  }

  @Test
  fun `save toggle recurring and filter reminders`() = runTest {
    val todayDue = DateTimeUtils.defaultTodayMillis()
    val id =
      repository.saveReminder(
        ReminderEntity(
          title = "Morning stretch",
          category = ReminderCategory.HEALTH,
          priority = ReminderPriority.HIGH,
          dueAtMillis = todayDue,
          hasTime = true,
          repeatInterval = RepeatInterval.DAILY,
        )
      )
    assertTrue(id > 0L)

    val saved = repository.allReminders.first().single()
    val nextOccurrence = repository.toggleCompleted(saved)
    assertNotNull(nextOccurrence)
    assertFalse(nextOccurrence!!.isCompleted)

    val allItems = repository.allReminders.first()
    assertEquals(2, allItems.size)
    val completedOnly =
      ReminderViewModel.filterReminders(
        reminders = allItems,
        filter = ReminderFilter.COMPLETED,
        category = null,
        query = "",
        nowMillis = System.currentTimeMillis(),
      )
    assertEquals(1, completedOnly.size)
    assertTrue(completedOnly.first().isCompleted)
  }

  @Test
  fun `utc date picker conversion preserves calendar day`() {
    val utcCal =
      Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(2026, Calendar.DECEMBER, 25, 0, 0, 0)
      }
    val mergedLocal = DateTimeUtils.mergeUtcDateWithLocalTime(utcCal.timeInMillis, null, false)
    val localCal = Calendar.getInstance().apply { timeInMillis = mergedLocal }
    assertEquals(2026, localCal.get(Calendar.YEAR))
    assertEquals(Calendar.DECEMBER, localCal.get(Calendar.MONTH))
    assertEquals(25, localCal.get(Calendar.DAY_OF_MONTH))
  }

  @Test
  fun `filter reminders by overdue, no due date, category, and priority`() {
    val now = System.currentTimeMillis()
    val pastDue = now - 3_600_000L
    val futureDue = now + 2 * 86_400_000L

    val items =
      listOf(
        ReminderEntity(
          id = 1,
          title = "Overdue urgent work",
          dueAtMillis = pastDue,
          hasTime = true,
          category = ReminderCategory.WORK,
          priority = ReminderPriority.HIGH,
        ),
        ReminderEntity(
          id = 2,
          title = "Someday personal",
          dueAtMillis = null,
          category = ReminderCategory.PERSONAL,
          priority = ReminderPriority.LOW,
        ),
        ReminderEntity(
          id = 3,
          title = "Future errands",
          dueAtMillis = futureDue,
          category = ReminderCategory.ERRANDS,
          priority = ReminderPriority.MEDIUM,
        ),
      )

    val counts = ReminderViewModel.computeCounts(items, now)
    assertEquals(1, counts.overdueActive)
    assertEquals(1, counts.noDueDateActive)
    assertEquals(1, counts.upcomingActive)

    val noDueDate =
      ReminderViewModel.filterReminders(
        reminders = items,
        filter = ReminderFilter.NO_DUE_DATE,
        category = null,
        priority = null,
        query = "",
        nowMillis = now,
      )
    assertEquals(listOf(2L), noDueDate.map { it.id })

    val urgentWork =
      ReminderViewModel.filterReminders(
        reminders = items,
        filter = ReminderFilter.OVERDUE,
        category = ReminderCategory.WORK,
        priority = ReminderPriority.HIGH,
        query = "",
        nowMillis = now,
      )
    assertEquals(listOf(1L), urgentWork.map { it.id })
  }

  @Test
  fun `dynamic color preference persists in DataStore`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = com.example.data.UserPreferencesRepository(context)
    assertFalse(prefs.dynamicColorEnabled.first())
    prefs.setDynamicColorEnabled(true)
    assertTrue(prefs.dynamicColorEnabled.first())
  }

  @Test
  fun `day period selects dog, tiger, penguin, and owl by hour`() {
    assertEquals(com.example.ui.components.DayPeriod.MORNING, com.example.ui.components.DayPeriod.fromHour(8))
    assertEquals(com.example.ui.components.DayPeriod.AFTERNOON, com.example.ui.components.DayPeriod.fromHour(14))
    assertEquals(com.example.ui.components.DayPeriod.EVENING, com.example.ui.components.DayPeriod.fromHour(18))
    assertEquals(com.example.ui.components.DayPeriod.NIGHT, com.example.ui.components.DayPeriod.fromHour(21))
    assertEquals(com.example.ui.components.DayPeriod.NIGHT, com.example.ui.components.DayPeriod.fromHour(2))
  }

  @Test
  fun `theme mode and time format preferences persist in DataStore`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = com.example.data.UserPreferencesRepository(context)

    assertEquals(com.example.data.ThemeMode.SYSTEM, prefs.themeMode.first())
    prefs.setThemeMode(com.example.data.ThemeMode.DARK)
    assertEquals(com.example.data.ThemeMode.DARK, prefs.themeMode.first())
    prefs.setThemeMode(com.example.data.ThemeMode.LIGHT)
    assertEquals(com.example.data.ThemeMode.LIGHT, prefs.themeMode.first())

    assertFalse(prefs.use24HourFormat.first())
    prefs.setUse24HourFormat(true)
    assertTrue(prefs.use24HourFormat.first())
  }

  @Test
  fun `formatTimeOnly respects 12-hour and 24-hour settings`() {
    val afternoonMillis =
      Calendar.getInstance()
        .apply {
          set(Calendar.HOUR_OF_DAY, 14)
          set(Calendar.MINUTE, 5)
          set(Calendar.SECOND, 0)
          set(Calendar.MILLISECOND, 0)
        }
        .timeInMillis

    val formatted24h = DateTimeUtils.formatTimeOnly(afternoonMillis, use24Hour = true)
    assertEquals("14:05", formatted24h)

    val formatted12h = DateTimeUtils.formatTimeOnly(afternoonMillis, use24Hour = false)
    assertTrue(formatted12h.contains("2:05"))
  }

  @Test
  fun `daily repeat skips unselected days of week`() {
    val mondayCal =
      Calendar.getInstance().apply {
        set(2026, Calendar.DECEMBER, 7, 9, 0, 0) // Monday
        set(Calendar.MILLISECOND, 0)
      }
    val monWedMask =
      com.example.data.Weekday.MONDAY.bit or com.example.data.Weekday.WEDNESDAY.bit
    val reminder =
      ReminderEntity(
        title = "Gym",
        dueAtMillis = mondayCal.timeInMillis,
        hasTime = true,
        repeatInterval = RepeatInterval.DAILY,
        repeatDaysMask = monWedMask,
      )
    val nextDue = ReminderRepository.computeNextDueMillis(reminder)!!
    val nextCal = Calendar.getInstance().apply { timeInMillis = nextDue }
    assertEquals(Calendar.WEDNESDAY, nextCal.get(Calendar.DAY_OF_WEEK))
    assertEquals(9, nextCal.get(Calendar.DAY_OF_MONTH))
  }

  @Test
  fun `custom weekly repeat every 2 weeks stops after untilWeeks`() = runTest {
    val startCal =
      Calendar.getInstance().apply {
        set(2026, Calendar.DECEMBER, 6, 10, 0, 0)
        set(Calendar.MILLISECOND, 0)
      }
    val config =
      com.example.data.RepeatConfig(
        interval = RepeatInterval.WEEKLY,
        intervalWeeks = 2,
        untilWeeks = 4,
      )
    val endLimit =
      ReminderRepository.computeRepeatEndMillis(config, startCal.timeInMillis, startCal.timeInMillis)
    val firstId =
      repository.saveReminder(
        ReminderEntity(
          title = "Biweekly sync",
          dueAtMillis = startCal.timeInMillis,
          hasTime = true,
          repeatInterval = RepeatInterval.WEEKLY,
          repeatIntervalWeeks = 2,
          repeatUntilWeeks = 4,
          repeatEndMillis = endLimit,
        )
      )
    val first = repository.getById(firstId)!!
    val second = repository.toggleCompleted(first)
    assertNotNull(second)
    val diffDays = ((second!!.dueAtMillis!! - startCal.timeInMillis) / 86_400_000L).toInt()
    assertEquals(14, diffDays)

    val third = repository.toggleCompleted(second)
    assertNotNull(third)

    // +6 weeks exceeds the 4-week limit, so series should end cleanly
    val fourth = repository.toggleCompleted(third!!)
    assertEquals(null, fourth)
  }

  @Test
  fun `yearly repeat until 3 years from today stops after 3rd year`() {
    val nowCal =
      Calendar.getInstance().apply {
        set(2026, Calendar.DECEMBER, 6, 9, 0, 0)
        set(Calendar.MILLISECOND, 0)
      }
    val config =
      com.example.data.RepeatConfig(interval = RepeatInterval.YEARLY, untilYears = 3)
    val endMillis =
      ReminderRepository.computeRepeatEndMillis(config, nowCal.timeInMillis, nowCal.timeInMillis)

    val year2Cal = Calendar.getInstance().apply { timeInMillis = nowCal.timeInMillis; add(Calendar.YEAR, 2) }
    val year2Reminder =
      ReminderEntity(
        title = "Annual checkup",
        dueAtMillis = year2Cal.timeInMillis,
        repeatInterval = RepeatInterval.YEARLY,
        repeatUntilYears = 3,
        repeatEndMillis = endMillis,
      )
    val year3Due = ReminderRepository.computeNextDueMillis(year2Reminder)
    assertNotNull(year3Due)

    val year3Reminder = year2Reminder.copy(dueAtMillis = year3Due)
    val year4Due = ReminderRepository.computeNextDueMillis(year3Reminder)
    assertEquals(null, year4Due)
  }

  @Test
  fun `repeat summary formats daily weekly and yearly options`() {
    val customWeekly =
      ReminderEntity(
        title = "Trash",
        repeatInterval = RepeatInterval.WEEKLY,
        repeatIntervalWeeks = 5,
        repeatUntilWeeks = 15,
      )
    assertEquals("Every 5 wks • 15w", com.example.ui.components.formatRepeatSummary(customWeekly))

    val yearly3 =
      ReminderEntity(
        title = "Renewal",
        repeatInterval = RepeatInterval.YEARLY,
        repeatUntilYears = 3,
      )
    assertEquals("Yearly • 3y", com.example.ui.components.formatRepeatSummary(yearly3))

    val monthlyCustom =
      ReminderEntity(
        title = "Rent",
        repeatInterval = RepeatInterval.MONTHLY,
        repeatIntervalMonths = 2,
        repeatMonthlyLastDay = true,
        repeatUntilMonths = 6,
      )
    assertEquals(
      "Every 2 mos (last day) • 6m",
      com.example.ui.components.formatRepeatSummary(monthlyCustom),
    )
  }

  @Test
  fun `monthly repeat handles last day of month, custom interval, and month limit`() {
    val jan31 =
      Calendar.getInstance().apply {
        set(2026, Calendar.JANUARY, 31, 9, 0, 0)
        set(Calendar.MILLISECOND, 0)
      }
    val config =
      com.example.data.RepeatConfig(
        interval = RepeatInterval.MONTHLY,
        intervalMonths = 1,
        untilMonths = 2,
        monthlyLastDay = true,
      )
    val endLimit =
      ReminderRepository.computeRepeatEndMillis(config, jan31.timeInMillis, jan31.timeInMillis)

    val janReminder =
      ReminderEntity(
        title = "Month end report",
        dueAtMillis = jan31.timeInMillis,
        repeatInterval = RepeatInterval.MONTHLY,
        repeatIntervalMonths = 1,
        repeatUntilMonths = 2,
        repeatMonthlyLastDay = true,
        repeatEndMillis = endLimit,
      )

    val febDue = ReminderRepository.computeNextDueMillis(janReminder)
    assertNotNull(febDue)
    val febCal = Calendar.getInstance().apply { timeInMillis = febDue!! }
    assertEquals(Calendar.FEBRUARY, febCal.get(Calendar.MONTH))
    assertEquals(28, febCal.get(Calendar.DAY_OF_MONTH))

    val marDue = ReminderRepository.computeNextDueMillis(janReminder.copy(dueAtMillis = febDue))
    assertNotNull(marDue)
    val marCal = Calendar.getInstance().apply { timeInMillis = marDue!! }
    assertEquals(Calendar.MARCH, marCal.get(Calendar.MONTH))
    assertEquals(31, marCal.get(Calendar.DAY_OF_MONTH))

    val aprDue = ReminderRepository.computeNextDueMillis(janReminder.copy(dueAtMillis = marDue))
    assertEquals(null, aprDue)
  }

  @Test
  fun `drawer filter preferences persist across DataStore reads`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = com.example.data.UserPreferencesRepository(context)

    val initial = prefs.drawerFilters.first()
    assertEquals(ReminderFilter.ALL, initial.filter)
    assertEquals(null, initial.category)
    assertEquals(null, initial.priority)

    val custom =
      com.example.data.DrawerFilterPrefs(
        filter = ReminderFilter.TODAY,
        category = ReminderCategory.WORK,
        priority = ReminderPriority.HIGH,
      )
    prefs.setDrawerFilters(custom)

    val restored = prefs.drawerFilters.first()
    assertEquals(ReminderFilter.TODAY, restored.filter)
    assertEquals(ReminderCategory.WORK, restored.category)
    assertEquals(ReminderPriority.HIGH, restored.priority)

    prefs.setDrawerFilters(com.example.data.DrawerFilterPrefs())
    val reset = prefs.drawerFilters.first()
    assertEquals(ReminderFilter.ALL, reset.filter)
    assertEquals(null, reset.category)
    assertEquals(null, reset.priority)
  }

  @Test
  fun `backup codec round trip and repository import deduplicates safely`() = runTest {
    val item =
      ReminderEntity(
        title = "Pay rent",
        notes = "Building portal",
        dueAtMillis = 1_800_000_000_000L,
        hasTime = true,
        priority = ReminderPriority.HIGH,
        category = ReminderCategory.ERRANDS,
        repeatInterval = RepeatInterval.MONTHLY,
        repeatIntervalMonths = 1,
        repeatUntilMonths = 12,
        repeatMonthlyLastDay = true,
        isPinned = true,
        createdAtMillis = 1_799_000_000_000L,
      )
    repository.saveReminder(item)

    val snapshot = repository.getAllSnapshot()
    val json = com.example.data.ReminderBackupCodec.encodeToJson(snapshot)
    val decoded = com.example.data.ReminderBackupCodec.decodeFromJson(json)
    assertEquals(1, decoded.size)
    assertEquals("Pay rent", decoded.first().title)
    assertEquals(ReminderCategory.ERRANDS, decoded.first().category)
    assertTrue(decoded.first().repeatMonthlyLastDay)
    assertTrue(decoded.first().isPinned)

    // Importing the same backup again should deduplicate
    val duplicateImport = repository.importReminders(decoded)
    assertEquals(0, duplicateImport.size)

    // Clearing and re-importing should restore the item cleanly
    repository.deleteReminder(snapshot.single())
    assertEquals(0, repository.getAllSnapshot().size)
    val restored = repository.importReminders(decoded)
    assertEquals(1, restored.size)
    assertEquals("Pay rent", repository.getAllSnapshot().single().title)
  }

  @Test
  fun `category repository seeds, creates, edits built-in, and reassigns deleted custom categories`() = runTest {
    val categoryRepo = com.example.data.CategoryRepository(db.categoryDao(), db.reminderDao())
    categoryRepo.ensureSeeded()

    val seeded = categoryRepo.getAllSnapshot()
    assertEquals(4, seeded.size)
    assertTrue(seeded.any { it.id == "PERSONAL" && it.isBuiltIn })
    assertTrue(seeded.any { it.id == "WORK" && it.isBuiltIn })

    // Customize built-in WORK category
    categoryRepo.updateCategory(id = "WORK", name = "Studio", iconKey = "brush", colorKey = "INDIGO")
    val updatedWork = categoryRepo.getAllSnapshot().first { it.id == "WORK" }
    assertEquals("Studio", updatedWork.name)
    assertEquals("brush", updatedWork.iconKey)
    assertEquals("INDIGO", updatedWork.colorKey)
    assertTrue(updatedWork.isBuiltIn)

    // Create custom category and attach a reminder to it
    val customCat = categoryRepo.createCategory(name = "Fitness", iconKey = "fitness", colorKey = "FOREST")
    assertFalse(customCat.isBuiltIn)
    val reminderId =
      repository.saveReminder(
        ReminderEntity(
          title = "Run 5k",
          category = ReminderCategory.PERSONAL,
          categoryId = customCat.id,
        )
      )

    // Deleting custom category should remove it and reassign its reminders back to PERSONAL
    categoryRepo.deleteCustomCategory(customCat)
    assertFalse(categoryRepo.getAllSnapshot().any { it.id == customCat.id })
    val reassigned = repository.getById(reminderId)!!
    assertEquals("PERSONAL", reassigned.effectiveCategoryId)
  }

  @Test
  fun `filterReminders and computeCounts handle custom categoryId`() {
    val now = System.currentTimeMillis()
    val customId = "cat_reading_abc123"
    val items =
      listOf(
        ReminderEntity(id = 1, title = "Read book", categoryId = customId, dueAtMillis = now + 3_600_000L),
        ReminderEntity(id = 2, title = "Pay bills", categoryId = "ERRANDS", dueAtMillis = now + 3_600_000L),
      )

    val counts = ReminderViewModel.computeCounts(items, now)
    assertEquals(1, counts.categoryCountsById[customId])
    assertEquals(1, counts.categoryCountsById["ERRANDS"])

    val filtered =
      ReminderViewModel.filterReminders(
        reminders = items,
        filter = ReminderFilter.ALL,
        categoryId = customId,
        priority = null,
        query = "",
        bounds = DateTimeUtils.dayBounds(now),
      )
    assertEquals(listOf(1L), filtered.map { it.id })
  }

  @Test
  fun `theme style and custom categoryId drawer filter persist in DataStore`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = com.example.data.UserPreferencesRepository(context)

    assertEquals(com.example.data.ThemeStyle.BOTANICAL, prefs.themeStyle.first())
    for (style in com.example.data.ThemeStyle.entries) {
      prefs.setThemeStyle(style)
      assertEquals(style, prefs.themeStyle.first())
    }

    val customCatId = "cat_travel_9911aa"
    prefs.setDrawerFilters(
      com.example.data.DrawerFilterPrefs(
        filter = ReminderFilter.UPCOMING,
        categoryId = customCatId,
        priority = ReminderPriority.MEDIUM,
      )
    )
    val restored = prefs.drawerFilters.first()
    assertEquals(ReminderFilter.UPCOMING, restored.filter)
    assertEquals(customCatId, restored.categoryId)
    assertEquals(ReminderPriority.MEDIUM, restored.priority)

    // Reset shared DataStore singleton state for other tests
    prefs.setThemeStyle(com.example.data.ThemeStyle.BOTANICAL)
    prefs.setDrawerFilters(com.example.data.DrawerFilterPrefs())
  }

  @Test
  fun `backup codec v2 encodes and decodes custom categories and categoryId`() {
    val customCategory =
      com.example.data.CategoryEntity(
        id = "cat_music_01",
        name = "Music",
        iconKey = "music",
        colorKey = "VIOLET",
        isBuiltIn = false,
        sortOrder = 4,
        createdAtMillis = 1_799_000_000_000L,
      )
    val reminder =
      ReminderEntity(
        title = "Practice piano",
        category = ReminderCategory.PERSONAL,
        categoryId = customCategory.id,
        createdAtMillis = 1_799_000_100_000L,
      )

    val json =
      com.example.data.ReminderBackupCodec.encodeToJson(
        reminders = listOf(reminder),
        categories = listOf(customCategory),
      )
    val payload = com.example.data.ReminderBackupCodec.decodePayloadFromJson(json)
    assertEquals(1, payload.categories.size)
    assertEquals("cat_music_01", payload.categories.first().id)
    assertEquals("Music", payload.categories.first().name)
    assertEquals("music", payload.categories.first().iconKey)
    assertEquals("VIOLET", payload.categories.first().colorKey)
    assertEquals(1, payload.reminders.size)
    assertEquals("cat_music_01", payload.reminders.first().effectiveCategoryId)
  }

  @Test
  fun `category ensureSeeded is no-op when already seeded and sampled bitmap respects max dimension`() =
    runTest {
      val categoryRepo = com.example.data.CategoryRepository(db.categoryDao(), db.reminderDao())
      categoryRepo.ensureSeeded()
      assertEquals(4, db.categoryDao().getCount())

      // Customize one category and call ensureSeeded again -> must skip insert and keep edit
      categoryRepo.updateCategory(id = "WORK", name = "Studio", iconKey = "work", colorKey = "INDIGO")
      categoryRepo.ensureSeeded()
      assertEquals(4, db.categoryDao().getCount())
      assertEquals("Studio", db.categoryDao().getById("WORK")?.name)

      // Verify sampled hero bitmap decodes cleanly without density upscaling
      val context = ApplicationProvider.getApplicationContext<Context>()
      val bitmap =
        com.example.ui.components.decodeSampledResourceBitmap(
          resources = context.resources,
          resId = R.drawable.img_morning_dog_cute_1796624413178,
          maxDimPx = 320,
        )
      assertNotNull(bitmap)
      assertTrue(bitmap!!.width <= 320 && bitmap.height <= 320)
    }
}
