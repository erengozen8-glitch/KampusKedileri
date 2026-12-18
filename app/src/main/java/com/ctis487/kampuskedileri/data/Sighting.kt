package com.ctis487.kampuskedileri.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

/** Bir kedinin görüldüğü an: "Bugün şurada gördüm" notu. */
@Entity(
    tableName = "sightings",
    foreignKeys = [
        ForeignKey(
            entity = Cat::class,
            parentColumns = ["id"],
            childColumns = ["catId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("catId")]
)
data class Sighting(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val catId: Long,
    val note: String = "",
    val location: String = "",
    /** Epoch millis; günlükte tarihe göre gruplamak için kullanılır. */
    val timestamp: Long = System.currentTimeMillis()
)

/** Gözlem günlüğünde kedinin adını/fotoğrafını göstermek için birleşik sonuç. */
data class SightingWithCat(
    @Embedded val sighting: Sighting,
    @Relation(parentColumn = "catId", entityColumn = "id")
    val cat: Cat
)
