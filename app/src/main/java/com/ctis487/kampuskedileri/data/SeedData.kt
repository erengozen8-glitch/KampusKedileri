package com.ctis487.kampuskedileri.data

/**
 * Veritabanı boşsa ilk açılışta örnek kediler ve gözlemler ekler, böylece
 * ekranlar (liste, detay, gözlem günlüğü) kedi eklemeden test edilebilir.
 * Sunumdan önce istemezsek ENABLED = false yapmak yeterli.
 */
object SeedData {

    const val ENABLED = true

    private const val DAY_MS = 24L * 60 * 60 * 1000

    suspend fun seedIfEmpty(repository: CatRepository) {
        if (repository.catCount() > 0) return

        val now = System.currentTimeMillis()

        val pamuk = repository.addCat(
            Cat(
                name = "Pamuk",
                temperament = "uykucu, sevilmeyi sever",
                color = "Beyaz",
                lastSeenLocation = "Kütüphane önü"
            )
        )
        val tekir = repository.addCat(
            Cat(
                name = "Tekir",
                temperament = "oyuncu, meraklı",
                color = "Gri tekir",
                lastSeenLocation = "Yemekhane girişi",
                isFavorite = true
            )
        )
        repository.addCat(
            Cat(
                name = "Karamel",
                temperament = "sakin, insanlara yakın",
                color = "Sarı",
                lastSeenLocation = "Mühendislik binası"
            )
        )
        repository.addCat(
            Cat(
                name = "Zeytin",
                temperament = "ürkek, mama saatini bilir",
                color = "Siyah",
                lastSeenLocation = "Yurt bahçesi"
            )
        )

        // Gözlem günlüğünde tarih başlıklarını denemek için farklı günlerde gözlemler.
        repository.addSighting(
            Sighting(catId = pamuk, note = "Güneşli bankta uyuyordu", location = "Kütüphane önü", timestamp = now)
        )
        repository.addSighting(
            Sighting(catId = tekir, note = "Öğle arası bir top peşinde koşuyordu", location = "Yemekhane girişi", timestamp = now - 1 * DAY_MS)
        )
        repository.addSighting(
            Sighting(catId = pamuk, note = "Bahçede çimenlerde yatıyordu", location = "Rektörlük bahçesi", timestamp = now - 1 * DAY_MS)
        )
        repository.addSighting(
            Sighting(catId = tekir, note = "Öğrencilerden mama aldı", location = "Kafeterya", timestamp = now - 3 * DAY_MS)
        )
    }
}
