package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AppDatabase
import com.example.data.ReminderEntity
import com.example.data.ReminderRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

object ReminderNotificationHelper {
  const val CHANNEL_ID = "nudge_reminders_channel_v2"
  const val GROUP_KEY_REMINDERS = "com.example.nudge.REMINDERS_GROUP"
  const val SUMMARY_NOTIFICATION_ID = 900_001
  const val TEST_NOTIFICATION_ID = 88_888

  const val ACTION_FIRE_REMINDER = "com.example.nudge.ACTION_FIRE_REMINDER"
  const val ACTION_MARK_DONE = "com.example.nudge.ACTION_MARK_DONE"
  const val ACTION_RESCHEDULE_REMINDER = "com.example.nudge.ACTION_RESCHEDULE_REMINDER"

  const val EXTRA_REMINDER_ID = "extra_reminder_id"
  const val EXTRA_TITLE = "extra_title"
  const val EXTRA_NOTES = "extra_notes"
  const val EXTRA_CATEGORY = "extra_category"

  fun ensureChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
      if (manager.getNotificationChannel(CHANNEL_ID) == null) {
        val channel =
          NotificationChannel(
              CHANNEL_ID,
              context.getString(R.string.notification_channel_name),
              NotificationManager.IMPORTANCE_HIGH,
            )
            .apply {
              description = context.getString(R.string.notification_channel_desc)
              enableVibration(true)
              enableLights(true)
            }
        manager.createNotificationChannel(channel)
      }
    }
  }

  fun hasNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    } else {
      true
    }
  }

  fun canScheduleExactAlarms(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
      alarmManager.canScheduleExactAlarms()
    } else {
      true
    }
  }

  fun openExactAlarmSettings(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      val intent =
        Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
          data = Uri.parse("package:${context.packageName}")
          flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
      context.startActivity(intent)
    }
  }

  fun scheduleReminder(context: Context, reminder: ReminderEntity): Boolean {
    val dueAt = reminder.dueAtMillis ?: return false
    if (reminder.isCompleted || !reminder.hasTime || reminder.id <= 0L) {
      cancelReminder(context, reminder.id)
      return false
    }

    val now = System.currentTimeMillis()
    if (dueAt <= now) {
      cancelReminder(context, reminder.id)
      return false
    }

    ensureChannel(context)
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val pendingIntent = buildFirePendingIntent(context, reminder)

    if (canScheduleExactAlarms(context)) {
      alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, dueAt, pendingIntent)
    } else {
      alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, dueAt, pendingIntent)
    }
    return true
  }

  fun cancelReminder(context: Context, reminderId: Long) {
    if (reminderId <= 0L) return
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent =
      Intent(context, ReminderReceiver::class.java).apply {
        action = ACTION_FIRE_REMINDER
        data = Uri.parse("nudge://reminder/$reminderId/fire")
      }
    val pendingIntent =
      PendingIntent.getBroadcast(
        context,
        reminderId.toInt(),
        intent,
        PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
      )
    if (pendingIntent != null) {
      alarmManager.cancel(pendingIntent)
      pendingIntent.cancel()
    }
    dismissReminderNotification(context, reminderId.toInt())
  }

  fun dismissReminderNotification(context: Context, notificationId: Int) {
    if (notificationId <= 0) return
    NotificationManagerCompat.from(context).cancel(notificationId)
    syncGroupSummaryNotification(context)
  }

  fun showNotificationNow(
    context: Context,
    notificationId: Int,
    reminderId: Long,
    title: String,
    notes: String,
    category: String,
  ) {
    if (!hasNotificationPermission(context)) return
    ensureChannel(context)

    val openAppIntent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      }
    val contentIntent =
      PendingIntent.getActivity(
        context,
        notificationId,
        openAppIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val subtitle =
      when {
        notes.isNotBlank() -> notes
        category.isNotBlank() -> "$category reminder"
        else -> context.getString(R.string.notification_default_body)
      }

    val builder =
      NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_notification_bell)
        .setContentTitle(title)
        .setContentText(subtitle)
        .setStyle(NotificationCompat.BigTextStyle().bigText(subtitle))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setCategory(NotificationCompat.CATEGORY_REMINDER)
        .setDefaults(NotificationCompat.DEFAULT_ALL)
        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
        .setAutoCancel(true)
        .setGroup(GROUP_KEY_REMINDERS)
        .setGroupAlertBehavior(NotificationCompat.GROUP_ALERT_CHILDREN)
        .setContentIntent(contentIntent)

    if (reminderId > 0L) {
      val doneIntent =
        Intent(context, ReminderReceiver::class.java).apply {
          action = ACTION_MARK_DONE
          data = Uri.parse("nudge://reminder/$reminderId/done")
          putExtra(EXTRA_REMINDER_ID, reminderId)
        }
      val donePendingIntent =
        PendingIntent.getBroadcast(
          context,
          (reminderId * 10L + 1L).toInt(),
          doneIntent,
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

      val rescheduleIntent =
        Intent(context, MainActivity::class.java).apply {
          action = ACTION_RESCHEDULE_REMINDER
          data = Uri.parse("nudge://reminder/$reminderId/reschedule")
          putExtra(EXTRA_REMINDER_ID, reminderId)
          flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
              Intent.FLAG_ACTIVITY_SINGLE_TOP or
              Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
      val reschedulePendingIntent =
        PendingIntent.getActivity(
          context,
          (reminderId * 10L + 2L).toInt(),
          rescheduleIntent,
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

      builder
        .addAction(
          0,
          context.getString(R.string.notification_action_done),
          donePendingIntent,
        )
        .addAction(
          0,
          context.getString(R.string.notification_action_reschedule),
          reschedulePendingIntent,
        )
    }

    NotificationManagerCompat.from(context).notify(notificationId, builder.build())
    syncGroupSummaryNotification(context)
  }

  fun syncGroupSummaryNotification(context: Context) {
    if (!hasNotificationPermission(context)) return
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val activeChildren =
      manager.activeNotifications.filter { sbn ->
        sbn.id != SUMMARY_NOTIFICATION_ID && sbn.notification.group == GROUP_KEY_REMINDERS
      }

    if (activeChildren.isEmpty()) {
      NotificationManagerCompat.from(context).cancel(SUMMARY_NOTIFICATION_ID)
      return
    }

    val openAppIntent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      }
    val summaryIntent =
      PendingIntent.getActivity(
        context,
        SUMMARY_NOTIFICATION_ID,
        openAppIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val inboxStyle = NotificationCompat.InboxStyle()
    activeChildren.forEach { sbn ->
      val childTitle =
        sbn.notification.extras.getCharSequence(android.app.Notification.EXTRA_TITLE)?.toString()
      if (!childTitle.isNullOrBlank()) {
        inboxStyle.addLine(childTitle)
      }
    }

    val summaryTitle =
      if (activeChildren.size == 1) {
        context.getString(R.string.notification_group_summary_title_one)
      } else {
        context.getString(R.string.notification_group_summary_title_many, activeChildren.size)
      }
    inboxStyle.setBigContentTitle(summaryTitle)

    val summaryNotification =
      NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_notification_bell)
        .setContentTitle(summaryTitle)
        .setContentText(context.getString(R.string.app_name))
        .setStyle(inboxStyle)
        .setGroup(GROUP_KEY_REMINDERS)
        .setGroupSummary(true)
        .setGroupAlertBehavior(NotificationCompat.GROUP_ALERT_CHILDREN)
        .setOnlyAlertOnce(true)
        .setAutoCancel(true)
        .setContentIntent(summaryIntent)
        .build()

    NotificationManagerCompat.from(context).notify(SUMMARY_NOTIFICATION_ID, summaryNotification)
  }

  private fun buildFirePendingIntent(context: Context, reminder: ReminderEntity): PendingIntent {
    val intent =
      Intent(context, ReminderReceiver::class.java).apply {
        action = ACTION_FIRE_REMINDER
        data = Uri.parse("nudge://reminder/${reminder.id}/fire")
        putExtra(EXTRA_REMINDER_ID, reminder.id)
        putExtra(EXTRA_TITLE, reminder.title)
        putExtra(EXTRA_NOTES, reminder.notes)
        putExtra(EXTRA_CATEGORY, reminder.category.label)
      }
    return PendingIntent.getBroadcast(
      context,
      reminder.id.toInt(),
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
  }
}

class ReminderReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    when (intent.action) {
      ReminderNotificationHelper.ACTION_MARK_DONE -> {
        val reminderId = intent.getLongExtra(ReminderNotificationHelper.EXTRA_REMINDER_ID, 0L)
        if (reminderId <= 0L) return

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
          try {
            val dao = AppDatabase.getInstance(context).reminderDao()
            val repository = ReminderRepository(dao)
            val reminder = repository.getById(reminderId)
            if (reminder != null && !reminder.isCompleted) {
              val nextOccurrence = repository.toggleCompleted(reminder)
              if (nextOccurrence != null) {
                ReminderNotificationHelper.scheduleReminder(context, nextOccurrence)
              }
            }
            ReminderNotificationHelper.dismissReminderNotification(context, reminderId.toInt())
          } finally {
            pendingResult.finish()
          }
        }
      }
      else -> {
        val reminderId = intent.getLongExtra(ReminderNotificationHelper.EXTRA_REMINDER_ID, 0L)
        val title = intent.getStringExtra(ReminderNotificationHelper.EXTRA_TITLE).orEmpty()
        val notes = intent.getStringExtra(ReminderNotificationHelper.EXTRA_NOTES).orEmpty()
        val category = intent.getStringExtra(ReminderNotificationHelper.EXTRA_CATEGORY).orEmpty()

        if (title.isBlank()) return

        ReminderNotificationHelper.showNotificationNow(
          context = context,
          notificationId =
            if (reminderId > 0L) reminderId.toInt() else ReminderNotificationHelper.TEST_NOTIFICATION_ID,
          reminderId = reminderId,
          title = title,
          notes = notes,
          category = category,
        )
      }
    }
  }
}
