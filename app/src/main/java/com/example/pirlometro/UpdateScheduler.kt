package com.example.pirlometro

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DayOption(
  val calendarDay: Int,
  val shortLabel: String,
  val fullLabel: String,
)

object UpdateScheduler {

  const val CHANNEL_ID = "pirlometro_updates_channel"
  private const val ALARM_REQUEST_CODE = 10042
  private const val NOTIFICATION_ID = 10043

  val weekDays: List<DayOption> =
    listOf(
      DayOption(Calendar.MONDAY, "LUN", "Lunedì"),
      DayOption(Calendar.TUESDAY, "MAR", "Martedì"),
      DayOption(Calendar.WEDNESDAY, "MER", "Mercoledì"),
      DayOption(Calendar.THURSDAY, "GIO", "Giovedì"),
      DayOption(Calendar.FRIDAY, "VEN", "Venerdì"),
      DayOption(Calendar.SATURDAY, "SAB", "Sabato"),
      DayOption(Calendar.SUNDAY, "DOM", "Domenica"),
    )

  /**
   * Computes the next future epoch millisecond matching the requested weekday and HH:mm.
   * If the time on the target weekday has already passed (or equals nowMillis), advances 7 days.
   */
  fun computeNextTriggerMillis(
    dayOfWeek: Int,
    hour: Int,
    minute: Int,
    nowMillis: Long = System.currentTimeMillis(),
  ): Long {
    val safeDay = if (dayOfWeek in Calendar.SUNDAY..Calendar.SATURDAY) dayOfWeek else Calendar.SUNDAY
    val safeHour = hour.coerceIn(0, 23)
    val safeMinute = minute.coerceIn(0, 59)

    val now = Calendar.getInstance().apply { timeInMillis = nowMillis }
    val target =
      Calendar.getInstance().apply {
        timeInMillis = nowMillis
        set(Calendar.HOUR_OF_DAY, safeHour)
        set(Calendar.MINUTE, safeMinute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }

    val currentDay = now.get(Calendar.DAY_OF_WEEK)
    var daysUntil = (safeDay - currentDay + 7) % 7
    target.add(Calendar.DAY_OF_YEAR, daysUntil)

    if (target.timeInMillis <= nowMillis) {
      target.add(Calendar.DAY_OF_YEAR, 7)
    }

    return target.timeInMillis
  }

  fun scheduleOrCancel(context: Context, settings: UpdateSettings) {
    if (settings.disableUpdates) {
      cancelWeeklyCheck(context)
    } else {
      scheduleWeeklyCheck(context, settings.dayOfWeek, settings.hour, settings.minute)
    }
  }

  fun scheduleWeeklyCheck(context: Context, dayOfWeek: Int, hour: Int, minute: Int): Long {
    val appContext = context.applicationContext
    val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return 0L
    val pendingIntent = buildAlarmPendingIntent(appContext)
    val triggerAtMillis = computeNextTriggerMillis(dayOfWeek, hour, minute)

    // Cancel any existing alarm before scheduling the new weekly trigger
    alarmManager.cancel(pendingIntent)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
      alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
    } else {
      alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
    }
    return triggerAtMillis
  }

  fun cancelWeeklyCheck(context: Context) {
    val appContext = context.applicationContext
    val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    alarmManager.cancel(buildAlarmPendingIntent(appContext))
  }

  private fun buildAlarmPendingIntent(context: Context): PendingIntent {
    val intent = Intent(context, UpdateCheckReceiver::class.java)
    val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    return PendingIntent.getBroadcast(context, ALARM_REQUEST_CODE, intent, flags)
  }

  fun ensureNotificationChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
      val channel =
        NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.updates_notification_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
          )
          .apply { description = context.getString(R.string.updates_notification_channel_desc) }
      manager.createNotificationChannel(channel)
    }
  }

  fun showUpdateNotification(context: Context) {
    if (
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) !=
          PackageManager.PERMISSION_GRANTED
    ) {
      return
    }

    ensureNotificationChannel(context)

    val openDriveIntent =
      Intent(Intent.ACTION_VIEW, Uri.parse(AppLinks.UPDATES_DRIVE_URL)).apply {
        addCategory(Intent.CATEGORY_BROWSABLE)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    val contentPendingIntent =
      PendingIntent.getActivity(
        context,
        NOTIFICATION_ID,
        openDriveIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val notification =
      NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle(context.getString(R.string.updates_notification_title))
        .setContentText(context.getString(R.string.updates_notification_body))
        .setStyle(
          NotificationCompat.BigTextStyle()
            .bigText(context.getString(R.string.updates_notification_body))
        )
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setContentIntent(contentPendingIntent)
        .setAutoCancel(true)
        .build()

    runCatching { NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification) }
  }

  fun dayLabel(calendarDay: Int): String =
    weekDays.firstOrNull { it.calendarDay == calendarDay }?.fullLabel ?: "Domenica"

  fun formatTime(hour: Int, minute: Int): String =
    String.format(Locale.ITALY, "%02d:%02d", hour.coerceIn(0, 23), minute.coerceIn(0, 59))

  fun formatDateTime(epochMs: Long): String {
    if (epochMs <= 0L) return ""
    val formatter = SimpleDateFormat("EEEE d MMM • HH:mm", Locale.ITALY)
    return formatter.format(Date(epochMs)).replaceFirstChar { it.titlecase(Locale.ITALY) }
  }
}
