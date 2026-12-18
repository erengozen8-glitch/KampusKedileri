package com.ctis487.kampuskedileri.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Kampüsteki bir kedi. Sabit özellikler (isim, huy, renk) ile günlük durum
 * (fedToday) aynı tabloda tutulur. fedToday her gece Worker ile sıfırlanır.
 */
@Entity(tableName = "cats")
data class Cat(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    /** Uygulama klasörüne kaydedilen fotoğrafın yolu (yoksa null). */
    val photoPath: String? = null,
    /** Örn: "oyuncu, uykucu, sevilmeyi sever". */
    val temperament: String = "",
    val color: String = "",
    /** Son görüldüğü yer, yazı olarak. */
    val lastSeenLocation: String = "",
    val isFavorite: Boolean = false,
    /** "Bugün mama verildi" kutucuğu. */
    val fedToday: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
