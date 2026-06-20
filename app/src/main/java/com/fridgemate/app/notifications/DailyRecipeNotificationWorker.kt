package com.fridgemate.app.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.fridgemate.app.data.FirebaseRecipeRepository
import com.fridgemate.app.data.forLanguage
import com.fridgemate.app.i18n.AppLocaleHelper

class DailyRecipeNotificationWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    private val recipeRepository = FirebaseRecipeRepository()

    override suspend fun doWork(): Result {
        if (!NotificationPrefs.isEnabled(applicationContext)) {
            return Result.success()
        }

        val recipe = recipeRepository.refreshDailyRecipeForToday() ?: return Result.success()
        val lang = AppLocaleHelper.getSavedLanguageCode(applicationContext)
        val localized = recipe.forLanguage(lang)
        val strings = NotificationHelper.stringsFor(applicationContext)
        val title = localized.title.ifBlank { strings.notifyRecipeFallback }
        val body = strings.notifyDailyRecipeBody.replace("{title}", title)

        NotificationHelper.showRecipeNotification(
            context = applicationContext,
            notificationId = NotificationHelper.ID_DAILY_RECIPE,
            title = strings.notifyDailyRecipeTitle,
            body = body,
            recipeId = localized.id
        )

        NotificationScheduler.scheduleDailyRecipeNotificationForTomorrow(applicationContext)
        return Result.success()
    }
}
