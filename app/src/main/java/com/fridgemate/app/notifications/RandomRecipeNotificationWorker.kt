package com.fridgemate.app.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.fridgemate.app.data.FirebaseRecipeRepository
import com.fridgemate.app.data.forLanguage
import com.fridgemate.app.i18n.AppLocaleHelper

class RandomRecipeNotificationWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    private val recipeRepository = FirebaseRecipeRepository()

    override suspend fun doWork(): Result {
        if (!NotificationPrefs.isEnabled(applicationContext)) {
            return Result.success()
        }

        val recipe = recipeRepository.getRandomRecipe() ?: return Result.success()
        val lang = AppLocaleHelper.getSavedLanguageCode(applicationContext)
        val localized = recipe.forLanguage(lang)
        val strings = NotificationHelper.stringsFor(applicationContext)
        val title = localized.title.ifBlank { strings.notifyRecipeFallback }
        val description = localized.description.ifBlank { strings.notifyRandomRecipeFallback }
        val body = NotificationHelper.truncate(description)

        NotificationHelper.showRecipeNotification(
            context = applicationContext,
            notificationId = NotificationHelper.ID_RANDOM_RECIPE,
            title = title,
            body = body,
            recipeId = localized.id
        )

        NotificationScheduler.scheduleRandomRecipeNotificationForTomorrow(applicationContext)
        return Result.success()
    }
}
