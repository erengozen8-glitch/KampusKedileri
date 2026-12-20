package com.ctis487.kampuskedileri.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.ctis487.kampuskedileri.CampusCatsApp

/** Her gece yarısı çalışır: tüm kedilerin "bugün mama verildi" işaretini sıfırlar. */
class ResetFedWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val repository = (applicationContext as CampusCatsApp).repository
        repository.resetAllFed()
        return Result.success()
    }
}
