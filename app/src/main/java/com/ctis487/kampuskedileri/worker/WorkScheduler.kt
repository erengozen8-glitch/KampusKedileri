package com.ctis487.kampuskedileri.worker

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ListenableWorker
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.time.Duration
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

/**
 * Günlük arka plan işleri:
 *  - 00:00: mama kutucuklarını sıfırla (ResetFedWorker)
 *  - 17:00: doyurulmamış kedi varsa hatırlat (FeedingReminderWorker)
 * Android pil tasarrufu nedeniyle periyodik işleri birkaç dakika kaydırabilir.
 */
object WorkScheduler {

    private const val RESET_WORK = "daily_reset_fed"
    private const val REMINDER_WORK = "daily_feeding_reminder"
    const val REMINDER_HOUR = 17

    /** Uygulama her açıldığında çağrılır; iş zaten planlıysa dokunmaz (KEEP). */
    fun scheduleDaily(context: Context) {
        val workManager = WorkManager.getInstance(context)
        workManager.enqueueUniquePeriodicWork(
            RESET_WORK,
            ExistingPeriodicWorkPolicy.KEEP,
            dailyRequest<ResetFedWorker>(millisUntil(0, 0))
        )
        workManager.enqueueUniquePeriodicWork(
            REMINDER_WORK,
            ExistingPeriodicWorkPolicy.KEEP,
            dailyRequest<FeedingReminderWorker>(millisUntil(REMINDER_HOUR, 0))
        )
    }

    /** Sunum/test için: sıfırlamayı hemen çalıştırır. */
    fun runResetNow(context: Context) {
        WorkManager.getInstance(context)
            .enqueue(OneTimeWorkRequestBuilder<ResetFedWorker>().build())
    }

    /** Sunum/test için: hatırlatmayı hemen çalıştırır (hepsi doyurulmuş olsa da bildirim gösterir). */
    fun runReminderNow(context: Context) {
        val request = OneTimeWorkRequestBuilder<FeedingReminderWorker>()
            .setInputData(workDataOf(FeedingReminderWorker.KEY_FORCE to true))
            .build()
        WorkManager.getInstance(context).enqueue(request)
    }

    private inline fun <reified W : ListenableWorker> dailyRequest(initialDelayMillis: Long) =
        PeriodicWorkRequestBuilder<W>(24, TimeUnit.HOURS)
            .setInitialDelay(initialDelayMillis, TimeUnit.MILLISECONDS)
            .build()

    /** Şu andan itibaren bir sonraki saat:dakika'ya kalan süre. */
    private fun millisUntil(hour: Int, minute: Int): Long {
        val now = ZonedDateTime.now(ZoneId.systemDefault())
        var next = now.withHour(hour).withMinute(minute).withSecond(0).withNano(0)
        if (!next.isAfter(now)) next = next.plusDays(1)
        return Duration.between(now, next).toMillis()
    }
}
