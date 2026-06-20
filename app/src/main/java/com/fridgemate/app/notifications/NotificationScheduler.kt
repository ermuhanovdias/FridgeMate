package com.fridgemate.app.notifications

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.concurrent.TimeUnit
import kotlin.random.Random

object NotificationScheduler {

    private const val WORK_DAILY_ROTATION = "daily_recipe_rotation_work"
    private const val WORK_DAILY_NOTIFY = "daily_recipe_notification_work"
    private const val WORK_RANDOM_NOTIFY = "random_recipe_notification_work"

    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    data class WindowTime(val hour: Int, val minute: Int = 0)

    private val dailyNotifyStart = WindowTime(10, 0)
    private val dailyNotifyEnd = WindowTime(18, 0)
    private val randomNotifyStart = WindowTime(1, 0)
    private val randomNotifyEnd = WindowTime(23, 0)

    /** Called on every app start. Rotation always runs; recipe pushes only when enabled. */
    fun scheduleOnAppStart(context: Context) {
        scheduleDailyRecipeRotationIfNeeded(context)
        if (NotificationPrefs.isEnabled(context)) {
            scheduleRecipeNotificationsIfNeeded(context)
        }
    }

    fun enableRecipeNotifications(context: Context) {
        scheduleRecipeNotificationsIfNeeded(context)
    }

    fun disableRecipeNotifications(context: Context) {
        val workManager = WorkManager.getInstance(context)
        workManager.cancelUniqueWork(WORK_DAILY_NOTIFY)
        workManager.cancelUniqueWork(WORK_RANDOM_NOTIFY)
        NotificationPrefs.clearRecipeNotificationSchedule(context)
        NotificationHelper.cancelAll(context)
    }

    fun scheduleRecipeNotificationsIfNeeded(context: Context) {
        scheduleDailyRecipeNotificationIfNeeded(context)
        scheduleRandomRecipeNotificationIfNeeded(context)
    }

    fun scheduleDailyRecipeNotificationForTomorrow(context: Context) {
        enqueueDailyRecipeNotification(
            context = context,
            targetDayOffset = 1,
            targetDayKey = NotificationPrefs.tomorrowKey(),
            replace = true
        )
    }

    fun scheduleRandomRecipeNotificationForTomorrow(context: Context) {
        enqueueRandomRecipeNotification(
            context = context,
            targetDayOffset = 1,
            targetDayKey = NotificationPrefs.tomorrowKey(),
            replace = true
        )
    }

    fun scheduleDailyRecipeRotationIfNeeded(context: Context) {
        val targetDayKey = NotificationPrefs.tomorrowKey()
        if (NotificationPrefs.getScheduledRotationDay(context) == targetDayKey) return

        val request = OneTimeWorkRequestBuilder<DailyRecipeRotationWorker>()
            .setInitialDelay(delayUntilNextMidnight(), TimeUnit.MILLISECONDS)
            .setConstraints(networkConstraints())
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            WORK_DAILY_ROTATION,
            ExistingWorkPolicy.KEEP,
            request
        )
        NotificationPrefs.setScheduledRotationDay(context, targetDayKey)
    }

    fun rescheduleDailyRecipeRotation(context: Context) {
        val targetDayKey = NotificationPrefs.tomorrowKey()
        val request = OneTimeWorkRequestBuilder<DailyRecipeRotationWorker>()
            .setInitialDelay(delayUntilNextMidnight(), TimeUnit.MILLISECONDS)
            .setConstraints(networkConstraints())
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            WORK_DAILY_ROTATION,
            ExistingWorkPolicy.REPLACE,
            request
        )
        NotificationPrefs.setScheduledRotationDay(context, targetDayKey)
    }

    private fun scheduleDailyRecipeNotificationIfNeeded(context: Context) {
        val targetDayOffset = dayOffsetForWindow(dailyNotifyStart, dailyNotifyEnd)
        val targetDayKey = dateKeyForOffset(targetDayOffset)
        if (NotificationPrefs.getScheduledDailyNotifyDay(context) == targetDayKey) return

        enqueueDailyRecipeNotification(
            context = context,
            targetDayOffset = targetDayOffset,
            targetDayKey = targetDayKey,
            replace = false
        )
    }

    private fun scheduleRandomRecipeNotificationIfNeeded(context: Context) {
        val targetDayOffset = dayOffsetForWindow(randomNotifyStart, randomNotifyEnd)
        val targetDayKey = dateKeyForOffset(targetDayOffset)
        if (NotificationPrefs.getScheduledRandomNotifyDay(context) == targetDayKey) return

        enqueueRandomRecipeNotification(
            context = context,
            targetDayOffset = targetDayOffset,
            targetDayKey = targetDayKey,
            replace = false
        )
    }

    private fun enqueueDailyRecipeNotification(
        context: Context,
        targetDayOffset: Int,
        targetDayKey: String,
        replace: Boolean
    ) {
        val delay = randomDelayInWindow(dailyNotifyStart, dailyNotifyEnd, targetDayOffset)
        val request = OneTimeWorkRequestBuilder<DailyRecipeNotificationWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setConstraints(networkConstraints())
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            WORK_DAILY_NOTIFY,
            if (replace) ExistingWorkPolicy.REPLACE else ExistingWorkPolicy.KEEP,
            request
        )
        NotificationPrefs.setScheduledDailyNotifyDay(context, targetDayKey)
    }

    private fun enqueueRandomRecipeNotification(
        context: Context,
        targetDayOffset: Int,
        targetDayKey: String,
        replace: Boolean
    ) {
        val delay = randomDelayInWindow(randomNotifyStart, randomNotifyEnd, targetDayOffset)
        val request = OneTimeWorkRequestBuilder<RandomRecipeNotificationWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setConstraints(networkConstraints())
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            WORK_RANDOM_NOTIFY,
            if (replace) ExistingWorkPolicy.REPLACE else ExistingWorkPolicy.KEEP,
            request
        )
        NotificationPrefs.setScheduledRandomNotifyDay(context, targetDayKey)
    }

    private fun networkConstraints(): Constraints =
        Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

    private fun delayUntilNextMidnight(): Long {
        val calendar = Calendar.getInstance()
        val now = calendar.timeInMillis
        calendar.add(Calendar.DAY_OF_YEAR, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis - now
    }

    /** Returns 0 for today or 1 for tomorrow if today's window has already ended. */
    private fun dayOffsetForWindow(start: WindowTime, end: WindowTime): Int {
        val nowMs = System.currentTimeMillis()
        val windowEnd = calendarForDayOffset(0, end)
        return if (nowMs >= windowEnd.timeInMillis) 1 else 0
    }

    private fun dateKeyForOffset(dayOffset: Int): String =
        LocalDate.now().plusDays(dayOffset.toLong()).format(dateFormatter)

    /**
     * Returns delay until a random moment inside the time window on the given day offset.
     * Supports minutes. If today's window has passed and [daysFromToday] is 0, schedules tomorrow.
     */
    fun randomDelayInWindow(
        start: WindowTime,
        end: WindowTime,
        daysFromToday: Int = 0
    ): Long {
        require(start.hour in 0..23 && end.hour in 0..23)
        require(start.minute in 0..59 && end.minute in 0..59)

        val nowMs = System.currentTimeMillis()
        val windowStart = calendarForDayOffset(daysFromToday, start)
        val windowEnd = calendarForDayOffset(daysFromToday, end)

        require(windowEnd.timeInMillis > windowStart.timeInMillis) {
            "Window end must be after window start"
        }

        if (daysFromToday == 0 && nowMs >= windowEnd.timeInMillis) {
            return randomDelayInWindow(start, end, daysFromToday = 1)
        }

        val randomStartMs = if (daysFromToday == 0 && nowMs > windowStart.timeInMillis) {
            nowMs
        } else {
            windowStart.timeInMillis
        }

        val windowRemaining = (windowEnd.timeInMillis - randomStartMs).coerceAtLeast(1L)
        val randomOffset = Random.nextLong(windowRemaining)
        return randomStartMs + randomOffset - nowMs
    }

    private fun calendarForDayOffset(dayOffset: Int, time: WindowTime): Calendar =
        Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, dayOffset)
            set(Calendar.HOUR_OF_DAY, time.hour)
            set(Calendar.MINUTE, time.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
}
