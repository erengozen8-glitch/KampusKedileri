package com.ctis487.kampuskedileri.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface SightingDao {

    /** Tek bir kedinin gözlemleri, en yeni üstte. */
    @Query("SELECT * FROM sightings WHERE catId = :catId ORDER BY timestamp DESC")
    fun observeForCat(catId: Long): Flow<List<Sighting>>

    /** Tüm kedilerin gözlem günlüğü (kedi bilgisiyle), en yeni üstte. */
    @Transaction
    @Query("SELECT * FROM sightings ORDER BY timestamp DESC")
    fun observeAllWithCat(): Flow<List<SightingWithCat>>

    @Insert
    suspend fun insert(sighting: Sighting): Long

    @Delete
    suspend fun delete(sighting: Sighting)
}
