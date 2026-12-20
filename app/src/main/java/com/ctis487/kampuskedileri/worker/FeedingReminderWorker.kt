package com.ctis487.kampuskedileri.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.ctis487.kampuskedileri.CampusCatsApp
import com.ctis487.kampuskedileri.util.NotificationHelper

/**
 * Her gün belirlenen saatte çalışır: bugün henüz doyurulmamış kedi varsa bildirim gösterir.
 * Elle tetiklenirse (KEY_FORCE) hepsi doyurulmuş olsa bile bildirim gösterir (sunum için).
 */
class FeedingReminderWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val repository = (applicationContext as CampusCatsApp).repository
        val notFedCount = repository.notFedCount()
        val force = inputData.getBoolean(KEY_FORCE, false)
        if (notFedCount > 0 || force) {
            NotificationHelper.showFeedingReminder(applicationContext, notFedCount)
        }
        return Result.success()
    }

    companion object {
        const val KEY_FORCE = "force"
    }
}
