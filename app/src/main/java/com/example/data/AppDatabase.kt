package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [ReminderEntity::class, CategoryEntity::class], version = 5, exportSchema = false)
@TypeConverters(ReminderConverters::class)
abstract class AppDatabase : RoomDatabase() {
  abstract fun reminderDao(): ReminderDao

  abstract fun categoryDao(): CategoryDao

  companion object {
    @Volatile private var instance: AppDatabase? = null

    val MIGRATION_1_2 =
      object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            "ALTER TABLE reminders ADD COLUMN repeatDaysMask INTEGER NOT NULL DEFAULT 127"
          )
          db.execSQL(
            "ALTER TABLE reminders ADD COLUMN repeatIntervalWeeks INTEGER NOT NULL DEFAULT 1"
          )
          db.execSQL("ALTER TABLE reminders ADD COLUMN repeatUntilWeeks INTEGER")
          db.execSQL("ALTER TABLE reminders ADD COLUMN repeatUntilYears INTEGER")
          db.execSQL("ALTER TABLE reminders ADD COLUMN repeatEndMillis INTEGER")
        }
      }

    val MIGRATION_2_3 =
      object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            "ALTER TABLE reminders ADD COLUMN repeatIntervalMonths INTEGER NOT NULL DEFAULT 1"
          )
          db.execSQL("ALTER TABLE reminders ADD COLUMN repeatUntilMonths INTEGER")
          db.execSQL(
            "ALTER TABLE reminders ADD COLUMN repeatMonthlyLastDay INTEGER NOT NULL DEFAULT 0"
          )
        }
      }

    val MIGRATION_3_4 =
      object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_reminders_isCompleted` ON `reminders` (`isCompleted`)"
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_reminders_dueAtMillis` ON `reminders` (`dueAtMillis`)"
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_reminders_category` ON `reminders` (`category`)"
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_reminders_priority` ON `reminders` (`priority`)"
          )
        }
      }

    val MIGRATION_4_5 =
      object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            "ALTER TABLE reminders ADD COLUMN categoryId TEXT NOT NULL DEFAULT 'PERSONAL'"
          )
          db.execSQL("UPDATE reminders SET categoryId = category")
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_reminders_categoryId` ON `reminders` (`categoryId`)"
          )
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `categories` (
              `id` TEXT NOT NULL,
              `name` TEXT NOT NULL,
              `iconKey` TEXT NOT NULL,
              `colorKey` TEXT NOT NULL,
              `isBuiltIn` INTEGER NOT NULL,
              `sortOrder` INTEGER NOT NULL,
              `createdAtMillis` INTEGER NOT NULL,
              PRIMARY KEY(`id`)
            )
            """.trimIndent()
          )
          seedBuiltInCategories(db)
        }
      }

    fun seedBuiltInCategories(db: SupportSQLiteDatabase) {
      CategoryDefaults.builtInSeeds().forEach { seed ->
        db.execSQL(
          """
          INSERT OR IGNORE INTO `categories`
          (`id`, `name`, `iconKey`, `colorKey`, `isBuiltIn`, `sortOrder`, `createdAtMillis`)
          VALUES (?, ?, ?, ?, ?, ?, ?)
          """.trimIndent(),
          arrayOf<Any>(
            seed.id,
            seed.name,
            seed.iconKey,
            seed.colorKey,
            if (seed.isBuiltIn) 1 else 0,
            seed.sortOrder,
            seed.createdAtMillis,
          ),
        )
      }
    }

    fun getInstance(context: Context): AppDatabase {
      return instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "nudge_reminders.db",
              )
              .setJournalMode(JournalMode.WRITE_AHEAD_LOGGING)
              .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
              .addCallback(
                object : Callback() {
                  override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    seedBuiltInCategories(db)
                  }
                }
              )
              .build()
              .also { instance = it }
        }
    }
  }
}
