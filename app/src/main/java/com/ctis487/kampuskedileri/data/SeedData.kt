package com.ctis487.kampuskedileri.data

import android.content.Context
import com.ctis487.kampuskedileri.R

/**
 * Veritabanı boşsa ilk açılışta örnek kediler ve gözlemler ekler, böylece
 * ekranlar (liste, detay, gözlem günlüğü) kedi eklemeden test edilebilir.
 * Sunumdan önce istemezsek ENABLED = false yapmak yeterli.
 */
object SeedData {

    const val ENABLED = true

    private const val DAY_MS = 24L * 60 * 60 * 1000

    suspend fun seedIfEmpty(context: Context, repository: CatRepository) {
        if (repository.catCount() > 0) return

        val now = System.currentTimeMillis()

        val pamuk = repository.addCat(
            Cat(
                name = "Pamuk",
                temperament = context.getString(R.string.seed_pamuk_temperament),
                color = context.getString(R.string.seed_pamuk_color),
                lastSeenLocation = context.getString(R.string.seed_loc_library)
            )
        )
        val tekir = repository.addCat(
            Cat(
                name = "Tekir",
                temperament = context.getString(R.string.seed_tekir_temperament),
                color = context.getString(R.string.seed_tekir_color),
                lastSeenLocation = context.getString(R.string.seed_loc_dining),
                isFavorite = true
            )
        )
        repository.addCat(
            Cat(
                name = "Karamel",
                temperament = context.getString(R.string.seed_karamel_temperament),
                color = context.getString(R.string.seed_karamel_color),
                lastSeenLocation = context.getString(R.string.seed_loc_engineering)
            )
        )
        repository.addCat(
            Cat(
                name = "Zeytin",
                temperament = context.getString(R.string.seed_zeytin_temperament),
                color = context.getString(R.string.seed_zeytin_color),
                lastSeenLocation = context.getString(R.string.seed_loc_dorm)
            )
        )

        // Gözlem günlüğünde tarih başlıklarını denemek için farklı günlerde gözlemler.
        repository.addSighting(
            Sighting(catId = pamuk, note = context.getString(R.string.seed_note_pamuk_bench), location = context.getString(R.string.seed_loc_library), timestamp = now)
        )
        repository.addSighting(
            Sighting(catId = tekir, note = context.getString(R.string.seed_note_tekir_ball), location = context.getString(R.string.seed_loc_dining), timestamp = now - 1 * DAY_MS)
        )
        repository.addSighting(
            Sighting(catId = pamuk, note = context.getString(R.string.seed_note_pamuk_grass), location = context.getString(R.string.seed_loc_rectorate), timestamp = now - 1 * DAY_MS)
        )
        repository.addSighting(
            Sighting(catId = tekir, note = context.getString(R.string.seed_note_tekir_food), location = context.getString(R.string.seed_loc_cafe), timestamp = now - 3 * DAY_MS)
        )
    }
}
