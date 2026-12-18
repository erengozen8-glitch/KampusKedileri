package com.ctis487.kampuskedileri

import android.app.Application
import com.ctis487.kampuskedileri.data.AppDatabase
import com.ctis487.kampuskedileri.data.CatRepository

/**
 * Uygulama genelinde tek veritabanı ve tek repository.
 * Fragment'ta:  (requireActivity().application as CampusCatsApp).repository
 */
class CampusCatsApp : Application() {
    val database by lazy { AppDatabase.getInstance(this) }
    val repository by lazy { CatRepository(database.catDao(), database.sightingDao()) }
}
