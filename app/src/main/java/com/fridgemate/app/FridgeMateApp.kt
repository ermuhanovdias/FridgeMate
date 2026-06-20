package com.fridgemate.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.fridgemate.app.i18n.AppLocaleHelper
import com.fridgemate.app.notifications.NotificationScheduler

class FridgeMateApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppLocaleHelper.init(this)
        createNotificationChannel()
        NotificationScheduler.scheduleOnAppStart(this)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_RECIPES,
                "Recipe suggestions",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily recipe and random recipe suggestions"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_RECIPES = "fridge_recipe_channel"
    }
}
