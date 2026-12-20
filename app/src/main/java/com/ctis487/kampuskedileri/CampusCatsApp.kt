package com.ctis487.kampuskedileri

import android.app.Application
import com.ctis487.kampuskedileri.data.AppDatabase
import com.ctis487.kampuskedileri.data.CatRepository
import com.ctis487.kampuskedileri.data.SeedData
import com.ctis487.kampuskedileri.worker.WorkScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Uygulama genelinde tek veritabanı ve tek repository.
 * Fragment'ta:  (requireActivity().application as CampusCatsApp).repository
 */
class CampusCatsApp : Application() {
    val database by lazy { AppDatabase.getInstance(this) }
    val repository by lazy { CatRepository(database.catDao(), database.sightingDao()) }

    /** Uygulama ömrü boyunca yaşayan arka plan scope'u (veritabanı işleri için). */
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        WorkScheduler.scheduleDaily(this)
        if (SeedData.ENABLED) {
            applicationScope.launch { SeedData.seedIfEmpty(this@CampusCatsApp, repository) }
        }
    }
}
