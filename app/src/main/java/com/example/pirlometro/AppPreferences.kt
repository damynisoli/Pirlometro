package com.example.pirlometro

import android.content.Context
import android.content.SharedPreferences
import java.util.Calendar

data class UpdateSettings(
  val disableUpdates: Boolean = false,
  val dayOfWeek: Int = Calendar.SUNDAY,
  val hour: Int = 10,
  val minute: Int = 0,
  val lastCheckEpochMs: Long = 0L,
)

class AppPreferences(context: Context) {

  private val prefs: SharedPreferences =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  fun loadSoundEnabled(): Boolean = prefs.getBoolean(KEY_SOUND_ENABLED, true)

  fun saveSoundEnabled(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_SOUND_ENABLED, enabled).apply()
  }

  fun loadAssistantName(): String {
    val saved = prefs.getString(KEY_ASSISTANT_NAME, DEFAULT_ASSISTANT_NAME)?.trim()
    return saved.takeUnless { it.isNullOrEmpty() } ?: DEFAULT_ASSISTANT_NAME
  }

  fun saveAssistantName(name: String) {
    val cleaned = name.trim().take(MAX_ASSISTANT_NAME_LENGTH).ifEmpty { DEFAULT_ASSISTANT_NAME }
    prefs.edit().putString(KEY_ASSISTANT_NAME, cleaned).apply()
  }

  fun loadUpdateSettings(): UpdateSettings {
    val savedDay = prefs.getInt(KEY_UPDATE_DAY, Calendar.SUNDAY)
    val validDay =
      if (savedDay in Calendar.SUNDAY..Calendar.SATURDAY) savedDay else Calendar.SUNDAY
    return UpdateSettings(
      disableUpdates = prefs.getBoolean(KEY_DISABLE_UPDATES, false),
      dayOfWeek = validDay,
      hour = prefs.getInt(KEY_UPDATE_HOUR, 10).coerceIn(0, 23),
      minute = prefs.getInt(KEY_UPDATE_MINUTE, 0).coerceIn(0, 59),
      lastCheckEpochMs = prefs.getLong(KEY_LAST_CHECK_MS, 0L),
    )
  }

  fun saveUpdateSettings(settings: UpdateSettings) {
    prefs.edit()
      .putBoolean(KEY_DISABLE_UPDATES, settings.disableUpdates)
      .putInt(KEY_UPDATE_DAY, settings.dayOfWeek)
      .putInt(KEY_UPDATE_HOUR, settings.hour.coerceIn(0, 23))
      .putInt(KEY_UPDATE_MINUTE, settings.minute.coerceIn(0, 59))
      .putLong(KEY_LAST_CHECK_MS, settings.lastCheckEpochMs)
      .apply()
  }

  fun recordLastCheck(epochMs: Long) {
    prefs.edit().putLong(KEY_LAST_CHECK_MS, epochMs).apply()
  }

  fun loadPhraseRotationState(): String = prefs.getString(KEY_PHRASE_ROTATION, "") ?: ""

  fun savePhraseRotationState(serialized: String) {
    prefs.edit().putString(KEY_PHRASE_ROTATION, serialized).apply()
  }

  fun loadDisclosureAccepted(): Boolean = prefs.getBoolean(KEY_DISCLOSURE_ACCEPTED, false)

  fun saveDisclosureAccepted(accepted: Boolean) {
    prefs.edit().putBoolean(KEY_DISCLOSURE_ACCEPTED, accepted).apply()
  }

  companion object {
    const val DEFAULT_ASSISTANT_NAME = "Lyn"
    const val MAX_ASSISTANT_NAME_LENGTH = 24
    private const val PREFS_NAME = "pirlometro_prefs"
    private const val KEY_SOUND_ENABLED = "sound_enabled"
    private const val KEY_ASSISTANT_NAME = "assistant_name"
    private const val KEY_DISABLE_UPDATES = "disable_updates"
    private const val KEY_UPDATE_DAY = "update_day_of_week"
    private const val KEY_UPDATE_HOUR = "update_hour"
    private const val KEY_UPDATE_MINUTE = "update_minute"
    private const val KEY_LAST_CHECK_MS = "last_check_epoch_ms"
    private const val KEY_PHRASE_ROTATION = "phrase_rotation_state"
    private const val KEY_DISCLOSURE_ACCEPTED = "disclosure_accepted"
  }
}
