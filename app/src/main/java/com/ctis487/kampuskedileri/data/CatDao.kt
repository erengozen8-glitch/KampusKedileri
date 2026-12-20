package com.ctis487.kampuskedileri.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CatDao {

    @Query("SELECT * FROM cats ORDER BY name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<Cat>>

    @Query(
        "SELECT * FROM cats WHERE name LIKE '%' || :query || '%' " +
            "OR temperament LIKE '%' || :query || '%' " +
            "ORDER BY name COLLATE NOCASE ASC"
    )
    fun search(query: String): Flow<List<Cat>>

    @Query("SELECT * FROM cats WHERE id = :id")
    fun observeById(id: Long): Flow<Cat?>

    @Query("SELECT * FROM cats WHERE id = :id")
    suspend fun getById(id: Long): Cat?

    @Query("SELECT COUNT(*) FROM cats")
    suspend fun count(): Int

    /** Bugün henüz doyurulmamış kedi sayısı (hatırlatma bildirimi için). */
    @Query("SELECT COUNT(*) FROM cats WHERE fedToday = 0")
    suspend fun countNotFed(): Int

    /** Yeni kedi ekler, oluşan id'yi döndürür. */
    @Insert
    suspend fun insert(cat: Cat): Long

    @Update
    suspend fun update(cat: Cat)

    @Delete
    suspend fun delete(cat: Cat)

    @Query("UPDATE cats SET fedToday = :fed WHERE id = :id")
    suspend fun setFed(id: Long, fed: Boolean)

    @Query("UPDATE cats SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: Long, favorite: Boolean)

    @Query("UPDATE cats SET lastSeenLocation = :location WHERE id = :id")
    suspend fun setLastSeen(id: Long, location: String)

    /** Gece Worker'ı bunu çağırır: tüm "mama verildi" kutucukları sıfırlanır. */
    @Query("UPDATE cats SET fedToday = 0")
    suspend fun resetAllFed()
}
