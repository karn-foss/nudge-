# Nudge

**A 100% offline, privacy-first FOSS reminder app for Android built with Kotlin, Jetpack Compose, and Material 3.**

Nudge keeps your schedules, notes, and routines strictly on your device. It requests **no internet permission**, contains **no trackers or analytics**, and uses **no cloud sync**—giving you a calm, fast, and dependable daily companion.

---

## Git Repository Description (About)

> 100% offline FOSS Android reminder app built with Jetpack Compose & Material 3. Features zero internet permission, custom categories, flexible repeat schedules, 4 distinct theme styles (Liquid Glass, Retro, Cyber Synth, Botanical), exact alarm notifications, and local JSON backup/restore.

**Suggested Topics:** `android` `kotlin` `jetpack-compose` `material3` `foss` `privacy` `offline-first` `reminders` `room-database` `datastore`

---

## Features

- **100% Offline & Private by Design**
  - Zero `INTERNET` permission in `AndroidManifest.xml`
  - No accounts, no cloud servers, no ads, and no telemetry
- **Smart & Flexible Repeat Schedules**
  - **Once** (one-time reminders or anytime tasks without a due date)
  - **Daily** with weekday selection and quick presets (*Every day*, *Weekdays*, *Weekends*)
  - **Weekly** with custom intervals (e.g. *every 2 weeks*, *every 5 weeks*) and optional week limits
  - **Monthly** with custom intervals, *same date* or *last day of month* handling, and optional month limits
  - **Yearly** with multi-year repeat horizons (e.g. *until 3 years from today*)
- **Custom & Customizable Categories**
  - Customize built-in categories (*Personal*, *Work*, *Health*, *Errands*) or create your own
  - Pick from 12 color palettes and 18 icons with live pill previews
  - Deleting a custom category safely reassigns its reminders to *Personal*
- **4 Distinct Theme Styles**
  - **Liquid Glass** — translucent frosted surfaces with luminous borders
  - **Retro** — warm arcade paper tones with crisp borders and monospace metadata
  - **Cyber Synth** — electric neon accents and midnight depth
  - **Botanical** — organic terracotta, sage, and warm linen
  - Supports **System**, **Light**, and **Dark** theme modes, optional **Material You** dynamic color (Android 12+), and **12-hour / 24-hour** time formatting
- **Fast Organization & Filtering**
  - Side drawer filters by due date (*All*, *Today*, *Overdue*, *Upcoming*, *Without Due Date*, *Completed*), category, and priority (*High*, *Medium*, *Low*)
  - Instant search across titles, notes, and categories
  - Pin important reminders, swipe to complete or delete with instant undo, and track daily progress alongside time-of-day animal companions
- **Exact Alarms & Interactive Notifications**
  - Uses `AlarmManager` exact alarms (`SCHEDULE_EXACT_ALARM`) so alerts fire at the scheduled minute
  - Notification quick actions to mark **Done** or **Reschedule** right from the shade
- **Durable Local Storage & JSON Backup**
  - Automatic persistence via **Room (SQLite WAL)** and **Jetpack DataStore**
  - Export and restore portable JSON backups (including custom categories and schedules) using the Android Storage Access Framework—no broad storage permissions required

---

## Permissions

Nudge follows least-privilege principles and only requests permissions strictly needed for local reminder alerts:

| Permission | Purpose |
| --- | --- |
| `POST_NOTIFICATIONS` | Display scheduled reminder notifications on Android 13+ |
| `SCHEDULE_EXACT_ALARM` | Trigger reminder alerts at the exact scheduled minute |

*`android.permission.INTERNET` is intentionally omitted.*

---

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose, Material 3, Edge-to-Edge
- **Architecture:** MVVM with `ViewModel`, Kotlin Coroutines, and `StateFlow`
- **Persistence:** Room (`version = 5`, SQLite WAL mode) & Jetpack DataStore Preferences
- **Testing:** JUnit 4, Kotlinx Coroutines Test, Robolectric
- **SDK Support:** `minSdk 24` (Android 7.0) · `targetSdk 36` · `compileSdk 36`

---

## Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt                  # Single-activity Compose entry point & edge-to-edge setup
├── data/
│   ├── AppDatabase.kt               # Room database & migrations (v1 → v5)
│   ├── CategoryCatalog.kt           # Color palettes, icon options & built-in category seeds
│   ├── CategoryDao.kt               # Room DAO for categories
│   ├── CategoryEntity.kt            # Category table entity
│   ├── CategoryRepository.kt        # Category CRUD & safe deletion reassignment
│   ├── ReminderBackupCodec.kt       # Portable JSON backup/restore codec (schema v2)
│   ├── ReminderConverters.kt        # Room enum converters
│   ├── ReminderDao.kt               # Transactional Room DAO for reminders
│   ├── ReminderEntity.kt            # Reminder table entity with indexed fields
│   ├── ReminderEnums.kt             # Priorities, filters, repeat intervals & weekday bitmasks
│   ├── ReminderRepository.kt        # Reminder CRUD & repeat rollover scheduling
│   └── UserPreferencesRepository.kt # DataStore prefs (theme style/mode, 12/24h, drawer filters)
├── notifications/
│   └── ReminderNotificationHelper.kt # Exact alarm scheduling, channels & Done/Reschedule receiver
└── ui/
    ├── DateTimeUtils.kt             # Cached day-bounds & locale-aware date/time formatting
    ├── ReminderViewModel.kt         # Reactive state pipeline & UI events
    ├── RemindersScreen.kt           # Main scaffold, drawer, filter/search bar & backdrop
    ├── components/                  # Hero header, cards, sheets, dialogs, dock & Settings screen
    └── theme/                       # 4 theme palettes, shapes, typography & ThemeSpec
```

---

## Building & Testing

```bash
# Build a debug APK
./gradlew assembleDebug

# Run local JVM & Robolectric unit tests
./gradlew :app:testDebugUnitTest
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

---

## About the Developer

Hi, I'm **Karn** — I love Android and strongly believe in Free and Open Source Software (FOSS) for better security and privacy. I built **Nudge** by **vibe coding** to create a calm, dependable, strictly offline reminder companion where your personal data stays yours.
