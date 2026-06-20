package com.fridgemate.app.notifications

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.fridgemate.app.FridgeMateApp
import com.fridgemate.app.MainActivity
import com.fridgemate.app.R
import com.fridgemate.app.i18n.AppLocaleHelper
import com.fridgemate.app.i18n.AppStrings

object NotificationHelper {

    const val EXTRA_RECIPE_ID = "recipe_id"

    const val ID_DAILY_RECIPE = 2001
    const val ID_RANDOM_RECIPE = 2002

    fun showRecipeNotification(
        context: Context,
        notificationId: Int,
        title: String,
        body: String,
        recipeId: String
    ) {
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_RECIPE_ID, recipeId)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, FridgeMateApp.CHANNEL_RECIPES)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        context.getSystemService(NotificationManager::class.java)
            .notify(notificationId, notification)
    }

    fun cancelAll(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.cancel(ID_DAILY_RECIPE)
        manager.cancel(ID_RANDOM_RECIPE)
    }

    fun stringsFor(context: Context): AppStrings {
        val code = AppLocaleHelper.getSavedLanguageCode(context)
        return AppStrings.forCode(code)
    }

    fun truncate(text: String, maxLength: Int = 140): String {
        val trimmed = text.trim()
        if (trimmed.length <= maxLength) return trimmed
        return trimmed.take(maxLength - 1).trimEnd() + "…"
    }
}
