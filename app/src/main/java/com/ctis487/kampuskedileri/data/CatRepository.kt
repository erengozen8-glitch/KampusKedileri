package com.ctis487.kampuskedileri.data

import kotlinx.coroutines.flow.Flow

/**
 * Ekranlar ve Worker veritabanına sadece buradan erişir.
 * Flow dönenler UI'da collect edilir, suspend olanlar coroutine içinde çağrılır.
 */
class CatRepository(
    private val catDao: CatDao,
    private val sightingDao: SightingDao
) {

    // --- Kediler ---
    val allCats: Flow<List<Cat>> = catDao.observeAll()

    fun searchCats(query: String): Flow<List<Cat>> = catDao.search(query)

    fun observeCat(id: Long): Flow<Cat?> = catDao.observeById(id)

    suspend fun getCat(id: Long): Cat? = catDao.getById(id)

    suspend fun catCount(): Int = catDao.count()

    suspend fun notFedCount(): Int = catDao.countNotFed()

    suspend fun addCat(cat: Cat): Long = catDao.insert(cat)

    suspend fun updateCat(cat: Cat) = catDao.update(cat)

    suspend fun deleteCat(cat: Cat) = catDao.delete(cat)

    suspend fun setFed(id: Long, fed: Boolean) = catDao.setFed(id, fed)

    suspend fun setFavorite(id: Long, favorite: Boolean) = catDao.setFavorite(id, favorite)

    /** Gece Worker'ı için. */
    suspend fun resetAllFed() = catDao.resetAllFed()

    // --- Gözlemler ---
    fun sightingsForCat(catId: Long): Flow<List<Sighting>> = sightingDao.observeForCat(catId)

    val allSightings: Flow<List<SightingWithCat>> = sightingDao.observeAllWithCat()

    /** Gözlemi kaydeder; yer yazıldıysa kedinin "son görüldüğü yer" bilgisini de günceller. */
    suspend fun addSighting(sighting: Sighting): Long {
        val id = sightingDao.insert(sighting)
        if (sighting.location.isNotBlank()) {
            catDao.setLastSeen(sighting.catId, sighting.location)
        }
        return id
    }

    suspend fun deleteSighting(sighting: Sighting) = sightingDao.delete(sighting)

    /** Silinen gözlemi aynı id ile geri koyar ("son görüldüğü yer" değişmez). */
    suspend fun restoreSighting(sighting: Sighting) = sightingDao.insert(sighting)
}
