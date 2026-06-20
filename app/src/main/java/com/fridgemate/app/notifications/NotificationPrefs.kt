package com.fridgemate.app.notifications

import android.content.Context
import java.time.LocalDate
import java.time.format.DateTimeFormatter

object NotificationPrefs {

    private const val PREFS = "notification_prefs"
    private const val KEY_ENABLED = "notifications_enabled"
    private const val KEY_DAILY_NOTIFY_DAY = "daily_notify_day"
    private const val KEY_RANDOM_NOTIFY_DAY = "random_notify_day"
    private const val KEY_ROTATION_DAY = "rotation_day"

    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ENABLED, enabled)
            .apply()
    }

    fun isEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_ENABLED, true)

    fun getScheduledDailyNotifyDay(context: Context): String? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_DAILY_NOTIFY_DAY, null)

    fun setScheduledDailyNotifyDay(context: Context, day: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_DAILY_NOTIFY_DAY, day)
            .apply()
    }

    fun getScheduledRandomNotifyDay(context: Context): String? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_RANDOM_NOTIFY_DAY, null)

    fun setScheduledRandomNotifyDay(context: Context, day: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_RANDOM_NOTIFY_DAY, day)
            .apply()
    }

    fun getScheduledRotationDay(context: Context): String? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_ROTATION_DAY, null)

    fun setScheduledRotationDay(context: Context, day: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ROTATION_DAY, day)
            .apply()
    }

    fun clearRecipeNotificationSchedule(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_DAILY_NOTIFY_DAY)
            .remove(KEY_RANDOM_NOTIFY_DAY)
            .apply()
    }

    fun todayKey(): String = LocalDate.now().format(dateFormatter)

    fun tomorrowKey(): String = LocalDate.now().plusDays(1).format(dateFormatter)
}
