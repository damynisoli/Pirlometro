package com.example.pirlometro

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class UpdateCheckReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val prefs = AppPreferences(context)
    val settings = prefs.loadUpdateSettings()
    if (settings.disableUpdates) {
      UpdateScheduler.cancelWeeklyCheck(context)
      return
    }

    prefs.recordLastCheck(System.currentTimeMillis())
    UpdateScheduler.showUpdateNotification(context)

    // Schedule next week's check at the same user-selected day and time
    UpdateScheduler.scheduleWeeklyCheck(
      context = context,
      dayOfWeek = settings.dayOfWeek,
      hour = settings.hour,
      minute = settings.minute,
    )
  }
}
