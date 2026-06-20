package com.fridgemate.app.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.fridgemate.app.data.FirebaseRecipeRepository

class DailyRecipeRotationWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        FirebaseRecipeRepository().refreshDailyRecipeForToday()
        NotificationScheduler.rescheduleDailyRecipeRotation(applicationContext)
        return Result.success()
    }
}
